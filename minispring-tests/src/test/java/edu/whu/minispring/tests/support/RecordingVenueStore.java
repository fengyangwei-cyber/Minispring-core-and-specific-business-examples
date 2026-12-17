package edu.whu.minispring.tests.support;

import edu.whu.minispring.venue.VenueStore;

import java.util.Objects;

/**
 * Venue store spy that records the {@code target} event before delegating to the
 * production store. It is used to prove that a monitored service really reached its
 * target once and in the expected interceptor order.
 */
public final class RecordingVenueStore extends VenueStore {

    private final TraceRecorder recorder;

    public RecordingVenueStore(TraceRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder, "recorder");
    }

    @Override
    public void save(String record) {
        recorder.record("target");
        super.save(record);
    }
}
