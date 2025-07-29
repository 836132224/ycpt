package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class MaterialDto {
    private String materialCode;

    /** 数量 */
    @Excel(name = "数量")
    private Integer materialNum;

    /** 产品性质key（0:主品 1:赠品 2:秒杀品） */
    @Excel(name = "产品性质key（0:主品 1:赠品 2:秒杀品）")
    private String materialPropertiesKey;
}
