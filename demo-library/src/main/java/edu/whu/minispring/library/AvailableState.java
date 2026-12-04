package edu.whu.minispring.library;

/** State object for AVAILABLE books. */
public final class AvailableState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    @Override
    public void borrow(Book book) {
        throw new UnsupportedOperationException("TODO: AvailableState.borrow is not implemented yet");
    }

    @Override
    public void returnBook(Book book) {
        throw new UnsupportedOperationException("TODO: AvailableState.returnBook is not implemented yet");
    }
}
