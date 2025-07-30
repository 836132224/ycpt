package com.ruoyi.common.utils;

import com.ruoyi.common.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
public class RedisSequenceGenerator {
    
    @Autowired
    private RedisCache redisCache;
    
    private static final String SEQUENCE_PREFIX = "approval_sequence:";
    private static final String DATE_FORMAT = "yyyyMM";
    
    /**
     * 生成唯一的审批单号
     * @return 唯一的审批单号
     */
    public synchronized String generateId() {
        String currentDate = new SimpleDateFormat(DATE_FORMAT).format(new Date());
        String key = SEQUENCE_PREFIX + currentDate;
        // 使用Redis的increment操作保证原子性
        Long sequence = redisCache.redisTemplate.opsForValue().increment(key);
        // 计算当月剩余天数, 确保每月自动清理过期的key
        LocalDate now = LocalDate.now();
        LocalDate monthEnd = now.with(TemporalAdjusters.lastDayOfMonth());
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, monthEnd) + 1; // +1 包含当天

        // 设置过期时间，确保跨月后能自动过期
        redisCache.expire(key, daysLeft, TimeUnit.DAYS);

        // 如果是第一次获取序列号（即sequence为1），说明是当月第一次生成单号
        // 这样就实现了每月初自动从1开始的功能
        return String.format("%s%03d", currentDate, sequence);
    }
}
