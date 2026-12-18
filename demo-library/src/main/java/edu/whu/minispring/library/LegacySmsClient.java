package edu.whu.minispring.library;

/**
 * Simulated third-party SMS component.
 *
 * <p>The public class declaration and pushText signature are part of the frozen contract.
 * The result factory and observation methods support deterministic simulation and
 * tests without changing the legacy send operation.</p>
 */
public final class LegacySmsClient {

    private final boolean nextResult;
    private int pushCount;
    private String lastPhone;
    private String lastText;

    public LegacySmsClient() {
        this(true);
    }

    private LegacySmsClient(boolean nextResult) {
        this.nextResult = nextResult;
    }

    /** Creates a simulated client whose next and subsequent sends return the given result. */
    public static LegacySmsClient returning(boolean result) {
        return new LegacySmsClient(result);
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

    public int pushCount() {
        return pushCount;
    }

    public String lastPhone() {
        return lastPhone;
    }

    public String lastText() {
        return lastText;
    }
}
