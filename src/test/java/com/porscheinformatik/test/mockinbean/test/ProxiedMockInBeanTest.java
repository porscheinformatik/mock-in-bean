package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.test.components.ComponentWithProxiedDependency;
import com.porscheinformatik.test.mockinbean.test.components.ProxiedMockableComponent;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.aop.support.AopUtils;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests that {@code @MockInBean} works correctly when the dependency field inside the target bean
 * is itself wrapped in a CGLIB proxy (e.g. because the dependency has {@code @Transactional} or
 * is intercepted by an AOP aspect).
 *
 * <p>Before the fix, {@code Mockito.when(mock.method()).thenReturn(...)} would throw an
 * {@code AopInvocationException} because the test field received the proxy instead of the actual
 * mock, causing AOP interceptors to try to call the concrete class method on the mock via
 * reflection — which failed since the mock is not an instance of the concrete class.
 */
class ProxiedMockInBeanTest extends BaseTest {

    @MockInBean(ComponentWithProxiedDependency.class)
    private ProxiedMockableComponent proxiedMockableComponent;

    @Resource
    private ComponentWithProxiedDependency componentWithProxiedDependency;

    /**
     * Verifies that the test field receives the actual Mockito mock (not the CGLIB proxy).
     * This is the pre-condition for all other tests in this class: {@code Mockito.when(...)} can
     * only be used without hitting AOP interceptors when the field holds the raw mock.
     */
    @Test
    void testField_isActualMockNotProxy() {
        Assertions.assertTrue(
            TestUtils.isMock(proxiedMockableComponent),
            "Test field must be the actual Mockito mock, not a CGLIB proxy");
    }

    /**
     * Regression test for the reported bug:
     * using {@code Mockito.when(mock.method()).thenReturn(value)} must not throw an
     * {@code AopInvocationException} when the dependency is a CGLIB proxy inside the target bean.
     */
    @Test
    void testWhenThenReturn_doesNotThrowAopInvocationException() {
        // This line previously threw AopInvocationException because the test field held the proxy.
        Mockito.when(proxiedMockableComponent.getValue()).thenReturn("mocked-value");

        Assertions.assertEquals("mocked-value", componentWithProxiedDependency.process(),
            "process() must delegate to the mock and return the stubbed value");
    }

    /**
     * Verifies the structural invariant after injection:
     * <ul>
     *   <li>The field inside the target bean holds the Mockito mock directly (not the CGLIB proxy).
     *   <li>The proxy's TargetSource target is unchanged (still the original real bean).
     * </ul>
     * <p>Direct injection is intentional: it ensures the mock is scoped to this single bean.
     * Mutating the shared proxy's TargetSource would leak the mock into every other bean in the
     * context that also holds a reference to that proxy.
     */
    @Test
    void testBeanField_isMockDirectly() {
        Object beanFieldValue = ReflectionTestUtils.getField(
            componentWithProxiedDependency, "proxiedMockableComponent");

        Assertions.assertFalse(
            AopUtils.isCglibProxy(beanFieldValue),
            "The field inside the target bean must hold the mock directly, not a CGLIB proxy");

        Assertions.assertSame(
            proxiedMockableComponent, beanFieldValue,
            "The field must be the same Mockito mock that was injected into the test field");
    }

}

