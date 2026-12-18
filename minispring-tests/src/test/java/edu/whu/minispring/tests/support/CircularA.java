package edu.whu.minispring.tests.support;

/** One half of a constructor dependency cycle: A depends on B. */
public final class CircularA {

    private final CircularB dependency;

    public CircularA(CircularB dependency) {
        this.dependency = dependency;
    }

    public CircularB dependency() {
        return dependency;
    }
}
