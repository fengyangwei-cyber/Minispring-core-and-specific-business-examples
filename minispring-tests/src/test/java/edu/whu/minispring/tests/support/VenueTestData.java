package edu.whu.minispring.tests.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Public acceptance data for the venue registration scenario, loaded from test resources. */
public final class VenueTestData {

    private static final Properties PROPERTIES = load();

    public static final String ACTIVITY_ID = required("venue.activityId");
    public static final String ROOM = required("venue.room");
    public static final String LEADER = required("venue.leader");
    public static final String RECORD = required("venue.record");
    public static final String RECEIPT = required("venue.receipt");

    public static final String VENUE_STORE_BEAN = "venueStore";
    public static final String EMAIL_NOTICE_BEAN = "emailNotice";
    public static final String CAMPUS_NOTICE_BEAN = "campusNotice";
    public static final String VENUE_SERVICE_BEAN = "venueService";
    public static final String TRACE_RECORDER_BEAN = "traceRecorder";

    private VenueTestData() {
    }

    private static Properties load() {
        InputStream stream = VenueTestData.class.getResourceAsStream("/venue-test-data.properties");
        if (stream == null) {
            throw new IllegalStateException("missing test resource: /venue-test-data.properties");
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("cannot load /venue-test-data.properties", exception);
        }
    }

    private static String required(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("missing venue test data key: " + key);
        }
        return value;
    }
}
