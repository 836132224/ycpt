package com.ruoyi.approval.main.service;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.dto.ApprovalRequestDto;
import com.ruoyi.approval.main.vo.ApprovalProcessVo;
import com.ruoyi.common.core.domain.BaseEntity;
import org.springframework.http.HttpMethod;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 成本测算审批主Service接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
public interface ICostEstimationApprovalMainService 
{
    /**
     * 查询成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id);

    /**
     * 查询成本测算审批主列表
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主集合
     */
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain);

    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainListNew(CostEstimationApprovalMain costEstimationApprovalMain);


    List<Map<String,Object>> selectCostEstimationApprovallistOfProduct(Map<String,Object> map);

    /**
     *
     * @param map
     * @return
     *
     */
    List<Map<String,Object>> selectCostEstimationApprovalcbReport(Map<String,Object> map);



    public JSONObject callFeishuApi(String url, HttpMethod method, Object requestBody, String accessToken);



    /**
     * 新增成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 提交成本测算审批
     * @param costEstimationApprovalMain
     * @return
     */
    public int submitCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 异步发送消息
     */
    public void sendRemindMessageAsync(String subject,String approvalNo);


    /**
     * 生成消息链接
     * @param approvalNo
     * @return
     */
    public String generateMsgUrl(String approvalNo);


    /**
     * 定时发送推送消息
     */
    public void sendMsgByTime();

    /**
     * 修改成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);


    public String generateFeishuOAuthUrl(String approvalNo);

    int resetPackDef2(Map<String,Object> map);
    /**
     * 批量删除成本测算审批主
     * 
     * @param ids 需要删除的成本测算审批主主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainByIds(Long[] ids);

    /**
     * 删除成本测算审批主信息
     * 
     * @param id 成本测算审批主主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainById(Long id);

    /**
     * 批量更新
     * @param costEstimationApprovalMainList
     * @return
     */
    int updateBatch(List<CostEstimationApprovalMain> costEstimationApprovalMainList);

    public void approveTask(@NotBlank String taskId, @NotBlank String operatorOpenId,
                            String approvalCode, String instanceCode );

    public void rejectTask(@NotBlank String taskId, @NotBlank String operatorOpenId,
                            String approvalCode, String instanceCode );


    ApprovalRequestDto selectApprovalParams(BaseEntity map);

    CostEstimationApprovalDetailsFlow approveTaskDetail(CostEstimationApprovalDetailsFlow costEstimationApprovalDetails);

    List<ApprovalProcessVo> getProcess(String instanceCode);

    int updateByInstanceCode(CostEstimationApprovalInstanceDetail instance);

    /**
     * 获取BIP计量单位字段
     * @return
     */
    List<Map<String, Object>> selectBipDW();

    CostEstimationApprovalMain selectByInstanceCode(String instanceCode);

    void sendMsgToKj(BaseEntity entity);

    CostEstimationApprovalMain getApprovalFlowDetail(String approvalNo);

    CostEstimationApprovalMain getApprovalDetail(String approvalNo);

    CostEstimationApprovalTask yumiApproval(CostEstimationApprovalMain costEstimationApprovalMain);

    CostEstimationApprovalTask zyxApproval(CostEstimationApprovalMain costEstimationApprovalMain);

    int batchUpate(CostEstimationApprovalMain costEstimationApprovalMain);

    void updateByApprovalId(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 获取首页数据
     */
    Map<String, Object> getIndexDetail();


    List<ApprovalProcessVo> getNewProgress(String instanceCode);

    String selectCostEstimationApprovalMainByApprovalNo(String approvalNo);

    int updateStatus(String approvalId, String status);

    List<CostEstimationApprovalMain> selectTodoList(CostEstimationApprovalMain costEstimationApprovalMain);

}
