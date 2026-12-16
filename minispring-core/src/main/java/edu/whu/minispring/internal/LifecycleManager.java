package edu.whu.minispring.internal;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.ContainerCloseException;
import edu.whu.minispring.exception.LifecycleException;

/**
 * Tracks initialization order and invokes lifecycle callbacks. Owned by member B;
 * this is a minimal joint-debug version delivered by member A, aligned with the
 * frozen baseline v1.1 (A03):
 *
 * <ul>
 *   <li>a bean class may declare several @Init / @Destroy methods; they run once
 *       per target, superclass methods before overridden subclass methods, and
 *       within one class in source declaration order;</li>
 *   <li>a callback method must be public, no-argument and void - otherwise the
 *       creation phase fails with {@link BeanDefinitionException};</li>
 *   <li>{@code recordInitialized} remembers successfully initialized singleton
 *       targets in creation order (prototypes are never recorded);</li>
 *   <li>{@code destroyAll} destroys them in reverse initialization order, keeps
 *       going after an individual failure, and reports all failures in one
 *       {@link ContainerCloseException} with suppressed causes; repeated calls
 *       perform no further cleanup (close stays idempotent).</li>
 * </ul>
 */
public final class LifecycleManager {

    /** Successfully initialized singleton targets, in initialization order. */
    private final List<Object> initializedSingletons = new ArrayList<>();

    /** Runs every @Init method of the target after construction and injection. */
    public void initialize(Object target) {
        for (Method method : findCallbackMethods(target.getClass(), Init.class, "@Init")) {
            invokeCallback(target, method, "@Init");
        }
    }

    public void recordInitialized(String beanName, Object target) {
        initializedSingletons.add(target);
    }

    /** Destroys initialized singleton targets in reverse order; cleanup happens once. */
    public void destroyAll() {
        List<RuntimeException> failures = new ArrayList<>();
        for (int i = initializedSingletons.size() - 1; i >= 0; i--) {
            Object target = initializedSingletons.get(i);
            try {
                for (Method method : findCallbackMethods(target.getClass(), Destroy.class, "@Destroy")) {
                    invokeCallback(target, method, "@Destroy");
                }
            } catch (RuntimeException e) {
                failures.add(e); // one failed destroy must not stop the others
            }
        }
        initializedSingletons.clear();
        if (!failures.isEmpty()) {
            ContainerCloseException closeFailure = new ContainerCloseException(
                    failures.size() + " bean(s) failed to destroy while closing the container");
            for (RuntimeException failure : failures) {
                closeFailure.addSuppressed(failure);
            }
            throw closeFailure;
        }
    }

    /**
     * Collects the annotated callback methods of the type hierarchy: declared
     * methods of subclasses first, then inherited ones, skipping methods already
     * overridden by a subclass. Within one class this relies on the JVM returning
     * declared methods in source declaration order, which is the observable
     * order the frozen baseline A03 defines.
     */
    private List<Method> findCallbackMethods(Class<?> type, Class<? extends Annotation> annotationType, String label) {
        List<Method> found = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Method method : current.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(annotationType)) {
                    continue;
                }
                if (!Modifier.isPublic(method.getModifiers())
                        || method.getParameterCount() != 0
                        || method.getReturnType() != void.class) {
                    throw new BeanDefinitionException(label + " method must be public, no-argument and void: "
                            + current.getName() + "." + method.getName());
                }
                if (!isOverridden(method, found)) {
                    found.add(method);
                }
            }
            current = current.getSuperclass();
        }
        return found;
    }

    private boolean isOverridden(Method candidate, List<Method> collected) {
        for (Method existing : collected) {
            if (existing.getName().equals(candidate.getName())
                    && Arrays.equals(existing.getParameterTypes(), candidate.getParameterTypes())) {
                return true;
            }
        }
        return false;
    }

    private void invokeCallback(Object target, Method method, String label) {
        try {
            method.invoke(target);
        } catch (InvocationTargetException e) {
            // surface the business exception thrown by the callback itself
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            throw new LifecycleException("Exception thrown by " + label + " method " + method.getName()
                    + " of " + target.getClass().getName(), cause);
        } catch (IllegalAccessException e) {
            throw new LifecycleException("Cannot access " + label + " method " + method.getName()
                    + " of " + target.getClass().getName(), e);
        }
    }
}
