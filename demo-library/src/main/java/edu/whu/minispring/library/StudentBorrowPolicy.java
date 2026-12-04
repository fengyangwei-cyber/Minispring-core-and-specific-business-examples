package edu.whu.minispring.library;

/** Student borrowing policy skeleton. The 14-day rule is implemented in phase four. */
public final class StudentBorrowPolicy implements BorrowPolicy {

    @Override
    public BorrowerType borrowerType() {
        return BorrowerType.STUDENT;
    }

    @Override
    public int loanDays() {
        throw new UnsupportedOperationException("TODO: StudentBorrowPolicy.loanDays is not implemented yet");
    }
}
