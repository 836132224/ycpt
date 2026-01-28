package com.ruoyi.pricecontractson.service;

import java.util.List;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;

/**
 * 合同价格申请子Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
public interface IPriceContractApplicationSonService 
{
    /**
     * 查询合同价格申请子
     * 
     * @param id 合同价格申请子主键
     * @return 合同价格申请子
     */
    public PriceContractApplicationSon selectPriceContractApplicationSonById(Long id);

    /**
     * 查询合同价格申请子列表
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 合同价格申请子集合
     */
    public List<PriceContractApplicationSon> selectPriceContractApplicationSonList(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 新增合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    public int insertPriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 修改合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    public int updatePriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 批量删除合同价格申请子
     * 
     * @param ids 需要删除的合同价格申请子主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationSonByIds(Long[] ids);

    /**
     * 删除合同价格申请子信息
     * 
     * @param id 合同价格申请子主键
     * @return 结果
     */
    public int deletePriceContractApplicationSonById(Long id);

    List<PriceContractApplicationSon> selectByMainId(Long id);
}
