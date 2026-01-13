package com.ruoyi.approvallog.mapper;

import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * 流程审批日志Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
public interface PriceApprovalLogMapper 
{
    /**
     * 查询流程审批日志
     * 
     * @param id 流程审批日志主键
     * @return 流程审批日志
     */
    public PriceApprovalLog selectPriceApprovalLogById(Long id);

    /**
     * 查询流程审批日志列表
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 流程审批日志集合
     */
    public List<PriceApprovalLog> selectPriceApprovalLogList(PriceApprovalLog priceApprovalLog);

    /**
     * 新增流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    public int insertPriceApprovalLog(PriceApprovalLog priceApprovalLog);

    /**
     * 修改流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    public int updatePriceApprovalLog(PriceApprovalLog priceApprovalLog);

    /**
     * 删除流程审批日志
     * 
     * @param id 流程审批日志主键
     * @return 结果
     */
    public int deletePriceApprovalLogById(Long id);

    /**
     * 批量删除流程审批日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceApprovalLogByIds(Long[] ids);

    List<PriceApprovalLog> selectByLogId(String detailId);

    List<PriceApprovalLog> batchSelectByLogId(@Param("list") List<String> detailId);

    List<PriceApprovalLog> selectByUserIdAndInstanceId(@Param("userId") String userId,
                                                       @Param("approvalId") String approvalId);
}
