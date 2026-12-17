package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.metrics.BeanAccessStats;
import edu.whu.minispring.scope.ScopeType;

/**
 * T12 (member C): the metrics decorator counts every external getBean request
 * exactly once, records failures without swallowing or wrapping the original
 * exception, and only publishes immutable snapshots that satisfy
 * total = successful + failed (design 3.5).
 */
@DisplayName("T12: 访问统计只计外部获取，失败原样抛出，快照满足等式")
class T12_AccessStatsTest {

    public static class AlphaService {
    }

    @Test
    @DisplayName("两次成功与一次失败的 getBean：total=3，success=2，failed=1")
    void countsExternalLookups() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("alpha", AlphaService.class, ScopeType.SINGLETON);
            context.start();

            Object byName = context.getBean("alpha");
            Object byType = context.getBean(AlphaService.class);
            assertSame(byName, byType, "singleton must return the same final reference");

            MissingBeanException failure = assertThrows(MissingBeanException.class,
                    () -> context.getBean("missing"),
                    "the original framework exception must propagate instead of being wrapped");
            assertTrue(failure.getMessage().contains("missing bean: name=missing"),
                    "frozen keyword 'missing bean: name={name}' expected, got: " + failure.getMessage());

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(3, stats.totalRequests(), "total requests");
            assertEquals(2, stats.successfulRequests(), "successful requests");
            assertEquals(1, stats.failedRequests(), "failed requests");
            assertEquals(stats.totalRequests(), stats.successfulRequests() + stats.failedRequests(),
                    "snapshot invariant total = success + failed");
        }
    }

    @Test
    @DisplayName("按类型获取只计一次，内部转换为名称查找不重复计数")
    void typeLookupCountsExactlyOnce() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("alpha", AlphaService.class, ScopeType.SINGLETON);
            context.start();

            context.getBean(AlphaService.class);

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(1, stats.totalRequests(),
                    "class lookup converted to name lookup must not be counted twice");
            assertEquals(1, stats.successfulRequests());
            assertEquals(0, stats.failedRequests());
        }
    }

    @Test
    @DisplayName("缺失类型获取只记录一次失败")
    void missingTypeLookupCountsOneFailure() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.start();

            assertThrows(MissingBeanException.class, () -> context.getBean(AlphaService.class));

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(1, stats.totalRequests());
            assertEquals(0, stats.successfulRequests());
            assertEquals(1, stats.failedRequests());
        }
    }

    @Test
    @DisplayName("register、start、读取统计和 close 不计入获取请求")
    void nonLookupOperationsDoNotCount() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("alpha", AlphaService.class, ScopeType.SINGLETON);
        context.start();
        context.getBeanAccessStats();
        assertEquals(0, context.getBeanAccessStats().totalRequests(),
                "only getBean requests are counted");
        context.close();
        context.getBeanAccessStats();
        assertEquals(0, context.getBeanAccessStats().totalRequests(),
                "close must not add lookup requests");
    }

    @Test
    @DisplayName("统计快照不可变：后续请求不改变已获取的旧快照")
    void snapshotIsImmutable() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("alpha", AlphaService.class, ScopeType.SINGLETON);
            context.start();

            context.getBean("alpha");
            BeanAccessStats before = context.getBeanAccessStats();

            context.getBean("alpha");
            BeanAccessStats after = context.getBeanAccessStats();

            assertEquals(1, before.totalRequests(), "previous snapshot must stay unchanged");
            assertEquals(1, before.successfulRequests());
            assertEquals(0, before.failedRequests());

            assertEquals(2, after.totalRequests(), "new snapshot must include the second lookup");
            assertEquals(2, after.successfulRequests());
            assertEquals(0, after.failedRequests());
        }
    }

    @Test
    @DisplayName("BeanAccessStats 构造校验：负数或等式不成立立即失败")
    void snapshotRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new BeanAccessStats(1, 2, 3),
                "total != success + failed must be rejected");
        assertThrows(IllegalArgumentException.class, () -> new BeanAccessStats(-1, 0, -1),
                "negative values must be rejected");
        BeanAccessStats valid = new BeanAccessStats(3, 2, 1);
        assertEquals(3, valid.totalRequests());
        assertEquals(2, valid.successfulRequests());
        assertEquals(1, valid.failedRequests());
    }
}
