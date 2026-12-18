package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.scope.ScopeType;

/** Explicit T09-T11 and T13 contract tests through the public context entry. */
@DisplayName("T09-T11/T13: 拦截链、注入代理、异常原样传播及递归统计边界")
class T09ToT13AopMetricsContractTest {

    private static final AtomicInteger TARGET_CALLS = new AtomicInteger();
    private static final AtomicInteger DEPENDENCY_INSTANCES = new AtomicInteger();
    private static final IllegalStateException ORIGINAL_FAILURE =
            new IllegalStateException("original monitored failure");

    interface Operation {
        String run(String value);

        void fail();
    }

    public static class OperationImpl implements Operation {
        @Override
        @Monitored
        public String run(String value) {
            TARGET_CALLS.incrementAndGet();
            System.out.println("target:run");
            return "result:" + value;
        }

        @Override
        @Monitored
        public void fail() {
            System.out.println("target:fail");
            throw ORIGINAL_FAILURE;
        }
    }

    public static class OperationConsumer {
        private final Operation operation;

        public OperationConsumer(Operation operation) {
            this.operation = operation;
        }

        Operation operation() {
            return operation;
        }
    }

    interface MonitoredDependency {
        String work();
    }

    public static class MonitoredDependencyImpl implements MonitoredDependency {
        public MonitoredDependencyImpl() {
            DEPENDENCY_INSTANCES.incrementAndGet();
        }

        @Override
        @Monitored
        public String work() {
            System.out.println("target:work");
            return "worked";
        }
    }

    public static class SingletonDependencyConsumer {
        private final MonitoredDependency dependency;

        public SingletonDependencyConsumer(MonitoredDependency dependency) {
            this.dependency = dependency;
        }

        MonitoredDependency dependency() {
            return dependency;
        }
    }

    public static class PrototypeDependencyConsumer {
        private final MonitoredDependency dependency;

        public PrototypeDependencyConsumer(MonitoredDependency dependency) {
            this.dependency = dependency;
        }

        MonitoredDependency dependency() {
            return dependency;
        }
    }

    @BeforeEach
    void reset() {
        TARGET_CALLS.set(0);
        DEPENDENCY_INSTANCES.set(0);
    }

    @Test
    @DisplayName("T09: 监控方法轨迹固定，目标只执行一次且返回代理对象")
    void t09FixedTraceAndSingleTargetInvocation() {
        MiniApplicationContext context = contextWithOperation();
        Operation operation = context.getBean(Operation.class);

        String[] result = new String[1];
        List<String> output = capture(() -> result[0] = operation.run("ok"));

        assertEquals("result:ok", result[0]);
        assertEquals(1, TARGET_CALLS.get());
        assertEquals(List.of("log-enter", "timer-start", "target:run", "timer-end", "log-exit"),
                tokens(output));
        assertTrue(Proxy.isProxyClass(operation.getClass()));
        assertEquals("java.lang.reflect.Proxy", operation.getClass().getSuperclass().getName());
        context.close();
    }

    @Test
    @DisplayName("T10: 目标异常对象原样传播，计时与日志finally仍逆序退出")
    void t10OriginalExceptionAndFinallyTrace() {
        MiniApplicationContext context = contextWithOperation();
        Operation operation = context.getBean(Operation.class);

        List<String> output = new ArrayList<>();
        IllegalStateException thrown;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            thrown = assertThrows(IllegalStateException.class, operation::fail);
        } finally {
            System.setOut(originalOut);
            output.addAll(lines(captured.toString(StandardCharsets.UTF_8)));
        }

        assertSame(ORIGINAL_FAILURE, thrown);
        assertEquals(List.of("log-enter", "timer-start", "target:fail", "timer-end", "log-exit"),
                tokens(output));
        context.close();
    }

    @Test
    @DisplayName("T11: 增强Bean按接口注入消费者后仍是代理，按实现类获取明确失败")
    void t11InjectedProxyAndConcreteClassFailure() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("operation", OperationImpl.class, ScopeType.SINGLETON);
            context.register("consumer", OperationConsumer.class, ScopeType.SINGLETON);
            context.start();

            OperationConsumer consumer = context.getBean(OperationConsumer.class);
            Operation injected = consumer.operation();
            assertTrue(Proxy.isProxyClass(injected.getClass()));
            assertSame(injected, context.getBean(Operation.class));

            List<String> output = capture(() -> assertEquals("result:injected", injected.run("injected")));
            assertEquals(List.of("log-enter", "timer-start", "target:run", "timer-end", "log-exit"),
                    tokens(output));

            BeanTypeMismatchException typeFailure = assertThrows(
                    BeanTypeMismatchException.class,
                    () -> context.getBean(OperationImpl.class));
            assertTrue(typeFailure.getMessage().contains(Operation.class.getName()));
        }
    }

    @Test
    @DisplayName("T13: 递归创建代理依赖不计内部请求；统计不改变singleton和prototype代理语义")
    void t13RecursiveResolutionDoesNotCountAndProxySemanticsStayIntact() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", MonitoredDependencyImpl.class, ScopeType.SINGLETON);
            context.register("consumer", SingletonDependencyConsumer.class, ScopeType.SINGLETON);
            context.start();

            SingletonDependencyConsumer consumer = context.getBean(SingletonDependencyConsumer.class);
            assertTrue(Proxy.isProxyClass(consumer.dependency().getClass()));
            assertEquals(1, context.getBeanAccessStats().totalRequests(),
                    "内部构造器依赖解析和代理创建只属于最外层请求");
            assertEquals(1, DEPENDENCY_INSTANCES.get());

            capture(() -> assertEquals("worked", consumer.dependency().work()));
            assertSame(consumer.dependency(), context.getBean(MonitoredDependency.class));
            assertEquals(2, context.getBeanAccessStats().totalRequests(),
                    "业务调用和内部转换不额外计为 getBean；只有第二次显式按类型获取计数");
        }

        DEPENDENCY_INSTANCES.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", MonitoredDependencyImpl.class, ScopeType.PROTOTYPE);
            context.register("consumer", PrototypeDependencyConsumer.class, ScopeType.PROTOTYPE);
            context.start();

            PrototypeDependencyConsumer first =
                    context.getBean(PrototypeDependencyConsumer.class);
            PrototypeDependencyConsumer second =
                    context.getBean(PrototypeDependencyConsumer.class);

            assertNotSame(first, second);
            assertNotSame(first.dependency(), second.dependency());
            assertTrue(Proxy.isProxyClass(first.dependency().getClass()));
            assertTrue(Proxy.isProxyClass(second.dependency().getClass()));
            assertEquals(2, DEPENDENCY_INSTANCES.get(),
                    "每次 prototype 消费者创建都会重新创建其 prototype 代理依赖");
            assertEquals(2, context.getBeanAccessStats().totalRequests(),
                    "每次外层获取只计一次，内部 prototype 依赖不增加统计");
        }
    }

    private static MiniApplicationContext contextWithOperation() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("operation", OperationImpl.class, ScopeType.SINGLETON);
        context.start();
        return context;
    }

    private static List<String> capture(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(originalOut);
        }
        return lines(captured.toString(StandardCharsets.UTF_8));
    }

    private static List<String> lines(String output) {
        return output.lines().filter(line -> !line.isBlank()).toList();
    }

    private static List<String> tokens(List<String> output) {
        List<String> result = new ArrayList<>();
        for (String line : output) {
            if (line.startsWith("log-enter:")) {
                result.add("log-enter");
            } else if (line.startsWith("timer-start:")) {
                result.add("timer-start");
            } else if (line.startsWith("target:")) {
                result.add(line);
            } else if (line.startsWith("timer-end:")) {
                result.add("timer-end");
            } else if (line.startsWith("log-exit:")) {
                result.add("log-exit");
            }
        }
        return result;
    }
}
