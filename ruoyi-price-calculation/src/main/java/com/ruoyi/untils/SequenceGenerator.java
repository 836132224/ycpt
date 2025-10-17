package com.ruoyi.untils;

import com.ruoyi.common.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component("SequenceGenerator")
public class  SequenceGenerator {
    @Autowired
    private RedisCache redisCache;

    private static final String sequence = "activity_seq";
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

    public synchronized String getNextSequenceId() {
            String today = dateFormat.format(new Date());
            String key = sequence + today;
            Long sequence = redisCache.redisTemplate.opsForValue().increment(key);
            // 计算当天剩余天数, 确保当天自动清理过期的key
            LocalDate now = LocalDate.now();
            LocalDate tomorrow = now.plusDays(1);
            long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, tomorrow); // 剩余1天，确保当天过期
            // 设置过期时间，确保跨月后能自动过期
            redisCache.expire(key, daysLeft, TimeUnit.DAYS);
            // 如果是第一次获取序列号（即sequence为1），说明是当月第一次生成单号
            return String.format("%s%03d", today, sequence);
    }


    public synchronized String getNextSequenceIdOfKey(String keyPrefix) {
        String today = dateFormat.format(new Date());
        String key = keyPrefix + today;
        Long sequence = redisCache.redisTemplate.opsForValue().increment(key);
        // 计算当天剩余天数, 确保当天自动清理过期的key
        LocalDate now = LocalDate.now();
        LocalDate tomorrow = now.plusDays(1);
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, tomorrow); // 剩余1天，确保当天过期
        // 设置过期时间，确保跨月后能自动过期
        redisCache.expire(key, daysLeft, TimeUnit.DAYS);
        // 如果是第一次获取序列号（即sequence为1），说明是当月第一次生成单号
        return String.format("%s%04d", today, sequence);
    }
}
