package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.ContainerCloseException;
import edu.whu.minispring.exception.LifecycleException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class U03_LifecycleManagerTest {

    @BeforeEach
    void resetFixtures() {
        Trace.events.clear();
        FlakyInit.attempts = 0;
        FlakyInit.destroyed = 0;
        PrototypeLifecycle.constructions = 0;
        PrototypeLifecycle.initializations = 0;
        PrototypeLifecycle.destructions = 0;
    }

    @Test
    void initializesDependenciesThenDependentsAndDestroysInReverseOrder() {
        TestRegistry registry = new TestRegistry();
        registry.register("base", BaseLifecycle.class, ScopeType.SINGLETON);
        registry.register("dependent", DependentLifecycle.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        DependentLifecycle dependent = factory.getBean(DependentLifecycle.class);

        assertSame(dependent.base, factory.getBean(BaseLifecycle.class));
        assertEquals(
                List.of("base-ctor", "base-init", "dependent-ctor", "dependent-init"),
                Trace.events);

        factory.close();
        factory.close();

        assertEquals(
                List.of(
                        "base-ctor", "base-init",
                        "dependent-ctor", "dependent-init",
                        "dependent-destroy", "base-destroy"),
                Trace.events);
    }

    @Test
    void prototypeIsInitializedEachTimeButNeverDestroyedByFactory() {
        TestRegistry registry = new TestRegistry();
        registry.register("prototype", PrototypeLifecycle.class, ScopeType.PROTOTYPE);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        Object first = factory.getBean(PrototypeLifecycle.class);
        Object second = factory.getBean(PrototypeLifecycle.class);
        factory.close();

        assertNotSame(first, second);
        assertEquals(2, PrototypeLifecycle.constructions);
        assertEquals(2, PrototypeLifecycle.initializations);
        assertEquals(0, PrototypeLifecycle.destructions);
    }

    @Test
    void failedInitializationIsNotCachedOrRecordedAndCanRetry() {
        TestRegistry registry = new TestRegistry();
        registry.register("flaky", FlakyInit.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        LifecycleException exception = assertThrows(
                LifecycleException.class,
                () -> factory.getBean(FlakyInit.class));
        assertInstanceOf(IllegalStateException.class, exception.getCause());

        FlakyInit created = factory.getBean(FlakyInit.class);
        assertSame(created, factory.getBean(FlakyInit.class));
        assertEquals(2, FlakyInit.attempts);

        factory.close();
        assertEquals(1, FlakyInit.destroyed);
    }

    @Test
    void destroyFailureContinuesRemainingBeansAndReportsSuppressedErrors() {
        TestRegistry registry = new TestRegistry();
        registry.register("first", FirstDestroyed.class, ScopeType.SINGLETON);
        registry.register("middle", MiddleDestroyThrows.class, ScopeType.SINGLETON);
        registry.register("last", LastDestroyed.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);
        factory.getBean(FirstDestroyed.class);
        factory.getBean(MiddleDestroyThrows.class);
        factory.getBean(LastDestroyed.class);

        ContainerCloseException exception = assertThrows(
                ContainerCloseException.class,
                factory::close);

        assertEquals("container close failed: 1 destroy method(s)", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length);
        assertInstanceOf(LifecycleException.class, exception.getSuppressed()[0]);
        assertInstanceOf(IllegalStateException.class, exception.getSuppressed()[0].getCause());
        assertEquals(
                List.of(
                        "first-init", "middle-init", "last-init",
                        "last-destroy", "middle-destroy", "first-destroy"),
                Trace.events);

        factory.close();
        assertEquals(6, Trace.events.size());
    }

    @Test
    void invalidLifecycleMethodFailsBeanCreation() {
        TestRegistry registry = new TestRegistry();
        registry.register("invalid", InvalidInitLifecycle.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        BeanDefinitionException exception = assertThrows(
                BeanDefinitionException.class,
                () -> factory.getBean(InvalidInitLifecycle.class));

        assertTrue(exception.getMessage().contains("@Init method badInit"));
        assertTrue(exception.getMessage().contains("must be public"));
    }

    @Test
    void multipleInitAndDestroyMethodsEachRunOnce() {
        TestRegistry registry = new TestRegistry();
        registry.register("multi", MultipleLifecycleMethods.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        assertSame(factory.getBean(MultipleLifecycleMethods.class), factory.getBean(MultipleLifecycleMethods.class));
        factory.close();
        factory.close();

        assertTrue(Trace.events.contains("init-one"));
        assertTrue(Trace.events.contains("init-two"));
        assertTrue(Trace.events.contains("destroy-one"));
        assertTrue(Trace.events.contains("destroy-two"));
        assertEquals(4, Trace.events.size());
    }
    public static final class Trace {
        static final List<String> events = new ArrayList<>();
    }

    public static final class BaseLifecycle {
        public BaseLifecycle() {
            Trace.events.add("base-ctor");
        }

        @Init
        public void init() {
            Trace.events.add("base-init");
        }

        @Destroy
        public void destroy() {
            Trace.events.add("base-destroy");
        }
    }

    public static final class DependentLifecycle {
        final BaseLifecycle base;

        public DependentLifecycle(BaseLifecycle base) {
            this.base = base;
            Trace.events.add("dependent-ctor");
        }

        @Init
        public void init() {
            Trace.events.add("dependent-init");
        }

        @Destroy
        public void destroy() {
            Trace.events.add("dependent-destroy");
        }
    }

    public static final class PrototypeLifecycle {
        static int constructions;
        static int initializations;
        static int destructions;

        public PrototypeLifecycle() {
            constructions++;
        }

        @Init
        public void init() {
            initializations++;
        }

        @Destroy
        public void destroy() {
            destructions++;
        }
    }

    public static final class FlakyInit {
        static int attempts;
        static int destroyed;

        @Init
        public void init() {
            attempts++;
            if (attempts == 1) {
                throw new IllegalStateException("first init failed");
            }
        }

        @Destroy
        public void destroy() {
            destroyed++;
        }
    }

    public static final class FirstDestroyed {
        @Init
        public void init() {
            Trace.events.add("first-init");
        }

        @Destroy
        public void destroy() {
            Trace.events.add("first-destroy");
        }
    }

    public static final class MiddleDestroyThrows {
        @Init
        public void init() {
            Trace.events.add("middle-init");
        }

        @Destroy
        public void destroy() {
            Trace.events.add("middle-destroy");
            throw new IllegalStateException("destroy failed");
        }
    }

    public static final class LastDestroyed {
        @Init
        public void init() {
            Trace.events.add("last-init");
        }

        @Destroy
        public void destroy() {
            Trace.events.add("last-destroy");
        }
    }

    public static final class InvalidInitLifecycle {
        @Init
        private void badInit() {
        }
    }

    public static final class MultipleLifecycleMethods {
        @Init
        public void initOne() {
            Trace.events.add("init-one");
        }

        @Init
        public void initTwo() {
            Trace.events.add("init-two");
        }

        @Destroy
        public void destroyOne() {
            Trace.events.add("destroy-one");
        }

        @Destroy
        public void destroyTwo() {
            Trace.events.add("destroy-two");
        }
    }

    private static final class TestRegistry implements BeanDefinitionRegistry {

        private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

        @Override
        public void register(String name, Class<?> type, ScopeType scope) {
            definitions.put(name, new BeanDefinition(name, type, scope));
        }

        @Override
        public BeanDefinition require(String name) {
            BeanDefinition definition = definitions.get(name);
            if (definition == null) {
                throw new MissingBeanException("missing bean: name=" + name);
            }
            return definition;
        }

        @Override
        public boolean contains(String name) {
            return definitions.containsKey(name);
        }

        @Override
        public List<String> findNamesByType(Class<?> requiredType) {
            return definitions.values().stream()
                    .filter(definition -> requiredType.isAssignableFrom(definition.type()))
                    .map(BeanDefinition::name)
                    .toList();
        }
    }
}
