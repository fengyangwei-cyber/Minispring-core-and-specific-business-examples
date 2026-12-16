package edu.whu.minispring.internal;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Singleton scope strategy (strategy pattern). Owned by member B; this is a minimal
 * joint-debug version delivered by member A: the first successful creation is cached
 * under the bean name and every later request returns the same final reference.
 *
 * <p>A failed creation (the supplier throws) never reaches the cache, so a bean
 * whose construction or initialization failed is retried on the next request
 * instead of being served from a broken cache entry.</p>
 */
public final class SingletonScope implements Scope {

    private final Map<String, Object> instances = new HashMap<>();

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        Object cached = instances.get(definition.name());
        if (cached != null) {
            return cached;
        }
        Object created = creator.get();
        instances.put(definition.name(), created);
        return created;
    }
}
