package com.ruoyi.pricecontractfreegift.service;

import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;

import java.util.List;

/**
 * 赠品价值清单Service接口
 *
 * @author ruoyi
 * @date 2025-10-15
 */
public interface IPriceContractFreeGiftService
{
    /**
     * 查询赠品价值清单
     *
     * @param customerCode 赠品价值清单主键
     * @return 赠品价值清单
     */
    public PriceContractFreeGift selectPriceContractFreeGiftByCustomerCode(String customerCode);

    /**
     * 查询赠品价值清单列表
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 赠品价值清单集合
     */
    public List<PriceContractFreeGift> selectPriceContractFreeGiftList(PriceContractFreeGift priceContractFreeGift);

    /**
     * 新增赠品价值清单
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 结果
     */
    public int insertPriceContractFreeGift(PriceContractFreeGift priceContractFreeGift);

    /**
     * 修改赠品价值清单
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 结果
     */
    public int updatePriceContractFreeGift(PriceContractFreeGift priceContractFreeGift);

    /**
     * 批量删除赠品价值清单
     *
     * @param customerCodes 需要删除的赠品价值清单主键集合
     * @return 结果
     */
    public int deletePriceContractFreeGiftByCustomerCodes(String[] customerCodes);

    /**
     * 删除赠品价值清单信息
     *
     * @param customerCode 赠品价值清单主键
     * @return 结果
     */
    public int deletePriceContractFreeGiftByCustomerCode(String customerCode);

    /**
     * 导入赠品价值清单数据
     *
     * @param giftList 赠品价值清单列表
     * @param updateSupport 是否更新支持
     * @param operName 操作用户
     * @return 结果
     */
    public String importGift(List<PriceContractFreeGift> giftList, boolean updateSupport, String operName);
}
