package com.porscheinformatik.test.mockinbean;

import org.springframework.aop.TargetSource;
import org.springframework.test.context.TestContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Field;

/**
 * Special kind of {@link BeanFieldState} for proxied beans (e.g. those wrapped by AOP aspects).<br>
 * The mock/spy is not injected into the {@code field} directly but into the {@code target} of the
 * proxy's {@link TargetSource}.
 */
class ProxiedBeanFieldState extends BeanFieldState {

    private static void setTargetSourceValue(TargetSource targetSource, Object value) {
        ReflectionTestUtils.setField(targetSource, "target", value);
    }

    final TargetSource proxyTargetSource;
    final Object proxyTargetOriginalValue;

    ProxiedBeanFieldState(Object inBean, Field beanField, Object beanFieldValue,
            TargetSource proxyTargetSource, Definition definition) throws Exception {
        super(inBean, beanField, beanFieldValue, definition);
        this.proxyTargetSource = proxyTargetSource;
        this.proxyTargetOriginalValue = proxyTargetSource.getTarget();
    }

    @Override
    public void rollback(TestContext testContext) {
        setTargetSourceValue(proxyTargetSource, proxyTargetOriginalValue);
    }

    @Override
    public Object createMockOrSpy() {
        Object mockOrSpy = definition.create(proxyTargetOriginalValue);
        setTargetSourceValue(proxyTargetSource, mockOrSpy);
        return mockOrSpy;
    }

    /**
     * Returns the proxy wrapper so that the bean's field keeps pointing to the proxy (with
     * the mock already set as its target). This preserves the AOP chain for the bean under test
     * while still allowing {@code Mockito.when(...)} to work directly on the mock in the test.
     */
    @Override
    Object getValueToInjectIntoBean(Object mockOrSpy) {
        return originalValue; // originalValue is the proxy
    }

}
