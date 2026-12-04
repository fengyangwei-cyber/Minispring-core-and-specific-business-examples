package edu.whu.minispring.exception;

/** Signals a constructor dependency cycle. */
public class CircularDependencyException extends MiniSpringException {

    public CircularDependencyException(String message) {
        super(message);
    }

    public CircularDependencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
