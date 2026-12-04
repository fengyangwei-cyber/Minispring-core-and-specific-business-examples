package edu.whu.minispring.aop;

import java.util.List;

/** Creates a JDK interface proxy for a monitored bean. */
public final class ProxyFactory {

    public Object createProxy(Object target, Class<?>[] interfaces, List<MethodInterceptor> interceptors) {
        throw new UnsupportedOperationException("TODO: ProxyFactory.createProxy is not implemented yet");
    }
}
