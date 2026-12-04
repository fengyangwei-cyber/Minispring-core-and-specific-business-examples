package edu.whu.minispring.library;

/** State-object contract for state-specific book operations. */
public interface BookState {

    BookStatus status();

    void borrow(Book book);

    void returnBook(Book book);
}
