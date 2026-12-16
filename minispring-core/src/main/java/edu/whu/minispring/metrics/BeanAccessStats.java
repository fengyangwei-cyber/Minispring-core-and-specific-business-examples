package edu.whu.minispring.metrics;

/**
 * Immutable snapshot of external BeanFactory access statistics.
 *
 * <p>Frozen baseline v1.1: all three values are non-negative and the invariant
 * totalRequests = successfulRequests + failedRequests is validated at construction
 * time, so no producer can publish a broken snapshot.</p>
 */
public record BeanAccessStats(
        long totalRequests,
        long successfulRequests,
        long failedRequests) {

    public BeanAccessStats {
        if (totalRequests < 0 || successfulRequests < 0 || failedRequests < 0) {
            throw new IllegalArgumentException("statistics values must not be negative");
        }
        if (totalRequests != successfulRequests + failedRequests) {
            throw new IllegalArgumentException(
                    "totalRequests must equal successfulRequests + failedRequests");
        }
    }
}
