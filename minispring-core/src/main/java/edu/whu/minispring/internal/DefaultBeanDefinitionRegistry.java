package edu.whu.minispring.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Modifier;

import edu.whu.minispring.exception.BeanDefinitionException;
import edu.whu.minispring.exception.DuplicateBeanException;
import edu.whu.minispring.exception.MissingBeanException;
import edu.whu.minispring.scope.ScopeType;

/**
 * Default {@link BeanDefinitionRegistry} implementation. Owned by member A.
 *
 * <p>Responsibilities: store bean definitions, keep names unique, and answer
 * name/type lookups. Registration only saves metadata and never instantiates
 * anything; object creation belongs to the bean factory (member B).</p>
 */
public final class DefaultBeanDefinitionRegistry implements BeanDefinitionRegistry {

    /** Insertion order is preserved so ambiguity error messages are deterministic. */
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    @Override
    public void register(String name, Class<?> type, ScopeType scope) {
        if (name == null || name.isBlank()) {
            throw new BeanDefinitionException("Bean name must not be null or blank");
        }
        if (type == null) {
            throw new BeanDefinitionException("Bean type must not be null (bean name: '" + name + "')");
        }
        if (scope == null) {
            throw new BeanDefinitionException("Bean scope must not be null (bean name: '" + name + "')");
        }
        if (type.isInterface() || type.isPrimitive() || type.isArray() || Modifier.isAbstract(type.getModifiers())) {
            throw new BeanDefinitionException("Bean type must be a concrete class but got: " + type.getName());
        }
        BeanDefinition previous = definitions.putIfAbsent(name, new BeanDefinition(name, type, scope));
        if (previous != null) {
            // frozen message keyword: duplicate bean name: {name}
            throw new DuplicateBeanException("duplicate bean name: " + name
                    + "; registration rejected, original definition kept");
        }
    }

    @Override
    public BeanDefinition require(String name) {
        BeanDefinition definition = definitions.get(name);
        if (definition == null) {
            // frozen message keyword: missing bean: name={name}
            throw new MissingBeanException("missing bean: name=" + name);
        }
        return definition;
    }

    @Override
    public boolean contains(String name) {
        return definitions.containsKey(name);
    }

    @Override
    public List<String> findNamesByType(Class<?> requiredType) {
        List<String> names = new ArrayList<>();
        for (BeanDefinition definition : definitions.values()) {
            if (requiredType.isAssignableFrom(definition.type())) {
                names.add(definition.name());
            }
        }
        return Collections.unmodifiableList(names);
    }
}