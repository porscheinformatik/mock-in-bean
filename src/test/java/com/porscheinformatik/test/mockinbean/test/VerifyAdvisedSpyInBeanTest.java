package com.porscheinformatik.test.mockinbean.test;

import static org.mockito.Mockito.verify;

import com.porscheinformatik.test.mockinbean.SpyInBean;
import com.porscheinformatik.test.mockinbean.test.VerifyAdvisedSpyInBeanTest.Config.AnAspect;
import com.porscheinformatik.test.mockinbean.test.VerifyAdvisedSpyInBeanTest.Config.LoggingService;
import com.porscheinformatik.test.mockinbean.test.VerifyAdvisedSpyInBeanTest.Config.ProviderService;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.TestExecutionListeners.MergeMode;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Covering test case from <a href="https://github.com/inkassso/mock-in-bean-issue-23">mock-in-bean-issue-23</a>
 */
@TestExecutionListeners(value = {VerifyAdvisedSpyInBeanTest.class}, mergeMode = MergeMode.MERGE_WITH_DEFAULTS)
@SpringBootTest
public class VerifyAdvisedSpyInBeanTest implements TestExecutionListener, Ordered {

    @org.springframework.boot.test.context.TestConfiguration
    static class Config {

        @Aspect
        @Component
        public static class AnAspect {

            private final AtomicInteger invocationCounter = new AtomicInteger();

            @Before("execution(* com.porscheinformatik.test.mockinbean.test.VerifyAdvisedSpyInBeanTest.Config.ProviderService.provideValue())")
            public void run() {
                invocationCounter.incrementAndGet();
            }
        }

        @Service
        public static class ProviderService {
            public String provideValue() {
                return "";
            }
        }

        @Component
        public static class LoggingService {

            @Autowired
            private ProviderService providerService;

            public String logCurrentValue() {
                return providerService.provideValue();
            }
        }
    }

    @Autowired
    protected LoggingService loggingService;

    @Autowired
    protected AnAspect anAspect;

    @SpyInBean(LoggingService.class)
    private ProviderService providerService;

    @Test
    void testAspectInvocation() {
        int initialCounterValue = anAspect.invocationCounter.get();
        loggingService.logCurrentValue();
        Assertions.assertEquals(initialCounterValue + 1, anAspect.invocationCounter.get());
        // verify(spy) goes directly to the spy — it bypasses the Spring AOP proxy, so the
        // aspect is NOT triggered again. The counter must stay at initialCounterValue + 1.
        verify(providerService).provideValue();
        Assertions.assertEquals(initialCounterValue + 1, anAspect.invocationCounter.get());
    }

    @Test
    void testSpyAnswer() {
        Mockito.doAnswer(_ -> "value").when(providerService).provideValue();
        Assertions.assertEquals("value", loggingService.logCurrentValue());
    }

    @Override
    public void afterTestClass(TestContext testContext) {
        final ApplicationContext applicationContext = testContext.getApplicationContext();

        // ensure context clean
        final Object loggingServiceBean = applicationContext.getBean(LoggingService.class);
        final Object providerServiceInBean = ReflectionTestUtils.getField(loggingServiceBean, "providerService");
        Assertions.assertFalse(TestUtils.isMockOrSpy(providerServiceInBean));
        Assertions.assertSame(applicationContext.getBean(ProviderService.class), providerServiceInBean);

        // ensure aspect invoked
        // Each test method triggers the aspect exactly once (via loggingService.logCurrentValue()).
        // verify(spy) does NOT go through the proxy, so it does not contribute additional triggers.
        // 2 test methods × 1 trigger each = 2 total.
        final AnAspect anAspect = applicationContext.getBean(AnAspect.class);
        Assertions.assertEquals(2, anAspect.invocationCounter.get());
    }

    @Override
    public int getOrder() {
        return Integer.MAX_VALUE;
    }
}
