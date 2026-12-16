package edu.whu.minispring.internal;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.exception.CircularDependencyException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;

/**
 * Default bean factory. Owned by member B; this file currently holds a joint-debug
 * version delivered by member A so that T01/T05/T07/E01/E04 can run:
 * definition lookup, unique-public-constructor instantiation, constructor
 * injection by type and {@code @Qualifier}, singleton/prototype scope resolution,
 * @Init invocation via the lifecycle manager, and constructor circular dependency
 * detection with a full path report (frozen keyword:
 * {@code circular dependency: {a -> b -> a}}).
 *
 * <p>Extension points left to member B: richer creation diagnostics and any proxy
 * integration agreed with member C.</p>
 */
public class DefaultBeanFactory implements BeanFactory {

    private final BeanDefinitionRegistry registry;
    private final ConstructorResolver constructorResolver;
    private final SingletonScope singletonScope;
    private final PrototypeScope prototypeScope;
    private final LifecycleManager lifecycleManager;
    /** Bean names currently being created; single-threaded per the assignment scope. */
    private final List<String> creationStack = new ArrayList<>();

    public DefaultBeanFactory(BeanDefinitionRegistry registry) {
        this(registry, new LifecycleManager());
    }

    public DefaultBeanFactory(BeanDefinitionRegistry registry, LifecycleManager lifecycleManager) {
        this.registry = registry;
        this.constructorResolver = new ConstructorResolver();
        this.singletonScope = new SingletonScope();
        this.prototypeScope = new PrototypeScope();
        this.lifecycleManager = lifecycleManager;
    }

    protected BeanDefinitionRegistry registry() {
        return registry;
    }

    @Override
    public Object getBean(String name) {
        BeanDefinition definition = registry.require(name);
        return getOrCreate(definition);
    }

    @Override
    public <T> T getBean(Class<T> type) {
        List<String> candidates = registry.findNamesByType(type);
        if (candidates.isEmpty()) {
            // frozen message keyword: missing bean: type={type}
            throw new MissingBeanException("missing bean: type=" + type.getName());
        }
        if (candidates.size() > 1) {
            // frozen message keyword: ambiguous bean: type={type}, candidates={names}
            throw new AmbiguousBeanException("ambiguous bean: type=" + type.getName()
                    + ", candidates=" + candidates + "; use @Qualifier to select one explicitly");
        }
        Object bean = getBean(candidates.get(0));
        if (!type.isInstance(bean)) {
            throw new BeanTypeMismatchException("Bean '" + candidates.get(0)
                    + "' cannot be exposed as requested type " + type.getName());
        }
        return type.cast(bean);
    }

    private Scope scopeFor(BeanDefinition definition) {
        return definition.scope() == ScopeType.SINGLETON ? singletonScope : prototypeScope;
    }

    /**
     * Creates the bean on first request, guarded by the creation stack. Requesting
     * a bean that is already being created means a constructor dependency cycle:
     * it fails immediately with the complete path (design 4.2) instead of
     * recursing until StackOverflowError. The finally block pops the marker, so a
     * failed creation leaves no stale marker behind (design A05) and later
     * independent requests still work.
     */
    private Object getOrCreate(BeanDefinition definition) {
        String name = definition.name();
        if (creationStack.contains(name)) {
            // frozen message keyword: circular dependency: {a -> b -> a}
            throw new CircularDependencyException("circular dependency: " + cyclePath(name));
        }
        creationStack.add(name);
        try {
            return scopeFor(definition).resolve(definition, () -> createBean(definition));
        } finally {
            creationStack.remove(name);
        }
    }

    /** Builds "a -> b -> ... -> requested" from the current creation stack. */
    private String cyclePath(String requestedName) {
        List<String> path = new ArrayList<>(creationStack);
        path.add(requestedName);
        return String.join(" -> ", path);
    }

    /**
     * Creates a brand-new target: unique public constructor + constructor injection
     * + @Init callback. The scope layer decides caching, and because creation happens
     * inside the scope's creator supplier, a failed creation never enters the
     * singleton cache. Already-successful singleton dependencies are kept in the
     * cache on failure paths (design A04).
     */
    private Object createBean(BeanDefinition definition) {
        Constructor<?> constructor = constructorResolver.requireUniquePublicConstructor(definition);
        Object[] arguments = constructorResolver.resolveArguments(definition, this);
        Object target;
        try {
            target = constructor.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new BeanCreationException("Failed to instantiate bean '" + definition.name() + "'", e);
        }
        try {
            lifecycleManager.initialize(target);
        } catch (RuntimeException e) {
            throw new BeanCreationException("Failed to initialize bean '" + definition.name() + "'", e);
        }
        if (definition.scope() == ScopeType.SINGLETON) {
            lifecycleManager.recordInitialized(definition.name(), target);
        }
        return target;
    }
}
