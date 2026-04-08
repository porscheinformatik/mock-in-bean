package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.MockInBeans;
import com.porscheinformatik.test.mockinbean.test.components.MockableComponent1;
import com.porscheinformatik.test.mockinbean.test.components.MockableComponent2;
import com.porscheinformatik.test.mockinbean.test.components.TestComponent1;
import com.porscheinformatik.test.mockinbean.test.components.TestComponent2;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class MockInBeanTest extends MockInBeanBaseTest {

    @MockInBeans({
        @MockInBean(TestComponent1.class),
        @MockInBean(TestComponent2.class)
    })
    private MockableComponent1 mockableComponent1;

    @MockInBean(TestComponent1.class)
    private MockableComponent2 mockableComponent2;

    /** Note: Will fail if run individually — run as a class. */
    @Test
    public void test() {
        Assertions.assertTrue(TestUtils.isMock(mockableComponent1));
        Assertions.assertSame(mockableComponent1, ReflectionTestUtils.getField(testComponent1, "mockableComponent1"));
        Assertions.assertSame(mockableComponent1, ReflectionTestUtils.getField(testComponent2, "mockableComponent1"));

        Assertions.assertTrue(TestUtils.isMock(mockableComponent2));
        Assertions.assertSame(mockableComponent2, ReflectionTestUtils.getField(testComponent1, "mockableComponent2"));
        Assertions.assertNotSame(mockableComponent2, ReflectionTestUtils.getField(testComponent2, "mockableComponent2"));
        Assertions.assertFalse(TestUtils.isMockOrSpy(ReflectionTestUtils.getField(testComponent2, "mockableComponent2")));
    }

    @Override
    MockableComponent1 getMockableComponent1() {
        return mockableComponent1;
    }

    @Override
    MockableComponent2 getMockableComponent2() {
        return mockableComponent2;
    }

}
