package edu.whu.minispring.library;

import edu.whu.minispring.annotation.Monitored;

/** Public library service. */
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
        return borrowWorkflow.borrow(new BorrowRequest(borrowerId, borrowerType, bookId));
    }

    @Override
    public void returnBook(String bookId) {
        Book book = bookRepository.requireById(bookId);
        book.state().returnBook(book);
    }

    protected AbstractBorrowWorkflow borrowWorkflow() {
        return borrowWorkflow;
    }

    protected BookRepository bookRepository() {
        return bookRepository;
    }
}
