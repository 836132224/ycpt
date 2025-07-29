package com.ruoyi.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class IdGenerator {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random random = new Random();

    // 生成固定位数的随机数
    private static int getRandomNumber(int digitCount) {
        int min = (int) Math.pow(10, digitCount - 1);
        return random.nextInt(9 * min) + min;
    }

    public static long generateTimestampWithRandom(int randomDigits) {
        String timestamp = LocalDateTime.now().format(formatter);
        int randomPart = getRandomNumber(randomDigits);
        return Long.parseLong(timestamp + randomPart);
    }

    public static void main(String[] args) {
        // 示例：生成带3位随机数的时间戳
        long id = generateTimestampWithRandom(3);
        System.out.println("生成的ID: " + id);
    }
}
