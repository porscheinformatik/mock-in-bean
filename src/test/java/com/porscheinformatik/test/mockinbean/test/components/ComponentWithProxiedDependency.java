package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * A component that holds a dependency on {@link ProxiedMockableComponent}, which is itself
 * a CGLIB proxy at runtime. Used in proxy-related {@code @MockInBean} tests.
 */
@Component
public class ComponentWithProxiedDependency {

    @Resource
    private ProxiedMockableComponent proxiedMockableComponent;

    public String process() {
        return proxiedMockableComponent.getValue();
    }

}

