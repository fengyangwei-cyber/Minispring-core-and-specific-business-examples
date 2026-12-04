package edu.whu.minispring.library;

/** Mutable aggregate root for one book. State behavior is added in phase four. */
public final class Book {

    private final String id;
    private BookStatus status;

    public Book(String id, BookStatus initialStatus) {
        this.id = id;
        this.status = initialStatus;
    }

    public String id() {
        return id;
    }

    public BookStatus status() {
        return status;
    }

    public void transitionTo(BookStatus nextStatus) {
        throw new UnsupportedOperationException("TODO: Book state transition is not implemented yet");
    }
}
