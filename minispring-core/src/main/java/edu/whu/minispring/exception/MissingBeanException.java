package edu.whu.minispring.exception;

/** Signals that no matching bean definition exists. */
public class MissingBeanException extends MiniSpringException {

    public MissingBeanException(String message) {
        super(message);
    }

    public MissingBeanException(String message, Throwable cause) {
        super(message, cause);
    }
}
