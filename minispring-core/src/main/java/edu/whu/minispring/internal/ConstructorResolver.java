package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.DependencyResolutionException;
import edu.whu.minispring.exception.MissingBeanException;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Objects;

/** Resolves the unique public constructor and its dependencies. */
public final class ConstructorResolver {

    /**
     * Resolves arguments for the unique public constructor of the definition.
     *
     * <p>This convenience method is kept for callers that only need arguments.
     * Creation should normally use {@link #instantiate(BeanDefinition, BeanFactory)}.</p>
     */
    public Object[] resolveArguments(BeanDefinition definition, BeanFactory beanFactory) {
        Constructor<?> constructor = selectConstructor(definition);
        return resolveArguments(constructor, definition, beanFactory);
    }

    /** Selects the only public constructor declared by the registered concrete class. */
    public Constructor<?> selectConstructor(BeanDefinition definition) {
        Objects.requireNonNull(definition, "definition must not be null");
        Class<?> type = Objects.requireNonNull(definition.type(), "definition type must not be null");

        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            throw new BeanDefinitionException("bean " + definition.name() + " must be a concrete class");
        }

        Constructor<?>[] constructors = type.getConstructors();
        if (constructors.length != 1) {
            throw new BeanDefinitionException(
                    "bean " + definition.name()
                            + " must declare exactly one public constructor, found "
                            + constructors.length);
        }
        return constructors[0];
    }

    /** Resolves every constructor parameter in declaration order. */
    public Object[] resolveArguments(
            Constructor<?> constructor,
            BeanDefinition definition,
            BeanFactory beanFactory) {
        Objects.requireNonNull(constructor, "constructor must not be null");
        Objects.requireNonNull(definition, "definition must not be null");
        Objects.requireNonNull(beanFactory, "beanFactory must not be null");

        var parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];

        for (int index = 0; index < parameters.length; index++) {
            var parameter = parameters[index];
            Class<?> requiredType = parameter.getType();
            rejectValueType(definition, index, requiredType);

            Qualifier qualifier = findQualifier(parameter.getAnnotations());
            if (qualifier != null) {
                arguments[index] = resolveQualified(definition, index, requiredType, qualifier, beanFactory);
            } else {
                arguments[index] = resolveByType(definition, index, requiredType, beanFactory);
            }
        }
        return arguments;
    }

    /** Selects the constructor, resolves its arguments and creates the target instance. */
    public Object instantiate(BeanDefinition definition, BeanFactory beanFactory) {
        Constructor<?> constructor = selectConstructor(definition);
        Object[] arguments = resolveArguments(constructor, definition, beanFactory);
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException exception) {
            throw new BeanCreationException(
                    "bean " + definition.name() + " constructor failed",
                    exception.getCause());
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            throw new BeanCreationException(
                    "bean " + definition.name() + " could not be instantiated",
                    exception);
        }
    }

    private Object resolveQualified(
            BeanDefinition definition,
            int index,
            Class<?> requiredType,
            Qualifier qualifier,
            BeanFactory beanFactory) {
        String qualifierName = qualifier.value() == null ? "" : qualifier.value().trim();
        if (qualifierName.isEmpty()) {
            throw qualifierFailure(definition, index, requiredType, qualifierName, null);
        }

        Object candidate;
        try {
            candidate = beanFactory.getBean(qualifierName);
        } catch (MissingBeanException exception) {
            throw qualifierFailure(definition, index, requiredType, qualifierName, exception);
        }
        return requireCompatible(
                definition, index, requiredType, qualifierName, candidate);
    }

    private Object resolveByType(
            BeanDefinition definition,
            int index,
            Class<?> requiredType,
            BeanFactory beanFactory) {
        Object candidate = beanFactory.getBean(requiredType);
        if (candidate == null) {
            throw new DependencyResolutionException(
                    "parameter " + index + " of bean " + definition.name()
                            + " resolved to null for type " + requiredType.getName());
        }
        if (!requiredType.isInstance(candidate)) {
            throw new DependencyResolutionException(
                    "parameter " + index + " of bean " + definition.name()
                            + " expected type " + requiredType.getName()
                            + " but got " + candidate.getClass().getName());
        }
        return candidate;
    }

    private Object requireCompatible(
            BeanDefinition definition,
            int index,
            Class<?> requiredType,
            String qualifierName,
            Object candidate) {
        if (candidate == null || !requiredType.isInstance(candidate)) {
            String actualType = candidate == null ? "null" : candidate.getClass().getName();
            throw new DependencyResolutionException(
                    "qualifier " + qualifierName
                            + " on parameter " + index
                            + " of bean " + definition.name()
                            + " does not resolve to " + requiredType.getName()
                            + " (actual type: " + actualType + ")");
        }
        return candidate;
    }

    private DependencyResolutionException qualifierFailure(
            BeanDefinition definition,
            int index,
            Class<?> requiredType,
            String qualifierName,
            Throwable cause) {
        String message = "qualifier " + qualifierName
                + " on parameter " + index
                + " of bean " + definition.name()
                + " does not resolve to " + requiredType.getName();
        return cause == null
                ? new DependencyResolutionException(message)
                : new DependencyResolutionException(message, cause);
    }

    private void rejectValueType(BeanDefinition definition, int index, Class<?> type) {
        if (type.isPrimitive()
                || type.isEnum()
                || type == String.class
                || type == Boolean.class
                || type == Character.class
                || Number.class.isAssignableFrom(type)) {
            throw new DependencyResolutionException(
                    "unsupported value dependency: parameter " + index
                            + " of bean " + definition.name()
                            + " has type " + type.getName());
        }
    }

    private Qualifier findQualifier(Annotation[] annotations) {
        for (Annotation annotation : annotations) {
            if (annotation instanceof Qualifier qualifier) {
                return qualifier;
            }
        }
        return null;
    }
}
