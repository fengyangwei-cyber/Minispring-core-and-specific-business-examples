package edu.whu.minispring.tests;

import edu.whu.minispring.tests.support.RecordingVenueNoticeSender;
import edu.whu.minispring.tests.support.RecordingVenueStore;
import edu.whu.minispring.tests.support.TraceRecorder;
import edu.whu.minispring.tests.support.VenueTestData;
import edu.whu.minispring.venue.VenueService;
import edu.whu.minispring.venue.VenueStore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Business tests for the venue workflow, independent of container creation. */
class VenueServiceTest {

    @Test
    void reserveSavesRecordBuildsReceiptNotifiesAndReturnsReceipt() {
        TraceRecorder recorder = new TraceRecorder();
        RecordingVenueStore store = new RecordingVenueStore(recorder);
        RecordingVenueNoticeSender sender = new RecordingVenueNoticeSender(recorder);
        VenueService service = new VenueService(store, sender);

        String receipt = service.reserve(
                VenueTestData.ACTIVITY_ID,
                VenueTestData.ROOM,
                VenueTestData.LEADER);

        assertAll(
                () -> assertEquals(VenueTestData.RECEIPT, receipt),
                () -> assertEquals(1, store.count()),
                () -> assertEquals(List.of(VenueTestData.RECORD), store.records()),
                () -> assertEquals(1, service.getRegisteredCount()),
                () -> assertEquals(1, sender.sentCount()),
                () -> assertEquals(VenueTestData.LEADER, sender.sentNotices().get(0).recipient()),
                () -> assertEquals(receipt, sender.sentNotices().get(0).message()),
                () -> assertEquals(List.of("target", "notice"), recorder.events()));
    }

    @Test
    void emptyStoreHasNoRecords() {
        VenueService service = new VenueService(new VenueStore(), new RecordingVenueNoticeSender());
        assertEquals(0, service.getRegisteredCount());
    }

    @Test
    void notificationFailurePropagatesAfterRecordIsSaved() {
        RuntimeException exception = new IllegalStateException("notice delivery failed");
        RecordingVenueNoticeSender sender = new RecordingVenueNoticeSender();
        sender.failWith(exception);
        VenueService service = new VenueService(new VenueStore(), sender);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> service.reserve(
                        VenueTestData.ACTIVITY_ID,
                        VenueTestData.ROOM,
                        VenueTestData.LEADER));

        assertSame(exception, thrown);
        assertEquals(1, service.getRegisteredCount(), "the record is saved before notification");
        assertEquals(1, sender.sentCount(), "the failed notification was attempted once");
    }
}
