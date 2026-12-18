package edu.whu.minispring.library;

/** State object for AVAILABLE books. */
public final class AvailableState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    @Override
    public void borrow(Book book) {
        book.transitionTo(BookStatus.BORROWED);
    }

    @Override
    public void returnBook(Book book) {
        throw new BorrowRejectedException(book.id(), BookStatus.AVAILABLE, "book is already available");
    }
}
