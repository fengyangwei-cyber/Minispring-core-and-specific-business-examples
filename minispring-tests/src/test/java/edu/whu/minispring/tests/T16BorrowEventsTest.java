package edu.whu.minispring.tests;

import edu.whu.minispring.library.AuditListener;
import edu.whu.minispring.library.Book;
import edu.whu.minispring.library.BookStatus;
import edu.whu.minispring.library.BorrowEventPublisher;
import edu.whu.minispring.library.BorrowPolicyRouter;
import edu.whu.minispring.library.BorrowRecordStore;
import edu.whu.minispring.library.BorrowRejectedException;
import edu.whu.minispring.library.BorrowSucceededEvent;
import edu.whu.minispring.library.BorrowSucceededListener;
import edu.whu.minispring.library.BorrowerType;
import edu.whu.minispring.library.InMemoryBookRepository;
import edu.whu.minispring.library.LibraryBorrowWorkflow;
import edu.whu.minispring.library.LibraryService;
import edu.whu.minispring.library.NoticeListener;
import edu.whu.minispring.library.NoticeDeliveryException;
import edu.whu.minispring.library.StudentBorrowPolicy;
import edu.whu.minispring.library.TeacherBorrowPolicy;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** T16：成功借阅发布一次事件，通知与审计各一次；失败流程不发布事件。 */
class T16BorrowEventsTest {

    private final InMemoryBookRepository bookRepository = new InMemoryBookRepository();
    private final BorrowRecordStore recordStore = new BorrowRecordStore();
    private final BorrowEventPublisher publisher = new BorrowEventPublisher();
    private final AtomicInteger noticeCount = new AtomicInteger();
    private final AtomicInteger eventCount = new AtomicInteger();
    private final AuditListener auditListener = new AuditListener();
    private final LibraryService service;

    T16BorrowEventsTest() {
        BorrowSucceededListener counter = event -> eventCount.incrementAndGet();
        publisher.addListener(counter);
        publisher.addListener(new NoticeListener((recipient, message) -> noticeCount.incrementAndGet()));
        publisher.addListener(auditListener);
        service = new LibraryService(
                new LibraryBorrowWorkflow(
                        new BorrowPolicyRouter(new StudentBorrowPolicy(), new TeacherBorrowPolicy()),
                        bookRepository,
                        recordStore,
                        publisher),
                bookRepository);
    }

    @Test
    void t16_successfulBorrowPublishesExactlyOneEvent() {
        bookRepository.save(new Book("B001", BookStatus.AVAILABLE));

        service.borrow("S01", BorrowerType.STUDENT, "B001");

        assertEquals(1, eventCount.get());
        assertEquals(1, noticeCount.get());
        assertEquals(1, auditListener.count());
        assertEquals(1, recordStore.count());
    }

    @Test
    void t16_rejectedBorrowPublishesNothing() {
        bookRepository.save(new Book("B002", BookStatus.BORROWED));

        assertThrows(BorrowRejectedException.class,
                () -> service.borrow("S01", BorrowerType.STUDENT, "B002"));

        assertEquals(0, eventCount.get());
        assertEquals(0, noticeCount.get());
        assertEquals(0, auditListener.count());
        assertEquals(0, recordStore.count());
        assertEquals(BookStatus.BORROWED, bookRepository.requireById("B002").status());
    }

    @Test
    void t16_maintenanceBorrowRejectedAndPublishesNothing() {
        bookRepository.save(new Book("B004", BookStatus.MAINTENANCE));

        assertThrows(BorrowRejectedException.class,
                () -> service.borrow("S01", BorrowerType.STUDENT, "B004"));

        assertEquals(0, eventCount.get());
        assertEquals(0, noticeCount.get());
        assertEquals(0, auditListener.count());
        assertEquals(0, recordStore.count());
        assertEquals(BookStatus.MAINTENANCE, bookRepository.requireById("B004").status());
    }

    @Test
    void t16_eventCarriesBorrowDetails() {
        bookRepository.save(new Book("B003", BookStatus.AVAILABLE));
        BorrowSucceededEvent[] received = new BorrowSucceededEvent[1];
        publisher.addListener(event -> received[0] = event);

        service.borrow("T01", BorrowerType.TEACHER, "B003");

        assertEquals("T01", received[0].borrowerId());
        assertEquals(BorrowerType.TEACHER, received[0].borrowerType());
        assertEquals("B003", received[0].bookId());
        assertEquals(30, received[0].loanDays());
    }

    @Test
    void t16_noticeFailureDoesNotRollbackBorrow() {
        InMemoryBookRepository repository = new InMemoryBookRepository();
        repository.save(new Book("B009", BookStatus.AVAILABLE));
        BorrowRecordStore records = new BorrowRecordStore();
        AtomicInteger published = new AtomicInteger();
        BorrowEventPublisher failingPublisher = new BorrowEventPublisher();
        failingPublisher.addListener(event -> published.incrementAndGet());
        failingPublisher.addListener(event -> {
            throw new NoticeDeliveryException("S01", "短信发送失败");
        });
        LibraryService failingService = new LibraryService(
                new LibraryBorrowWorkflow(
                        new BorrowPolicyRouter(new StudentBorrowPolicy(), new TeacherBorrowPolicy()),
                        repository,
                        records,
                        failingPublisher),
                repository);

        assertThrows(NoticeDeliveryException.class,
                () -> failingService.borrow("S01", BorrowerType.STUDENT, "B009"));

        assertEquals(BookStatus.BORROWED, repository.requireById("B009").status());
        assertEquals(1, records.count());
        assertEquals(1, published.get());
    }
}
