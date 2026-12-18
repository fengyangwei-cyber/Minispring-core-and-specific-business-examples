package edu.whu.minispring.library;

/** Adapts the legacy SMS API to the application NoticeSender interface. */
public final class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = client;
    }

    @Override
    public void send(String recipient, String message) {
        boolean ok = client.pushText(recipient, message);
        if (!ok) {
            throw new NoticeDeliveryException(recipient, message);
        }
    }
}
