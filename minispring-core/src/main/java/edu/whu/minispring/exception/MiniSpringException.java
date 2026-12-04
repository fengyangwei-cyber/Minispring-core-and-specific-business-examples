package edu.whu.minispring.exception;

/** Base unchecked exception for MiniSpring framework failures. */
public class MiniSpringException extends RuntimeException {

    public MiniSpringException(String message) {
        super(message);
    }

    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}
