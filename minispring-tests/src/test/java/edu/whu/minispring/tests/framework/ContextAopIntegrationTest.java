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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.exception.ProxyCreationException;
import edu.whu.minispring.scope.ScopeType;

/** Public-entry integration coverage for context creation, AOP and metrics. */
@DisplayName("A+B+C 联调：容器自动代理、拦截轨迹、异常、作用域与销毁")
class ContextAopIntegrationTest {

    private static final List<String> LIFECYCLE = new ArrayList<>();
    private static final IllegalStateException TARGET_FAILURE =
            new IllegalStateException("original failure");

    interface GreetingOperations {
        String greet(String name);

        String raw(String name);

        void fail();
    }

    public static class GreetingService implements GreetingOperations {
        private int calls;

        @Init
        public void init() {
            LIFECYCLE.add("init");
        }

        @Destroy
        public void destroy() {
            LIFECYCLE.add("destroy");
        }

        @Override
        @Monitored
        public String greet(String name) {
            calls++;
            System.out.println("target:greet");
            return "hello " + name;
        }

        @Override
        public String raw(String name) {
            calls++;
            System.out.println("target:raw");
            return "raw " + name;
        }

        @Override
        @Monitored
        public void fail() {
            System.out.println("target:fail");
            throw TARGET_FAILURE;
        }

        @Override
        public String toString() {
            return "greeting-service";
        }
    }

    public static class NoInterfaceService {
        @Monitored
        public String work() {
            return "work";
        }
    }

    @Test
    @DisplayName("Monitored Bean 被自动代理，接口和名称返回同一代理，按实现类获取明确失败")
    void contextReturnsAndCachesMonitoredProxy() {
        LIFECYCLE.clear();
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();

        GreetingOperations byType = context.getBean(GreetingOperations.class);
        Object byName = context.getBean("greeting");

        assertTrue(Proxy.isProxyClass(byType.getClass()));
        assertSame(byType, byName);
        assertEquals("greeting-service", byType.toString(),
                "Object 方法不应进入拦截链");
        assertThrows(BeanTypeMismatchException.class,
                () -> context.getBean(GreetingService.class),
                "代理 Bean 只能保证按接口获取");

        List<String> output = runCapturingStdout(() -> assertEquals("hello Spring", byType.greet("Spring")));
        assertEquals(List.of(
                "log-enter",
                "timer-start",
                "target:greet",
                "timer-end",
                "log-exit"), tokens(output));

        List<String> rawOutput = runCapturingStdout(() -> assertEquals("raw Spring", byType.raw("Spring")));
        assertEquals(List.of("target:raw"), tokens(rawOutput),
                "未标注 @Monitored 的方法不得进入拦截链");

        context.close();
        assertEquals(List.of("init", "destroy"), LIFECYCLE,
                "初始化与销毁都针对原始目标，代理不会被当作生命周期目标");
    }

    @Test
    @DisplayName("目标异常原样传播，两个 finally 轨迹仍按顺序记录")
    void exceptionKeepsIdentityAndFinallyTrace() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();
        GreetingOperations service = context.getBean(GreetingOperations.class);

        List<String> output = new ArrayList<>();
        IllegalStateException failure;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            failure = assertThrows(IllegalStateException.class, service::fail);
        } finally {
            System.setOut(originalOut);
        }
        output.addAll(lines(captured.toString(StandardCharsets.UTF_8)));

        assertSame(TARGET_FAILURE, failure, "代理必须传播目标抛出的同一个异常实例");
        assertEquals(List.of(
                "log-enter",
                "timer-start",
                "target:fail",
                "timer-end",
                "log-exit"), tokens(output));
        context.close();
    }

    @Test
    @DisplayName("prototype 每次创建新目标和新代理，并分别初始化；关闭不销毁")
    void prototypeIsProxiedOnEveryRequest() {
        LIFECYCLE.clear();
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("greeting", GreetingService.class, ScopeType.PROTOTYPE);
        context.start();

        GreetingOperations first = context.getBean(GreetingOperations.class);
        GreetingOperations second = context.getBean(GreetingOperations.class);
        assertNotSame(first, second);
        assertTrue(Proxy.isProxyClass(first.getClass()));
        assertTrue(Proxy.isProxyClass(second.getClass()));
        assertEquals(List.of("init", "init"), LIFECYCLE);

        context.close();
        assertEquals(List.of("init", "init"), LIFECYCLE);
    }

    @Test
    @DisplayName("无接口的 Monitored Bean 创建失败、计为一次失败且不进入单例缓存")
    void monitoredBeanWithoutInterfaceFailsClearly() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("noInterface", NoInterfaceService.class, ScopeType.SINGLETON);
        context.start();

        assertThrows(ProxyCreationException.class, () -> context.getBean("noInterface"));
        assertThrows(ProxyCreationException.class, () -> context.getBean("noInterface"));
        assertEquals(2, context.getBeanAccessStats().totalRequests());
        assertEquals(0, context.getBeanAccessStats().successfulRequests());
        assertEquals(2, context.getBeanAccessStats().failedRequests());
        context.close();
    }

    private static List<String> runCapturingStdout(Runnable action) {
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
