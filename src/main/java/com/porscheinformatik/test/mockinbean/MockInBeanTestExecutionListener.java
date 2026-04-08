package com.porscheinformatik.test.mockinbean;

import org.junit.jupiter.api.Nested;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.aop.TargetSource;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;
import org.springframework.test.context.support.AbstractTestExecutionListener;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>{@link TestExecutionListener} that handles the creation and injection of {@link Mock}s and
 * {@link Spy}s declared with {@link MockInBean} and {@link SpyInBean} in test classes.
 *
 * <p>New mocks/spies are created and injected {@link #beforeTestMethod(TestContext)}.
 * Original Spring Beans are re-injected in the related Spring Beans {@link #afterTestClass(TestContext)}.
 */
public class MockInBeanTestExecutionListener extends AbstractTestExecutionListener {

    private static final String ORIGINAL_VALUES_ATTRIBUTE_NAME = "MockBeanIn.originalValues";

    private static final Map<Class<?>, TestContext> ROOT_TEST_CONTEXT_TRACKER =
        new ConcurrentHashMap<>(new HashMap<>());

    /**
     * Extracts the mock/spy bean definitions, captures original values, and validates uniqueness.
     */
    @Override
    public void beforeTestClass(TestContext testContext) throws Exception {
        if (isNestedTestClass(testContext.getTestClass())) {
            return;
        }
        ROOT_TEST_CONTEXT_TRACKER.put(testContext.getTestClass(), testContext);
        final InBeanDefinitionsParser parser = new InBeanDefinitionsParser();
        final Class<?> targetTestClass = resolveTestClass(testContext.getTestClass());
        parser.parse(targetTestClass);

        final Set<Field> visitedFields = new HashSet<>();
        final LinkedList<FieldState> originalValues = new LinkedList<>();

        for (Entry<Definition, List<InBeanDefinition>> entry : parser.getDefinitions().entrySet()) {
            final Definition definition = entry.getKey();
            final Class<?> mockOrSpyType = extractClass(definition);
            Field beanField = null;

            for (InBeanDefinition inBeanDefinition : entry.getValue()) {
                final Object inBean = BeanUtils.findBean(
                    inBeanDefinition.clazz, inBeanDefinition.name, testContext.getApplicationContext());
                beanField = BeanUtils.findField(inBean.getClass(), definition.getName(), mockOrSpyType);
                Assert.notNull(beanField, "Cannot find any field for definition: " + definition);
                beanField.setAccessible(true);
                final Object beanFieldValue = ReflectionUtils.getField(beanField, inBean);
                final TargetSource proxyTarget = BeanUtils.getProxyTarget(beanFieldValue);
                final BeanFieldState beanFieldState;
                if (proxyTarget != null && definition instanceof SpyDefinition) {
                    // For spies only: keep the proxy in the field and redirect the proxy's
                    // TargetSource to the spy. This preserves the AOP chain so that aspects
                    // (e.g. @Transactional) still fire when the spied method is called through
                    // the proxy. The proxy is a shared singleton, but spy injection is intentional
                    // for a single target bean anyway.
                    beanFieldState = new ProxiedBeanFieldState(inBean, beanField, beanFieldValue, proxyTarget, definition);
                } else {
                    // For mocks (and non-proxied spies): inject directly into the field.
                    // This is critical for mocks: the proxy is a singleton shared by every bean
                    // that depends on this proxied bean. Mutating the proxy's TargetSource would
                    // leak the mock into ALL those beans, not just the one named in @MockInBean.
                    // Direct injection changes only this one field; all other beans are unaffected.
                    beanFieldState = new BeanFieldState(inBean, beanField, beanFieldValue, definition);
                }
                originalValues.add(beanFieldState);
            }

            Assert.isTrue(
                visitedFields.add(beanField),
                beanField + " can only be mapped once, as a mock or a spy, not both!");

            final Field testField = ReflectionUtils.findField(targetTestClass, definition.getName(), mockOrSpyType);
            assert testField != null;
            testField.setAccessible(true);
            originalValues.add(new TestFieldState(testField, definition));
        }

        testContext.setAttribute(ORIGINAL_VALUES_ATTRIBUTE_NAME, originalValues);
        super.beforeTestClass(testContext);
    }

    /**
     * Creates mocks/spies and injects them into the target beans and the test instance.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void beforeTestMethod(TestContext testContext) throws Exception {
        final TestContext applicableTestContext = ROOT_TEST_CONTEXT_TRACKER
            .get(resolveTestClass(testContext.getTestClass()));
        final Map<Definition, Object> mockOrSpys = new HashMap<>();
        final LinkedList<FieldState> fieldStates =
            (LinkedList<FieldState>) applicableTestContext.getAttribute(ORIGINAL_VALUES_ATTRIBUTE_NAME);
        final Map<Object, Object> spyTracker = new IdentityHashMap<>();

        // First pass: create all mocks and spies
        assert fieldStates != null;
        fieldStates.stream()
            .filter(BeanFieldState.class::isInstance)
            .map(BeanFieldState.class::cast)
            .forEach(fieldState -> {
                if (!mockOrSpys.containsKey(fieldState.definition)) {
                    Object mockOrSpy = fieldState.createMockOrSpy();
                    mockOrSpys.put(fieldState.definition, mockOrSpy);
                    if (fieldState.definition instanceof SpyDefinition) {
                        spyTracker.put(fieldState.originalValue, mockOrSpy);
                    }
                }
            });

        // Second pass: inject mocks/spies into beans and test instance (handling mocks-in-spies)
        // Use `testContext` (current method context) for resolving targets so that TestFieldState
        // always injects into the current test instance, not the stale class-level context.
        fieldStates.forEach(fieldState -> {
            final Object mockOrSpy = mockOrSpys.get(fieldState.definition);
            final Object bean = fieldState.resolveTarget(testContext);
            // For BeanFieldState the actual injected value may differ from the mock/spy
            // (e.g. ProxiedBeanFieldState keeps the proxy in the bean field so the AOP
            // chain stays intact, while the test field always receives the plain mock/spy).
            final Object valueToInject = (fieldState instanceof BeanFieldState bfs)
                ? bfs.getValueToInjectIntoBean(mockOrSpy)
                : mockOrSpy;
            inject(fieldState.field, bean, valueToInject);
            Optional.ofNullable(spyTracker.get(bean))
                .ifPresent(spy -> inject(fieldState.field, spy, valueToInject));
        });

        super.beforeTestMethod(testContext);
    }

    /**
     * Restores original Spring Bean field values in all target beans.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void afterTestClass(TestContext testContext) throws Exception {
        if (isNestedTestClass(testContext.getTestClass())) {
            return;
        }
        ((LinkedList<FieldState>) Objects.requireNonNull(testContext.getAttribute(ORIGINAL_VALUES_ATTRIBUTE_NAME))).stream()
            .filter(BeanFieldState.class::isInstance)
            .map(BeanFieldState.class::cast)
            .forEach(fieldState -> fieldState.rollback(testContext));
        ROOT_TEST_CONTEXT_TRACKER.remove(testContext.getTestClass());
        super.afterTestClass(testContext);
    }

    private void inject(Field field, Object inObject, Object toInject) {
        ReflectionUtils.setField(field, inObject, toInject);
    }

    private Class<?> extractClass(Definition definition) {
        Type type = definition.getResolvableType().getType();
        if (type instanceof ParameterizedType parameterized) {
            type = parameterized.getRawType();
        }
        return (Class<?>) type;
    }

    private Class<?> resolveTestClass(Class<?> candidate) {
        if (isNestedTestClass(candidate)) {
            return resolveTestClass(candidate.getEnclosingClass());
        }
        return candidate;
    }

    private boolean isNestedTestClass(Class<?> candidate) {
        return AnnotationUtils.isAnnotationDeclaredLocally(Nested.class, candidate)
            && candidate.getEnclosingClass() != null;
    }

}
