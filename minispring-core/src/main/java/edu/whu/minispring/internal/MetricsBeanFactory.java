package edu.whu.minispring.internal;

import edu.whu.minispring.metrics.BeanAccessStats;

/** Decorator responsible for counting external bean lookup requests. */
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
        totalRequests++;
        try {
            Object bean = delegate.getBean(name);
            successfulRequests++;
            return bean;
        } catch (RuntimeException | Error e) {
            failedRequests++;
            // 统计失败后原样抛出，不改变容器异常语义
            throw e;
        }
    }

    @Override
    public <T> T getBean(Class<T> type) {
        totalRequests++;
        try {
            T bean = delegate.getBean(type);
            successfulRequests++;
            return bean;
        } catch (RuntimeException | Error e) {
            failedRequests++;
            throw e;
        }
    }

    public BeanAccessStats getBeanAccessStats() {
        // 只读取不可变快照，不暴露内部计数器
        return new BeanAccessStats(totalRequests, successfulRequests, failedRequests);
    }
}
