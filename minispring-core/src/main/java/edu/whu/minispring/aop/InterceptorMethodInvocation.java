package edu.whu.minispring.aop;

import java.lang.reflect.InvocationTargetException;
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
        this.arguments = arguments == null ? new Object[0] : arguments.clone();
        this.interceptors = interceptors == null ? List.of() : List.copyOf(interceptors);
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
        // 游标只向前推进，保证拦截器链按固定顺序执行且目标最多被调用一次
        if (currentIndex < interceptors.size()) {
            MethodInterceptor interceptor = interceptors.get(currentIndex++);
            return interceptor.invoke(this);
        }
        return invokeTarget();
    }

    private Object invokeTarget() throws Throwable {
        // 测试替身可能是包内可见类型，公开接口方法也需在反射调用前放开访问检查
        if (!method.canAccess(target)) {
            method.setAccessible(true);
        }
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException e) {
            // 目标方法的原始异常必须原样传播，不能被包装成反射异常
            throw e.getTargetException();
        }
    }
}
