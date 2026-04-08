package com.porscheinformatik.test.mockinbean;

/**
 * Holds the class and optional name of a Spring Bean in which a mock/spy should be injected.
 */
class InBeanDefinition {

    final Class<?> clazz;
    final String name;

    InBeanDefinition(Class<?> clazz, String name) {
        this.clazz = clazz;
        this.name = name;
    }

}
