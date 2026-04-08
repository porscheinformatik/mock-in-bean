package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.test.components.AnotherComponentWithProxiedDependency;
import com.porscheinformatik.test.mockinbean.test.components.ComponentWithProxiedDependency;
import com.porscheinformatik.test.mockinbean.test.components.ProxiedMockableComponent;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Regression test for the bug where {@code @MockInBean} with a proxied dependency would mutate
 * the shared CGLIB proxy's {@code TargetSource}, leaking the mock into <em>every</em> bean in the
 * context that held a reference to that proxy — not just the one declared in the annotation.
 *
 * <p>The fix injects the mock directly into the target bean's field instead of replacing the
 * proxy's target. This ensures that only {@link ComponentWithProxiedDependency} uses the mock
 * while {@link AnotherComponentWithProxiedDependency} keeps using the real bean.
 */
class ProxiedMockInBeanIsolationTest extends BaseTest {

    @MockInBean(ComponentWithProxiedDependency.class)
    private ProxiedMockableComponent proxiedMockableComponent;

    @Resource
    private ComponentWithProxiedDependency componentWithProxiedDependency;

    @Resource
    private AnotherComponentWithProxiedDependency anotherComponentWithProxiedDependency;

    /**
     * The targeted bean must use the mock and return the stubbed value.
     */
    @Test
    void targetedBean_usesMock() {
        Mockito.when(proxiedMockableComponent.getValue()).thenReturn("mocked");
        Assertions.assertEquals("mocked", componentWithProxiedDependency.process());
    }

    /**
     * The non-targeted bean must still use the real bean.
     * Before the fix, this would also silently use the mock because the shared proxy's
     * TargetSource had been replaced — causing the stub to be returned here too.
     */
    @Test
    void nonTargetedBean_usesRealBean() {
        Mockito.when(proxiedMockableComponent.getValue()).thenReturn("mocked");
        // The real ProxiedMockableComponent.getValue() throws UnsupportedOperationException.
        // If the mock leaked into this bean, "mocked" would be returned instead and the
        // assertion would fail silently (or the exception would not be thrown).
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            anotherComponentWithProxiedDependency::process,
            "Non-targeted bean must still invoke the real (unproxied) implementation");
    }

}
