package edu.whu.minispring.library;

import java.util.HashMap;
import java.util.Map;

/** In-memory book repository. */
public final class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> books = new HashMap<>();

    @Override
    public void save(Book book) {
        books.put(book.id(), book);
    }

    @Override
    public Book requireById(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("book not found: " + bookId);
        }
        return book;
    }
}
