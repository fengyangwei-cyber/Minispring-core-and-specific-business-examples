package edu.whu.minispring.tests.support;

/** One half of a constructor dependency cycle: B depends on A. */
public final class CircularB {

    private final CircularA dependency;

    public CircularB(CircularA dependency) {
        this.dependency = dependency;
    }

    public CircularA dependency() {
        return dependency;
    }
}
