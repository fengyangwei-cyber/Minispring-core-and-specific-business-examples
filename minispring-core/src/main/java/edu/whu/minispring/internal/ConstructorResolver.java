package edu.whu.minispring.internal;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;

import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.DependencyResolutionException;

/**
 * Resolves the unique public constructor and its dependencies. Owned by member B;
 * this is a minimal joint-debug version delivered by member A: exactly one public
 * constructor is required, parameters are resolved by type, and a
 * {@code @Qualifier} narrows the lookup to an exact bean name. Recursive
 * dependency resolution intentionally calls the undecorated factory passed in, so
 * metrics never count internal recursion.
 */
public final class ConstructorResolver {

    /** Returns the single public constructor, failing clearly on zero or several. */
    public Constructor<?> requireUniquePublicConstructor(BeanDefinition definition) {
        Class<?> type = definition.type();
        Constructor<?>[] publicConstructors = type.getConstructors();
        // frozen message keyword: bean {name} must declare exactly one public constructor, found {n}
        if (publicConstructors.length == 0) {
            throw new BeanDefinitionException("bean " + type.getName()
                    + " must declare exactly one public constructor, found 0");
        }
        if (publicConstructors.length > 1) {
            throw new BeanDefinitionException("bean " + type.getName()
                    + " must declare exactly one public constructor, found " + publicConstructors.length);
        }
        return publicConstructors[0];
    }

    /** Resolves every constructor parameter to a dependency instance. */
    public Object[] resolveArguments(BeanDefinition definition, BeanFactory beanFactory) {
        Constructor<?> constructor = requireUniquePublicConstructor(definition);
        Parameter[] parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = resolveArgument(definition, i, parameters[i], beanFactory);
        }
        return arguments;
    }

    private Object resolveArgument(BeanDefinition owner, int index, Parameter parameter, BeanFactory beanFactory) {
        Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
        if (qualifier != null) {
            Object dependency = beanFactory.getBean(qualifier.value());
            if (!parameter.getType().isInstance(dependency)) {
                // frozen message keyword: qualifier {q} on parameter {i} of bean {name} does not resolve to {type}
                // spec 3.2 additionally requires the actual type in the message
                throw new DependencyResolutionException("qualifier " + qualifier.value() + " on parameter "
                        + index + " of bean " + owner.name() + " does not resolve to " + parameter.getType().getName()
                        + " (resolved bean is an instance of " + dependency.getClass().getName() + ")");
            }
            return dependency;
        }
        Object dependency = beanFactory.getBean(parameter.getType());
        if (!parameter.getType().isInstance(dependency)) {
            throw new DependencyResolutionException("Bean '" + owner.name() + "' constructor parameter #"
                    + index + " expects type " + parameter.getType().getName()
                    + " but the resolved bean is not an instance of it");
        }
        return dependency;
    }

}
