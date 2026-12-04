package edu.whu.minispring.library;

/** Event published exactly once after a successful borrow. */
public record BorrowSucceededEvent(
        String borrowerId,
        BorrowerType borrowerType,
        String bookId,
        int loanDays) {
}
