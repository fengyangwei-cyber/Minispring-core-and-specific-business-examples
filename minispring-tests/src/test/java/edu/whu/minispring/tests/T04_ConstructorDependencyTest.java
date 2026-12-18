package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T04: 构造器依赖按类型注入，singleton 依赖跨消费者复用")
class T04_ConstructorDependencyTest {

    private static final AtomicInteger DEPENDENCY_CONSTRUCTIONS = new AtomicInteger();

    public static class Dependency {
        public Dependency() {
            DEPENDENCY_CONSTRUCTIONS.incrementAndGet();
        }
    }

    public static class Consumer {
        private final Dependency dependency;

        public Consumer(Dependency dependency) {
            this.dependency = dependency;
        }

        Dependency dependency() {
            return dependency;
        }
    }

    public static class AnotherConsumer {
        private final Dependency dependency;

        public AnotherConsumer(Dependency dependency) {
            this.dependency = dependency;
        }

        Dependency dependency() {
            return dependency;
        }
    }

    @Test
    void constructorDependencyIsResolvedAndSingletonIsReused() {
        DEPENDENCY_CONSTRUCTIONS.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", Dependency.class, ScopeType.SINGLETON);
            context.register("consumer", Consumer.class, ScopeType.SINGLETON);
            context.register("anotherConsumer", AnotherConsumer.class, ScopeType.PROTOTYPE);
            context.start();

            Consumer first = context.getBean(Consumer.class);
            Consumer second = context.getBean(Consumer.class);
            AnotherConsumer another = context.getBean(AnotherConsumer.class);

            assertSame(first, second);
            assertSame(first.dependency(), context.getBean(Dependency.class));
            assertSame(first.dependency(), another.dependency());
            assertEquals(1, DEPENDENCY_CONSTRUCTIONS.get());
        }
    }
}
