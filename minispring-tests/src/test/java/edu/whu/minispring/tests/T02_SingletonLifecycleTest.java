package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T02: singleton 多次获取返回同一最终引用，构造与初始化各一次")
class T02_SingletonLifecycleTest {

    private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();
    private static final AtomicInteger INITS = new AtomicInteger();
    private static final AtomicInteger DESTROYS = new AtomicInteger();

    public static class SingletonBean {
        public SingletonBean() {
            CONSTRUCTIONS.incrementAndGet();
        }

        @Init
        public void init() {
            INITS.incrementAndGet();
        }

        @Destroy
        public void destroy() {
            DESTROYS.incrementAndGet();
        }
    }

    @Test
    void singletonKeepsIdentityAndRunsEachLifecycleCallbackOnce() {
        CONSTRUCTIONS.set(0);
        INITS.set(0);
        DESTROYS.set(0);

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("singleton", SingletonBean.class, ScopeType.SINGLETON);
            context.start();

            SingletonBean byName = (SingletonBean) context.getBean("singleton");
            SingletonBean byType = context.getBean(SingletonBean.class);

            assertSame(byName, byType);
            assertEquals(1, CONSTRUCTIONS.get());
            assertEquals(1, INITS.get());
        }
        assertEquals(1, DESTROYS.get());
    }
}
