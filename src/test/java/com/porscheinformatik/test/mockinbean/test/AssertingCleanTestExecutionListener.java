package com.porscheinformatik.test.mockinbean.test;

import org.junit.jupiter.api.Assertions;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;
import org.springframework.util.ReflectionUtils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Ensures that the context is clean after the test (i.e. no Spring bean contains a mock or a spy).
 * Also verifies that CGLIB-proxied fields have their original (non-mock) bean restored as the
 * proxy's target — covering the proxied-bean rollback path.
 */
class AssertingCleanTestExecutionListener implements TestExecutionListener, Ordered {

    @Override
    public void afterTestClass(TestContext testContext) {
        final AtomicInteger verifiedCounter = new AtomicInteger();
        final ApplicationContext applicationContext = testContext.getApplicationContext();
        for (String beanName : applicationContext.getBeanDefinitionNames()) {
            final Object bean = applicationContext.getBean(beanName);
            if (bean.getClass().getName().startsWith("com.porscheinformatik.test.mockinbean.test.components")) {
                ReflectionUtils.doWithFields(bean.getClass(), field -> {
                    field.setAccessible(true);
                    Object fieldValue = field.get(bean);
                    Assertions.assertFalse(TestUtils.isMockOrSpy(fieldValue),
                        "Field " + field.getName() + " in " + bean.getClass().getSimpleName()
                            + " must not contain a mock/spy after test class cleanup");
                    // For proxied fields: also assert that the proxy's target is not a mock/spy.
                    if (AopUtils.isCglibProxy(fieldValue)) {
                        try {
                            Object proxyTarget = ((Advised) fieldValue).getTargetSource().getTarget();
                            Assertions.assertFalse(TestUtils.isMockOrSpy(proxyTarget),
                                "CGLIB proxy target of field " + field.getName() + " in "
                                    + bean.getClass().getSimpleName()
                                    + " must not contain a mock/spy after test class cleanup");
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to inspect proxy target for field "
                                + field.getName(), e);
                        }
                    }
                    verifiedCounter.getAndIncrement();
                });
            }
        }
        Assertions.assertTrue(verifiedCounter.get() >= 10);
    }

    @Override
    public int getOrder() {
        return Integer.MAX_VALUE;
    }

}


