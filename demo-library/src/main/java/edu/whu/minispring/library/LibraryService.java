package edu.whu.minispring.library;

import edu.whu.minispring.annotation.Monitored;

/** Public library service skeleton. */
public final class LibraryService implements LibraryOperations {

    private final AbstractBorrowWorkflow borrowWorkflow;
    private final BookRepository bookRepository;

    public LibraryService(AbstractBorrowWorkflow borrowWorkflow, BookRepository bookRepository) {
        this.borrowWorkflow = borrowWorkflow;
        this.bookRepository = bookRepository;
    }

    @Override
    @Monitored
    public BorrowReceipt borrow(String borrowerId, BorrowerType borrowerType, String bookId) {
        throw new UnsupportedOperationException("TODO: LibraryService.borrow is not implemented yet");
    }

    @Override
    public void returnBook(String bookId) {
        throw new UnsupportedOperationException("TODO: LibraryService.returnBook is not implemented yet");
    }

    protected AbstractBorrowWorkflow borrowWorkflow() {
        return borrowWorkflow;
    }

    protected BookRepository bookRepository() {
        return bookRepository;
    }
}
