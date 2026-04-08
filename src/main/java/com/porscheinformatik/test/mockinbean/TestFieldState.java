package com.porscheinformatik.test.mockinbean;

import org.springframework.test.context.TestContext;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * {@link FieldState} for the annotated field on the test class itself.
 * Resolves to the test instance so the mock/spy can be injected into it.
 */
class TestFieldState extends FieldState {

    TestFieldState(Field field, Definition definition) {
        super(field, definition);
    }

    @Override
    public Object resolveTarget(TestContext testContext) {
        Object instance = testContext.getTestInstance();
        // For @Nested tests, walk up enclosing instances via synthetic this$0 until we find
        // the instance that actually declares the annotated field.
        while (instance != null && !field.getDeclaringClass().isAssignableFrom(instance.getClass())) {
            try {
                var field = Arrays.stream(instance.getClass().getDeclaredFields()).filter(e -> e.getName().startsWith("this$")).findFirst();
                java.lang.reflect.Field outer = field.orElseThrow(NoSuchFieldException::new);
                outer.setAccessible(true);
                instance = outer.get(instance);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                instance = null;
            }
        }
        return instance;
    }

}
