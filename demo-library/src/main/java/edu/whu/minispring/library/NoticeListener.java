package edu.whu.minispring.library;

/**
 * Sends one notification after a successful borrow.
 *
 * <p>The email or SMS implementation is selected by registering exactly one
 * NoticeSender under the stable bean name noticeSender in each application
 * configuration.</p>
 */
public final class NoticeListener implements BorrowSucceededListener {

    private final NoticeSender noticeSender;

    public NoticeListener(NoticeSender noticeSender) {
        this.noticeSender = noticeSender;
    }

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        throw new UnsupportedOperationException("TODO: NoticeListener.onBorrowSucceeded is not implemented yet");
    }

    protected NoticeSender noticeSender() {
        return noticeSender;
    }
}
