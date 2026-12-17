package edu.whu.minispring.tests.support;

import edu.whu.minispring.venue.NoticeSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Deterministic venue notification stand-in with call recording and optional failure. */
public final class RecordingVenueNoticeSender implements NoticeSender {

    public record SentNotice(String recipient, String message) {
    }

    private final List<SentNotice> sentNotices = new ArrayList<>();
    private final TraceRecorder recorder;
    private RuntimeException failure;

    public RecordingVenueNoticeSender() {
        this(null);
    }

    public RecordingVenueNoticeSender(TraceRecorder recorder) {
        this.recorder = recorder;
    }

    @Override
    public void send(String recipient, String message) {
        sentNotices.add(new SentNotice(recipient, message));
        if (recorder != null) {
            recorder.record("notice");
        }
        if (failure != null) {
            throw failure;
        }
    }

    public RecordingVenueNoticeSender failWith(RuntimeException failure) {
        this.failure = Objects.requireNonNull(failure, "failure");
        return this;
    }

    public List<SentNotice> sentNotices() {
        return List.copyOf(sentNotices);
    }

    public int sentCount() {
        return sentNotices.size();
    }

    public void clear() {
        sentNotices.clear();
        failure = null;
    }
}
