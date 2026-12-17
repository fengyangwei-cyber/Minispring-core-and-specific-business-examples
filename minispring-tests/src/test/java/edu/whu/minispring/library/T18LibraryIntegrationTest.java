package edu.whu.minispring.library;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T18：用真实容器装配图书借阅，检查 AOP 代理和邮件/短信两套配置。
 *
 * <p>容器（A/B/C 负责）尚未实现，先保留测试，等核心就绪后去掉 @Disabled。</p>
 */
@Disabled("等待容器实现后启用 T18 集成测试")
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

            BorrowReceipt receipt = operations.borrow("S01", BorrowerType.STUDENT, "B001");

            assertEquals(14, receipt.loanDays());
            assertEquals(BookStatus.BORROWED, bookRepository.requireById("B001").status());
            assertEquals(1, context.getBean(BorrowRecordStore.class).count());
            assertEquals(1, context.getBean(AuditListener.class).count());
            LegacySmsClient sms = (LegacySmsClient) context.getBean("legacySmsClient");
            assertEquals(1, sms.pushCount());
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
            operations.borrow("S01", BorrowerType.STUDENT, "B001");

            EmailNoticeSender email = (EmailNoticeSender) context.getBean("noticeSender");
            assertEquals(1, email.sentMessages().size());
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
}
