package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.test.components.ComponentWithInheritedProxiedDependency;
import com.porscheinformatik.test.mockinbean.test.components.InheritedServiceInterface;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.aop.support.AopUtils;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Regression test for the case where a {@code @MockInBean} field is typed as an interface, but
 * the underlying Spring bean is a concrete class that extends an abstract base class and does NOT
 * override the interface method. In that scenario the CGLIB proxy's join-point method is declared
 * on the abstract base class, and {@code Method.invoke(target, args)} requires the target to be an
 * instance of that base class — not just the interface.
 *
 * <p>Without the fix, calling {@code paymentRequestDeleteHistorizeBatchService.doWorkForCountry(...)}
 * (or any equivalent invocation) would throw:
 * <pre>
 *   org.springframework.aop.AopInvocationException: AOP configuration seems to be invalid:
 *   tried calling method [... AbstractInheritedServiceBase.getValue(...)] on target [...]
 *   Caused by: java.lang.IllegalArgumentException: object of type
 *   InheritedServiceInterface$MockitoMock$... is not an instance of AbstractInheritedServiceBase
 * </pre>
 */
class ProxiedMockInBeanWithClassHierarchyTest extends BaseTest {

    /**
     * The test field is typed as the INTERFACE — this is the condition that previously caused the
     * bug: MockDefinition would create {@code mock(InheritedServiceInterface.class)}, which does
     * not extend {@code AbstractInheritedServiceBase}, causing CGLIB proxy invocation to fail.
     */
    @MockInBean(ComponentWithInheritedProxiedDependency.class)
    private InheritedServiceInterface inheritedService;

    @Resource
    private ComponentWithInheritedProxiedDependency componentWithInheritedProxiedDependency;

    /**
     * Regression test: stubbing the mock and then invoking the method through the CGLIB proxy
     * chain must not throw {@code AopInvocationException}.
     */
    @Test
    void testWhenThenReturn_doesNotThrowAopInvocationExceptionWithClassHierarchy() {
        Mockito.when(inheritedService.getValue()).thenReturn("mocked-inherited-value");

        Assertions.assertEquals("mocked-inherited-value",
            componentWithInheritedProxiedDependency.process(),
            "process() must delegate to the mock and return the stubbed value");
    }

    /**
     * Verifies the test field receives the actual Mockito mock (not the proxy), which is required
     * for {@code Mockito.when(...)} to work without hitting AOP interceptors.
     */
    @Test
    void testField_isActualMockNotProxy() {
        Assertions.assertTrue(
            TestUtils.isMock(inheritedService),
            "Test field must be the actual Mockito mock, not a CGLIB proxy");
    }

    /**
     * Verifies the structural invariant: the bean field holds the mock directly (not the proxy),
     * ensuring the mock is scoped to this single bean and does not affect other beans in the
     * context that share the same CGLIB proxy.
     */
    @Test
    void testBeanField_isMockDirectly() {
        Object beanFieldValue = ReflectionTestUtils.getField(
            componentWithInheritedProxiedDependency, "inheritedService");

        Assertions.assertFalse(
            AopUtils.isCglibProxy(beanFieldValue),
            "The field inside the target bean must hold the mock directly, not a CGLIB proxy");

        Assertions.assertSame(inheritedService, beanFieldValue,
            "The field must be the same Mockito mock that was injected into the test field");
    }

}
