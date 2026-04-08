package com.porscheinformatik.test.mockinbean;

import org.springframework.test.context.TestContext;

import java.lang.reflect.Field;

/**
 * Base state holder for a field involved in mock/spy injection.
 */
abstract class FieldState {

    final Field field;
    final Definition definition;

    FieldState(Field field, Definition definition) {
        this.field = field;
        this.definition = definition;
    }

    /**
     * Resolves the target object (the bean or test instance) for injection.
     */
    abstract Object resolveTarget(TestContext testContext);

}
