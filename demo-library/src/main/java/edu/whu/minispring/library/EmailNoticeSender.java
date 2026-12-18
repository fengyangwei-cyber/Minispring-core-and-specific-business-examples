package edu.whu.minispring.library;

import java.util.ArrayList;
import java.util.List;

/** Email notification implementation for the library application. No real network is used. */
public final class EmailNoticeSender implements NoticeSender {

    private final List<String> sentMessages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sentMessages.add(recipient + ":" + message);
    }

    public List<String> sentMessages() {
        return List.copyOf(sentMessages);
    }
}
