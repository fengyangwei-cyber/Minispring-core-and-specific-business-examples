package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.ProxyCreationException;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("E05: 无接口类标注 Monitored 时明确失败，不退化到类代理")
class E05_NoInterfaceMonitoredTest {

    public static class MonitoredWithoutInterface {
        @Monitored
        public void work() {
        }
    }

    @Test
    void monitoredBeanWithoutInterfaceFailsAndIsNotCached() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("withoutInterface", MonitoredWithoutInterface.class, ScopeType.SINGLETON);
        context.start();

        ProxyCreationException first = assertThrows(
                ProxyCreationException.class,
                () -> context.getBean("withoutInterface"));
        ProxyCreationException second = assertThrows(
                ProxyCreationException.class,
                () -> context.getBean("withoutInterface"));

        assertTrue(first.getMessage().contains("withoutInterface"));
        assertTrue(first.getMessage().contains("interface"));
        assertTrue(second.getMessage().contains("withoutInterface"));
        assertEquals(2, context.getBeanAccessStats().failedRequests());
        assertEquals(0, context.getBeanAccessStats().successfulRequests());
    }
}
