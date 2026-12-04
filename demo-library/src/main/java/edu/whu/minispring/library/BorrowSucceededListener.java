package edu.whu.minispring.library;

/** Synchronous listener for successful borrow events. */
@FunctionalInterface
public interface BorrowSucceededListener {

    void onBorrowSucceeded(BorrowSucceededEvent event);
}
