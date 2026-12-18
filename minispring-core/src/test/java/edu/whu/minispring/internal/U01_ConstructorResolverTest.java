package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.DependencyResolutionException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class U01_ConstructorResolverTest {

    private final ConstructorResolver resolver = new ConstructorResolver();

    @Test
    void instantiatesBeanWithNoArguments() {
        Object bean = resolver.instantiate(definition("noArg", NoArgBean.class), new MapBeanFactory());

        assertInstanceOf(NoArgBean.class, bean);
    }

    @Test
    void resolvesConstructorDependencyByType() {
        DependencyImpl dependency = new DependencyImpl();
        MapBeanFactory factory = new MapBeanFactory();
        factory.addType(Dependency.class, dependency);

        OneDependencyBean bean = (OneDependencyBean) resolver.instantiate(
                definition("oneDependency", OneDependencyBean.class), factory);

        assertSame(dependency, bean.dependency);
    }

    @Test
    void resolvesQualifiedDependencyByExactName() {
        DependencyImpl dependency = new DependencyImpl();
        MapBeanFactory factory = new MapBeanFactory();
        factory.addName("selectedDependency", dependency);

        QualifiedDependencyBean bean = (QualifiedDependencyBean) resolver.instantiate(
                definition("qualifiedDependency", QualifiedDependencyBean.class), factory);

        assertSame(dependency, bean.dependency);
    }

    @Test
    void reportsMissingUnqualifiedDependency() {
        MissingBeanException exception = assertThrows(
                MissingBeanException.class,
                () -> resolver.instantiate(
                        definition("oneDependency", OneDependencyBean.class),
                        new MapBeanFactory()));

        assertTrue(exception.getMessage().contains("missing bean"));
        assertTrue(exception.getMessage().contains(Dependency.class.getName()));
    }

    @Test
    void reportsMissingQualifiedDependency() {
        DependencyResolutionException exception = assertThrows(
                DependencyResolutionException.class,
                () -> resolver.instantiate(
                        definition("qualifiedDependency", QualifiedDependencyBean.class),
                        new MapBeanFactory()));

        assertTrue(exception.getMessage().contains("qualifier selectedDependency on parameter 0"));
        assertTrue(exception.getMessage().contains(Dependency.class.getName()));
        assertInstanceOf(MissingBeanException.class, exception.getCause());
    }

    @Test
    void reportsQualifiedDependencyWithWrongType() {
        MapBeanFactory factory = new MapBeanFactory();
        factory.addName("selectedDependency", "not a dependency");

        DependencyResolutionException exception = assertThrows(
                DependencyResolutionException.class,
                () -> resolver.instantiate(
                        definition("qualifiedDependency", QualifiedDependencyBean.class),
                        factory));

        assertTrue(exception.getMessage().contains("qualifier selectedDependency on parameter 0"));
        assertTrue(exception.getMessage().contains(Dependency.class.getName()));
    }

    @Test
    void rejectsMultiplePublicConstructors() {
        BeanDefinitionException exception = assertThrows(
                BeanDefinitionException.class,
                () -> resolver.selectConstructor(
                        definition("multipleConstructors", MultipleConstructorsBean.class)));

        assertTrue(exception.getMessage().contains("exactly one public constructor"));
        assertTrue(exception.getMessage().contains("found 2"));
    }

    @Test
    void rejectsValueTypeDependency() {
        DependencyResolutionException exception = assertThrows(
                DependencyResolutionException.class,
                () -> resolver.instantiate(
                        definition("valueDependency", ValueDependencyBean.class),
                        new MapBeanFactory()));

        assertTrue(exception.getMessage().contains("unsupported value dependency"));
        assertTrue(exception.getMessage().contains(String.class.getName()));
    }

    @Test
    void rejectsNullDependency() {
        MapBeanFactory factory = new MapBeanFactory();
        factory.addType(Dependency.class, null);

        DependencyResolutionException exception = assertThrows(
                DependencyResolutionException.class,
                () -> resolver.instantiate(
                        definition("oneDependency", OneDependencyBean.class),
                        factory));

        assertTrue(exception.getMessage().contains("resolved to null"));
    }

    @Test
    void preservesConstructorFailureAsCause() {
        BeanCreationException exception = assertThrows(
                BeanCreationException.class,
                () -> resolver.instantiate(
                        definition("failingConstructor", FailingConstructorBean.class),
                        new MapBeanFactory()));

        assertInstanceOf(IllegalStateException.class, exception.getCause());
        assertEquals("constructor boom", exception.getCause().getMessage());
    }

    private static BeanDefinition definition(String name, Class<?> type) {
        return new BeanDefinition(name, type, ScopeType.SINGLETON);
    }

    public interface Dependency {
    }

    public static final class DependencyImpl implements Dependency {
    }

    public static final class NoArgBean {
        public NoArgBean() {
        }
    }

    public static final class OneDependencyBean {
        private final Dependency dependency;

        public OneDependencyBean(Dependency dependency) {
            this.dependency = dependency;
        }
    }

    public static final class QualifiedDependencyBean {
        private final Dependency dependency;

        public QualifiedDependencyBean(
                @Qualifier("selectedDependency") Dependency dependency) {
            this.dependency = dependency;
        }
    }

    public static final class MultipleConstructorsBean {
        public MultipleConstructorsBean() {
        }

        public MultipleConstructorsBean(Dependency dependency) {
        }
    }

    public static final class ValueDependencyBean {
        public ValueDependencyBean(String value) {
        }
    }

    public static final class FailingConstructorBean {
        public FailingConstructorBean() {
            throw new IllegalStateException("constructor boom");
        }
    }

    private static final class MapBeanFactory implements BeanFactory {

        private final Map<String, Object> beansByName = new HashMap<>();
        private final Map<Class<?>, Object> beansByType = new HashMap<>();

        void addName(String name, Object bean) {
            beansByName.put(name, bean);
        }

        void addType(Class<?> type, Object bean) {
            beansByType.put(type, bean);
        }

        @Override
        public Object getBean(String name) {
            if (!beansByName.containsKey(name)) {
                throw new MissingBeanException("missing bean: name=" + name);
            }
            return beansByName.get(name);
        }

        @Override
        public <T> T getBean(Class<T> type) {
            if (!beansByType.containsKey(type)) {
                throw new MissingBeanException("missing bean: type=" + type.getName());
            }
            return type.cast(beansByType.get(type));
        }
    }
}
