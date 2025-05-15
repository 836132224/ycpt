package com.ruoyi.untils;

import java.math.BigDecimal;

public class ValidationUtils {

    public static boolean isAnyNull(Object... objects) {
        for (Object obj : objects) {
            if (obj == null) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAnyNullOrZero(BigDecimal... decimals) {
        for (BigDecimal d : decimals) {
            if (d == null || d.compareTo(BigDecimal.ZERO) < 0) {
                return true;
            }
        }
        return false;
    }
}
