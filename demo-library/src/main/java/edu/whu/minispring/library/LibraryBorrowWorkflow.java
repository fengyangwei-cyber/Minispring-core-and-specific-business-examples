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
        throw new UnsupportedOperationException("TODO: LibraryBorrowWorkflow.selectPolicy is not implemented yet");
    }

    @Override
    protected Book loadBook(BorrowRequest request) {
        throw new UnsupportedOperationException("TODO: LibraryBorrowWorkflow.loadBook is not implemented yet");
    }

    @Override
    protected void borrowBook(Book book) {
        throw new UnsupportedOperationException("TODO: LibraryBorrowWorkflow.borrowBook is not implemented yet");
    }

    @Override
    protected BorrowRecord createRecord(BorrowRequest request, int loanDays) {
        throw new UnsupportedOperationException("TODO: LibraryBorrowWorkflow.createRecord is not implemented yet");
    }

    @Override
    protected void publishSuccess(BorrowRecord record) {
        throw new UnsupportedOperationException("TODO: LibraryBorrowWorkflow.publishSuccess is not implemented yet");
    }
}
