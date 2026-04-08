package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class GenericTestComponent {

    @Resource
    private GenericMockableComponent<String> genericMockableComponent;

}
