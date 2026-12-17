package edu.whu.minispring.library;

import edu.whu.minispring.annotation.Qualifier;

/** Selects a borrow policy according to the borrower identity. */
public final class BorrowPolicyRouter {

    private final BorrowPolicy studentPolicy;
    private final BorrowPolicy teacherPolicy;

    public BorrowPolicyRouter(
            @Qualifier("studentPolicy") BorrowPolicy studentPolicy,
            @Qualifier("teacherPolicy") BorrowPolicy teacherPolicy) {
        this.studentPolicy = studentPolicy;
        this.teacherPolicy = teacherPolicy;
    }

    public BorrowPolicy select(BorrowerType borrowerType) {
        if (borrowerType == BorrowerType.STUDENT) {
            return studentPolicy;
        }
        if (borrowerType == BorrowerType.TEACHER) {
            return teacherPolicy;
        }
        throw new IllegalArgumentException("unknown borrower type: " + borrowerType);
    }

    protected BorrowPolicy studentPolicy() {
        return studentPolicy;
    }

    protected BorrowPolicy teacherPolicy() {
        return teacherPolicy;
    }
}
