package edu.whu.minispring.library;

/** Signals that the current book state does not allow the requested operation. */
public final class BorrowRejectedException extends RuntimeException {

    private final String bookId;
    private final BookStatus currentStatus;
    private final String reason;

    public BorrowRejectedException(String bookId, BookStatus currentStatus, String reason) {
        super("borrow rejected: book=" + bookId + ", status=" + currentStatus + ", reason=" + reason);
        this.bookId = bookId;
        this.currentStatus = currentStatus;
        this.reason = reason;
    }

    public String bookId() {
        return bookId;
    }

    public BookStatus currentStatus() {
        return currentStatus;
    }

    public String reason() {
        return reason;
    }
}
