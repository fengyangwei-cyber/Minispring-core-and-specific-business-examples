package edu.whu.minispring.library;

/** State object for BORROWED books. */
public final class BorrowedState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    @Override
    public void borrow(Book book) {
        throw new UnsupportedOperationException("TODO: BorrowedState.borrow is not implemented yet");
    }

    @Override
    public void returnBook(Book book) {
        throw new UnsupportedOperationException("TODO: BorrowedState.returnBook is not implemented yet");
    }
}
