package com.ruoyi.common;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.vo.SysUserDetails;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.approval.main.service.impl.CostEstimationApprovalMainServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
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

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private FeishuConfig feishuConfig;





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


    public void sendMsgToKj(String nickName, String submitTime, StringBuilder productNames,String approvalNo) {
        String url = generateMsgUrl(approvalNo);
        TextMessage textMessage = new TextMessage("98g632ed", "【" + nickName + "】"  +"提交了【"+ productNames
                + "】成本测算申请，各环节提交测算结果时间:【" + submitTime+"】之前,点击链接查看详情：" + url );

        materialArchiveService.sendMessage(textMessage);
    }


    public String generateMsgUrl(String approvalNo) {
        try {
            String userId = SecurityUtils.getUserId();
            SysUser user = sysUserMapper.selectUserById(userId);
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));
            String token = tokenService.createToken(loginUser);

            String appId = feishuConfig.getAppId();

            // 1. 首先构建基础的OAuth URL
            String baseOAuthUrl = String.format(
                    "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                    appId,
                    URLEncoder.encode(
                            String.format("https://yc.xajuzi.com/prod-api/approval/main/messageView",
                                    token),
                            "UTF-8"
                    )
//                    URLEncoder.encode(
//                            String.format("https://yc.xajuzi.com/prod-api/approval/main/messageView?token=%s",
//                                    token),
//                            "UTF-8"
//                    )
            );

            // 2. 使用applink包装OAuth URL
            String appLinkUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                    appId,
                    URLEncoder.encode(baseOAuthUrl, "UTF-8")
            );

            return appLinkUrl;
        } catch (Exception e) {
            log.error("生成飞书授权链接失败", e);
            return null;
        }
    }

    @Async
    public void sendMsgToKuaiJi(String nickName, String submitTime, StringBuilder productNames,List<String> roleKey) {
        if(roleKey.contains("cost_formula") || roleKey.contains("sj_cost_formula")){
            TextMessage textMessage = new TextMessage("98g632ed", "【" + nickName + "】"  +"提交了"+ productNames + "配方确认，各环节提交测算结果时间:" + submitTime+"之前");
            materialArchiveService.sendMessage(textMessage);
        }else if(roleKey.contains("in_pack_quotation") || roleKey.contains("sj_in_pack_quotation")){
            TextMessage textMessage = new TextMessage("98g632ed", "【" + nickName + "】"  +"提交了"+ productNames + "内包材报价，各环节提交测算结果时间:" + submitTime+"之前");
            materialArchiveService.sendMessage(textMessage);
        }else if(roleKey.contains("out_pack_quotation") || roleKey.contains("sj_out_pack_quotation")){
            TextMessage textMessage = new TextMessage("98g632ed", "【" + nickName + "】"  +"提交了"+ productNames + "外包材报价，各环节提交测算结果时间:" + submitTime+"之前");
            materialArchiveService.sendMessage(textMessage);
        }else if(roleKey.contains("sj_cost_production_hours") || roleKey.contains("cost_production_hours")){
            TextMessage textMessage = new TextMessage("98g632ed", "【" + nickName + "】"  +"提交了"+ productNames + "生产工时上报，各环节提交测算结果时间:" + submitTime+"之前");
            materialArchiveService.sendMessage(textMessage);
        }

    }

    public void sendSubmitMsg(String nickName, String submitTime, StringBuilder productNames, String role, String approvalNo) {
        String msg = "【" + nickName + "】"+"在"+submitTime+ "时提交了【"+ productNames
                + "】的"+role+",点击链接查看详情：" + generateMsgUrl(approvalNo);
        TextMessage textMessage = new TextMessage("98g632ed", msg);
        materialArchiveService.sendMessage(textMessage);
    }

    /**
     * 异步提交永霞审批
     * @param userId
     * @param form
     * @param costEstimationApprovalMain
     */
    @Async
    public void asyncYxSubmitApproval(String userId, String form, CostEstimationApprovalMain costEstimationApprovalMain) {
        try {
            JSONObject jsonObject = feishuApprovalService.submitYxApproval(userId, form);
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
            costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
        } catch (Exception e) {
            log.error("异步提交审批失败", e);
        }
    }
}
