package edu.whu.minispring.internal;

import edu.whu.minispring.scope.ScopeType;

/** Metadata registered for a bean. Registration does not instantiate the bean. */
public record BeanDefinition(String name, Class<?> type, ScopeType scope) {
}
