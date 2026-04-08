package com.porscheinformatik.test.mockinbean.test.components;

/**
 * Interface used to test that {@code @MockInBean} works correctly when the dependency field
 * is typed as an interface but the underlying bean is a concrete class extending an abstract base.
 */
public interface InheritedServiceInterface {

    String getValue();

}
