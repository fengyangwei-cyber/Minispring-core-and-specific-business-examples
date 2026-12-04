package edu.whu.minispring.exception;

/** Signals one or more failures while closing the container. */
public class ContainerCloseException extends MiniSpringException {

    public ContainerCloseException(String message) {
        super(message);
    }

    public ContainerCloseException(String message, Throwable cause) {
        super(message, cause);
    }
}
