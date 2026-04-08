package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.MockInBeans;
import com.porscheinformatik.test.mockinbean.test.components.MockableComponent1;
import com.porscheinformatik.test.mockinbean.test.components.TestComponent3;
import com.porscheinformatik.test.mockinbean.test.components.TestComponentOn3;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class MultipleComponentsThroughInheritanceTest extends BaseTest {

    @MockInBeans({
        @MockInBean(TestComponentOn3.class),
        @MockInBean(value = TestComponent3.class, name = "testComponent3"),
    })
    private MockableComponent1 mockableComponent1;

    @Resource
    private TestComponentOn3 testComponentOn3;

    @Resource
    private TestComponent3 testComponent3;

    @Test
    public void test() {
        Assertions.assertTrue(TestUtils.isMock(mockableComponent1));
        Assertions.assertSame(mockableComponent1, ReflectionTestUtils.getField(testComponentOn3, "mockableComponent1"));
        Assertions.assertSame(mockableComponent1, ReflectionTestUtils.getField(testComponent3, "mockableComponent1"));
        Assertions.assertFalse(TestUtils.isMockOrSpy(ReflectionTestUtils.getField(testComponentOn3, "mockableComponent2")));
        Assertions.assertFalse(TestUtils.isMockOrSpy(ReflectionTestUtils.getField(testComponent3, "mockableComponent2")));
    }

}
