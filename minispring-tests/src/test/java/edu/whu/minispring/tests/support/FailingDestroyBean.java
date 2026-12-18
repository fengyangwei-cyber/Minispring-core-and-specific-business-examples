package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Destroy;

/** Destruction failure fixture. */
public final class FailingDestroyBean {

    public FailingDestroyBean() {
    }

    @Destroy
    public void destroy() {
        throw new IllegalStateException("failing destroy");
    }
}
