package com.ruoyi.pricecontract.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合同价格申请主表Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@DataSource(DataSourceType.SLAVE)
public interface PriceContractApplicationMainMapper 
{

    List<CostEstimationApprovalTaskDto> selectInstanceDetail(String instanceCode);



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
     * 修改合同价格申请主表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 结果
     */
    public int updatePriceContractApplicationMain(PriceContractApplicationMain priceContractApplicationMain);

    /**
     * 删除合同价格申请主表
     * 
     * @param id 合同价格申请主表主键
     * @return 结果
     */
    public int deletePriceContractApplicationMainById(Long id);

    /**
     * 批量删除合同价格申请主表
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationMainByIds(@Param("ids") List<String> ids);

    /**
     * 审批接口根据审批编号更新审批状态
     * @param priceContractApplicationMain
     * @return
     */
    int updateStatus(PriceContractApplicationMain priceContractApplicationMain);

    /**
     * 根据审批实例code更新审批状态
     * @param main
     * @return
     */
    int updateStatusByDef1(PriceContractApplicationMain main);

    PriceContractApplicationMain selectMainListByMainId(@Param("mainId") Long mainId);

    PriceContractApplicationMain selectMainPrice(@Param("def1") String instanceCode);

    List<CostEstimationApprovalTaskDto> selectByInstanceCode(@Param("instanceCode") String instanceCode);

    PriceContractApplicationMain selectByDef1(@Param("def1") String def1);

    List<PriceContractApplicationGrandson> selectBySonIdsAndNature(@Param("sonIds") List<Long> sonIds, @Param("productNature") String productNature);

    /**
     * 删除主表数据
     * @param ids
     * @return
     */
    int updateBatch(Long[] ids);

    /**
     * 获取提交数量
     * @param username
     * @return
     */
    int submitCount(String username);

    /**
     * 查询TOB销售价格管理系统待审批数据
     * @param openId
     * @return
     */
    List<PriceContractApplicationMain> selectWaitingApproval(String openId);

    /**
     * 查询主表id
     * @param queryParam
     * @return
     */
    List<Long> selectMainId(PriceContractApplicationGrandson queryParam);
}
