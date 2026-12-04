package edu.whu.minispring.exception;

/** Signals invalid or unsupported bean definition metadata. */
public class BeanDefinitionException extends MiniSpringException {

    public BeanDefinitionException(String message) {
        super(message);
    }

    public BeanDefinitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
