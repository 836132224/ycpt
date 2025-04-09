package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MLLDto {

    /**
     * 大促等级
     */
    private String promotionLevel;

    /**
     * 0-达播，1-自播
     */
    private Integer mechanismType;

    /**
     * 售卖价格
     */
    private BigDecimal price;

    /**
     * 物品列表
     */
    private List<MaterialDto> materials;
}
