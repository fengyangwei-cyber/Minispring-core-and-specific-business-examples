package edu.whu.minispring.library;

/** Signals that a notice could not be delivered. */
public final class NoticeDeliveryException extends RuntimeException {

    private final String recipient;

    public NoticeDeliveryException(String recipient, String message) {
        super("notice delivery failed: recipient=" + recipient + ", message=" + message);
        this.recipient = recipient;
    }

    public String recipient() {
        return recipient;
    }
}
