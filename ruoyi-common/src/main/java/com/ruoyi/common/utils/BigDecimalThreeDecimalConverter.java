package com.ruoyi.common.utils;

import com.ruoyi.common.utils.poi.ExcelHandlerAdapter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Workbook;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * BigDecimal保留三位小数转换器
 */
public class BigDecimalThreeDecimalConverter implements ExcelHandlerAdapter {

    @Override
    public Object format(Object value, String[] args, Cell cell, Workbook wb) {
        if (value instanceof BigDecimal) {
            BigDecimal decimal = (BigDecimal) value;
            return decimal.setScale(2, RoundingMode.HALF_UP);
        }
        return value;
    }
}
