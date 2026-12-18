package edu.whu.minispring.tests;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.exception.DependencyResolutionException;
import edu.whu.minispring.scope.ScopeType;

@DisplayName("T06: Qualifier 精确选名，并诊断缺失名称和类型不兼容")
class T06_QualifierResolutionTest {

    interface Color {
        String value();
    }

    interface Shape {
    }

    public static class Red implements Color {
        @Override
        public String value() {
            return "red";
        }
    }

    public static class Blue implements Color {
        @Override
        public String value() {
            return "blue";
        }
    }

    public static class QualifiedConsumer {
        private final Color color;

        public QualifiedConsumer(@Qualifier("blue") Color color) {
            this.color = color;
        }

        Color color() {
            return color;
        }
    }

    public static class MissingQualifiedConsumer {
        public MissingQualifiedConsumer(@Qualifier("green") Color color) {
        }
    }

    public static class WrongQualifiedTypeConsumer {
        public WrongQualifiedTypeConsumer(@Qualifier("red") Shape shape) {
        }
    }

    @Test
    void qualifierSelectsExactNameAndReportsBothFailureKinds() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("red", Red.class, ScopeType.SINGLETON);
            context.register("blue", Blue.class, ScopeType.SINGLETON);
            context.register("qualified", QualifiedConsumer.class, ScopeType.SINGLETON);
            context.register("missingQualified", MissingQualifiedConsumer.class, ScopeType.SINGLETON);
            context.register("wrongQualified", WrongQualifiedTypeConsumer.class, ScopeType.SINGLETON);
            context.start();

            QualifiedConsumer qualified = context.getBean(QualifiedConsumer.class);
            assertSame(context.getBean("blue"), qualified.color());

            DependencyResolutionException missing = assertThrows(
                    DependencyResolutionException.class,
                    () -> context.getBean(MissingQualifiedConsumer.class));
            assertTrue(missing.getMessage().contains("green"));
            assertTrue(missing.getMessage().contains("parameter 0"));
            assertTrue(missing.getMessage().contains(Color.class.getName()));

            DependencyResolutionException wrongType = assertThrows(
                    DependencyResolutionException.class,
                    () -> context.getBean(WrongQualifiedTypeConsumer.class));
            assertTrue(wrongType.getMessage().contains("red"));
            assertTrue(wrongType.getMessage().contains(Shape.class.getName()));
            assertTrue(wrongType.getMessage().contains(Red.class.getName()));
        }
    }
}
