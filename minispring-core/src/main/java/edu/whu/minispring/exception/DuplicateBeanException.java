package edu.whu.minispring.exception;

/** Signals that a bean name has already been registered. */
public class DuplicateBeanException extends MiniSpringException {

    public DuplicateBeanException(String message) {
        super(message);
    }

    public DuplicateBeanException(String message, Throwable cause) {
        super(message, cause);
    }
}
