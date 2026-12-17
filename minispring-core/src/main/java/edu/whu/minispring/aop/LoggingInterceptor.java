package edu.whu.minispring.aop;

/** Outer interceptor responsible for log-enter and log-exit events. */
public final class LoggingInterceptor implements MethodInterceptor {

    /**
     * 轨迹按行输出到标准输出，测试可通过标准流捕获 log-enter / timer-start /
     * timer-end / log-exit 的完整顺序（与 TraceRecorder 夹具一致）。
     */
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String method = methodName(invocation);
        System.out.println("log-enter: " + method);
        try {
            return invocation.proceed();
        } finally {
            // 正常返回与异常退出都必须记录 log-exit
            System.out.println("log-exit: " + method);
        }
    }

    private static String methodName(MethodInvocation invocation) {
        return invocation.getTarget().getClass().getSimpleName()
                + "." + invocation.getMethod().getName();
    }
}
