package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;

import java.util.Objects;

/** Second lifecycle bean used to observe reverse singleton destroy ordering. */
public final class LifecycleBeta {

    private final TraceRecorder recorder;

    public LifecycleBeta(TraceRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder, "recorder");
    }

    @Init
    public void init() {
        recorder.record("beta-init");
    }

    @Destroy
    public void destroy() {
        recorder.record("beta-destroy");
    }
}
