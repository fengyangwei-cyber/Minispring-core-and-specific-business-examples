package edu.whu.minispring.internal;

import edu.whu.minispring.exception.BeanCreationException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Singleton scope caches the external object produced by the first successful creation.
 *
 * <p>The raw target and proxy lifecycle are managed separately by DefaultBeanFactory.</p>
 */
public final class SingletonScope implements Scope {

    private final Map<String, Object> singletonObjects = new HashMap<>();

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        Objects.requireNonNull(definition, "definition must not be null");
        Objects.requireNonNull(creator, "creator must not be null");

        if (singletonObjects.containsKey(definition.name())) {
            return singletonObjects.get(definition.name());
        }

        Object created = requireCreated(definition, creator.get());
        singletonObjects.put(definition.name(), created);
        return created;
    }

    private Object requireCreated(BeanDefinition definition, Object created) {
        if (created == null) {
            throw new BeanCreationException(
                    "bean " + definition.name() + " creator returned null");
        }
        return created;
    }
}