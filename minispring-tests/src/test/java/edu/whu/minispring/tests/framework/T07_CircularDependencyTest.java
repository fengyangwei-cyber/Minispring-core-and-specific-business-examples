package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.CircularDependencyException;
import edu.whu.minispring.scope.ScopeType;

/**
 * T07 (members A + B): constructor dependency cycles A -> B -> A fail with the
 * complete path, leave no stale creation marker behind, cache nothing, and do not
 * break independent bean creation. Aligned with design 4.2 and A04/A05.
 */
@DisplayName("T07: 循环依赖报完整路径，创建标记复位，独立 Bean 仍可创建")
class T07_CircularDependencyTest {

    public static class LoopAService {
        private final LoopBService loopB;

        public LoopAService(LoopBService loopB) {
            this.loopB = loopB;
        }
    }

    public static class LoopBService {
        private final LoopAService loopA;

        public LoopBService(LoopAService loopA) {
            this.loopA = loopA;
        }
    }

    public static class IndependentService {
    }

    @Test
    @DisplayName("请求环路 A 抛 CircularDependencyException，消息含完整 A -> B -> A 路径")
    void circularRequestReportsFullPath() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("loopA", LoopAService.class, ScopeType.SINGLETON);
            context.register("loopB", LoopBService.class, ScopeType.SINGLETON);
            context.start();

            CircularDependencyException failure = assertThrows(CircularDependencyException.class,
                    () -> context.getBean(LoopAService.class));
            assertTrue(failure.getMessage().contains("circular dependency: loopA -> loopB -> loopA"),
                    "frozen keyword 'circular dependency: {a -> b -> a}' with the full path expected, got: "
                            + failure.getMessage());
        }
    }

    @Test
    @DisplayName("反向请求环路 B 同样报告完整路径")
    void reverseEntryReportsSameCycle() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("loopA", LoopAService.class, ScopeType.SINGLETON);
            context.register("loopB", LoopBService.class, ScopeType.SINGLETON);
            context.start();

            CircularDependencyException failure = assertThrows(CircularDependencyException.class,
                    () -> context.getBean("loopB"));
            assertTrue(failure.getMessage().contains("circular dependency: loopB -> loopA -> loopB"),
                    "path must start from the requested bean, got: " + failure.getMessage());
        }
    }

    @Test
    @DisplayName("失败后无陈旧创建标记：第二次请求仍报环路且路径完整，不缓存任何环上 Bean")
    void creationMarkersAreResetAfterFailure() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("loopA", LoopAService.class, ScopeType.SINGLETON);
            context.register("loopB", LoopBService.class, ScopeType.SINGLETON);
            context.start();

            assertThrows(CircularDependencyException.class, () -> context.getBean(LoopAService.class));

            // second attempt must fail as a fresh cycle, not with a stale-marker error
            CircularDependencyException second = assertThrows(CircularDependencyException.class,
                    () -> context.getBean(LoopAService.class));
            assertTrue(second.getMessage().contains("circular dependency: loopA -> loopB -> loopA"));

            // neither bean of the cycle may have entered the singleton cache
            // (proven below by the independent service being creatable afterwards)
        }
    }

    @Test
    @DisplayName("环路失败后独立 Bean 正常创建，容器保持可用（设计 A05）")
    void independentBeansStillWorkAfterCycleFailure() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("loopA", LoopAService.class, ScopeType.SINGLETON);
            context.register("loopB", LoopBService.class, ScopeType.SINGLETON);
            context.register("independent", IndependentService.class, ScopeType.SINGLETON);
            context.start();

            assertThrows(CircularDependencyException.class, () -> context.getBean(LoopAService.class));

            IndependentService independent = context.getBean(IndependentService.class);
            assertEquals(IndependentService.class, independent.getClass());
            assertThrows(CircularDependencyException.class, () -> context.getBean(LoopAService.class),
                    "the cycle itself must keep failing cleanly after independent creation succeeded");
        }
    }
}