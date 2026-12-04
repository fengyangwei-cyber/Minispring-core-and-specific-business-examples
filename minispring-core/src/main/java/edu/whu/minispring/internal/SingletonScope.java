package edu.whu.minispring.internal;

import java.util.function.Supplier;

/** Singleton scope skeleton. Caching will be implemented in phase two. */
public final class SingletonScope implements Scope {

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        throw new UnsupportedOperationException("TODO: SingletonScope is not implemented yet");
    }
}
