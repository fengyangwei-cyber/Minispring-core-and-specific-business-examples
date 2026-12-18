package edu.whu.minispring.library;

/** State object for BORROWED books. */
public final class BorrowedState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    @Override
    public void borrow(Book book) {
        throw new BorrowRejectedException(book.id(), BookStatus.BORROWED, "book is already borrowed");
    }

    @Override
    public void returnBook(Book book) {
        book.transitionTo(BookStatus.AVAILABLE);
    }
}
