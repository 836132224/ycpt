package com.ruoyi.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class SequenceGenerator {

    // 年月格式化器(格式: yyyyMM)
    private static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    //日时分秒毫秒格式化器(格式: ddHHmmssSSS)
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("ddHHmmssSSS");
    private static final Random random = new Random();
    /**
     * 序列号ID生成器*
     *
     */
    public static synchronized String getNextSequenceId() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        String yearMonth = currentDateTime.format(YEAR_MONTH_FORMATTER);
        String timeStamp = currentDateTime.format(DATE_TIME_FORMATTER);
        // 生成一个介于1000到999999之间的随机数
        int randomNumber = 1000 + random.nextInt(900000);
        // 拼接年月、随机数和时间戳
        return String.format("%s%06d%s", yearMonth, randomNumber,timeStamp);
    }
}
