package com.ruoyi.pricecontract.service;

import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;

import java.util.List;

/**
 * 合同价格申请主表Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
public interface IPriceContractApplicationMainService 
{
    /**
     * 查询合同价格申请主表
     * 
     * @param id 合同价格申请主表主键
     * @return 合同价格申请主表
     */
    public PriceContractApplicationMain selectPriceContractApplicationMainById(Long id);

    /**
     * 查询合同价格申请主表列表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 合同价格申请主表集合
     */
    public List<PriceContractApplicationMain> selectPriceContractApplicationMainList(PriceContractApplicationMain priceContractApplicationMain);

    /**
     * 新增合同价格申请主表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 结果
     */
    public int insertPriceContractApplicationMain(PriceContractApplicationMain priceContractApplicationMain);

    /**
     * 查询审批详情
     * @param instanceCode
     * @return
     */
    List<CostEstimationApprovalTaskDto> selectInstanceDetail(String instanceCode);




    /**
     * 修改合同价格申请主表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 结果
     */
    public int updatePriceContractApplicationMain(PriceContractApplicationMain priceContractApplicationMain);

    /**
     * 批量删除合同价格申请主表
     * 
     * @param ids 需要删除的合同价格申请主表主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationMainByIds(List<String> ids);

    /**
     * 删除合同价格申请主表信息
     * 
     * @param id 合同价格申请主表主键
     * @return 结果
     */
    public int deletePriceContractApplicationMainById(Long id);

    String genertateUrl(long applicationMainId);

    int updateStatusByDef1(PriceContractApplicationMain main);

    PriceContractApplicationMain selectMainListByMainId(Long mainId);

    PriceContractApplicationMain selectMainPrice(String instanceCode);

    List<CostEstimationApprovalTaskDto> selectByInstanceCode(String instanceCode);

    PriceContractApplicationMain selectByDef1(String instanceId);

    List<Long> selectMainId(PriceContractApplicationGrandson queryParam);
}
