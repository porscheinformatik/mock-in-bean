package com.porscheinformatik.test.mockinbean;

import org.mockito.MockSettings;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;
import org.springframework.test.context.bean.override.mockito.MockReset;

import static org.mockito.Mockito.mock;

class MockDefinition extends Definition {

    MockDefinition(String name, ResolvableType type) {
        super(name, type);
    }

    @Override
    @SuppressWarnings("unchecked")
    <T> T create(Object originalValue) {
        MockSettings settings = MockReset.withSettings(MockReset.AFTER);
        settings.name(name);
        // When an original (non-proxy) value is provided, mock its concrete class so that the mock
        // extends the same class hierarchy. This is required when the mock is set as the target of a
        // CGLIB proxy: the proxy's join-point method is resolved against the concrete class (or its
        // abstract parent), and Method.invoke(target, args) requires target to be an instance of
        // that class. Mocking only the declared interface would fail with IllegalArgumentException.
        Class<?> typeToMock = (originalValue != null && !AopUtils.isAopProxy(originalValue))
            ? originalValue.getClass()
            : resolvableType.resolve();
        return (T) mock(typeToMock, settings);
    }

}
