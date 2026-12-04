package edu.whu.minispring.exception;

/** Signals a constructor dependency that cannot be resolved. */
public class DependencyResolutionException extends MiniSpringException {

    public DependencyResolutionException(String message) {
        super(message);
    }

    public DependencyResolutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
