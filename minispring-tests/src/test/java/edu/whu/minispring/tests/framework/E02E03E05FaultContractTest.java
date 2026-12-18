package edu.whu.minispring.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.exception.ProxyCreationException;
import edu.whu.minispring.scope.ScopeType;

/** Public-entry coverage for E02, E03 and E05 configuration failures. */
@DisplayName("E02/E03/E05: 缺失依赖、多public构造器与无接口增强失败")
class E02E03E05FaultContractTest {

    public static class MissingDependency {
    }

    public static class MissingDependencyConsumer {
        public MissingDependencyConsumer(MissingDependency dependency) {
        }
    }

    public static class MultipleConstructorBean {
        public MultipleConstructorBean() {
        }

        public MultipleConstructorBean(String value) {
        }
    }

    public static class MonitoredWithoutInterface {
        @Monitored
        public void work() {
        }
    }

    @Test
    @DisplayName("E02: 构造器依赖未注册时失败，不注入null且不缓存失败对象")
    void e02MissingDependencyFails() {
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

    @Test
    @DisplayName("E03: 两个public构造器属于配置错误并报告实际数量")
    void e03MultiplePublicConstructorsFail() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("multiple", MultipleConstructorBean.class, ScopeType.SINGLETON);
        context.start();

        BeanDefinitionException exception = assertThrows(
                BeanDefinitionException.class,
                () -> context.getBean(MultipleConstructorBean.class));

        assertTrue(exception.getMessage().contains("multiple"));
        assertTrue(exception.getMessage().contains("exactly one public constructor"));
        assertTrue(exception.getMessage().contains("found 2"));
    }

    @Test
    @DisplayName("E05: 无接口类标注Monitored时明确失败且不退化到类代理")
    void e05MonitoredWithoutInterfaceFails() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("withoutInterface", MonitoredWithoutInterface.class, ScopeType.SINGLETON);
        context.start();

        ProxyCreationException exception = assertThrows(
                ProxyCreationException.class,
                () -> context.getBean("withoutInterface"));

        assertTrue(exception.getMessage().contains("withoutInterface"));
        assertTrue(exception.getMessage().contains("interface"));
    }
}
