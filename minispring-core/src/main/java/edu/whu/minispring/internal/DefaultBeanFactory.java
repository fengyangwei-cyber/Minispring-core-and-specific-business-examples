package edu.whu.minispring.internal;

/**
 * Default bean factory boundary.
 *
 * <p>Implementation is intentionally deferred to phase two.</p>
 */
public class DefaultBeanFactory implements BeanFactory {

    private final BeanDefinitionRegistry registry;

    public DefaultBeanFactory(BeanDefinitionRegistry registry) {
        this.registry = registry;
    }

    protected BeanDefinitionRegistry registry() {
        return registry;
    }

    @Override
    public Object getBean(String name) {
        throw notImplemented("getBean(String)");
    }

    @Override
    public <T> T getBean(Class<T> type) {
        throw notImplemented("getBean(Class<T>)");
    }

    private static UnsupportedOperationException notImplemented(String operation) {
        return new UnsupportedOperationException("TODO: DefaultBeanFactory." + operation + " is not implemented yet");
    }
}
