package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * A second component that depends on {@link ProxiedMockableComponent}.
 * Used in isolation tests to verify that {@code @MockInBean} on
 * {@link ComponentWithProxiedDependency} does NOT leak the mock into this bean.
 */
@Component
public class AnotherComponentWithProxiedDependency {

    @Resource
    private ProxiedMockableComponent proxiedMockableComponent;

    public String process() {
        return proxiedMockableComponent.getValue();
    }

}
