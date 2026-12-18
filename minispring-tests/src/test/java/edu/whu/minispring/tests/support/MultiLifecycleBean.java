package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;

import java.util.Objects;

/** Bean with multiple lifecycle callbacks to expose declaration-order behavior. */
public final class MultiLifecycleBean {

    private final TraceRecorder recorder;

    public MultiLifecycleBean(TraceRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder, "recorder");
    }

    @Init
    public void initOne() {
        recorder.record("multi-init-1");
    }

    @Init
    public void initTwo() {
        recorder.record("multi-init-2");
    }

    @Destroy
    public void destroyOne() {
        recorder.record("multi-destroy-1");
    }

    @Destroy
    public void destroyTwo() {
        recorder.record("multi-destroy-2");
    }
}
