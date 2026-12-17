package edu.whu.minispring.venue;

import java.util.ArrayList;
import java.util.List;

/**
 * Alternate notification implementation used to exercise qualifier selection.
 *
 * <p>Like {@link EmailNoticeSender}, deliveries stay in memory.</p>
 */
public class CampusNoticeSender implements NoticeSender {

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
