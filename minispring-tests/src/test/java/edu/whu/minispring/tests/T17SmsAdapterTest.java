package edu.whu.minispring.tests;

import edu.whu.minispring.library.LegacySmsClient;
import edu.whu.minispring.library.NoticeDeliveryException;
import edu.whu.minispring.library.SmsNoticeAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** T17：短信适配器调用第三方模拟接口并映射 success/false 结果。 */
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
        LegacySmsClient client = LegacySmsClient.returning(false);
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        NoticeDeliveryException exception = assertThrows(NoticeDeliveryException.class,
                () -> adapter.send("13800000000", "借阅成功:B001:14天"));

        assertEquals("13800000000", exception.recipient());
        assertEquals(1, client.pushCount());
    }
}
