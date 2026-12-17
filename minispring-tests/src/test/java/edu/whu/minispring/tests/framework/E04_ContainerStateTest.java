package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.ContainerStateException;
import edu.whu.minispring.scope.ScopeType;

/**
 * E04 (member A): the NEW -> RUNNING -> CLOSED state machine rejects operations
 * in the wrong state. A closed container refuses every getBean, and close() is
 * idempotent - repeated calls never clean up twice nor throw.
 */
@DisplayName("E04: 容器状态机——NEW/RUNNING/CLOSED 的非法操作全部拒绝")
class E04_ContainerStateTest {

    public static class PlainBean {
    }

    @Test
    @DisplayName("NEW 状态下 getBean 被拒绝，start 之后才允许获取")
    void getBeanBeforeStartIsRejected() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("plain", PlainBean.class, ScopeType.SINGLETON);

        assertThrows(ContainerStateException.class, () -> context.getBean("plain"));
        assertThrows(ContainerStateException.class, () -> context.getBean(PlainBean.class));

        context.start();
        assertDoesNotThrow(() -> context.getBean("plain"));
        context.close();
    }

    @Test
    @DisplayName("RUNNING 状态下 register/start 被拒绝")
    void registerAndStartAfterRunningAreRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.start();

            assertThrows(ContainerStateException.class,
                    () -> context.register("late", PlainBean.class, ScopeType.SINGLETON));
            assertThrows(ContainerStateException.class, context::start);
        }
    }

    @Test
    @DisplayName("close 之后 getBean(String) 与 getBean(Class) 均被拒绝")
    void getBeanAfterCloseIsRejected() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("plain", PlainBean.class, ScopeType.SINGLETON);
        context.start();
        context.close();

        assertThrows(ContainerStateException.class, () -> context.getBean("plain"));
        assertThrows(ContainerStateException.class, () -> context.getBean(PlainBean.class));
    }

    @Test
    @DisplayName("close 幂等：重复 close 和 try-with-resources 二次关闭都不抛异常")
    void closeIsIdempotent() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("plain", PlainBean.class, ScopeType.SINGLETON);
        context.start();
        context.close();
        assertDoesNotThrow(context::close, "a second close must be a no-op");

        try (MiniApplicationContext autoClosed = new MiniApplicationContext()) {
            autoClosed.register("plain", PlainBean.class, ScopeType.SINGLETON);
            autoClosed.start();
            assertDoesNotThrow(() -> autoClosed.getBean("plain"));
        } // implicit first close
        assertDoesNotThrow(() -> {
            try (MiniApplicationContext reopened = new MiniApplicationContext()) {
                reopened.register("plain", PlainBean.class, ScopeType.SINGLETON);
            }
        }, "a fresh container must be unaffected by previous closes");
    }

    @Test
    @DisplayName("close 之后 register 也被拒绝")
    void registerAfterCloseIsRejected() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.close();
        assertThrows(ContainerStateException.class,
                () -> context.register("late", PlainBean.class, ScopeType.SINGLETON));
    }

    @Test
    @DisplayName("统计口径：NEW/CLOSED 状态被拒的 getBean 未到达装饰器，不计数")
    void stateRejectedLookupsDoNotCount() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("plain", PlainBean.class, ScopeType.SINGLETON);

        assertThrows(ContainerStateException.class, () -> context.getBean("plain"));
        assertEquals(0, context.getBeanAccessStats().totalRequests(),
                "a request rejected by the state machine never reaches the metrics decorator");

        context.start();
        context.getBean("plain");
        assertEquals(1, context.getBeanAccessStats().totalRequests());

        context.close();
        assertThrows(ContainerStateException.class, () -> context.getBean("plain"));
        assertThrows(ContainerStateException.class, () -> context.getBean(PlainBean.class));
        assertEquals(1, context.getBeanAccessStats().totalRequests(),
                "lookups rejected after close must not change the statistics");
        assertEquals(1, context.getBeanAccessStats().successfulRequests());
        assertEquals(0, context.getBeanAccessStats().failedRequests());
    }
}