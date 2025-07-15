package com.ruoyi.untils;

import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

@Component("SequenceGenerator")
public class  SequenceGenerator {

    private static AtomicInteger sequence = new AtomicInteger();
    private static Object lock = new Object();
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private static String lastDate = "";

    public static String getLastDate() {
        return lastDate;
    }

    public static void setLastDate(String lastDate) {
        SequenceGenerator.lastDate = lastDate;
    }

    public static AtomicInteger getSequence() {
        return sequence;
    }

    public static void setSequence(AtomicInteger sequence) {
        SequenceGenerator.sequence = sequence;
    }

    public static String getNextSequenceId() {
        synchronized (lock) {
            String today = dateFormat.format(new Date());
            // 如果是新的一天，则重置 sequence
            if (!today.equals(lastDate)) {
                sequence.set(0); // 设置初始值
                lastDate = today;
            }

            int seq = sequence.incrementAndGet();
//            if (seq >= 9999) {
//                sequence.set(0);
//                seq = sequence.incrementAndGet();
//            }

            return today + String.format("%03d", seq);
        }
    }


    public void resetSequenceAtMidnight() {
        synchronized (SequenceGenerator.class) {
            String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
            SequenceGenerator.setLastDate(today);
            SequenceGenerator.getSequence().set(0);
        }
    }

}
