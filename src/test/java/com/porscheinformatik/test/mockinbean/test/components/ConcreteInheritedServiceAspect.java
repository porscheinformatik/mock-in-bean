package com.porscheinformatik.test.mockinbean.test.components;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * Aspect that intercepts {@link ConcreteInheritedService} methods, causing Spring AOP to wrap
 * that bean in a CGLIB proxy. This simulates the real-world scenario where a service implementing
 * an interface AND extending an abstract base class is wrapped by a transactional or other proxy.
 */
@Aspect
@Component
public class ConcreteInheritedServiceAspect {

    @Before("execution(* com.porscheinformatik.test.mockinbean.test.components.AbstractInheritedServiceBase+.*(..))")
    public void intercept() {
    }

}
