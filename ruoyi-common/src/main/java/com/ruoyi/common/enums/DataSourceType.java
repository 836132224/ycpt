package com.ruoyi.common.enums;

/**
 * 数据源类型
 */
public enum DataSourceType {
    MASTER("主库"),
    SLAVE("从库");

    private final String description;

    DataSourceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static boolean isSlave(String dataSourceType) {
        return SLAVE.name().equals(dataSourceType);
    }
}
