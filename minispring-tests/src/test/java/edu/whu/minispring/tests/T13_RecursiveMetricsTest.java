package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T13: 内部递归依赖不增加外部统计，装饰器不改变作用域与代理语义")
class T13_RecursiveMetricsTest {

    private static final AtomicInteger DEPENDENCY_INSTANCES = new AtomicInteger();

    interface DependencyOperations {
        String work();
    }

    public static class DependencyBean implements DependencyOperations {
        public DependencyBean() {
            DEPENDENCY_INSTANCES.incrementAndGet();
        }

        @Override
        @Monitored
        public String work() {
            return "worked";
        }
    }

    public static class SingletonConsumer {
        private final DependencyOperations dependency;

        public SingletonConsumer(DependencyOperations dependency) {
            this.dependency = dependency;
        }

        DependencyOperations dependency() {
            return dependency;
        }
    }

    public static class PrototypeConsumer {
        private final DependencyOperations dependency;

        public PrototypeConsumer(DependencyOperations dependency) {
            this.dependency = dependency;
        }

        DependencyOperations dependency() {
            return dependency;
        }
    }

    @Test
    void recursiveResolutionIsNotCountedAndProxyScopeSemanticsRemainIntact() {
        DEPENDENCY_INSTANCES.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", DependencyBean.class, ScopeType.SINGLETON);
            context.register("consumer", SingletonConsumer.class, ScopeType.SINGLETON);
            context.start();

            SingletonConsumer consumer = context.getBean(SingletonConsumer.class);
            assertTrue(Proxy.isProxyClass(consumer.dependency().getClass()));
            assertEquals(1, context.getBeanAccessStats().totalRequests());
            assertEquals(1, DEPENDENCY_INSTANCES.get());
            assertEquals("worked", consumer.dependency().work());
            assertSame(consumer.dependency(), context.getBean(DependencyOperations.class));
            assertEquals(2, context.getBeanAccessStats().totalRequests());
        }

        DEPENDENCY_INSTANCES.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", DependencyBean.class, ScopeType.PROTOTYPE);
            context.register("consumer", PrototypeConsumer.class, ScopeType.PROTOTYPE);
            context.start();

            PrototypeConsumer first = context.getBean(PrototypeConsumer.class);
            PrototypeConsumer second = context.getBean(PrototypeConsumer.class);

            assertNotSame(first, second);
            assertNotSame(first.dependency(), second.dependency());
            assertTrue(Proxy.isProxyClass(first.dependency().getClass()));
            assertTrue(Proxy.isProxyClass(second.dependency().getClass()));
            assertEquals(2, DEPENDENCY_INSTANCES.get());
            assertEquals(2, context.getBeanAccessStats().totalRequests());
        }
    }
}
