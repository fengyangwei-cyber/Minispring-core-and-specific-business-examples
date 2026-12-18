package edu.whu.minispring.tests;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;
import edu.whu.minispring.tests.support.RecordingVenueNoticeSender;
import edu.whu.minispring.tests.support.RecordingVenueStore;
import edu.whu.minispring.tests.support.TraceRecorder;
import edu.whu.minispring.tests.support.VenueTestData;
import edu.whu.minispring.venue.CampusNoticeSender;
import edu.whu.minispring.venue.EmailNoticeSender;
import edu.whu.minispring.venue.VenueOperations;
import edu.whu.minispring.venue.VenueService;
import edu.whu.minispring.venue.VenueStore;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** T14: 场地登记业务规则、通知顺序与真实容器集成。 */
class T14VenueIntegrationTest {

    private static final List<String> EXPECTED_AOP_TRACE =
            List.of("log-enter", "timer-start", "target", "timer-end", "log-exit");

    @Test
    void t14_venueRegistrationEndToEnd() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register(VenueTestData.TRACE_RECORDER_BEAN, TraceRecorder.class, ScopeType.SINGLETON);
            context.register(VenueTestData.VENUE_STORE_BEAN, RecordingVenueStore.class, ScopeType.SINGLETON);
            context.register(VenueTestData.EMAIL_NOTICE_BEAN, EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register(VenueTestData.VENUE_SERVICE_BEAN, VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations service = context.getBean(VenueOperations.class);
            TraceRecorder recorder = context.getBean(TraceRecorder.class);
            assertNotNull(service);
            assertSame(recorder, context.getBean(VenueTestData.TRACE_RECORDER_BEAN),
                    "目标与测试必须观察到容器中的同一个 singleton TraceRecorder");
            assertTrue(Proxy.isProxyClass(service.getClass()), "VenueOperations must be a JDK proxy");
            assertSame(service, context.getBean(VenueOperations.class),
                    "repeated lookup must return the same singleton proxy");
            assertSame(service, context.getBean(VenueTestData.VENUE_SERVICE_BEAN),
                    "name lookup must return the same singleton proxy");

            String[] receipt = new String[1];
            recorder.withCapture(() -> receipt[0] = service.reserve(
                    VenueTestData.ACTIVITY_ID,
                    VenueTestData.ROOM,
                    VenueTestData.LEADER));

            assertEquals(VenueTestData.RECEIPT, receipt[0]);
            VenueStore store = context.getBean(VenueStore.class);
            EmailNoticeSender email = (EmailNoticeSender) context.getBean(VenueTestData.EMAIL_NOTICE_BEAN);
            assertEquals(1, store.count(), "one record must be saved");
            assertEquals(List.of(VenueTestData.RECORD), store.records());
            assertEquals(1, service.getRegisteredCount());
            assertEquals(1, email.sentCount(), "email must be sent exactly once");
            assertEquals(List.of(VenueTestData.LEADER), email.sentRecipients());
            assertEquals(List.of(VenueTestData.RECEIPT), email.sentMessages());
            assertEquals(EXPECTED_AOP_TRACE, aopTrace(recorder.events()));
        }
    }

    @Test
    void venueServiceUsesEmailQualifierWhenBothNoticeCandidatesExist() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register(VenueTestData.VENUE_STORE_BEAN, VenueStore.class, ScopeType.SINGLETON);
            context.register(VenueTestData.EMAIL_NOTICE_BEAN, EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register(VenueTestData.CAMPUS_NOTICE_BEAN, CampusNoticeSender.class, ScopeType.SINGLETON);
            context.register(VenueTestData.VENUE_SERVICE_BEAN, VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations service = context.getBean(VenueOperations.class);
            String receipt = service.reserve(
                    VenueTestData.ACTIVITY_ID,
                    VenueTestData.ROOM,
                    VenueTestData.LEADER);
            EmailNoticeSender email = (EmailNoticeSender) context.getBean(VenueTestData.EMAIL_NOTICE_BEAN);
            CampusNoticeSender campus =
                    (CampusNoticeSender) context.getBean(VenueTestData.CAMPUS_NOTICE_BEAN);

            assertEquals(VenueTestData.RECEIPT, receipt);
            assertEquals(1, email.sentCount(), "the qualifier must select emailNotice");
            assertEquals(0, campus.sentCount(), "campusNotice must not receive the notice");
            assertEquals(List.of(receipt), email.sentMessages());
        }
    }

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

    private static List<String> aopTrace(List<String> events) {
        return events.stream()
                .map(T14VenueIntegrationTest::aopToken)
                .filter(Objects::nonNull)
                .toList();
    }

    private static String aopToken(String event) {
        if ("target".equals(event)) {
            return "target";
        }
        for (String token : List.of("log-enter", "timer-start", "timer-end", "log-exit")) {
            if (event.contains(token)) {
                return token;
            }
        }
        return null;
    }
}
