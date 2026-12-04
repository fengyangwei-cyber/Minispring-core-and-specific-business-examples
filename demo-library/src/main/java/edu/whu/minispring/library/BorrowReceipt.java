package edu.whu.minispring.library;

/** Immutable result of a successful borrow operation. */
public record BorrowReceipt(
        String borrowerId,
        BorrowerType borrowerType,
        String bookId,
        int loanDays) {
}
