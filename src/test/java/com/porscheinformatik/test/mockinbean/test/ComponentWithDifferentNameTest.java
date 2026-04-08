package com.porscheinformatik.test.mockinbean.test;

import com.porscheinformatik.test.mockinbean.MockInBean;
import com.porscheinformatik.test.mockinbean.test.components.MockableComponent1;
import com.porscheinformatik.test.mockinbean.test.components.TestComponent1;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ComponentWithDifferentNameTest extends BaseTest {

    @MockInBean(TestComponent1.class)
    private MockableComponent1 differentName;

    @Resource
    private TestComponent1 testComponent1;

    @Test
    public void test() {
        Assertions.assertTrue(TestUtils.isMock(differentName));
        Assertions.assertSame(differentName, ReflectionTestUtils.getField(testComponent1, "mockableComponent1"));
    }

}
