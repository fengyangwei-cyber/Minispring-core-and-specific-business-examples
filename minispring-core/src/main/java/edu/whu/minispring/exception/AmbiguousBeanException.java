package edu.whu.minispring.exception;

/** Signals that more than one bean matches a requested type. */
public class AmbiguousBeanException extends MiniSpringException {

    public AmbiguousBeanException(String message) {
        super(message);
    }

    public AmbiguousBeanException(String message, Throwable cause) {
        super(message, cause);
    }
}
