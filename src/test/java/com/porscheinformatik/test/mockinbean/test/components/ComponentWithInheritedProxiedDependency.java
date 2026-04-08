package com.porscheinformatik.test.mockinbean.test.components;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * A component whose dependency is typed as the {@link InheritedServiceInterface} interface,
 * while the actual bean at runtime is {@link ConcreteInheritedService} wrapped in a CGLIB proxy.
 * Used to reproduce the scenario where mocking only the interface type causes an
 * {@code AopInvocationException} at invocation time.
 */
@Component
public class ComponentWithInheritedProxiedDependency {

    @Resource
    private InheritedServiceInterface inheritedService;

    public String process() {
        return inheritedService.getValue();
    }

}
