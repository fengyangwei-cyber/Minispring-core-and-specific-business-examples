package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.DependencyResolutionException;
import edu.whu.minispring.scope.ScopeType;

/**
 * T02/T03/T04/T06/T08 through the public context entry. The grey-box B tests
 * additionally exercise internal recovery branches.
 */
@DisplayName("T02-T08: 公共入口的作用域、构造器注入、Qualifier与生命周期契约")
class T02ToT08ContainerContractTest {

    private static final List<String> EVENTS = new ArrayList<>();
    private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();
    private static final AtomicInteger INIT_COUNT = new AtomicInteger();
    private static final AtomicInteger DESTROY_COUNT = new AtomicInteger();

    interface Color {
        String value();
    }

    interface Shape {
    }

    public static class CountedSingleton {
        public CountedSingleton() {
            CONSTRUCTIONS.incrementAndGet();
        }

        @Init
        public void init() {
            INIT_COUNT.incrementAndGet();
            EVENTS.add("init:singleton");
        }

        @Destroy
        public void destroy() {
            DESTROY_COUNT.incrementAndGet();
            EVENTS.add("destroy:singleton");
        }
    }

    public static class CountedPrototype {
        public CountedPrototype() {
            CONSTRUCTIONS.incrementAndGet();
        }

        @Init
        public void init() {
            INIT_COUNT.incrementAndGet();
            EVENTS.add("init:prototype");
        }

        @Destroy
        public void destroy() {
            DESTROY_COUNT.incrementAndGet();
            EVENTS.add("destroy:prototype");
        }
    }

    public static class Dependency {
        public Dependency() {
            CONSTRUCTIONS.incrementAndGet();
        }

        @Init
        public void init() {
            EVENTS.add("init:dependency");
        }

        @Destroy
        public void destroy() {
            EVENTS.add("destroy:dependency");
        }
    }

    public static class Consumer {
        private final Dependency dependency;

        public Consumer(Dependency dependency) {
            this.dependency = dependency;
            EVENTS.add("construct:consumer");
        }

        @Init
        public void init() {
            EVENTS.add("init:consumer");
        }

        @Destroy
        public void destroy() {
            EVENTS.add("destroy:consumer");
        }

        Dependency dependency() {
            return dependency;
        }
    }

    public static class Red implements Color {
        @Override
        public String value() {
            return "red";
        }
    }

    public static class Blue implements Color {
        @Override
        public String value() {
            return "blue";
        }
    }

    public static class QualifiedConsumer {
        private final Color color;

        public QualifiedConsumer(@Qualifier("blue") Color color) {
            this.color = color;
        }

        Color color() {
            return color;
        }
    }

    public static class MissingQualifiedConsumer {
        public MissingQualifiedConsumer(@Qualifier("green") Color color) {
        }
    }

    public static class WrongQualifiedTypeConsumer {
        public WrongQualifiedTypeConsumer(@Qualifier("red") Shape shape) {
        }
    }

    @BeforeEach
    void reset() {
        EVENTS.clear();
        CONSTRUCTIONS.set(0);
        INIT_COUNT.set(0);
        DESTROY_COUNT.set(0);
    }

    @Test
    @DisplayName("T02: singleton 两次获取为同一最终引用，构造与初始化各一次")
    void t02SingletonIdentityAndLifecycleCounts() {
        try (MiniApplicationContext context = newContext()) {
            context.register("singleton", CountedSingleton.class, ScopeType.SINGLETON);
            context.start();

            CountedSingleton byName = (CountedSingleton) context.getBean("singleton");
            CountedSingleton byType = context.getBean(CountedSingleton.class);

            assertSame(byName, byType);
            assertEquals(1, CONSTRUCTIONS.get());
            assertEquals(1, INIT_COUNT.get());
        }
        assertEquals(1, DESTROY_COUNT.get());
    }

    @Test
    @DisplayName("T03: prototype 两次获取为不同对象，每个目标各初始化一次且关闭不销毁")
    void t03PrototypeCreatesAndInitializesEachTime() {
        MiniApplicationContext context = newContext();
        context.register("prototype", CountedPrototype.class, ScopeType.PROTOTYPE);
        context.start();

        CountedPrototype first = context.getBean(CountedPrototype.class);
        CountedPrototype second = context.getBean(CountedPrototype.class);
        assertNotSame(first, second);
        assertEquals(2, CONSTRUCTIONS.get());
        assertEquals(2, INIT_COUNT.get());

        context.close();
        assertEquals(0, DESTROY_COUNT.get());
    }

    @Test
    @DisplayName("T04: A(B) 按类型注入，singleton 依赖被不同消费者请求时复用")
    void t04ConstructorDependencyAndSingletonReuse() {
        try (MiniApplicationContext context = newContext()) {
            context.register("dependency", Dependency.class, ScopeType.SINGLETON);
            context.register("consumer", Consumer.class, ScopeType.SINGLETON);
            context.register("anotherConsumer", Consumer.class, ScopeType.PROTOTYPE);
            context.start();

            Consumer first = (Consumer) context.getBean("consumer");
            Consumer second = (Consumer) context.getBean("consumer");
            Consumer another = (Consumer) context.getBean("anotherConsumer");

            assertSame(first, second);
            assertSame(first.dependency(), context.getBean(Dependency.class));
            assertSame(first.dependency(), another.dependency());
            assertEquals(1, CONSTRUCTIONS.get(),
                    "依赖是 singleton，应只构造一次，而不是每个消费者各建一份");
        }
    }

    @Test
    @DisplayName("T06: Qualifier 精确选中名称；缺失名称和类型不兼容分别明确失败")
    void t06QualifierSuccessAndFailurePaths() {
        try (MiniApplicationContext context = newContext()) {
            context.register("red", Red.class, ScopeType.SINGLETON);
            context.register("blue", Blue.class, ScopeType.SINGLETON);
            context.register("qualified", QualifiedConsumer.class, ScopeType.SINGLETON);
            context.register("missingQualified", MissingQualifiedConsumer.class, ScopeType.SINGLETON);
            context.register("wrongQualified", WrongQualifiedTypeConsumer.class, ScopeType.SINGLETON);
            context.start();

            QualifiedConsumer qualified = context.getBean(QualifiedConsumer.class);
            assertSame(context.getBean("blue"), qualified.color());

            DependencyResolutionException missing = assertThrows(
                    DependencyResolutionException.class,
                    () -> context.getBean(MissingQualifiedConsumer.class));
            assertTrue(missing.getMessage().contains("green"));
            assertTrue(missing.getMessage().contains("parameter 0"));
            assertTrue(missing.getMessage().contains(Color.class.getName()));

            DependencyResolutionException wrongType = assertThrows(
                    DependencyResolutionException.class,
                    () -> context.getBean(WrongQualifiedTypeConsumer.class));
            assertTrue(wrongType.getMessage().contains("red"));
            assertTrue(wrongType.getMessage().contains(Shape.class.getName()));
            assertTrue(wrongType.getMessage().contains(Red.class.getName()));
        }
    }

    @Test
    @DisplayName("T08: 依赖先初始化，关闭按逆序各销毁一次，重复 close 不重复释放")
    void t08LifecycleOrderAndIdempotentClose() {
        MiniApplicationContext context = newContext();
        context.register("dependency", Dependency.class, ScopeType.SINGLETON);
        context.register("consumer", Consumer.class, ScopeType.SINGLETON);
        context.start();
        context.getBean(Consumer.class);

        assertEquals(List.of(
                "init:dependency",
                "construct:consumer",
                "init:consumer"), EVENTS);

        context.close();
        context.close();
        assertEquals(List.of(
                "init:dependency",
                "construct:consumer",
                "init:consumer",
                "destroy:consumer",
                "destroy:dependency"), EVENTS);
    }

    private static MiniApplicationContext newContext() {
        return new MiniApplicationContext();
    }
}
