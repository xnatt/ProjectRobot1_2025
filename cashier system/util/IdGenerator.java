package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 唯一ID生成器（小票ID、交易ID）
 */
public class IdGenerator {
    // 生成交易ID（前缀+时间戳+随机数）
    public static String generateTransactionId(String prefix) {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = UUID.randomUUID().toString().substring(0, 4);
        return prefix + "_" + timeStr + "_" + randomStr;
    }

    // 生成小票ID（时间戳+随机数）
    public static String generateReceiptId() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String randomStr = UUID.randomUUID().toString().substring(0, 6);
        return "RECEIPT_" + timeStr + "_" + randomStr;
    }
}