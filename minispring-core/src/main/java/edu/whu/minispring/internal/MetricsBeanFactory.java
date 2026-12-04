package edu.whu.minispring.internal;

import edu.whu.minispring.metrics.BeanAccessStats;

/** Decorator responsible for counting external bean lookup requests. */
public final class MetricsBeanFactory implements BeanFactory {

    private final BeanFactory delegate;

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = delegate;
    }

    @Override
    public Object getBean(String name) {
        throw notImplemented("getBean(String)");
    }

    @Override
    public <T> T getBean(Class<T> type) {
        throw notImplemented("getBean(Class<T>)");
    }

    public BeanAccessStats getBeanAccessStats() {
        throw notImplemented("getBeanAccessStats");
    }

    private static UnsupportedOperationException notImplemented(String operation) {
        return new UnsupportedOperationException("TODO: MetricsBeanFactory." + operation + " is not implemented yet");
    }
}
