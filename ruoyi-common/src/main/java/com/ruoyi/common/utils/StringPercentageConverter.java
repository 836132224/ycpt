package com.ruoyi.common.utils;

import com.ruoyi.common.utils.poi.ExcelHandlerAdapter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Workbook;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * String类型百分比转换器（保留一位小数）
 */
public class StringPercentageConverter implements ExcelHandlerAdapter {

    @Override
    public Object format(Object value, String[] args, Cell cell, Workbook wb) {
        if (value instanceof String) {
            try {
                String stringValue = (String) value;
                if (stringValue.isEmpty()) {
                    return value;
                }
                
                BigDecimal decimalValue = new BigDecimal(stringValue);
                if (decimalValue.compareTo(BigDecimal.ZERO) == 0) {
                    return "0.0%";
                }
                
                // 乘以100并保留一位小数
                return decimalValue.multiply(BigDecimal.valueOf(100))
                        .setScale(1, RoundingMode.HALF_UP) + "%";
            } catch (NumberFormatException e) {
                // 如果转换失败，返回原始值
                return value;
            }
        }
        return value;
    }
}
