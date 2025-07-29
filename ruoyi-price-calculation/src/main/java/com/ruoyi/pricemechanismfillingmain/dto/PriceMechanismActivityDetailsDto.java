package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityDetails;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceMechanismActivityDetailsDto {

    private String activityId;

    /**
     * 跨店满减
     */
    private List<PriceMechanismActivityDetails>  crossStoreList;

    /**
     * 优惠券
     */
    private List<PriceMechanismActivityDetails>  couponList;

    /**
     * 红包
     */
    private List<PriceMechanismActivityDetails>  redEnvelopeList;

    /**
     * 购物金
     */
    private List<PriceMechanismActivityDetails>  shoppingGoldList;

    /**
     * 是否有88VIP
     */
    private Long has88vip;

}
