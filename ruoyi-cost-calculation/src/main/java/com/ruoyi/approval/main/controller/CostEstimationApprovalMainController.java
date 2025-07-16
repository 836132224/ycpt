package com.ruoyi.approval.main.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.approval.flow.service.impl.CostEstimationApprovalDetailsFlowServiceImpl;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.dto.ApprovalRequestDto;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.approval.main.vo.ApprovalProcessVo;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.product.domain.CostEstimationProduct;
import org.checkerframework.checker.units.qual.A;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 成本测算审批主Controller
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/approval/main")
public class CostEstimationApprovalMainController extends BaseController
{
    @Autowired
    private ICostEstimationApprovalMainService costEstimationApprovalMainService;

    @Autowired
    private FeishuConfig config;

    @Autowired
    private ICostEstimationApprovalDetailsFlowService costEstimationApprovalDetailsFlowService;



    /**
     * 审批通过接口
     * @param dto 包含审批任务ID、操作人等信息
     */
    @PostMapping("/approve")
    @Anonymous
    public AjaxResult approve(@RequestBody ApprovalRequestDto dto) {
        try {
            costEstimationApprovalMainService.approveTask(dto.getTaskId(), dto.getOperatorOpenId(), dto.getApprovalCode(),
            dto.getInstanceCode());
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error("审批失败: " + e.getMessage());
        }
    }



    @PreAuthorize("@ss.hasPermi('approval:main:pass')")
    @PostMapping("/approvePass")
    //@Anonymous
    public AjaxResult approvePass(@RequestBody Map<String, String> map) {
        try {
            //置换成审批所需必要参数
            ApprovalRequestDto dto = costEstimationApprovalMainService.selectApprovalParams(map);
            if (dto == null) {
                return AjaxResult.error("审批参数错误");
            }
            dto.setApprovalCode(config.getApprovalCodeNew());
            costEstimationApprovalMainService.approveTask(dto.getTaskId(), dto.getOperatorOpenId(), dto.getApprovalCode(),
                    dto.getInstanceCode());

            //更新审批状态
            CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = new CostEstimationApprovalDetailsFlow();
            costEstimationApprovalDetailsFlow.setDef2(map.get("nodeId"));
            List<CostEstimationApprovalDetailsFlow> costEstimationApprovalDetailsFlows = costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
            for (CostEstimationApprovalDetailsFlow flow : costEstimationApprovalDetailsFlows) {
                // 1表示通过
                flow.setApprovalStatus(1L);
                costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(flow);
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error("审批失败: " + e.getMessage());
        }
    }




    @GetMapping("/getProcess")
    @Anonymous
    public AjaxResult getProcess(@RequestParam String instanceCode) {
        List<ApprovalProcessVo> process = costEstimationApprovalMainService.getProcess(instanceCode);
        // 使用 Java 8 Stream API 进行排序
        List<ApprovalProcessVo> sortedProcess = process.stream()
                .sorted(Comparator.comparingInt(ApprovalProcessVo::getNumber))
                .collect(Collectors.toList());
        return AjaxResult.success(sortedProcess);
    }


    @PostMapping("/approvalTask")
    @Anonymous
    public AjaxResult approvalTaskDetail(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        CostEstimationApprovalDetailsFlow detail = costEstimationApprovalMainService.approveTaskDetail(costEstimationApprovalDetailsFlow);
        return AjaxResult.success(detail);
    }


    /**
     * 查询成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        startPage();
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        return getDataTable(list);
    }

    /**
     * 导出成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:export')")
    @Log(title = "成本测算审批主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalMain costEstimationApprovalMain)
    {
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        ExcelUtil<CostEstimationApprovalMain> util = new ExcelUtil<CostEstimationApprovalMain>(CostEstimationApprovalMain.class);
        util.exportExcel(response, list, "成本测算审批主数据");
    }

    /**
     * 获取成本测算审批主详细信息
     */
//    @PreAuthorize("@ss.hasPermi('approval:main:query')")
    @GetMapping(value = "/details/{id}")
    @Anonymous
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainService.selectCostEstimationApprovalMainById(id);
        List<CostEstimationProduct> productList = costEstimationApprovalMain.getCostEstimationProductList();
        return success(productList);
    }

    /**
     * 新增成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:add')")
    @Log(title = "成本测算审批主", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain)
    {
        return toAjax(costEstimationApprovalMainService.insertCostEstimationApprovalMain(costEstimationApprovalMain));
    }

    /**
     * 修改成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:edit')")
    @Log(title = "成本测算审批主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain)
    {
        return toAjax(costEstimationApprovalMainService.updateCostEstimationApprovalMain(costEstimationApprovalMain));
    }



    @PutMapping("/editBatch")
    public AjaxResult editBatch(@RequestBody List<CostEstimationApprovalMain> costEstimationApprovalMainList)
    {
        int i = costEstimationApprovalMainService.updateBatch(costEstimationApprovalMainList);
        if(i == -1){
            return AjaxResult.error("撤销失败");
        }else {
            return AjaxResult.success("撤销成功",i);
        }
    }



    /**
     * 删除成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:remove')")
    @Log(title = "成本测算审批主", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationApprovalMainService.deleteCostEstimationApprovalMainByIds(ids));
    }


}
