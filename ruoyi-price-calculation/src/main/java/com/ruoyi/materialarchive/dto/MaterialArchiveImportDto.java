package com.ruoyi.materialarchive.dto;

import com.ruoyi.common.annotation.Excel;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

public class MaterialArchiveImportDto {
    @Excel(name = "存货编码")
    @NotBlank(message = "存货编码不能为空")
    private String inventoryCode;
    
    @Excel(name = "存货名称")
    private String inventoryName;
    
    @Excel(name = "存货成本")
    private BigDecimal inventoryCost;
    
    @Excel(name = "产品")
    private String product;

}