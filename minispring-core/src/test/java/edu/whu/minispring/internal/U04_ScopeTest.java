package edu.whu.minispring.internal;

import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class U04_ScopeTest {

    @Test
    void singletonCreatesOnceAndReturnsSameReference() {
        SingletonScope scope = new SingletonScope();
        BeanDefinition definition = definition("singleton", ScopeType.SINGLETON);
        AtomicInteger creations = new AtomicInteger();

        Object first = scope.resolve(definition, () -> {
            creations.incrementAndGet();
            return new Object();
        });
        Object second = scope.resolve(definition, () -> {
            creations.incrementAndGet();
            return new Object();
        });

        assertSame(first, second);
        assertEquals(1, creations.get());
    }

    @Test
    void singletonCachesSeparatelyByBeanName() {
        SingletonScope scope = new SingletonScope();

        Object first = scope.resolve(definition("first", ScopeType.SINGLETON), Object::new);
        Object second = scope.resolve(definition("second", ScopeType.SINGLETON), Object::new);

        assertNotSame(first, second);
    }

    @Test
    void singletonDoesNotCacheFailedCreation() {
        SingletonScope scope = new SingletonScope();
        BeanDefinition definition = definition("retryable", ScopeType.SINGLETON);
        AtomicInteger attempts = new AtomicInteger();

        assertThrows(IllegalStateException.class, () -> scope.resolve(definition, () -> {
            attempts.incrementAndGet();
            throw new IllegalStateException("first creation failed");
        }));

        Object created = scope.resolve(definition, () -> {
            attempts.incrementAndGet();
            return new Object();
        });

        assertEquals(2, attempts.get());
        assertSame(created, scope.resolve(definition, () -> {
            throw new AssertionError("singleton creator must not run again");
        }));
    }

    @Test
    void singletonRejectsNullCreatedObjectAndDoesNotCacheIt() {
        SingletonScope scope = new SingletonScope();
        BeanDefinition definition = definition("nullSingleton", ScopeType.SINGLETON);

        BeanCreationException exception = assertThrows(
                BeanCreationException.class,
                () -> scope.resolve(definition, () -> null));

        assertEquals("bean nullSingleton creator returned null", exception.getMessage());
    }

    @Test
    void prototypeCreatesNewReferenceOnEveryRequest() {
        PrototypeScope scope = new PrototypeScope();
        BeanDefinition definition = definition("prototype", ScopeType.PROTOTYPE);
        AtomicInteger creations = new AtomicInteger();

        Object first = scope.resolve(definition, () -> {
            creations.incrementAndGet();
            return new Object();
        });
        Object second = scope.resolve(definition, () -> {
            creations.incrementAndGet();
            return new Object();
        });

        assertNotSame(first, second);
        assertEquals(2, creations.get());
    }

    @Test
    void prototypeRejectsNullCreatedObject() {
        PrototypeScope scope = new PrototypeScope();
        BeanDefinition definition = definition("nullPrototype", ScopeType.PROTOTYPE);

        BeanCreationException exception = assertThrows(
                BeanCreationException.class,
                () -> scope.resolve(definition, () -> null));

        assertEquals("bean nullPrototype creator returned null", exception.getMessage());
    }

    private static BeanDefinition definition(String name, ScopeType scopeType) {
        return new BeanDefinition(name, Object.class, scopeType);
    }
}
