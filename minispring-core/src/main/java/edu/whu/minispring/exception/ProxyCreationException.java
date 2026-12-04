package edu.whu.minispring.exception;

/** Signals failure while creating a JDK dynamic proxy. */
public class ProxyCreationException extends MiniSpringException {

    public ProxyCreationException(String message) {
        super(message);
    }

    public ProxyCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
