package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Qualifier;

/** Service whose constructor explicitly selects the {@code secondGreeting} candidate. */
public final class QualifiedGreetingService {

    private final Greeting greeting;

    public QualifiedGreetingService(@Qualifier("secondGreeting") Greeting greeting) {
        this.greeting = greeting;
    }

    public Greeting greeting() {
        return greeting;
    }

    public String greet() {
        return greeting.greet();
    }
}
