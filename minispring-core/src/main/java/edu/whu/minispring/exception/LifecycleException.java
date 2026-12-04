package edu.whu.minispring.exception;

/** Signals failure while invoking a lifecycle callback. */
public class LifecycleException extends MiniSpringException {

    public LifecycleException(String message) {
        super(message);
    }

    public LifecycleException(String message, Throwable cause) {
        super(message, cause);
    }
}
