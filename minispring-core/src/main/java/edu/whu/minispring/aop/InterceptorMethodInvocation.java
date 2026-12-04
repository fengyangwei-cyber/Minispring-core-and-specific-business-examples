package edu.whu.minispring.aop;

import java.lang.reflect.Method;
import java.util.List;

/** Mutable invocation cursor used by the interceptor chain. */
public final class InterceptorMethodInvocation implements MethodInvocation {

    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<MethodInterceptor> interceptors;
    private int currentIndex;

    public InterceptorMethodInvocation(
            Object target,
            Method method,
            Object[] arguments,
            List<MethodInterceptor> interceptors) {
        this.target = target;
        this.method = method;
        this.arguments = arguments;
        this.interceptors = interceptors;
    }

    @Override
    public Object getTarget() {
        return target;
    }

    @Override
    public Method getMethod() {
        return method;
    }

    @Override
    public Object[] getArguments() {
        return arguments.clone();
    }

    @Override
    public Object proceed() throws Throwable {
        throw new UnsupportedOperationException("TODO: interceptor chain traversal is not implemented yet");
    }
}
