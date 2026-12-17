package edu.whu.minispring.internal;

import edu.whu.minispring.aop.LoggingInterceptor;
import edu.whu.minispring.aop.MethodInterceptor;
import edu.whu.minispring.aop.ProxyFactory;
import edu.whu.minispring.aop.TimingInterceptor;
import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.exception.CircularDependencyException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Default bean factory responsible for lookup, recursive dependency creation,
 * scope selection and creation-stack cleanup.
 */
public class DefaultBeanFactory implements BeanFactory, AutoCloseable {

    private final BeanDefinitionRegistry registry;
    private final ConstructorResolver constructorResolver;
    private final LifecycleManager lifecycleManager;
    private final ProxyFactory proxyFactory;
    private final List<MethodInterceptor> interceptors;
    private final Map<ScopeType, Scope> scopes;
    private final Deque<String> creationStack = new ArrayDeque<>();

    public DefaultBeanFactory(BeanDefinitionRegistry registry) {
        this(registry, new LifecycleManager());
    }

    public DefaultBeanFactory(BeanDefinitionRegistry registry, LifecycleManager lifecycleManager) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.constructorResolver = new ConstructorResolver();
        this.lifecycleManager = Objects.requireNonNull(lifecycleManager, "lifecycleManager must not be null");
        this.proxyFactory = new ProxyFactory();
        this.interceptors = List.of(new LoggingInterceptor(), new TimingInterceptor());
        this.scopes = createScopes();
    }

    protected BeanDefinitionRegistry registry() {
        return registry;
    }

    @Override
    public Object getBean(String name) {
        if (name == null || name.isBlank()) {
            throw new MissingBeanException("missing bean: name=" + name);
        }
        BeanDefinition definition = registry.require(name);
        return resolveDefinition(definition);
    }

    @Override
    public <T> T getBean(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");

        List<String> candidates = registry.findNamesByType(type);
        if (candidates == null || candidates.isEmpty()) {
            throw new MissingBeanException("missing bean: type=" + type.getName());
        }
        if (candidates.size() > 1) {
            throw new AmbiguousBeanException(
                    "ambiguous bean: type=" + type.getName() + ", candidates=" + candidates);
        }

        String name = candidates.get(0);
        BeanDefinition definition = registry.require(name);
        Object bean = resolveDefinition(definition);
        if (!type.isInstance(bean)) {
            throw typeMismatch(definition, type, bean);
        }
        return type.cast(bean);
    }

    private Object resolveDefinition(BeanDefinition definition) {
        Objects.requireNonNull(definition, "definition must not be null");
        Scope scope = scopes.get(definition.scope());
        if (scope == null) {
            throw new IllegalStateException("unsupported scope: " + definition.scope());
        }
        return scope.resolve(definition, () -> createTarget(definition));
    }

    private Object createTarget(BeanDefinition definition) {
        detectCycle(definition.name());
        creationStack.addLast(definition.name());
        try {
            Object target = constructorResolver.instantiate(definition, this);
            lifecycleManager.initialize(target);
            Object external = createExternalObject(definition, target);
            if (definition.scope() == ScopeType.SINGLETON) {
                lifecycleManager.recordInitialized(definition.name(), target);
            }
            return external;
        } finally {
            creationStack.removeLast();
        }
    }

    private Object createExternalObject(BeanDefinition definition, Object target) {
        if (!proxyFactory.requiresProxy(definition.type())) {
            return target;
        }
        return proxyFactory.createProxy(
                definition.name(),
                target,
                target.getClass().getInterfaces(),
                interceptors);
    }

    /**
     * Destroys successfully initialized singletons in reverse initialization order.
     */
    @Override
    public void close() {
        lifecycleManager.destroyAll();
    }

    private void detectCycle(String requestedName) {
        if (!creationStack.contains(requestedName)) {
            return;
        }

        List<String> path = new ArrayList<>();
        boolean cycleStarted = false;
        for (String name : creationStack) {
            if (name.equals(requestedName)) {
                cycleStarted = true;
            }
            if (cycleStarted) {
                path.add(name);
            }
        }
        path.add(requestedName);
        throw new CircularDependencyException(
                "circular dependency: " + String.join(" -> ", path));
    }

    private RuntimeException typeMismatch(
            BeanDefinition definition,
            Class<?> requestedType,
            Object bean) {
        if (definition.type().equals(requestedType) && !requestedType.isInstance(bean)) {
            return new BeanTypeMismatchException(
                    "proxied bean " + definition.name()
                            + " cannot be requested as " + requestedType.getName()
                            + "; use interface " + interfacesOf(definition.type()));
        }
        return new BeanTypeMismatchException(
                "bean " + definition.name()
                        + " is not assignable to requested type " + requestedType.getName());
    }

    private String interfacesOf(Class<?> type) {
        Class<?>[] interfaces = type.getInterfaces();
        List<String> names = new ArrayList<>(interfaces.length);
        for (Class<?> candidateInterface : interfaces) {
            names.add(candidateInterface.getName());
        }
        return names.toString();
    }

    private static Map<ScopeType, Scope> createScopes() {
        Map<ScopeType, Scope> result = new EnumMap<>(ScopeType.class);
        result.put(ScopeType.SINGLETON, new SingletonScope());
        result.put(ScopeType.PROTOTYPE, new PrototypeScope());
        return result;
    }
}
