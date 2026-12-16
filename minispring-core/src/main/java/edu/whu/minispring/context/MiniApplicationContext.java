package edu.whu.minispring.context;

import edu.whu.minispring.exception.ContainerStateException;
import edu.whu.minispring.internal.BeanDefinitionRegistry;
import edu.whu.minispring.internal.ContainerState;
import edu.whu.minispring.internal.DefaultBeanDefinitionRegistry;
import edu.whu.minispring.internal.DefaultBeanFactory;
import edu.whu.minispring.internal.LifecycleManager;
import edu.whu.minispring.internal.MetricsBeanFactory;
import edu.whu.minispring.metrics.BeanAccessStats;
import edu.whu.minispring.scope.ScopeType;

/**
 * Public facade of the MiniSpring container. Owned by member A.
 *
 * <p>Facade pattern: applications talk to this single entry point while the
 * container work is delegated to internal components. This class only owns the
 * NEW -> RUNNING -> CLOSED state machine and the component assembly; no container
 * logic is duplicated here.</p>
 *
 * <p>Assembly: {@link DefaultBeanDefinitionRegistry} stores definitions,
 * {@link DefaultBeanFactory} creates beans, and the factory is wrapped by exactly
 * one {@link MetricsBeanFactory} decorator so external lookups are counted once
 * while internal dependency recursion bypasses the decorator.</p>
 *
 * <p>Single-threaded correctness is guaranteed per the assignment scope.</p>
 */
public final class MiniApplicationContext implements AutoCloseable {

    private final BeanDefinitionRegistry registry = new DefaultBeanDefinitionRegistry();
    private final LifecycleManager lifecycleManager = new LifecycleManager();
    private final DefaultBeanFactory beanFactory = new DefaultBeanFactory(registry, lifecycleManager);
    /** The one and only decorator wrapping the default factory (member C's component). */
    private final MetricsBeanFactory metricsBeanFactory = new MetricsBeanFactory(beanFactory);

    private ContainerState state = ContainerState.NEW;

    public MiniApplicationContext() {
    }

    /** Saves a bean definition; only allowed while the container is NEW. */
    public void register(String name, Class<?> type, ScopeType scope) {
        requireState(ContainerState.NEW, "register");
        registry.register(name, type, scope);
    }

    /** Transitions NEW -> RUNNING; afterwards external getBean is allowed. */
    public void start() {
        if (state != ContainerState.NEW) {
            throw new ContainerStateException("start() is only allowed from NEW state, but container is " + state);
        }
        state = ContainerState.RUNNING;
    }

    public Object getBean(String name) {
        requireRunning();
        return metricsBeanFactory.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        requireRunning();
        return metricsBeanFactory.getBean(type);
    }

    /** Read-only snapshot of external lookup statistics; reading does not count. */
    public BeanAccessStats getBeanAccessStats() {
        return metricsBeanFactory.getBeanAccessStats();
    }

    @Override
    public void close() {
        if (state == ContainerState.CLOSED) {
            return; // idempotent: actual cleanup happens exactly once
        }
        try {
            lifecycleManager.destroyAll();
        } finally {
            state = ContainerState.CLOSED;
        }
    }

    private void requireState(ContainerState expected, String operation) {
        if (state != expected) {
            // frozen message keyword: container is {actual}, expected {expected}
            throw new ContainerStateException("container is " + state + ", expected " + expected
                    + " to " + operation);
        }
    }

    private void requireRunning() {
        requireState(ContainerState.RUNNING, "getBean");
    }
}
