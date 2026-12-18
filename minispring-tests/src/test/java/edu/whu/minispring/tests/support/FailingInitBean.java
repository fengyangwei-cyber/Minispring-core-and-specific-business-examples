package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Init;

/** Initialization failure fixture. */
public final class FailingInitBean {

    public FailingInitBean() {
    }

    @Init
    public void init() {
        throw new IllegalStateException("failing init");
    }
}
