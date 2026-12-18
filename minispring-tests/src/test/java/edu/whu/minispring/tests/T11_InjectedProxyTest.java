package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T11: 增强 Bean 以接口注入消费者仍是代理，按实现类获取明确失败")
class T11_InjectedProxyTest {

    interface GreetingOperations {
        String greet();
    }

    public static class GreetingService implements GreetingOperations {
        @Override
        @Monitored
        public String greet() {
            return "hello";
        }
    }

    public static class GreetingConsumer {
        private final GreetingOperations greetingOperations;

        public GreetingConsumer(GreetingOperations greetingOperations) {
            this.greetingOperations = greetingOperations;
        }

        GreetingOperations greetingOperations() {
            return greetingOperations;
        }
    }

    @Test
    void injectedDependencyIsTheSameProxyAndConcreteLookupFails() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
            context.register("greetingConsumer", GreetingConsumer.class, ScopeType.SINGLETON);
            context.start();

            GreetingConsumer consumer = context.getBean(GreetingConsumer.class);
            GreetingOperations injected = consumer.greetingOperations();

            assertTrue(Proxy.isProxyClass(injected.getClass()));
            assertSame(injected, context.getBean(GreetingOperations.class));

            BeanTypeMismatchException failure = assertThrows(
                    BeanTypeMismatchException.class,
                    () -> context.getBean(GreetingService.class));
            assertTrue(failure.getMessage().contains(GreetingOperations.class.getName()));
        }
    }
}
