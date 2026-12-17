package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.scope.ScopeType;

/**
 * T05 (member A): two candidates of the same type without a @Qualifier must fail
 * with an ambiguity error, while exact-name lookup still resolves each candidate.
 */
@DisplayName("T05: 同类型多候选且无 @Qualifier 时报告歧义")
class T05_AmbiguousTypeLookupTest {

    interface TaskStore {
        String name();
    }

    public static class MemoryTaskStore implements TaskStore {
        @Override
        public String name() {
            return "memory";
        }
    }

    public static class FileTaskStore implements TaskStore {
        @Override
        public String name() {
            return "file";
        }
    }

    @Test
    @DisplayName("两个同接口候选，按类型获取抛 AmbiguousBeanException 并列出候选名")
    void ambiguousTypeLookupFails() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryStore", MemoryTaskStore.class, ScopeType.SINGLETON);
            context.register("fileStore", FileTaskStore.class, ScopeType.SINGLETON);
            context.start();

            AmbiguousBeanException failure = assertThrows(AmbiguousBeanException.class,
                    () -> context.getBean(TaskStore.class));
            assertTrue(failure.getMessage().contains("ambiguous bean: type="),
                    "frozen keyword 'ambiguous bean: type={type}, candidates={names}' expected, got: "
                            + failure.getMessage());
            assertTrue(failure.getMessage().contains("candidates="));
            assertTrue(failure.getMessage().contains("memoryStore"),
                    "error must list the candidates, got: " + failure.getMessage());
            assertTrue(failure.getMessage().contains("fileStore"),
                    "error must list the candidates, got: " + failure.getMessage());
        }
    }

    @Test
    @DisplayName("存在歧义时按名称仍可精确获取每一个候选")
    void exactNameLookupStillWorks() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryStore", MemoryTaskStore.class, ScopeType.SINGLETON);
            context.register("fileStore", FileTaskStore.class, ScopeType.SINGLETON);
            context.start();

            TaskStore memory = (TaskStore) context.getBean("memoryStore");
            TaskStore file = (TaskStore) context.getBean("fileStore");
            assertEquals("memory", memory.name());
            assertEquals("file", file.name());
        }
    }
}