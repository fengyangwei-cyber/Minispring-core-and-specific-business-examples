package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;

/**
 * T01 (member A): register a bean explicitly, then fetch it by exact name and by
 * business interface type. Also covers the zero-candidate rule of spec 4.1.
 */
@DisplayName("T01: 注册 Bean 后按名称和业务接口类型获取")
class T01_RegisterAndLookupTest {

    interface GreetService {
        String greet();
    }

    public     static class SimpleGreetService implements GreetService {
        @Override
        public String greet() {
            return "hello-minispring";
        }
    }

    /** Counts constructor invocations to prove that registration never instantiates. */
    static final AtomicInteger CONSTRUCTION_COUNT = new AtomicInteger();

    public static class CountingGreetService implements GreetService {
        public CountingGreetService() {
            CONSTRUCTION_COUNT.incrementAndGet();
        }

        @Override
        public String greet() {
            return "counted";
        }
    }

    @Test
    @DisplayName("按名称精确获取，返回注册实现类的实例且行为正确")
    void fetchByExactName() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greetService", SimpleGreetService.class, ScopeType.SINGLETON);
            context.start();

            Object bean = context.getBean("greetService");
            assertTrue(bean instanceof GreetService, "bean registered under its concrete class must implement the interface");
            assertEquals(SimpleGreetService.class, bean.getClass());
            assertEquals("hello-minispring", ((GreetService) bean).greet());
        }
    }

    @Test
    @DisplayName("按业务接口类型获取，与按名称获取是同一个 singleton 实例")
    void fetchByBusinessInterfaceType() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greetService", SimpleGreetService.class, ScopeType.SINGLETON);
            context.start();

            GreetService byType = context.getBean(GreetService.class);
            Object byName = context.getBean("greetService");

            assertSame(byName, byType, "singleton scope must return the same final reference");
            assertEquals("hello-minispring", byType.greet());
        }
    }

    @Test
    @DisplayName("零候选：未知名称和未知类型均报告缺失而不是返回 null")
    void zeroCandidatesReportMissing() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greetService", SimpleGreetService.class, ScopeType.SINGLETON);
            context.start();

            MissingBeanException byName = assertThrows(MissingBeanException.class,
                    () -> context.getBean("no-such-bean"));
            assertTrue(byName.getMessage().contains("missing bean: name="),
                    "frozen keyword 'missing bean: name={name}' expected, got: " + byName.getMessage());
            assertTrue(byName.getMessage().contains("no-such-bean"));

            MissingBeanException byType = assertThrows(MissingBeanException.class,
                    () -> context.getBean(T01_RegisterAndLookupTest.class),
                    "a type that no registered class is assignable to must be reported missing");
            assertTrue(byType.getMessage().contains("missing bean: type="),
                    "frozen keyword 'missing bean: type={type}' expected, got: " + byType.getMessage());
        }
    }

    @Test
    @DisplayName("register 只保存定义：注册时构造计数为 0，首次获取后才创建（T01 设计口径）")
    void registerDoesNotInstantiate() {
        CONSTRUCTION_COUNT.set(0);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("countingService", CountingGreetService.class, ScopeType.SINGLETON);
            context.start();
            assertEquals(0, CONSTRUCTION_COUNT.get(),
                    "register must only save the definition and never instantiate the bean");

            context.getBean("countingService");
            assertEquals(1, CONSTRUCTION_COUNT.get(),
                    "the bean must be created lazily at the first external getBean");
        }
    }
}