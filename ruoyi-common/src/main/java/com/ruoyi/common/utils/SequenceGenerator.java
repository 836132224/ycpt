package com.ruoyi.common.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class SequenceGenerator {

    private static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    private static final Random random = new Random();

    public static synchronized String getNextSequenceId() {
        LocalDate currentDate = LocalDate.now();
        String yearMonth = currentDate.format(YEAR_MONTH_FORMATTER);

        // 生成4位随机数
        int randomNumber = 1000 + random.nextInt(900000); // 生成1000到9999之间的随机数

        return String.format("%s%04d", yearMonth, randomNumber);
    }
}
