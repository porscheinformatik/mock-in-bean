package com.porscheinformatik.test.mockinbean;

import org.springframework.test.context.TestContext;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

class BeanFieldState extends FieldState {

    final Object bean;
    final Object originalValue;

    BeanFieldState(Object bean, Field field, Object originalValue, Definition definition) {
        super(field, definition);
        this.bean = bean;
        this.originalValue = originalValue;
    }

    @Override
    public Object resolveTarget(TestContext testContext) {
        return bean;
    }

    void rollback(TestContext testContext) {
        ReflectionUtils.setField(field, resolveTarget(testContext), originalValue);
    }

    Object createMockOrSpy() {
        return definition.create(originalValue);
    }

    /**
     * Returns the value that should be injected into the bean's field.
     * For normal (non-proxied) beans this is the mock/spy itself.
     * Proxied-bean subclasses may override this to return the proxy wrapper instead,
     * keeping the AOP chain intact while the mock/spy is set as the proxy's target.
     *
     * @param mockOrSpy the mock or spy created for this field
     * @return the value to inject into the bean's field
     */
    Object getValueToInjectIntoBean(Object mockOrSpy) {
        return mockOrSpy;
    }

}
