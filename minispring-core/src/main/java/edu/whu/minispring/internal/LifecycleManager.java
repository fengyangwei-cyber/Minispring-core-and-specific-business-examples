package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.ContainerCloseException;
import edu.whu.minispring.exception.LifecycleException;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Tracks initialization order and invokes lifecycle callbacks. */
public final class LifecycleManager {

    private final List<InitializedBean> initializedSingletons = new ArrayList<>();

    /** Validates lifecycle methods and invokes every @Init method on the target. */
    public void initialize(Object target) {
        Objects.requireNonNull(target, "target must not be null");
        List<Method> initMethods = annotatedMethods(target.getClass(), Init.class, "@Init");
        annotatedMethods(target.getClass(), Destroy.class, "@Destroy");
        for (Method method : initMethods) {
            invoke(target, method, target.getClass().getSimpleName(), "@Init");
        }
    }

    /** Records a successfully initialized singleton in initialization completion order. */
    public void recordInitialized(String beanName, Object target) {
        if (beanName == null || beanName.isBlank()) {
            throw new LifecycleException("initialized singleton bean name must not be blank");
        }
        Objects.requireNonNull(target, "target must not be null");
        if (initializedSingletons.stream().anyMatch(entry -> entry.beanName().equals(beanName))) {
            throw new LifecycleException("singleton bean " + beanName + " is already recorded as initialized");
        }
        initializedSingletons.add(new InitializedBean(beanName, target));
    }

    /**
     * Destroys initialized singletons in reverse initialization order.
     *
     * <p>All remaining objects and methods are still invoked when one callback fails. The
     * callback list is cleared first so a repeated close cannot destroy an object twice.</p>
     */
    public void destroyAll() {
        if (initializedSingletons.isEmpty()) {
            return;
        }

        List<InitializedBean> snapshot = new ArrayList<>(initializedSingletons);
        initializedSingletons.clear();
        Collections.reverse(snapshot);

        List<Throwable> failures = new ArrayList<>();
        for (InitializedBean entry : snapshot) {
            List<Method> destroyMethods = annotatedMethods(
                    entry.target().getClass(), Destroy.class, "@Destroy");
            for (Method method : destroyMethods) {
                try {
                    invoke(entry.target(), method, entry.beanName(), "@Destroy");
                } catch (LifecycleException exception) {
                    failures.add(exception);
                }
            }
        }

        if (!failures.isEmpty()) {
            ContainerCloseException closeException = new ContainerCloseException(
                    "container close failed: " + failures.size() + " destroy method(s)");
            for (Throwable failure : failures) {
                closeException.addSuppressed(failure);
            }
            throw closeException;
        }
    }

    private List<Method> annotatedMethods(
            Class<?> type,
            Class<? extends Annotation> annotationType,
            String annotationName) {
        List<Method> result = new ArrayList<>();
        for (Method method : type.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(annotationType)) {
                continue;
            }
            validateLifecycleMethod(type, method, annotationName);
            result.add(method);
        }
        return result;
    }

    private void validateLifecycleMethod(Class<?> type, Method method, String annotationName) {
        int modifiers = method.getModifiers();
        boolean valid = Modifier.isPublic(modifiers)
                && !Modifier.isStatic(modifiers)
                && !Modifier.isAbstract(modifiers)
                && method.getParameterCount() == 0
                && method.getReturnType() == void.class;
        if (!valid) {
            throw new BeanDefinitionException(
                    "bean " + type.getName() + " " + annotationName
                            + " method " + method.getName()
                            + " must be public, non-static, non-abstract, no-arg and return void");
        }
    }

    private void invoke(Object target, Method method, String beanName, String annotationName) {
        try {
            if (!method.canAccess(target)) {
                method.trySetAccessible();
            }
            method.invoke(target);
        } catch (InvocationTargetException exception) {
            throw new LifecycleException(
                    "bean " + beanName + " " + annotationName
                            + " method " + method.getName() + " failed",
                    exception.getCause());
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            throw new LifecycleException(
                    "bean " + beanName + " " + annotationName
                            + " method " + method.getName() + " could not be invoked",
                    exception);
        }
    }

    private record InitializedBean(String beanName, Object target) {
    }
}