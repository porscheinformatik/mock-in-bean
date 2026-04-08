package com.porscheinformatik.test.mockinbean.test.annotations;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.test.components.TestComponent1;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@MockInBean(TestComponent1.class)
public @interface MockInBeanWithCustomName {
}
