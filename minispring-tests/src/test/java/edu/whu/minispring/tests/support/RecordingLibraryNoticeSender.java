package edu.whu.minispring.tests.support;

import edu.whu.minispring.library.NoticeSender;

import java.util.ArrayList;
import java.util.List;

/** Deterministic library notification stand-in shared by business and integration tests. */
public final class RecordingLibraryNoticeSender implements NoticeSender {

    public record SentNotice(String recipient, String message) {
    }

    private final List<SentNotice> sentNotices = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sentNotices.add(new SentNotice(recipient, message));
    }

    public List<SentNotice> sentNotices() {
        return List.copyOf(sentNotices);
    }

    public int sentCount() {
        return sentNotices.size();
    }

    public void clear() {
        sentNotices.clear();
    }
}
