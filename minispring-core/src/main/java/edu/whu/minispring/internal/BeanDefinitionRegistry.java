package edu.whu.minispring.internal;

import java.util.List;
import edu.whu.minispring.scope.ScopeType;

/** Stores bean definitions independently from bean creation. */
public interface BeanDefinitionRegistry {

    void register(String name, Class<?> type, ScopeType scope);

    BeanDefinition require(String name);

    boolean contains(String name);

    List<String> findNamesByType(Class<?> requiredType);
}
