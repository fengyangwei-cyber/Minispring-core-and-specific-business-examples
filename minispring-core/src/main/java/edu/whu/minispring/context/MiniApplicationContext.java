package edu.whu.minispring.context;

import edu.whu.minispring.metrics.BeanAccessStats;
import edu.whu.minispring.scope.ScopeType;

/**
 * Public facade of the MiniSpring container.
 *
 * <p>This class is a phase-one scaffold. Its behavior will be implemented in phase two
 * and phase three.</p>
 */
public final class MiniApplicationContext implements AutoCloseable {

    public MiniApplicationContext() {
    }

    public void register(String name, Class<?> type, ScopeType scope) {
        throw notImplemented("register");
    }

    public void start() {
        throw notImplemented("start");
    }

    public Object getBean(String name) {
        throw notImplemented("getBean(String)");
    }

    public <T> T getBean(Class<T> type) {
        throw notImplemented("getBean(Class<T>)");
    }

    public BeanAccessStats getBeanAccessStats() {
        throw notImplemented("getBeanAccessStats");
    }

    @Override
    public void close() {
        throw notImplemented("close");
    }

    private static UnsupportedOperationException notImplemented(String operation) {
        return new UnsupportedOperationException("TODO: MiniApplicationContext." + operation + " is not implemented yet");
    }
}
