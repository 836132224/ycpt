package com.ruoyi.pricecontractfreegift.mapper;

import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 赠品价值清单Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-16
 */
public interface PriceContractFreeGiftMapper 
{
    /**
     * 查询赠品价值清单
     * 
     * @param id 赠品价值清单主键
     * @return 赠品价值清单
     */
    public PriceContractFreeGift selectPriceContractFreeGiftById(Long id);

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
     * 删除赠品价值清单
     * 
     * @param id 赠品价值清单主键
     * @return 结果
     */
    public int deletePriceContractFreeGiftById(Long id);

    /**
     * 批量删除赠品价值清单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceContractFreeGiftByIds(Long[] ids);

    PriceContractFreeGift selectPriceContractFreeGiftByCustomerCodeAndProductBarcode(@Param("customerCode") String customerCode,
                                                                                     @Param("productBarcode") String productBarcode);
}
