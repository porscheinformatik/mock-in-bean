package com.porscheinformatik.test.mockinbean;

import org.mockito.Spy;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * <p>Annotation used to inject a Mockito {@link Spy} of a Spring Bean into another Spring Bean for the
 * duration of a test.
 * <p>This is a convenient alternative to {@link MockitoSpyBean @MockitoSpyBean} that provides surgical spy
 * injection without dirtying or polluting the Spring context:<br>
 * Spies are injected for every test method and the original Spring Bean(s) are re-injected after the
 * test class is done.
 * <hr>
 * <p><strong>Example:</strong><br>
 * Assuming you have the following service:<br>
 * <pre class="code">
 * &#064;Service
 * public class MyService {
 *
 *     &#064;Autowired
 *     private ExpensiveProcessor expensiveProcessor;
 *
 *     public Object process() {
 *         return expensiveProcessor.returnSomethingExpensive();
 *     }
 * }
 * </pre>
 * You can create a test that spies on the real {@code ExpensiveProcessor}:
 * <pre class="code">
 * &#064;SpringBootTest
 * public class MyServiceTest {
 *
 *     &#064;SpyInBean(MyService.class)
 *     private ExpensiveProcessor expensiveProcessor;
 *
 *     &#064;Autowired
 *     private MyService myService;
 *
 *     &#064;Test
 *     public void test() {
 *         myService.process();
 *         Mockito.verify(expensiveProcessor).returnSomethingExpensive();
 *     }
 * }
 * </pre>
 * <hr>
 * <p>In case the bean in which you are trying to inject a spy has multiple instances registered in the
 * context, you can specify the {@link #name() name} of the bean:
 * <pre class="code">
 * &#064;SpyInBean(value = MyService.class, name = "nameOfMyService")
 * private ExpensiveProcessor expensiveProcessor;
 * </pre>
 * <hr>
 * <p>You can also inject your spy in multiple beans by repeating the annotation:
 * <pre class="code">
 * &#064;SpyInBean(MyFirstService.class)
 * &#064;SpyInBean(MySecondService.class)
 * private ExpensiveProcessor expensiveProcessor;
 * </pre>
 *
 * @see MockInBean
 */
@Target({ElementType.FIELD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(SpyInBeans.class)
public @interface SpyInBean {

    /**
     * @return the {@code class} of the Spring Bean in which you want your {@link Spy} to be injected
     * for the duration of the test.
     */
    Class<?> value();

    /**
     * @return the {@code name} of the Spring Bean in which you want your {@link Spy} to be injected
     * for the duration of the test.<br>
     * This is only necessary if your context contains multiple beans of the same type with different names.
     */
    String name() default "";

}
