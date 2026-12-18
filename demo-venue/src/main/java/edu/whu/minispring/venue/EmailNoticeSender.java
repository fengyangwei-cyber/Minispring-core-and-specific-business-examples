package edu.whu.minispring.venue;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory email notification implementation.
 *
 * <p>No real network is used. Deliveries are retained so tests can assert the
 * recipient and message without adding observation hooks to the workflow.</p>
 */
public class EmailNoticeSender implements NoticeSender {

    private final List<String> recipients = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        recipients.add(recipient);
        messages.add(message);
    }

    public int sentCount() {
        return messages.size();
    }

    public List<String> sentRecipients() {
        return List.copyOf(recipients);
    }

    public List<String> sentMessages() {
        return List.copyOf(messages);
    }
}
