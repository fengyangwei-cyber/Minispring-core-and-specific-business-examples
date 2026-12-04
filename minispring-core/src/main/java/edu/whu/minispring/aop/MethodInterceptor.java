package edu.whu.minispring.aop;

/** One step in a method interception chain. */
@FunctionalInterface
public interface MethodInterceptor {

    Object invoke(MethodInvocation invocation) throws Throwable;
}
