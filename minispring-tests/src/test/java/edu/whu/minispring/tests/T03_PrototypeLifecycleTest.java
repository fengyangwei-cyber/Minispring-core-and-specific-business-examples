package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T03: prototype 每次创建并初始化新对象，关闭时不自动销毁")
class T03_PrototypeLifecycleTest {

    interface PrototypeOperations {
        String run();
    }

    public static class PrototypeBean implements PrototypeOperations {
        private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();
        private static final AtomicInteger INITS = new AtomicInteger();

        public PrototypeBean() {
            CONSTRUCTIONS.incrementAndGet();
        }

        @Init
        public void init() {
            INITS.incrementAndGet();
        }

        @Override
        @Monitored
        public String run() {
            return "run";
        }
    }

    @Test
    void prototypeCreatesInitializesAndProxiesEveryRequest() {
        PrototypeBean.CONSTRUCTIONS.set(0);
        PrototypeBean.INITS.set(0);
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("prototype", PrototypeBean.class, ScopeType.PROTOTYPE);
        context.start();

        PrototypeOperations first = context.getBean(PrototypeOperations.class);
        PrototypeOperations second = context.getBean(PrototypeOperations.class);

        assertNotSame(first, second);
        assertTrue(Proxy.isProxyClass(first.getClass()));
        assertTrue(Proxy.isProxyClass(second.getClass()));
        assertEquals(2, PrototypeBean.CONSTRUCTIONS.get());
        assertEquals(2, PrototypeBean.INITS.get());
        context.close();
    }
}
