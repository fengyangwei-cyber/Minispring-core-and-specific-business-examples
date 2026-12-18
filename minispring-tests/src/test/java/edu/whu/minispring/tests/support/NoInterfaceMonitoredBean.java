package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Monitored;

/** Bean with a monitored method but no implemented interface (failure fixture E05). */
public final class NoInterfaceMonitoredBean {

    @Monitored
    public String run() {
        return "ok";
    }
}
