package com.porscheinformatik.test.mockinbean.test.components;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InterceptedComponentAspect {

    @Before("execution(* com.porscheinformatik.test.mockinbean.test.components.InterceptedComponent.*(..))")
    public void intercept() {
    }

}
