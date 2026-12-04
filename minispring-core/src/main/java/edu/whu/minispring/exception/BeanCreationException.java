package edu.whu.minispring.exception;

/** Signals failure while constructing or initializing a bean. */
public class BeanCreationException extends MiniSpringException {

    public BeanCreationException(String message) {
        super(message);
    }

    public BeanCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
