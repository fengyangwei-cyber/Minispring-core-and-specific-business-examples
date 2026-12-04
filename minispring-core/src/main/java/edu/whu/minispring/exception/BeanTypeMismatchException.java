package edu.whu.minispring.exception;

/** Signals that a bean cannot be exposed using the requested concrete type. */
public class BeanTypeMismatchException extends MiniSpringException {

    public BeanTypeMismatchException(String message) {
        super(message);
    }

    public BeanTypeMismatchException(String message, Throwable cause) {
        super(message, cause);
    }
}
