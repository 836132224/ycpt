package com.ruoyi.pricemechanismfillingmain.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 二手价计算请求数据传输对象
 */
@Data
public class PromotionDto {
    /**
     * 促销级别
     */
    private Integer promotionLevel;
    
    /**
     * 是否超级头部(1:是 0:否)
     */
    private Integer isSuperHead;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 物料列表
     */
    private List<MaterialDto> materials;

}