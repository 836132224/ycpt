package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceMechanismActivityDto {

    /** 机制活动名称 */
    @Excel(name = "机制活动名称")
    private String activityName;

    /** 机制货品列表 */
    private List<PriceMechanismActivityMaterialDto> materials;
}
