package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class TestComponentInterfaceImpl implements TestComponentInterface {

    @Resource
    private TestComponent1 testComponent1;

}
