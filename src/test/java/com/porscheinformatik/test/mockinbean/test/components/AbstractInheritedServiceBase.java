package com.porscheinformatik.test.mockinbean.test.components;

/**
 * Abstract base class that provides a concrete implementation of {@link InheritedServiceInterface#getValue()}.
 * {@link ConcreteInheritedService} extends this class without overriding {@code getValue()}, so the
 * method's declaring class stays {@code AbstractInheritedServiceBase}. This is the key condition
 * that triggers the {@code AopInvocationException} bug when a CGLIB-proxied bean's mock is created
 * only from the interface type rather than the concrete class.
 */
public abstract class AbstractInheritedServiceBase implements InheritedServiceInterface {

    @Override
    public String getValue() {
        throw new UnsupportedOperationException("real getValue() must not be called in tests");
    }

}
