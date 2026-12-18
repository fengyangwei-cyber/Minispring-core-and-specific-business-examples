package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("E02: 构造器依赖未注册时失败，不注入 null 且不缓存失败对象")
class E02_MissingDependencyTest {

    public static class MissingDependency {
    }

    public static class MissingDependencyConsumer {
        public MissingDependencyConsumer(MissingDependency dependency) {
        }
    }

    @Test
    void missingDependencyFailsOnEveryRetryAndCountsEachFailure() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("consumer", MissingDependencyConsumer.class, ScopeType.SINGLETON);
        context.start();

        MissingBeanException first = assertThrows(
                MissingBeanException.class,
                () -> context.getBean(MissingDependencyConsumer.class));
        MissingBeanException second = assertThrows(
                MissingBeanException.class,
                () -> context.getBean(MissingDependencyConsumer.class));

        assertTrue(first.getMessage().contains(MissingDependency.class.getName()));
        assertTrue(second.getMessage().contains(MissingDependency.class.getName()));
        assertEquals(2, context.getBeanAccessStats().failedRequests());
        assertEquals(0, context.getBeanAccessStats().successfulRequests());
    }
}
