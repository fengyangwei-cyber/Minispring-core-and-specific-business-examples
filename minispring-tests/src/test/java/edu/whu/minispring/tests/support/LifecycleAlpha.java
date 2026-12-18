package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;

import java.util.Objects;

/** First lifecycle bean used to observe singleton init/destroy ordering. */
public final class LifecycleAlpha {

    private final TraceRecorder recorder;

    public LifecycleAlpha(TraceRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder, "recorder");
    }

    @Init
    public void init() {
        recorder.record("alpha-init");
    }

    @Destroy
    public void destroy() {
        recorder.record("alpha-destroy");
    }
}
