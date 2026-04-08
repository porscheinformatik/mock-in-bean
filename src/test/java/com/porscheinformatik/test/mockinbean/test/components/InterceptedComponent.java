package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class InterceptedComponent {

    @Resource
    private MockableComponent1 mockableComponent1;

    public void process() {
        mockableComponent1.doSomething();
    }

}
