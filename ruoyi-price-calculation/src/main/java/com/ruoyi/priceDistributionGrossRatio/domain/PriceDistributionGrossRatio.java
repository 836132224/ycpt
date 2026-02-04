package com.ruoyi.priceDistributionGrossRatio.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 分销毛保比例映射对象 price_distribution_gross_ratio
 *
 * @author ruoyi
 * @date 2026-02-04
 */

@Data
public class PriceDistributionGrossRatio extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 客户名称
     */
    @Excel(name = "客户名称")
    private String customerName;

    /**
     * 终端渠道
     */
    @Excel(name = "终端渠道")
    private String channel;

    /**
     * 分销商毛保比例(一级)
     */
    @Excel(name = "分销商毛保比例(一级)")
    private BigDecimal dealerGrossPercent;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /**
     * 删除标识（0:正常 1：删除）
     */
    private Long delFlag;

    /**
     * 预留字段1
     */
    //@Excel(name = "预留字段1")
    private String def1;

    /**
     * 预留字段2
     */
    //@Excel(name = "预留字段2")
    private String def2;

    /**
     * 预留字段3
     */
    //@Excel(name = "预留字段3")
    private String def3;

    /**
     * 预留字段4
     */
    //@Excel(name = "预留字段4")
    private String def4;

    /**
     * 预留字段5
     */
    //@Excel(name = "预留字段5")
    private String def5;
}
