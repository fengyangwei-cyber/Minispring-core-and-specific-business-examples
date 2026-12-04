package edu.whu.minispring.aop;

import java.lang.reflect.Method;

/** Context for one proxied method invocation. */
public interface MethodInvocation {

    Object getTarget();

    Method getMethod();

    Object[] getArguments();

    Object proceed() throws Throwable;
}
