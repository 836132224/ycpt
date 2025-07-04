package com.ruoyi.approval.main.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.mapper.CostEstimationApprovalDetailsFlowMapper;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 成本测算审批主Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
public class CostEstimationApprovalMainServiceImpl implements ICostEstimationApprovalMainService
{
    @Autowired
    private CostEstimationApprovalMainMapper costEstimationApprovalMainMapper;

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;

    @Autowired
    private CostEstimationApprovalDetailsFlowMapper costEstimationApprovalDetailsFlowMapper;

    @Autowired
    private FeishuApprovalService feishuApprovalService;


    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    @Override
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id)
    {
        return costEstimationApprovalMainMapper.selectCostEstimationApprovalMainById(id);
    }

    /**
     * 查询成本测算审批主列表
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主
     */
    @Override
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        List<CostEstimationApprovalMain> costEstimationApprovalMains = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {
            //获取审批编号
            String approvalNo = estimationApprovalMain.getApprovalId();
            //根据审批编号查询审批详情数据列表
            List<CostEstimationApprovalDetails>  costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(approvalNo);
            //产品数据纳入对应审批主表中
            estimationApprovalMain.setCostEstimationApprovalDetailsList(costEstimationApprovalDetailsList);
        }
        return costEstimationApprovalMains;
    }

    /**
     * 新增成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        // 1. 设置工作节点ID（单次设置即可）
        SnowflakeIdGenerator.setWorkerId(1);
        // 2. 直接生成ID
        long id = SnowflakeIdGenerator.nextId();
        System.out.println("雪花id: " + id);
        long approvalNo = IdGenerator.generateTimestampWithRandom(4);
        if(costEstimationApprovalMain.getHasSecond().equals("1")){
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
        }else {
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
            costEstimationApprovalMain.setApprovalId(String.valueOf(approvalNo));
        }
        costEstimationApprovalMain.setApprovalStatus("0");
        costEstimationApprovalMain.setCreateBy("admin");
        costEstimationApprovalMain.setUpdateBy("admin");
        costEstimationApprovalMain.setId(id);
        costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
        costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
        costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            // 1. 设置工作节点ID（单次设置即可）
            SnowflakeIdGenerator.setWorkerId(1);
            // 2. 直接生成ID
            long detailId = SnowflakeIdGenerator.nextId();
            System.out.println("雪花id: " + id);
            costEstimationApprovalDetails.setId(detailId);
            costEstimationApprovalDetails.setApprovalId(approvalNo);
            costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
            costEstimationApprovalDetails.setCreateBy("admin");
            costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalDetails.setUpdateBy("admin");
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(costEstimationApprovalDetails.getProductId());
            String subject = costEstimationProduct.getSubject();
            //查询产品的审批人数
            List<CostEstimationApprovalDetailsFlow> flowList = new ArrayList<>();
            if(subject.equals("西巨")){
                int xjNum = costEstimationApprovalDetailsMapper.countNumber();
                for (int i = 0; i < xjNum; i++) {
                    CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                    // 可以设置一些基础属性，例如审批ID、创建时间等
                    long flowId = SnowflakeIdGenerator.nextId();
                    flow.setId(flowId);
                    flow.setCreateTime(DateUtils.getNowDate());
                    flow.setApprovalDetailsId(detailId);
                    flow.setCreateBy("admin");
                    flow.setUpdateBy("admin");
                    flow.setUpdateTime(DateUtils.getNowDate());
                    flowList.add(flow);
                }
                costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
            }else if(subject.equals("陕巨")){
                int sjNum = costEstimationApprovalDetailsMapper.countSJNumber();
                for (int i = 0; i < sjNum; i++) {
                    CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                    // 可以设置一些基础属性，例如审批ID、创建时间等
                    long flowId = SnowflakeIdGenerator.nextId();
                    flow.setId(flowId);
                    flow.setCreateTime(DateUtils.getNowDate());
                    flow.setApprovalDetailsId(detailId);
                    flow.setCreateBy("admin");
                    flow.setUpdateBy("admin");
                    flow.setUpdateTime(DateUtils.getNowDate());
                    flowList.add(flow);
                }
                costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
            }else {
                throw new RuntimeException("缺少产品主体，请联系技术人员");
            }

        }
        int i = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
        String userId = SecurityUtils.getUserId();
//        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        feishuApprovalService.submitCBApproval(sysUser.getFeishuUserId(),"测试");
        return i;
    }

    /**
     * 修改成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
        return costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
    }

    /**
     * 批量删除成本测算审批主
     * 
     * @param ids 需要删除的成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainByIds(Long[] ids)
    {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainByIds(ids);
    }

    /**
     * 删除成本测算审批主信息
     * 
     * @param id 成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainById(Long id)
    {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainById(id);
    }
}
