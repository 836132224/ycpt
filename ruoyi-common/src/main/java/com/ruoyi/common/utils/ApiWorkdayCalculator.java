package com.ruoyi.common.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 基于第三方 API 的工作日计算器
 */
public class ApiWorkdayCalculator {
    
    private static final String HOLIDAY_API_URL = "http://timor.tech/api/holiday/info/";
    private static RestTemplate restTemplate = new RestTemplate();
    
    /**
     * 使用第三方 API 计算 T+1 工作日
     * 给定一个日期，返回该日期之后的第一个工作日
     * @param inputDateTime 输入的日期时间
     * @return T+1 工作日
     */
    public static LocalDateTime calculateTPlusOneWorkday(LocalDateTime inputDateTime) {
        // 从输入日期的下一天开始计算
        LocalDateTime nextDay = inputDateTime.plusDays(1);
        
        // 循环查找下一个工作日
        while (!isWorkday(nextDay.toLocalDate())) {
            nextDay = nextDay.plusDays(1);
        }
        
        // 返回工作日的相同时间
        return nextDay;
    }
    
    /**
     * 判断是否为工作日
     * @param date 日期
     * @return true-工作日，false-非工作日
     */
    private static boolean isWorkday(java.time.LocalDate date) {
        try {
            String url = HOLIDAY_API_URL + date.toString();
            String response = restTemplate.getForObject(url, String.class);
            
            if (response == null) {
                // API调用失败，默认认为是工作日
                return true;
            }
            
            JSONObject jsonObject = JSON.parseObject(response);
            JSONObject holidayInfo = jsonObject.getJSONObject("holiday");
            
            // 如果 holiday 为 null，说明是普通日期（工作日）
            // 如果 holiday 不为 null：
            //   - type == 0: 法定节假日
            //   - type == 1: 正常休息日（周末）
            //   - type == 2: 调休工作日
            if (holidayInfo == null) {
                // 普通日期，检查是否为周末
                int dayOfWeek = date.getDayOfWeek().getValue();
                return dayOfWeek <= 5; // 周一到周五是工作日
            } else {
                int type = holidayInfo.getIntValue("type");
                return type == 2; // 只有调休工作日才是工作日
            }
        } catch (Exception e) {
            // API 调用失败，默认认为是工作日（但要排除周末）
            int dayOfWeek = date.getDayOfWeek().getValue();
            return dayOfWeek <= 5;
        }
    }
    
    /**
     * 字符串版本的 T+1 工作日计算
     */
    public static String calculateTPlusOneWorkday(String dateTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime inputDateTime = LocalDateTime.parse(dateTimeStr, formatter);
        LocalDateTime result = calculateTPlusOneWorkday(inputDateTime);
        return result.format(formatter);
    }
    
    /**
     * 重载方法：只传入日期，返回 T+1 工作日的 9:00:00
     */
    public static LocalDateTime calculateTPlusOneWorkday(java.time.LocalDate inputDate) {
        return calculateTPlusOneWorkday(inputDate.atStartOfDay());
    }
    
    /**
     * 重载方法：只传入日期字符串
     */
    public static String calculateTPlusOneWorkdayDate(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        java.time.LocalDate inputDate = java.time.LocalDate.parse(dateStr, formatter);
        LocalDateTime result = calculateTPlusOneWorkday(inputDate);
        return result.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
