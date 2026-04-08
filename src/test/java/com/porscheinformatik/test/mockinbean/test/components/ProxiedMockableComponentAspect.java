package com.porscheinformatik.test.mockinbean.test.components;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
/**
 * Aspect that intercepts ProxiedMockableComponent methods, causing Spring AOP to wrap
 * that bean in a CGLIB proxy. This simulates the real-world case where a dependency injected
 * into another bean is itself an AOP proxy (e.g. due to @Transactional).
 */
@Aspect
@Component
public class ProxiedMockableComponentAspect {
    @Before("execution(* com.porscheinformatik.test.mockinbean.test.components.ProxiedMockableComponent.*(..))")
    public void intercept() {
    }
}
