package edu.whu.minispring.library;

/**
 * Simulated third-party SMS component.
 *
 * <p>The public class declaration and pushText signature are part of the frozen contract.
 * The package-private constructor is a test seam for simulating a false result.</p>
 */
public final class LegacySmsClient {

    private final boolean nextResult;

    public LegacySmsClient() {
        this(true);
    }

    LegacySmsClient(boolean nextResult) {
        this.nextResult = nextResult;
    }

    public boolean pushText(String phone, String text) {
        throw new UnsupportedOperationException("TODO: LegacySmsClient.pushText is not implemented yet");
    }

    boolean configuredResult() {
        return nextResult;
    }
}
