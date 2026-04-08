package com.porscheinformatik.test.mockinbean.test.components;

import org.springframework.stereotype.Component;

/**
 * A component that is intentionally wrapped in a CGLIB proxy by
 * {@link ProxiedMockableComponentAspect}. Used to test that {@code @MockInBean} correctly handles
 * the case where the dependency field inside a target bean holds a proxy, not the raw bean.
 */
@Component
public class ProxiedMockableComponent {

    public String getValue() {
        throw new UnsupportedOperationException("real getValue() must not be called in tests");
    }

}

