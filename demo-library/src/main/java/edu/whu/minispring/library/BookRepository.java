package edu.whu.minispring.library;

/** Retrieves and stores in-memory books. */
public interface BookRepository {

    void save(Book book);

    Book requireById(String bookId);
}
