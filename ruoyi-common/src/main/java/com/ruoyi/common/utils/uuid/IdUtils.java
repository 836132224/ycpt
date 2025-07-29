package com.ruoyi.common.utils.uuid;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.net.NetUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * ID生成器工具类
 *
 * @author ruoyi
 */
public class IdUtils {
    /**
     * 获取随机UUID
     *
     * @return 随机UUID
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String simpleUUID() {
        return UUID.randomUUID().toString(true);
    }

    /**
     * 获取随机UUID，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 随机UUID
     */
    public static String fastUUID() {
        return UUID.fastUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String fastSimpleUUID() {
        return UUID.fastUUID().toString(true);
    }

    /**
     * 生成基于Snowflake算法的唯一ID
     *
     * @return 生成的唯一ID
     */
    public static String generateSnowflakeId() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        long workerId = NetUtil.ipv4ToLong(NetUtil.getLocalhostStr()) % 32;
        long datacenterId = 1L;
        Snowflake snowflake = new Snowflake(workerId, datacenterId);
        long id = snowflake.nextId();
        return datePrefix + id;
    }

    public static void main(String[] args) {
        System.out.println(generateSnowflakeId());
    }

}
