package edu.whu.minispring.library;

/** Immutable record added after a successful borrow. */
public record BorrowRecord(
        String borrowerId,
        BorrowerType borrowerType,
        String bookId,
        int loanDays) {
}
