package edu.whu.minispring.tests.support;

/** Consumer that depends on a {@link CountingBean} for constructor injection tests. */
public final class DependentService {

    private final CountingBean dependency;

    public DependentService(CountingBean dependency) {
        this.dependency = dependency;
    }

    public CountingBean dependency() {
        return dependency;
    }
}
