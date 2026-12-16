package edu.whu.minispring.internal;

import java.util.function.Supplier;

/**
 * Prototype scope strategy (strategy pattern). Owned by member B; this is a minimal
 * joint-debug version delivered by member A: every request runs the creator again,
 * producing a brand-new target with its own injection and initialization. Prototype
 * targets are never recorded for destruction (the container does not auto-destroy
 * prototypes), enforced in {@link DefaultBeanFactory#createBean}.
 */
public final class PrototypeScope implements Scope {

    @Override
    public Object resolve(BeanDefinition definition, Supplier<Object> creator) {
        return creator.get();
    }
}
