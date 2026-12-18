package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T10: 目标异常原样传播，计时与日志 finally 仍按顺序退出")
class T10_ProxyExceptionTest {

    private static final IllegalStateException ORIGINAL_FAILURE =
            new IllegalStateException("original monitored failure");

    interface FailingOperations {
        void fail();
    }

    public static class FailingBean implements FailingOperations {
        @Override
        @Monitored
        public void fail() {
            System.out.println("target:fail");
            throw ORIGINAL_FAILURE;
        }
    }

    @Test
    void runtimeExceptionKeepsIdentityAndProducesFinallyTrace() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("failing", FailingBean.class, ScopeType.SINGLETON);
            context.start();
            FailingOperations operations = context.getBean(FailingOperations.class);

            PrintStream originalOut = System.out;
            ByteArrayOutputStream captured = new ByteArrayOutputStream();
            IllegalStateException thrown;
            try {
                System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
                thrown = assertThrows(IllegalStateException.class, operations::fail);
            } finally {
                System.setOut(originalOut);
            }

            assertSame(ORIGINAL_FAILURE, thrown);
            assertEquals(List.of("log-enter", "timer-start", "target:fail", "timer-end", "log-exit"),
                    tokens(captured.toString(StandardCharsets.UTF_8).lines().toList()));
        }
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
