package edu.whu.minispring.library;

/** Teacher borrowing policy: 30 days. */
public final class TeacherBorrowPolicy implements BorrowPolicy {

    @Override
    public BorrowerType borrowerType() {
        return BorrowerType.TEACHER;
    }

    @Override
    public int loanDays() {
        return 30;
    }
}
