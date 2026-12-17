package edu.whu.minispring.tests;

import edu.whu.minispring.library.Book;
import edu.whu.minispring.library.BookStatus;
import edu.whu.minispring.library.BorrowEventPublisher;
import edu.whu.minispring.library.BorrowPolicyRouter;
import edu.whu.minispring.library.BorrowReceipt;
import edu.whu.minispring.library.BorrowRecordStore;
import edu.whu.minispring.library.BorrowRejectedException;
import edu.whu.minispring.library.BorrowerType;
import edu.whu.minispring.library.InMemoryBookRepository;
import edu.whu.minispring.library.LibraryBorrowWorkflow;
import edu.whu.minispring.library.LibraryService;
import edu.whu.minispring.library.StudentBorrowPolicy;
import edu.whu.minispring.library.TeacherBorrowPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** T15：借期策略、三态图书和拒绝借阅的不变式。 */
class T15BorrowRulesTest {

    private final InMemoryBookRepository bookRepository = new InMemoryBookRepository();
    private final BorrowRecordStore recordStore = new BorrowRecordStore();
    private final LibraryService service = new LibraryService(
            new LibraryBorrowWorkflow(
                    new BorrowPolicyRouter(new StudentBorrowPolicy(), new TeacherBorrowPolicy()),
                    bookRepository,
                    recordStore,
                    new BorrowEventPublisher()),
            bookRepository);

    @Test
    void t15_studentBorrowsForFourteenDays() {
        bookRepository.save(new Book("B001", BookStatus.AVAILABLE));

        BorrowReceipt receipt = service.borrow("S01", BorrowerType.STUDENT, "B001");

        assertEquals(14, receipt.loanDays());
        assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
        assertEquals(1, recordStore.count());
    }

    @Test
    void t15_teacherBorrowsForThirtyDays() {
        bookRepository.save(new Book("B001", BookStatus.AVAILABLE));

        BorrowReceipt receipt = service.borrow("T01", BorrowerType.TEACHER, "B001");

        assertEquals(30, receipt.loanDays());
        assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
        assertEquals(1, recordStore.count());
    }

    @Test
    void t15_borrowedBookRejectsBorrowWithoutChanges() {
        bookRepository.save(new Book("B002", BookStatus.BORROWED));

        assertThrows(BorrowRejectedException.class,
                () -> service.borrow("S01", BorrowerType.STUDENT, "B002"));

        assertEquals(BookStatus.BORROWED, bookRepository.requireById("B002").status());
        assertEquals(0, recordStore.count());
    }

    @Test
    void t15_maintenanceBookRejectsBorrowWithoutChanges() {
        bookRepository.save(new Book("B003", BookStatus.MAINTENANCE));

        assertThrows(BorrowRejectedException.class,
                () -> service.borrow("S01", BorrowerType.STUDENT, "B003"));

        assertEquals(BookStatus.MAINTENANCE, bookRepository.requireById("B003").status());
        assertEquals(0, recordStore.count());
    }

    @Test
    void t15_returnBookRestoresAvailableThenCanBorrowAgain() {
        bookRepository.save(new Book("B001", BookStatus.AVAILABLE));
        service.borrow("S01", BorrowerType.STUDENT, "B001");

        service.returnBook("B001");

        assertEquals(BookStatus.AVAILABLE, bookRepository.requireById("B001").status());
        service.borrow("S02", BorrowerType.STUDENT, "B001");
        assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
        assertEquals(2, recordStore.count());
    }

    @Test
    void t15_returnAvailableBookIsRejected() {
        bookRepository.save(new Book("B001", BookStatus.AVAILABLE));

        assertThrows(BorrowRejectedException.class, () -> service.returnBook("B001"));

        assertEquals(BookStatus.AVAILABLE, bookRepository.requireById("B001").status());
        assertEquals(0, recordStore.count());
    }

    @Test
    void t15_returnMaintenanceBookIsRejectedWithoutChanges() {
        bookRepository.save(new Book("B004", BookStatus.MAINTENANCE));

        assertThrows(BorrowRejectedException.class, () -> service.returnBook("B004"));

        assertEquals(BookStatus.MAINTENANCE, bookRepository.requireById("B004").status());
        assertEquals(0, recordStore.count());
    }
}
