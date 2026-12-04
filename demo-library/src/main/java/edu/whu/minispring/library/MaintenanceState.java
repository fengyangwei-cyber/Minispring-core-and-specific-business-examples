package edu.whu.minispring.library;

/** State object for MAINTENANCE books. */
public final class MaintenanceState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }

    @Override
    public void borrow(Book book) {
        throw new UnsupportedOperationException("TODO: MaintenanceState.borrow is not implemented yet");
    }

    @Override
    public void returnBook(Book book) {
        throw new UnsupportedOperationException("TODO: MaintenanceState.returnBook is not implemented yet");
    }
}
