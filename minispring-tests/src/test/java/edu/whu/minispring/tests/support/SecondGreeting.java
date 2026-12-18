package edu.whu.minispring.tests.support;

/** Second {@link Greeting} candidate, selected explicitly by qualifier. */
public final class SecondGreeting implements Greeting {

    @Override
    public String greet() {
        return "second";
    }
}
