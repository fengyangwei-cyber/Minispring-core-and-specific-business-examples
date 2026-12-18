package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("E03: 两个 public 构造器属于配置错误并报告实际数量")
class E03_MultipleConstructorsTest {

    public static class MultipleConstructorBean {
        public MultipleConstructorBean() {
        }

        public MultipleConstructorBean(String value) {
        }
    }

    @Test
    void multiplePublicConstructorsFailWithCount() {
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
}
