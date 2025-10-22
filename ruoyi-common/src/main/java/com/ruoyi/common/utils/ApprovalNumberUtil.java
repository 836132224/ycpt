package com.ruoyi.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 审批编号生成工具类
 * 格式：年月 + 4位流水号，如：2025010001
 */
@Component
@ConditionalOnBean(RedisTemplate.class)
public class ApprovalNumberUtil {

    @Autowired
    private RedisTemplate redisTemplate;

    // Redis key前缀
    private static final String REDIS_KEY_PREFIX = "approval_no:";
    // 日期格式
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    // 序列号位数
    private static final int SEQUENCE_DIGITS = 4;

    /**
     * 生成审批编号
     * @return 审批编号，如：2025010001
     */
    public String generate() {
        return generate(REDIS_KEY_PREFIX, SEQUENCE_DIGITS);
    }
    
    /**
     * 生成审批编号（自定义前缀）
     * @param keyPrefix Redis key前缀
     * @return 审批编号
     */
    public String generate(String keyPrefix) {
        return generate(keyPrefix, SEQUENCE_DIGITS);
    }
    
    /**
     * 生成审批编号（自定义序列号位数）
     * @param sequenceDigits 序列号位数
     * @return 审批编号
     */
    public String generate(int sequenceDigits) {
        return generate(REDIS_KEY_PREFIX, sequenceDigits);
    }
    
    /**
     * 生成审批编号（完全自定义）
     * @param keyPrefix Redis key前缀
     * @param sequenceDigits 序列号位数
     * @return 审批编号
     */
    public String generate(String keyPrefix, int sequenceDigits) {
        String yearMonth = getCurrentYearMonth();
        String redisKey = buildRedisKey(keyPrefix, yearMonth);
        
        Long sequence = redisTemplate.opsForValue().increment(redisKey);
        
        // 设置过期时间（31天）
        if (sequence == 1) {
            redisTemplate.expire(redisKey, 31, TimeUnit.DAYS);
        }
        
        return formatApprovalNumber(yearMonth, sequence, sequenceDigits);
    }
    
    /**
     * 生成带业务前缀的审批编号
     * @param businessPrefix 业务前缀，如：APP, REQ, PAY等
     * @return 审批编号，如：APP2025010001
     */
    public String generateWithPrefix(String businessPrefix) {
        String number = generate();
        return businessPrefix + number;
    }
    
    /**
     * 获取当前序列号（不递增）
     * @return 当前序列号
     */
    public Long getCurrentSequence() {
        String yearMonth = getCurrentYearMonth();
        String redisKey = buildRedisKey(REDIS_KEY_PREFIX, yearMonth);
        
        Object value = redisTemplate.opsForValue().get(redisKey);
        return value != null ? Long.valueOf(value.toString()) : 0L;
    }
    
    /**
     * 重置序列号（谨慎使用）
     * @param yearMonth 年月，如：202501
     */
    public void resetSequence(String yearMonth) {
        String redisKey = buildRedisKey(REDIS_KEY_PREFIX, yearMonth);
        redisTemplate.delete(redisKey);
    }
    
    // ========== 私有方法 ==========
    
    private String getCurrentYearMonth() {
        return LocalDateTime.now().format(DATE_FORMATTER);
    }
    
    private String buildRedisKey(String prefix, String yearMonth) {
        return prefix + yearMonth;
    }
    
    private String formatApprovalNumber(String yearMonth, Long sequence, int sequenceDigits) {
        String sequenceStr = String.format("%0" + sequenceDigits + "d", sequence);
        return yearMonth + sequenceStr;
    }
}
