package edu.whu.minispring.library;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

/** Library application entry point. Run with "email" or "sms" to choose the notice channel. */
public final class LibraryApplication {

    private LibraryApplication() {
    }

    public static void main(String[] args) {
        boolean sms = args.length > 0 && "sms".equalsIgnoreCase(args[0]);
        MiniApplicationContext context = new MiniApplicationContext();
        try {
            registerCommonBeans(context);
            if (sms) {
                context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
                context.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
            } else {
                context.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
            }
            context.start();

            BookRepository bookRepository = context.getBean(BookRepository.class);
            bookRepository.save(new Book("B001", BookStatus.AVAILABLE));
            bookRepository.save(new Book("B002", BookStatus.BORROWED));

            BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
            publisher.addListener(context.getBean(NoticeListener.class));
            publisher.addListener(context.getBean(AuditListener.class));

            LibraryOperations operations = context.getBean(LibraryOperations.class);
            BorrowReceipt receipt = operations.borrow("S01", BorrowerType.STUDENT, "B001");
            System.out.println("借阅成功: " + receipt);

            try {
                operations.borrow("S01", BorrowerType.STUDENT, "B002");
            } catch (BorrowRejectedException e) {
                System.out.println("借阅被拒绝: " + e.reason());
            }

            operations.returnBook("B001");
            System.out.println("归还完成, 当前状态: " + bookRepository.requireById("B001").status());
            System.out.println("通知渠道: " + (sms ? "sms" : "email"));
        } finally {
            context.close();
        }
    }

    /** 两套配置共用的注册，只有 noticeSender 的实现随渠道不同。 */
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
