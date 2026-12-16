package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.DuplicateBeanException;
import edu.whu.minispring.scope.ScopeType;

/**
 * E01 (member A): duplicate bean names are rejected immediately with a clear
 * exception, the original definition is never overwritten, and after start()
 * the container still serves the original bean.
 */
@DisplayName("E01: 重复注册 Bean 名称立即报错且不覆盖原定义")
class E01_DuplicateRegistrationTest {

    interface Counter {
        int value();
    }

    public static class FirstCounter implements Counter {
        @Override
        public int value() {
            return 1;
        }
    }

    public static class SecondCounter implements Counter {
        @Override
        public int value() {
            return 2;
        }
    }

    @Test
    @DisplayName("重复注册抛 DuplicateBeanException")
    void duplicateNameIsRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("counter", FirstCounter.class, ScopeType.SINGLETON);

            DuplicateBeanException failure = assertThrows(DuplicateBeanException.class,
                    () -> context.register("counter", SecondCounter.class, ScopeType.SINGLETON));
            assertTrue(failure.getMessage().contains("duplicate bean name: counter"),
                    "frozen keyword 'duplicate bean name: {name}' expected, got: " + failure.getMessage());
        }
    }

    @Test
    @DisplayName("重复注册失败后原定义保留，获取的是第一个实现")
    void originalDefinitionIsKept() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("counter", FirstCounter.class, ScopeType.SINGLETON);
            assertThrows(DuplicateBeanException.class,
                    () -> context.register("counter", SecondCounter.class, ScopeType.SINGLETON));
            context.start();

            Counter bean = context.getBean(Counter.class);
            assertEquals(1, bean.value(), "the second registration must not replace the first definition");
            assertEquals(FirstCounter.class, context.getBean("counter").getClass());
        }
    }
}