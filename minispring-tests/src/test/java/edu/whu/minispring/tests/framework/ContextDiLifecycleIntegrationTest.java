package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.metrics.BeanAccessStats;
import edu.whu.minispring.scope.ScopeType;

/**
 * Public-entry integration coverage across A's context/registry and B's
 * constructor resolution, scopes and lifecycle management.
 */
@DisplayName("A+B 联调：公开入口的注入、作用域、生命周期与统计")
class ContextDiLifecycleIntegrationTest {

    private static final List<String> TRACE = new ArrayList<>();

    interface Engine {
        String name();
    }

    public static class PetrolEngine implements Engine {
        @Override
        public String name() {
            return "petrol";
        }

        @Init
        public void init() {
            TRACE.add("init:petrol");
        }

        @Destroy
        public void destroy() {
            TRACE.add("destroy:petrol");
        }
    }

    public static class ElectricEngine implements Engine {
        @Override
        public String name() {
            return "electric";
        }
    }

    public static class Car {
        private final Engine engine;

        public Car(@Qualifier("petrol") Engine engine) {
            this.engine = engine;
        }

        @Init
        public void init() {
            TRACE.add("init:car:" + engine.name());
        }

        @Destroy
        public void destroy() {
            TRACE.add("destroy:car");
        }
    }

    public static class PrototypeTask {
        @Init
        public void init() {
            TRACE.add("init:prototype");
        }

        @Destroy
        public void destroy() {
            TRACE.add("destroy:prototype");
        }
    }

    @Test
    @DisplayName("Context 共享生命周期管理器：注入、计数、逆序销毁且重复 close 不重复销毁")
    void contextWiresInjectionLifecycleAndMetrics() {
        TRACE.clear();

        MiniApplicationContext context = new MiniApplicationContext();
        context.register("petrol", PetrolEngine.class, ScopeType.SINGLETON);
        context.register("electric", ElectricEngine.class, ScopeType.SINGLETON);
        context.register("car", Car.class, ScopeType.SINGLETON);
        context.start();

        Car first = context.getBean(Car.class);
        Car second = (Car) context.getBean("car");
        assertSame(first, second);
        assertEquals("petrol", first.engine.name());
        assertEquals(List.of("init:petrol", "init:car:petrol"), TRACE);

        BeanAccessStats stats = context.getBeanAccessStats();
        assertEquals(new BeanAccessStats(2, 2, 0), stats,
                "内部构造器依赖和 @Qualifier 解析不得重复计数");

        context.close();
        context.close();
        assertEquals(List.of(
                "init:petrol",
                "init:car:petrol",
                "destroy:car",
                "destroy:petrol"), TRACE);
    }

    @Test
    @DisplayName("prototype 每次创建并初始化，但容器关闭不销毁 prototype")
    void contextLeavesPrototypeToItsOwner() {
        TRACE.clear();

        MiniApplicationContext context = new MiniApplicationContext();
        context.register("task", PrototypeTask.class, ScopeType.PROTOTYPE);
        context.start();

        PrototypeTask first = context.getBean(PrototypeTask.class);
        PrototypeTask second = context.getBean(PrototypeTask.class);
        assertNotSame(first, second);
        assertEquals(List.of("init:prototype", "init:prototype"), TRACE);

        context.close();
        assertEquals(List.of("init:prototype", "init:prototype"), TRACE);
    }
}
