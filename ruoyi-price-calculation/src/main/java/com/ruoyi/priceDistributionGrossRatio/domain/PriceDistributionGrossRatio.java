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
     * 分销综合毛保比例
     */
    @Excel(name = "分销综合毛保比例")
    private BigDecimal def2;

    /**
     * （是否有二级渠道（0是，1否））
     */
    @Excel(name = "是否有二级渠道",readConverterExp = "0=是,1=否")
    private BigDecimal def1;

    /**
     * 分销商毛保比例(一级)
     */
    @Excel(name = "分销商毛保比例(一级)")
    private BigDecimal dealerGrossPercent;

    /**
     * 渠道商毛保比例（二级）
     */
    @Excel(name = "渠道商毛保比例（二级）")
    private BigDecimal def3;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /**
     * 删除标识（0:正常 1：删除）
     */
    private Long delFlag;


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
