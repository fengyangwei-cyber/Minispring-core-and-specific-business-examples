package edu.whu.minispring.library;

/** Immutable input to the borrow workflow. */
public record BorrowRequest(
        String borrowerId,
        BorrowerType borrowerType,
        String bookId) {
}
