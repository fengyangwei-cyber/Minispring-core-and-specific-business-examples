package edu.whu.minispring.library;

/** Template boundary for the fixed borrow workflow. */
public abstract class AbstractBorrowWorkflow {

    public final BorrowReceipt borrow(BorrowRequest request) {
        throw new UnsupportedOperationException("TODO: AbstractBorrowWorkflow.borrow is not implemented yet");
    }

    protected abstract BorrowPolicy selectPolicy(BorrowRequest request);

    protected abstract Book loadBook(BorrowRequest request);

    protected abstract void borrowBook(Book book);

    protected abstract BorrowRecord createRecord(BorrowRequest request, int loanDays);

    protected abstract void publishSuccess(BorrowRecord record);
}
