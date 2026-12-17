package edu.whu.minispring.library;

/** Records one audit entry after a successful borrow. */
public final class AuditListener implements BorrowSucceededListener {

    private int count;

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        count++;
    }

    public int count() {
        return count;
    }
}
