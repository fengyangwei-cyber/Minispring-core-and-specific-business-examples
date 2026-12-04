package edu.whu.minispring.metrics;

/**
 * Immutable snapshot of external BeanFactory access statistics.
 */
public record BeanAccessStats(
        long totalRequests,
        long successfulRequests,
        long failedRequests) {
}
