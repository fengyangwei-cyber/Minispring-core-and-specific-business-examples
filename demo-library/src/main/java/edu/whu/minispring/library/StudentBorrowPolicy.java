package edu.whu.minispring.library;

/** Student borrowing policy: 14 days. */
public final class StudentBorrowPolicy implements BorrowPolicy {

    @Override
    public BorrowerType borrowerType() {
        return BorrowerType.STUDENT;
    }

    @Override
    public int loanDays() {
        return 14;
    }
}
