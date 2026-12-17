package edu.whu.minispring.metrics;

/**
 * Immutable snapshot of external BeanFactory access statistics.
 */
public record BeanAccessStats(
        long totalRequests,
        long successfulRequests,
        long failedRequests) {

    public BeanAccessStats {
        if (totalRequests < 0 || successfulRequests < 0 || failedRequests < 0) {
            throw new IllegalArgumentException("bean access stats must be non-negative");
        }
        if (totalRequests != successfulRequests + failedRequests) {
            throw new IllegalArgumentException(
                    "bean access stats must satisfy totalRequests = successfulRequests + failedRequests");
        }
    }
}
