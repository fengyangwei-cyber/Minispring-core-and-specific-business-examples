package edu.whu.minispring.aop;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Inner interceptor responsible for timer-start and timer-end events. */
public final class TimingInterceptor implements MethodInterceptor {

    private static final Logger LOGGER = Logger.getLogger("edu.whu.minispring.aop");

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String method = invocation.getTarget().getClass().getSimpleName()
                + "." + invocation.getMethod().getName();
        long start = System.nanoTime();
        LOGGER.log(Level.INFO, "timer-start: " + method);
        try {
            return invocation.proceed();
        } finally {
            // 异常路径同样要记录 timer-end，并先于外层的 log-exit 输出
            long elapsed = System.nanoTime() - start;
            LOGGER.log(Level.INFO, "timer-end: " + method + " (" + elapsed + " ns)");
        }
    }
}
