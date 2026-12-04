package edu.whu.minispring.library;

/** Adapts the legacy SMS API to the application NoticeSender interface. */
public final class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = client;
    }

    @Override
    public void send(String recipient, String message) {
        throw new UnsupportedOperationException("TODO: SmsNoticeAdapter.send is not implemented yet");
    }
}
