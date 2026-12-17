package edu.whu.minispring.internal;

import edu.whu.minispring.exception.BeanCreationException;

import java.util.Objects;
import java.util.function.Supplier;

/** Prototype scope creates and returns a new object for every request. */
public final class PrototypeScope implements Scope {

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        Objects.requireNonNull(definition, "definition must not be null");
        Objects.requireNonNull(creator, "creator must not be null");

        Object created = creator.get();
        if (created == null) {
            throw new BeanCreationException(
                    "bean " + definition.name() + " creator returned null");
        }
        return created;
    }
}