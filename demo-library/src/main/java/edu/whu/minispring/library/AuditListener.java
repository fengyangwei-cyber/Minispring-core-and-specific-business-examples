package edu.whu.minispring.library;

/** Records one audit entry after a successful borrow. */
public final class AuditListener implements BorrowSucceededListener {

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        throw new UnsupportedOperationException("TODO: AuditListener.onBorrowSucceeded is not implemented yet");
    }
}
