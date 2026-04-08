package com.porscheinformatik.test.mockinbean.test.components;

import org.springframework.stereotype.Component;

/**
 * Concrete service that extends {@link AbstractInheritedServiceBase} without overriding
 * {@code getValue()}. Spring AOP wraps this bean in a CGLIB proxy via
 * {@link ConcreteInheritedServiceAspect}. When the proxy invokes {@code getValue()}, the
 * join-point method's declaring class is {@code AbstractInheritedServiceBase} — not the interface
 * — which is what triggers the {@code AopInvocationException} if the mock is only an interface mock.
 */
@Component
public class ConcreteInheritedService extends AbstractInheritedServiceBase {
    // getValue() intentionally NOT overridden — inherited from AbstractInheritedServiceBase
}
