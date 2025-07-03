package com.ruoyi.common.utils;

import java.util.concurrent.atomic.AtomicLong;

public class SnowflakeIdGenerator {
    // 起始时间戳（2023-01-01 00:00:00 的毫秒时间戳）
    private static final long EPOCH = 1672531200000L;

    // 各部分的位数
    private static final long TIMESTAMP_BITS = 41;
    private static final long WORKER_ID_BITS = 10;
    private static final long SEQUENCE_BITS = 12;

    // 各部分的掩码
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

    // 各部分的移位
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;

    // 工作节点ID（建议在初始化时设置）
    private static long workerId = 1;

    // 上次生成ID的时间戳
    private static long lastTimestamp = -1L;

    // 序列号
    private static final AtomicLong sequence = new AtomicLong(0);

    // 设置工作节点ID（单机环境可固定值，集群环境需唯一）
    public static void setWorkerId(long workerId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException("Worker ID must be between 0 and " + MAX_WORKER_ID);
        }
        SnowflakeIdGenerator.workerId = workerId;
    }

    // 生成Snowflake ID
    public static synchronized long nextId() {
        long currentTimestamp = System.currentTimeMillis() - EPOCH;

        // 检查时钟回拨
        if (currentTimestamp < lastTimestamp) {
            long offset = lastTimestamp - currentTimestamp;
            if (offset <= 5) { // 允许5毫秒的回拨
                try {
                    Thread.sleep(offset);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                currentTimestamp = System.currentTimeMillis() - EPOCH;
            } else {
                throw new RuntimeException("Clock moved backwards. Refusing to generate id for " + offset + " milliseconds");
            }
        }

        // 重置序列号（新毫秒）
        if (currentTimestamp != lastTimestamp) {
            lastTimestamp = currentTimestamp;
            sequence.set(0);
        }

        // 检查序列号是否溢出
        long currentSequence = sequence.incrementAndGet();
        if (currentSequence > MAX_SEQUENCE) {
            currentTimestamp = tilNextMillis(lastTimestamp);
            lastTimestamp = currentTimestamp;
            sequence.set(0);
        }

        // 组装ID：时间戳 + 工作节点ID + 序列号
        return (currentTimestamp << TIMESTAMP_SHIFT) |
               (workerId << WORKER_ID_SHIFT) |
               (currentSequence & MAX_SEQUENCE);
    }

    // 等待下一毫秒
    private static long tilNextMillis(long lastTimestamp) {
        long timestamp = System.currentTimeMillis() - EPOCH;
        while (timestamp <= lastTimestamp) {
            timestamp = System.currentTimeMillis() - EPOCH;
        }
        return timestamp;
    }

    // 测试
    public static void main(String[] args) {
        // 设置工作节点ID（可选）
        setWorkerId(1);

        // 生成10个ID
        for (int i = 0; i < 10; i++) {
            long id = nextId();
            System.out.println("Generated ID: " + id);
        }
    }
}
