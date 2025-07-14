package com.ruoyi.untils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class SequenceGenerator {

    private static final AtomicInteger sequence = new AtomicInteger(0);
    private static final Object lock = new Object();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

    public static String getNextSequenceId() {
        synchronized (lock) {
            int seq = sequence.incrementAndGet();
            if (seq >= 1000) {
                sequence.set(0);
                seq = sequence.incrementAndGet();
            }
            return dateFormat.format(new Date()) + String.format("%03d", seq);
        }
    }
}
