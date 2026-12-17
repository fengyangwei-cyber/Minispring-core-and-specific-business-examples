package edu.whu.minispring.library;

/**
 * Simulated third-party SMS component.
 *
 * <p>The public class declaration and pushText signature are part of the frozen contract.
 * The package-private constructor is a test seam for simulating a false result.</p>
 */
public final class LegacySmsClient {

    private final boolean nextResult;
    private int pushCount;
    private String lastPhone;
    private String lastText;

    public LegacySmsClient() {
        this(true);
    }

    LegacySmsClient(boolean nextResult) {
        this.nextResult = nextResult;
    }

    public boolean pushText(String phone, String text) {
        pushCount++;
        lastPhone = phone;
        lastText = text;
        return nextResult;
    }

    boolean configuredResult() {
        return nextResult;
    }

    int pushCount() {
        return pushCount;
    }

    String lastPhone() {
        return lastPhone;
    }

    String lastText() {
        return lastText;
    }
}
