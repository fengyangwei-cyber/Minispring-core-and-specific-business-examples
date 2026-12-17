package edu.whu.minispring.tests.support;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reusable event recorder for order and count assertions.
 *
 * <p>Events can be recorded explicitly through {@link #record(String)}. Tests may also
 * capture lines printed by framework log/timer interceptors with {@link #withCapture},
 * which lets the production interceptors write their normal log output while assertions
 * still observe exact ordering.</p>
 */
public final class TraceRecorder {

    private final List<String> events = new ArrayList<>();
    private PrintStream originalOut;
    private PrintStream originalErr;
    private PrintStream captureOut;
    private PrintStream captureErr;

    public void record(String event) {
        events.add(Objects.requireNonNull(event, "event"));
    }

    public List<String> events() {
        return List.copyOf(events);
    }

    public void clear() {
        events.clear();
    }

    /**
     * Starts capturing standard output and standard error. Each complete line is appended
     * to this recorder synchronously so it interleaves correctly with explicit records.
     */
    public void startCapture() {
        if (captureOut != null) {
            throw new IllegalStateException("standard stream capture already started");
        }
        originalOut = System.out;
        originalErr = System.err;
        captureOut = new PrintStream(new LineRecordingOutputStream(this), true, StandardCharsets.UTF_8);
        captureErr = new PrintStream(new LineRecordingOutputStream(this), true, StandardCharsets.UTF_8);
        System.setOut(captureOut);
        System.setErr(captureErr);
    }

    /** Stops capturing and restores the original standard streams. */
    public void stopCapture() {
        if (captureOut == null) {
            return;
        }
        captureOut.flush();
        captureErr.flush();
        System.setOut(originalOut);
        System.setErr(originalErr);
        captureOut.close();
        captureErr.close();
        captureOut = null;
        captureErr = null;
        originalOut = null;
        originalErr = null;
    }

    /** Runs an action with standard output and standard error captured as trace events. */
    public void withCapture(Runnable action) {
        Objects.requireNonNull(action, "action");
        startCapture();
        try {
            action.run();
        } finally {
            stopCapture();
        }
    }

    private static final class LineRecordingOutputStream extends OutputStream {

        private final TraceRecorder recorder;
        private final ByteArrayOutputStream line = new ByteArrayOutputStream();

        private LineRecordingOutputStream(TraceRecorder recorder) {
            this.recorder = recorder;
        }

        @Override
        public void write(int value) {
            if (value == '\n') {
                recordLine();
            } else if (value != '\r') {
                line.write(value);
            }
        }

        @Override
        public void flush() {
            // A partial line is not an event; interceptors emit complete lines.
        }

        private void recordLine() {
            if (line.size() == 0) {
                return;
            }
            String text = line.toString(StandardCharsets.UTF_8);
            line.reset();
            recorder.record(text);
        }
    }
}
