package com.ruoyi.utils;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class PersistentSequenceGenerator {
    private static final String SEQUENCE_FILE = "sequence.properties";
    private static final String LAST_DATE_KEY = "lastDate";
    private static final String SEQUENCE_KEY = "sequence";
    private static final String DATE_FORMAT = "yyyyMM";
    
    private String lastDate;
    private int sequence;
    private final Properties properties;
    
    public PersistentSequenceGenerator() {
        properties = new Properties();
        loadSequence();
    }
    
    public synchronized String generateId() {
        String currentDate = new SimpleDateFormat(DATE_FORMAT).format(new Date());
        
        if (!currentDate.equals(lastDate)) {
            // 月份变化，重置序列号
            lastDate = currentDate;
            sequence = 1;
        } else {
            // 同月，序列号递增
            sequence++;
            
            if (sequence > 999) {
                // 如果超过999，可以抛出异常或者等待到下个月
                throw new IllegalStateException("Sequence overflow for month " + currentDate);
            }
        }
        
        saveSequence();
        return String.format("%s%03d", currentDate, sequence);
    }
    
    private void loadSequence() {
        try (InputStream input = new FileInputStream(SEQUENCE_FILE)) {
            properties.load(input);
            lastDate = properties.getProperty(LAST_DATE_KEY, "");
            sequence = Integer.parseInt(properties.getProperty(SEQUENCE_KEY, "0"));
            
            // 检查是否是当前月份
            String currentDate = new SimpleDateFormat(DATE_FORMAT).format(new Date());
            if (!currentDate.equals(lastDate)) {
                sequence = 0; // 重置序列号
            }
        } catch (IOException e) {
            // 文件不存在或其他IO错误，使用默认值
            lastDate = "";
            sequence = 0;
        }
    }
    
    private void saveSequence() {
        try (OutputStream output = new FileOutputStream(SEQUENCE_FILE)) {
            properties.setProperty(LAST_DATE_KEY, lastDate);
            properties.setProperty(SEQUENCE_KEY, String.valueOf(sequence));
            properties.store(output, "Persistent Sequence Generator State");
        } catch (IOException e) {
            throw new RuntimeException("Failed to save sequence state", e);
        }
    }
    
    // 测试
    public static void main(String[] args) {
        PersistentSequenceGenerator generator = new PersistentSequenceGenerator();
    }
}