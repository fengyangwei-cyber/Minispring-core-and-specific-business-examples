package edu.whu.minispring.library;

/** Concrete extension point for the library borrow workflow. */
public final class LibraryBorrowWorkflow extends AbstractBorrowWorkflow {

    private final BorrowPolicyRouter policyRouter;
    private final BookRepository bookRepository;
    private final BorrowRecordStore recordStore;
    private final BorrowEventPublisher eventPublisher;

    public LibraryBorrowWorkflow(
            BorrowPolicyRouter policyRouter,
            BookRepository bookRepository,
            BorrowRecordStore recordStore,
            BorrowEventPublisher eventPublisher) {
        this.policyRouter = policyRouter;
        this.bookRepository = bookRepository;
        this.recordStore = recordStore;
        this.eventPublisher = eventPublisher;
    }

    @Override
    protected BorrowPolicy selectPolicy(BorrowRequest request) {
        return policyRouter.select(request.borrowerType());
    }

    @Override
    protected Book loadBook(BorrowRequest request) {
        return bookRepository.requireById(request.bookId());
    }

    @Override
    protected void borrowBook(Book book) {
        book.state().borrow(book);
    }

    @Override
    protected BorrowRecord createRecord(BorrowRequest request, int loanDays) {
        BorrowRecord record = new BorrowRecord(
                request.borrowerId(), request.borrowerType(), request.bookId(), loanDays);
        recordStore.add(record);
        return record;
    }

    @Override
    protected void publishSuccess(BorrowRecord record) {
        eventPublisher.publish(new BorrowSucceededEvent(
                record.borrowerId(), record.borrowerType(), record.bookId(), record.loanDays()));
    }
}
