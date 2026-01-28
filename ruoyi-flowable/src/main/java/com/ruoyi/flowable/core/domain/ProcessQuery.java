package com.ruoyi.flowable.core.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 流程查询实体对象
 *
 */
@Data
public class ProcessQuery extends BaseEntity {

    /**
     * 流程标识
     */
    private String processKey;

    /**
     * 流程名称
     */
    private String processName;

    /**
     * 流程分类
     */
    private String category;

    /**
     * 状态
     */
    private String state;

    /**
     * 表单字段过滤条件
     * key: 表单字段名称, value: 字段值
     */
    private Map<String, Object> formFilters = new HashMap<>();

    /**
     * 请求参数
     */
    private Map<String, Object> params = new HashMap<>();
}
