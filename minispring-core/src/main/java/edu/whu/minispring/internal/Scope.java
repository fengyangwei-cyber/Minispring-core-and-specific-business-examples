package edu.whu.minispring.internal;

import java.util.function.Supplier;

/** Strategy boundary for singleton and prototype creation semantics. */
public interface Scope {

    Object resolve(BeanDefinition definition, Supplier<Object> creator);
}
