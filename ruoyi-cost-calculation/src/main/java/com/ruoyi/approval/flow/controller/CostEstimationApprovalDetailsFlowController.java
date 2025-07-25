package com.ruoyi.approval.flow.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.feishu.service.FeishuApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 人员确认Controller
 *
 * @author 殷瑜泰
 * @date 2025-07-03
 */
@RestController
@RequestMapping("/cost/flow")
public class CostEstimationApprovalDetailsFlowController extends BaseController {
    @Autowired
    private ICostEstimationApprovalDetailsFlowService costEstimationApprovalDetailsFlowService;

    @Autowired
    private FeishuApprovalService approvalService;

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService costEstimationApprovalInstanceDetailsService;



    @PostMapping("/submit")
    @Anonymous
    public AjaxResult submitApproval() {

        String feishuUserId = "37gadf6e";

        JSONArray formData = new JSONArray();

        JSONObject typeObject = new JSONObject();
        typeObject.put("id", "widget17516075573900001");
        typeObject.put("name", "产品名称");
        typeObject.put("type", "input");
        typeObject.put("value", "测试");
        formData.add(typeObject);

        String form = JSONArray.toJSONString(formData);

        // 提交审批
        JSONObject jsonObject = approvalService.submitCBApproval(feishuUserId, form);

        return AjaxResult.success("提交成功，请前往飞书审批流程查看详情", jsonObject);
    }

    @PostMapping("/cancel")
    @Anonymous
    public AjaxResult cancelApproval(@RequestBody Map<String, String> request) {
        String approvalCode = request.get("approvalCode");
        String instanceCode = request.get("instanceCode");
        String userId = request.get("userId");

        if (approvalCode == null || instanceCode == null || userId == null) {
            return AjaxResult.error("参数不能为空");
        }

        boolean result = approvalService.cancelApprovalInstance(approvalCode, instanceCode, userId);

        if (result) {
            return AjaxResult.success("审批撤回成功");
        } else {
            return AjaxResult.error("审批撤回失败");
        }
    }

    @PostMapping("/backApproval")
    public AjaxResult backApproval(String instanceId) {
        CostEstimationApprovalInstanceDetail detail = costEstimationApprovalInstanceDetailsService.selectApprovalData(instanceId);
        //获取要退回人的taskId和OpenId
        return AjaxResult.success();
    }

    @GetMapping("/getApprovalData")
    @Anonymous
    public AjaxResult getApprovalData(String instanceId) {
        Map<String, Object> approvalInstance = approvalService.getApprovalInstance(instanceId);
        return AjaxResult.success(approvalInstance);
    }

    @PostMapping("/searchApprovals")
    @Anonymous
    public AjaxResult searchApprovals(@RequestParam String approvalCode) {
        JSONObject result = approvalService.searchApprovalInstancesByCode(approvalCode);
        JSONArray jsonArray = result.getJSONObject("data").getJSONArray("instance_list");
        return AjaxResult.success(result);
    }


    @PostMapping("/searchDetail")
    @Anonymous
    public AjaxResult searchDetail(@RequestParam String approvalCode) {
        JSONObject result = approvalService.searchDetail(approvalCode);
        return AjaxResult.success(result);
    }


    /**
     * 查询人员确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        startPage();
        List<CostEstimationApprovalDetailsFlow> list = costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
        return getDataTable(list);
    }


    //@PreAuthorize("@ss.hasPermi('cost:flow:list')")
    @GetMapping("/getUserApprovalInfo")
    public AjaxResult getUserApprovalInfo() {
        Map<String, Object> result = new HashMap<>();
        result.put("ing", "0");
        result.put("done", "0");
        List<Map<String, String>> list = costEstimationApprovalDetailsFlowService
                .selectApprovalCountByLoginName(SecurityUtils.getUsername());

        for (Map<String, String> map : list) {
            String status = String.valueOf(map.get("approval_status")) ;
            String num = String.valueOf(map.get("num"));
            switch (status) {
                case "0":
                    result.put("ing", num);
                    break;
                case "1":
                    result.put("done", num);
                    break;
                default:
                    break;
            }
        }
        return AjaxResult.success(result);
    }


    /**
     * 导出人员确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:export')")
    @Log(title = "人员确认", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        List<CostEstimationApprovalDetailsFlow> list = costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
        ExcelUtil<CostEstimationApprovalDetailsFlow> util = new ExcelUtil<CostEstimationApprovalDetailsFlow>(CostEstimationApprovalDetailsFlow.class);
        util.exportExcel(response, list, "人员确认数据");
    }

    /**
     * 获取人员确认详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowById(id));
    }

    /**
     * 新增人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:add')")
    @Log(title = "人员确认", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        return toAjax(costEstimationApprovalDetailsFlowService.insertCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow));
    }

    /**
     * 修改人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:edit')")
    @Log(title = "人员确认", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        return toAjax(costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow));
    }

    /**
     * 删除人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:remove')")
    @Log(title = "人员确认", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(costEstimationApprovalDetailsFlowService.deleteCostEstimationApprovalDetailsFlowByIds(ids));
    }
}
