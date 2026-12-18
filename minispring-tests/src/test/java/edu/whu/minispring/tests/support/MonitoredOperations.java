package edu.whu.minispring.tests.support;

/** Interface used by interceptor-chain and proxy-boundary tests. */
public interface MonitoredOperations {

    String run();

    void fail(RuntimeException failure);

    String plain();
}
