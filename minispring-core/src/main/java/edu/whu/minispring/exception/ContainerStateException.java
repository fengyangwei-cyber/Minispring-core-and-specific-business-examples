package edu.whu.minispring.exception;

/** Signals an invalid container state transition or request. */
public class ContainerStateException extends MiniSpringException {

    public ContainerStateException(String message) {
        super(message);
    }

    public ContainerStateException(String message, Throwable cause) {
        super(message, cause);
    }
}
