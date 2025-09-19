package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceMechanismActivityMaterialDto extends PriceMechanismActivityMaterial {

    /** 货品编号 */
    @Excel(name = "货品编号")
    private String materialCode;

    /** 货品名称 */
    @Excel(name = "货品名称")
    private String materialName;

    /** 品牌 */
    @Excel(name = "品牌")
    private String materialBrand;

    /** 规格 */
    @Excel(name = "规格")
    private String materialSpecification;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal materialPrice;

    /** 数量 */
    @Excel(name = "数量")
    private Integer materialNum;

    /** 产品性质key（0:主品 1:赠品 2:秒杀品） */
    @Excel(name = "产品性质key（0:主品 1:赠品 2:秒杀品）")
    private String materialPropertiesKey;

    /** 产品性质名称 */
    @Excel(name = "产品性质名称")
    private String materialPropertiesName;

    /** 零售总价 */
    @Excel(name = "零售总价")
    private BigDecimal retailTotalPrice;

    @Excel(name = "a价")
    private String def1;

    @Excel(name = "二手控价")
    private String def2;

    @Excel(name = "超头单支控价")
    private String def3;

    @Excel(name = "非超头单支控价")
    private String def4;
}
