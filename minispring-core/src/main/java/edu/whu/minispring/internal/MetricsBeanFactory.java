package edu.whu.minispring.internal;

import java.util.function.Supplier;

import edu.whu.minispring.metrics.BeanAccessStats;

/**
 * Decorator counting external bean lookup requests (decorator pattern). Owned by
 * member C; this is a minimal joint-debug version delivered by member A so the
 * context facade can be wired end to end.
 *
 * <p>Counting rules: every {@code getBean(String)} / {@code getBean(Class)} call
 * that reaches this decorator counts exactly once; internal dependency recursion
 * inside {@link DefaultBeanFactory} never passes through here because the factory
 * resolves constructor dependencies against itself, not against this decorator.
 * Failures still throw their original exception - counting never swallows errors
 * and never changes scope, caching or exception semantics.</p>
 */
public final class MetricsBeanFactory implements BeanFactory {

    private final BeanFactory delegate;
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = delegate;
    }

    @Override
    public Object getBean(String name) {
        return countRequest(() -> delegate.getBean(name));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        return countRequest(() -> delegate.getBean(type));
    }

    /** Returns an immutable statistics snapshot (total = successful + failed). */
    public BeanAccessStats getBeanAccessStats() {
        return new BeanAccessStats(totalRequests, successfulRequests, failedRequests);
    }

    private <T> T countRequest(Supplier<T> request) {
        totalRequests++;
        try {
            T bean = request.get();
            successfulRequests++;
            return bean;
        } catch (RuntimeException e) {
            failedRequests++;
            throw e;
        }
    }
}
