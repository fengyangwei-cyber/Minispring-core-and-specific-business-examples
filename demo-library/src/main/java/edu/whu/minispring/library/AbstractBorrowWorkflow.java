package edu.whu.minispring.library;

/** Template boundary for the fixed borrow workflow. */
public abstract class AbstractBorrowWorkflow {

    /** 固定流程：选策略 → 取书 → 改状态 → 记记录 → 发事件 → 返回回执。 */
    public final BorrowReceipt borrow(BorrowRequest request) {
        BorrowPolicy policy = selectPolicy(request);
        Book book = loadBook(request);
        borrowBook(book);
        int loanDays = policy.loanDays();
        BorrowRecord record = createRecord(request, loanDays);
        publishSuccess(record);
        return new BorrowReceipt(request.borrowerId(), request.borrowerType(), request.bookId(), loanDays);
    }

    protected abstract BorrowPolicy selectPolicy(BorrowRequest request);

    protected abstract Book loadBook(BorrowRequest request);

    protected abstract void borrowBook(Book book);

    protected abstract BorrowRecord createRecord(BorrowRequest request, int loanDays);

    protected abstract void publishSuccess(BorrowRecord record);
}
