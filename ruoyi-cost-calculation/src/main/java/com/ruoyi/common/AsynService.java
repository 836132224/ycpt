package com.ruoyi.common;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.vo.SysUserDetails;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.service.impl.CostEstimationApprovalMainServiceImpl;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class AsynService {

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;


    @Autowired
    private CostEstimationApprovalMainMapper costEstimationApprovalMainMapper;



    @Async
    public void asyncSubmitApproval(String userId, String form, CostEstimationApprovalMain costEstimationApprovalMain) {
        try {
            JSONObject jsonObject = feishuApprovalService.submitCBApproval(userId, form);

            String instanceCode = jsonObject.getJSONObject("data").getString("instance_code");
            if (Objects.nonNull(instanceCode)) {
                List<CostEstimationProduct> costEstimationProductList = costEstimationApprovalMain.getCostEstimationProductList();
                for (int k = 0; k < costEstimationProductList.size(); k++) {
                    costEstimationProductList.get(k).setApproveStatus(1L);
                }
                costEstimationProductMapper.updateBatch(costEstimationProductList);
            } else {
                throw new RuntimeException("飞书审批提交失败，请联系财务信息部李旗！");
            }

            costEstimationApprovalMain.setApprovalId(instanceCode);
            JSONObject approvalStatus = feishuApprovalService.getApprovalStatus(instanceCode);
            costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
        } catch (Exception e) {
            log.error("异步提交审批失败", e);
        }
    }

}
