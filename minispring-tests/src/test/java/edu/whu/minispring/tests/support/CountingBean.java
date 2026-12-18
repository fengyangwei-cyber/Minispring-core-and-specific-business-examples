package edu.whu.minispring.tests.support;

import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bean with observable constructor, init and destroy counts.
 *
 * <p>Counter state is static because a test must be able to assert that
 * {@code register} alone did not construct the bean. Call {@link #reset()} at the start
 * of each test that uses these counts.</p>
 */
public final class CountingBean implements CountedOperations {

    private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();
    private static final AtomicInteger INITIALIZATIONS = new AtomicInteger();
    private static final AtomicInteger DESTRUCTIONS = new AtomicInteger();

    public CountingBean() {
        CONSTRUCTIONS.incrementAndGet();
    }

    @Init
    public void init() {
        INITIALIZATIONS.incrementAndGet();
    }

    @Destroy
    public void destroy() {
        DESTRUCTIONS.incrementAndGet();
    }

    @Override
    public String ping() {
        return "pong";
    }

    public static int constructions() {
        return CONSTRUCTIONS.get();
    }

    public static int initializations() {
        return INITIALIZATIONS.get();
    }

    public static int destructions() {
        return DESTRUCTIONS.get();
    }

    public static void reset() {
        CONSTRUCTIONS.set(0);
        INITIALIZATIONS.set(0);
        DESTRUCTIONS.set(0);
    }
}
