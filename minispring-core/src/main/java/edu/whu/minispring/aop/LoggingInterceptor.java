package edu.whu.minispring.aop;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Outer interceptor responsible for log-enter and log-exit events. */
public final class LoggingInterceptor implements MethodInterceptor {

    /**
     * 日志外层与计时内层共用同一个 JDK 日志通道，测试可用 Handler 捕获
     * log-enter / timer-start / timer-end / log-exit 的完整顺序。
     */
    private static final Logger LOGGER = Logger.getLogger("edu.whu.minispring.aop");

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String method = methodName(invocation);
        LOGGER.log(Level.INFO, "log-enter: " + method);
        try {
            return invocation.proceed();
        } finally {
            // 正常返回与异常退出都必须记录 log-exit
            LOGGER.log(Level.INFO, "log-exit: " + method);
        }
    }

    private static String methodName(MethodInvocation invocation) {
        return invocation.getTarget().getClass().getSimpleName()
                + "." + invocation.getMethod().getName();
    }
}
