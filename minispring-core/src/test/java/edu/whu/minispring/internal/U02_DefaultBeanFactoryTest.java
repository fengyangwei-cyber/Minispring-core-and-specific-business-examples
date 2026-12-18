package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.CircularDependencyException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class U02_DefaultBeanFactoryTest {

    @BeforeEach
    void resetCounters() {
        ServiceImpl.constructions = 0;
        DependencyImpl.constructions = 0;
        PrototypeDependency.constructions = 0;
        FailingSingleton.attempts.set(0);
    }

    @Test
    void returnsSingletonByExactNameAndInterfaceType() {
        TestRegistry registry = new TestRegistry();
        registry.register("service", ServiceImpl.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        Object byName = factory.getBean("service");
        ServiceApi byType = factory.getBean(ServiceApi.class);

        assertSame(byName, byType);
        assertEquals(1, ServiceImpl.constructions);
    }

    @Test
    void createsPrototypeOnEveryRequest() {
        TestRegistry registry = new TestRegistry();
        registry.register("prototype", PrototypeBean.class, ScopeType.PROTOTYPE);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        Object first = factory.getBean("prototype");
        Object second = factory.getBean(PrototypeBean.class);

        assertNotSame(first, second);
    }

    @Test
    void reusesSingletonDependencyAcrossDifferentConsumers() {
        TestRegistry registry = new TestRegistry();
        registry.register("dependency", DependencyImpl.class, ScopeType.SINGLETON);
        registry.register("consumerOne", ConsumerOne.class, ScopeType.SINGLETON);
        registry.register("consumerTwo", ConsumerTwo.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        ConsumerOne one = factory.getBean(ConsumerOne.class);
        ConsumerTwo two = factory.getBean(ConsumerTwo.class);

        assertSame(one.dependency, two.dependency);
        assertEquals(1, DependencyImpl.constructions);
    }

    @Test
    void resolvesQualifiedDependencyWhenMultipleCandidatesExist() {
        TestRegistry registry = new TestRegistry();
        registry.register("email", EmailSender.class, ScopeType.SINGLETON);
        registry.register("campus", CampusSender.class, ScopeType.SINGLETON);
        registry.register("consumer", QualifiedConsumer.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        QualifiedConsumer consumer = factory.getBean(QualifiedConsumer.class);

        assertTrue(consumer.sender instanceof EmailSender);
    }

    @Test
    void reportsAmbiguousTypeRequestWithCandidateNames() {
        TestRegistry registry = new TestRegistry();
        registry.register("email", EmailSender.class, ScopeType.SINGLETON);
        registry.register("campus", CampusSender.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        AmbiguousBeanException exception = assertThrows(
                AmbiguousBeanException.class,
                () -> factory.getBean(NoticeSender.class));

        assertTrue(exception.getMessage().contains("ambiguous bean: type=" + NoticeSender.class.getName()));
        assertTrue(exception.getMessage().contains("email"));
        assertTrue(exception.getMessage().contains("campus"));
    }

    @Test
    void reportsMissingBeanByNameAndType() {
        DefaultBeanFactory factory = new DefaultBeanFactory(new TestRegistry());

        MissingBeanException byName = assertThrows(
                MissingBeanException.class,
                () -> factory.getBean("missing"));
        MissingBeanException byType = assertThrows(
                MissingBeanException.class,
                () -> factory.getBean(ServiceApi.class));

        assertTrue(byName.getMessage().contains("missing bean: name=missing"));
        assertTrue(byType.getMessage().contains("missing bean: type=" + ServiceApi.class.getName()));
    }
    @Test
    void detectsCircularDependencyAndResetsCreationStack() {
        TestRegistry registry = new TestRegistry();
        registry.register("cycleA", CycleA.class, ScopeType.SINGLETON);
        registry.register("cycleB", CycleB.class, ScopeType.SINGLETON);
        registry.register("independent", IndependentBean.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        CircularDependencyException first = assertThrows(
                CircularDependencyException.class,
                () -> factory.getBean("cycleA"));
        CircularDependencyException second = assertThrows(
                CircularDependencyException.class,
                () -> factory.getBean("cycleA"));

        assertEquals("circular dependency: cycleA -> cycleB -> cycleA", first.getMessage());
        assertEquals(first.getMessage(), second.getMessage());
        assertSame(factory.getBean("independent"), factory.getBean(IndependentBean.class));
    }

    @Test
    void doesNotCacheFailedSingletonAndAllowsRetry() {
        TestRegistry registry = new TestRegistry();
        registry.register("failing", FailingSingleton.class, ScopeType.SINGLETON);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        assertThrows(BeanCreationException.class, () -> factory.getBean("failing"));
        assertThrows(BeanCreationException.class, () -> factory.getBean("failing"));

        assertEquals(2, FailingSingleton.attempts.get());
    }

    @Test
    void prototypeDependencyIsCreatedForEachPrototypeConsumerRequest() {
        TestRegistry registry = new TestRegistry();
        registry.register("prototypeDependency", PrototypeDependency.class, ScopeType.PROTOTYPE);
        registry.register("prototypeConsumer", PrototypeConsumer.class, ScopeType.PROTOTYPE);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        PrototypeConsumer first = factory.getBean(PrototypeConsumer.class);
        PrototypeConsumer second = factory.getBean(PrototypeConsumer.class);

        assertNotSame(first, second);
        assertNotSame(first.dependency, second.dependency);
        assertEquals(2, PrototypeDependency.constructions);
    }

    @Test
    void singletonDependencyIsCreatedOnceForPrototypeConsumers() {
        TestRegistry registry = new TestRegistry();
        registry.register("dependency", DependencyImpl.class, ScopeType.SINGLETON);
        registry.register("consumerOne", ConsumerOne.class, ScopeType.PROTOTYPE);
        registry.register("consumerTwo", ConsumerTwo.class, ScopeType.PROTOTYPE);
        DefaultBeanFactory factory = new DefaultBeanFactory(registry);

        ConsumerOne one = factory.getBean(ConsumerOne.class);
        ConsumerTwo two = factory.getBean(ConsumerTwo.class);

        assertNotSame(one, two);
        assertSame(one.dependency, two.dependency);
        assertEquals(1, DependencyImpl.constructions);
    }

    public interface ServiceApi {
    }

    public static final class ServiceImpl implements ServiceApi {
        static int constructions;

        public ServiceImpl() {
            constructions++;
        }
    }

    public static final class PrototypeBean {
        public PrototypeBean() {
        }
    }

    public interface Dependency {
    }

    public static final class DependencyImpl implements Dependency {
        static int constructions;

        public DependencyImpl() {
            constructions++;
        }
    }

    public static final class ConsumerOne {
        final Dependency dependency;

        public ConsumerOne(Dependency dependency) {
            this.dependency = dependency;
        }
    }

    public static final class ConsumerTwo {
        final Dependency dependency;

        public ConsumerTwo(Dependency dependency) {
            this.dependency = dependency;
        }
    }

    public interface NoticeSender {
    }

    public static final class EmailSender implements NoticeSender {
        public EmailSender() {
        }
    }

    public static final class CampusSender implements NoticeSender {
        public CampusSender() {
        }
    }

    public static final class QualifiedConsumer {
        final NoticeSender sender;

        public QualifiedConsumer(@Qualifier("email") NoticeSender sender) {
            this.sender = sender;
        }
    }

    public static final class CycleA {
        public CycleA(CycleB cycleB) {
        }
    }

    public static final class CycleB {
        public CycleB(CycleA cycleA) {
        }
    }

    public static final class IndependentBean {
        public IndependentBean() {
        }
    }

    public static final class FailingSingleton {
        static final AtomicInteger attempts = new AtomicInteger();

        public FailingSingleton() {
            attempts.incrementAndGet();
            throw new IllegalStateException("creation failed");
        }
    }

    public static final class PrototypeDependency {
        static int constructions;

        public PrototypeDependency() {
            constructions++;
        }
    }

    public static final class PrototypeConsumer {
        final PrototypeDependency dependency;

        public PrototypeConsumer(PrototypeDependency dependency) {
            this.dependency = dependency;
        }
    }

    private static final class TestRegistry implements BeanDefinitionRegistry {

        private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

        @Override
        public void register(String name, Class<?> type, ScopeType scope) {
            if (definitions.containsKey(name)) {
                throw new IllegalStateException("duplicate test bean name: " + name);
            }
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
