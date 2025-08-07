package com.ruoyi.common.utils;

import com.ruoyi.common.utils.poi.ExcelHandlerAdapter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Workbook;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 百分比转换器
 */
public class PercentageConverter implements ExcelHandlerAdapter {

    @Override
    public Object format(Object value, String[] args, Cell cell, Workbook wb) {
        if (value instanceof BigDecimal) {
            BigDecimal rate = (BigDecimal) value;
            if (rate.compareTo(BigDecimal.ZERO) == 0) {
                return "0.0%";
            }
            // 乘以100并保留一位小数
            return rate.multiply(BigDecimal.valueOf(100))
                      .setScale(1, RoundingMode.HALF_UP) + "%";
        }
        return value;
    }

}
