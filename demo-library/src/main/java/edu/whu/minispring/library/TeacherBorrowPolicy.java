package edu.whu.minispring.library;

/** Teacher borrowing policy skeleton. The 30-day rule is implemented in phase four. */
public final class TeacherBorrowPolicy implements BorrowPolicy {

    @Override
    public BorrowerType borrowerType() {
        return BorrowerType.TEACHER;
    }

    @Override
    public int loanDays() {
        throw new UnsupportedOperationException("TODO: TeacherBorrowPolicy.loanDays is not implemented yet");
    }
}
