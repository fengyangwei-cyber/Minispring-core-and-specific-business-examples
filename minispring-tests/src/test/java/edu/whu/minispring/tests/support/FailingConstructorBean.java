package edu.whu.minispring.tests.support;

/** Constructor failure fixture. */
public final class FailingConstructorBean {

    public FailingConstructorBean() {
        throw new IllegalStateException("failing constructor");
    }
}
