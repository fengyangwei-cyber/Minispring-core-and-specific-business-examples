package edu.whu.minispring.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.exception.ProxyCreationException;

/** Creates a JDK interface proxy for a monitored bean. */
public final class ProxyFactory {

    /**
     * 判断实现类是否存在需要增强的 public 方法。
     * 创建流程据此决定是否需要生成代理，避免给普通 Bean 增加代理开销。
     */
    public boolean requiresProxy(Class<?> type) {
        if (type == null) {
            throw new IllegalArgumentException("bean type must not be null");
        }
        for (Method method : type.getMethods()) {
            if (method.isAnnotationPresent(Monitored.class)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 兼容骨架的入口：Bean 名称缺省时使用实现类全名作为错误信息中的标识。
     */
    public Object createProxy(Object target, Class<?>[] interfaces, List<MethodInterceptor> interceptors) {
        if (target == null) {
            throw new IllegalArgumentException("target must not be null");
        }
        return createProxy(target.getClass().getName(), target, interfaces, interceptors);
    }

    /**
     * 按冻结规则创建 JDK 接口代理：无接口但需要增强时必须明确失败。
     */
    public Object createProxy(
            String beanName,
            Object target,
            Class<?>[] interfaces,
            List<MethodInterceptor> interceptors) {
        if (target == null) {
            throw new IllegalArgumentException("target must not be null");
        }
        if (interfaces == null || interfaces.length == 0) {
            throw new ProxyCreationException(
                    "monitored bean " + beanName + " must implement at least one interface");
        }

        List<MethodInterceptor> chain = interceptors == null ? List.of() : List.copyOf(interceptors);
        InvocationHandler handler = (proxy, method, args) -> {
            List<MethodInterceptor> activeChain =
                    method.getDeclaringClass() == Object.class || !isMonitored(target.getClass(), method)
                            ? List.of()
                            : chain;
            // 每次调用都创建新的上下文，避免拦截器链游标在多次调用间共享
            return new InterceptorMethodInvocation(target, method, args, activeChain).proceed();
        };

        try {
            return Proxy.newProxyInstance(target.getClass().getClassLoader(), interfaces, handler);
        } catch (IllegalArgumentException | SecurityException e) {
            throw new ProxyCreationException(
                    "failed to create proxy for monitored bean " + beanName + ": " + e.getMessage(), e);
        }
    }

    private static boolean isMonitored(Class<?> targetType, Method interfaceMethod) {
        try {
            Method implementationMethod =
                    targetType.getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
            return implementationMethod.isAnnotationPresent(Monitored.class);
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
