package edu.whu.minispring.library;

/** Strategy contract for borrower-specific loan rules. */
public interface BorrowPolicy {

    BorrowerType borrowerType();

    int loanDays();
}
