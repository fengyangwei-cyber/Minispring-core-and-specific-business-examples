package edu.whu.minispring.internal;

import java.util.function.Supplier;

/** Prototype scope skeleton. It must create a new target for each request in phase two. */
public final class PrototypeScope implements Scope {

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        throw new UnsupportedOperationException("TODO: PrototypeScope is not implemented yet");
    }
}
