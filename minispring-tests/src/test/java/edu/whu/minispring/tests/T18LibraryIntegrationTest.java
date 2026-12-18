package edu.whu.minispring.tests;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.library.*;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T18：用真实容器装配图书借阅，检查 AOP 代理和邮件/短信两套配置。
 *
 * <p>容器实现完成并完成 A+B+C 联调后，本测试已启用并真实执行。</p>
 */
class T18LibraryIntegrationTest {

    @Test
    void t18_smsConfigurationBorrowsThroughProxyAndSendsOnce() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            registerCommonBeans(context);
            context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            context.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
            context.start();

            BookRepository bookRepository = context.getBean(BookRepository.class);
            bookRepository.save(new Book("B001", BookStatus.AVAILABLE));
            BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
            publisher.addListener(context.getBean(NoticeListener.class));
            publisher.addListener(context.getBean(AuditListener.class));

            LibraryOperations operations = context.getBean(LibraryOperations.class);
            assertTrue(Proxy.isProxyClass(operations.getClass()), "LibraryOperations 必须是 JDK 代理");

            BorrowReceipt[] receiptHolder = new BorrowReceipt[1];
            List<String> trace = captureTrace(
                    () -> receiptHolder[0] = operations.borrow("S01", BorrowerType.STUDENT, "B001"));
            BorrowReceipt receipt = receiptHolder[0];

            assertEquals("S01", receipt.borrowerId());
            assertEquals(BorrowerType.STUDENT, receipt.borrowerType());
            assertEquals("B001", receipt.bookId());
            assertEquals(14, receipt.loanDays());
            assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
            assertEquals(1, context.getBean(BorrowRecordStore.class).count());
            assertEquals(1, context.getBean(AuditListener.class).count());
            LegacySmsClient sms = (LegacySmsClient) context.getBean("legacySmsClient");
            assertEquals(1, sms.pushCount());
            assertEquals("S01", sms.lastPhone(), "短信收件人应为借阅者标识");
            assertEquals("借阅成功:B001:14天", sms.lastText());
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), trace);
        }
    }

    @Test
    void t18_emailConfigurationSendsOnce() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            registerCommonBeans(context);
            context.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.start();

            BookRepository bookRepository = context.getBean(BookRepository.class);
            bookRepository.save(new Book("B001", BookStatus.AVAILABLE));
            BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
            publisher.addListener(context.getBean(NoticeListener.class));
            publisher.addListener(context.getBean(AuditListener.class));

            LibraryOperations operations = context.getBean(LibraryOperations.class);
            assertTrue(Proxy.isProxyClass(operations.getClass()), "邮件配置同样必须保留借阅方法代理");
            List<String> trace = captureTrace(
                    () -> operations.borrow("S01", BorrowerType.STUDENT, "B001"));

            EmailNoticeSender email = (EmailNoticeSender) context.getBean("noticeSender");
            assertEquals(List.of("S01:借阅成功:B001:14天"), email.sentMessages());
            assertEquals(1, context.getBean(BorrowRecordStore.class).count());
            assertEquals(1, context.getBean(AuditListener.class).count());
            assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), trace);
        }
    }

    private static void registerCommonBeans(MiniApplicationContext context) {
        context.register("studentPolicy", StudentBorrowPolicy.class, ScopeType.SINGLETON);
        context.register("teacherPolicy", TeacherBorrowPolicy.class, ScopeType.SINGLETON);
        context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("bookRepository", InMemoryBookRepository.class, ScopeType.SINGLETON);
        context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        context.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
        context.register("borrowWorkflow", LibraryBorrowWorkflow.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
    }

    private static List<String> captureTrace(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(originalOut);
        }
        List<String> trace = new ArrayList<>();
        captured.toString(StandardCharsets.UTF_8).lines().forEach(line -> {
            for (String token : List.of("log-enter", "timer-start", "timer-end", "log-exit")) {
                if (line.startsWith(token)) {
                    trace.add(token);
                }
            }
        });
        return trace;
    }
}
