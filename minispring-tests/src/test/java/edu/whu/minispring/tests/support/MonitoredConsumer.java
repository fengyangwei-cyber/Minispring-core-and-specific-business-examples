package edu.whu.minispring.tests.support;

/** Consumer that receives the monitored bean through its business interface. */
public final class MonitoredConsumer {

    private final MonitoredOperations operations;

    public MonitoredConsumer(MonitoredOperations operations) {
        this.operations = operations;
    }

    public String run() {
        return operations.run();
    }

    public MonitoredOperations operations() {
        return operations;
    }
}
