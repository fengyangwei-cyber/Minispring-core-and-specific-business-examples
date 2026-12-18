package edu.whu.minispring.library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T17：短信适配。放在 demo-library 包内，才能使用 LegacySmsClient 的包内测试接缝。
 */
class T17SmsAdapterTest {

    @Test
    void t17_successfulSendCallsLegacyClientOnce() {
        LegacySmsClient client = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        adapter.send("13800000000", "借阅成功:B001:14天");

        assertEquals(1, client.pushCount());
        assertEquals("13800000000", client.lastPhone());
        assertEquals("借阅成功:B001:14天", client.lastText());
    }

    @Test
    void t17_falseResultIsMappedToNoticeDeliveryException() {
        LegacySmsClient client = new LegacySmsClient(false);
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        NoticeDeliveryException exception = assertThrows(NoticeDeliveryException.class,
                () -> adapter.send("13800000000", "借阅成功:B001:14天"));

        assertEquals("13800000000", exception.recipient());
        assertEquals(1, client.pushCount());
    }
}
