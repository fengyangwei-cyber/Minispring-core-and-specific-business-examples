package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T09: 监控方法执行固定拦截轨迹，未监控方法和 Object 方法直通")
class T09_ProxyTraceTest {

    private static final AtomicInteger TARGET_CALLS = new AtomicInteger();

    interface Operation {
        String run(String value);

        String raw(String value);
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
        public String raw(String value) {
            TARGET_CALLS.incrementAndGet();
            System.out.println("target:raw");
            return "raw:" + value;
        }

        @Override
        public String toString() {
            return "operation-proxy-target";
        }
    }

    @Test
    void monitoredCallUsesBothInterceptorsWhileOtherCallsBypassChain() {
        TARGET_CALLS.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("operation", OperationImpl.class, ScopeType.SINGLETON);
            context.start();
            Operation operation = context.getBean(Operation.class);

            assertTrue(Proxy.isProxyClass(operation.getClass()));
            assertEquals("operation-proxy-target", operation.toString());
            assertEquals(0, TARGET_CALLS.get(), "Object 方法不得进入目标业务方法");

            String[] result = new String[1];
            List<String> output = capture(() -> result[0] = operation.run("ok"));
            assertEquals("result:ok", result[0]);
            assertEquals(1, TARGET_CALLS.get());
            assertEquals(List.of("log-enter", "timer-start", "target:run", "timer-end", "log-exit"),
                    tokens(output));

            List<String> rawOutput = capture(() -> assertEquals("raw:ok", operation.raw("ok")));
            assertEquals(List.of("target:raw"), tokens(rawOutput));
            assertEquals(2, TARGET_CALLS.get());
        }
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
        return captured.toString(StandardCharsets.UTF_8).lines()
                .filter(line -> !line.isBlank())
                .toList();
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
