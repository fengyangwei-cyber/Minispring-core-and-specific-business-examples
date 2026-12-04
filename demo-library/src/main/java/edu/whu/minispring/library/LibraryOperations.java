package edu.whu.minispring.library;

/** Public operations of the library application. */
public interface LibraryOperations {

    BorrowReceipt borrow(String borrowerId, BorrowerType borrowerType, String bookId);

    void returnBook(String bookId);
}
