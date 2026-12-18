package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Monitored;

import java.util.Objects;

/** Target bean with monitored and unmonitored public interface methods. */
public final class MonitoredBean implements MonitoredOperations {

    private final TraceRecorder recorder;

    public MonitoredBean(TraceRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder, "recorder");
    }

    @Override
    @Monitored
    public String run() {
        recorder.record("target");
        return "ok";
    }

    @Override
    @Monitored
    public void fail(RuntimeException failure) {
        recorder.record("target");
        throw Objects.requireNonNull(failure, "failure");
    }

    @Override
    public String plain() {
        return "plain";
    }
}
