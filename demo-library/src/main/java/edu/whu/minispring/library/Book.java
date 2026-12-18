package edu.whu.minispring.library;

/** Mutable aggregate root for one book. */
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
        this.status = nextStatus;
    }

    /** 当前状态对应的状态对象，借阅和归还都委托给它判断。 */
    public BookState state() {
        switch (status) {
            case AVAILABLE:
                return new AvailableState();
            case BORROWED:
                return new BorrowedState();
            default:
                return new MaintenanceState();
        }
    }
}
