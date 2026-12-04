package edu.whu.minispring.internal;

/** Common bean lookup contract used by the default factory and its decorator. */
public interface BeanFactory {

    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
