package edu.whu.minispring.library;

/** In-memory book repository skeleton. */
public final class InMemoryBookRepository implements BookRepository {

    @Override
    public void save(Book book) {
        throw new UnsupportedOperationException("TODO: InMemoryBookRepository.save is not implemented yet");
    }

    @Override
    public Book requireById(String bookId) {
        throw new UnsupportedOperationException("TODO: InMemoryBookRepository.requireById is not implemented yet");
    }
}
