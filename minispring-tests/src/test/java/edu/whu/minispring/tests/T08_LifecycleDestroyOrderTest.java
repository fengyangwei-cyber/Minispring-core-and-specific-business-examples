package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T08: 初始化按依赖顺序完成，销毁逆序且重复 close 不重复执行")
class T08_LifecycleDestroyOrderTest {

    private static final List<String> EVENTS = new ArrayList<>();

    public static class Dependency {
        @Init
        public void init() {
            EVENTS.add("init:dependency");
        }

        @Destroy
        public void destroy() {
            EVENTS.add("destroy:dependency");
        }
    }

    public static class Consumer {
        public Consumer(Dependency dependency) {
            EVENTS.add("construct:consumer");
        }

        @Init
        public void init() {
            EVENTS.add("init:consumer");
        }

        @Destroy
        public void destroy() {
            EVENTS.add("destroy:consumer");
        }
    }

    @Test
    void lifecycleRunsDependencyFirstAndDestroysInReverseOnlyOnce() {
        EVENTS.clear();
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("dependency", Dependency.class, ScopeType.SINGLETON);
        context.register("consumer", Consumer.class, ScopeType.SINGLETON);
        context.start();
        context.getBean(Consumer.class);
        context.close();
        context.close();

        assertEquals(List.of(
                "init:dependency",
                "construct:consumer",
                "init:consumer",
                "destroy:consumer",
                "destroy:dependency"), EVENTS);
    }
}
