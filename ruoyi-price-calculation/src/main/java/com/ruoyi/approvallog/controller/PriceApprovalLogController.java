package com.ruoyi.approvallog.controller;

import java.util.List;
import java.util.Objects;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.approvallog.service.IPriceApprovalLogService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 流程审批日志Controller
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@RestController
@RequestMapping("/system/log")
public class PriceApprovalLogController extends BaseController
{
    @Autowired
    private IPriceApprovalLogService priceApprovalLogService;

    /**
     * 查询流程审批日志列表
     */
    @PreAuthorize("@ss.hasPermi('system:log:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceApprovalLog priceApprovalLog)
    {
        startPage();
        List<PriceApprovalLog> list = priceApprovalLogService.selectPriceApprovalLogList(priceApprovalLog);
        return getDataTable(list);
    }

    /**
     * 导出流程审批日志列表
     */
    @PreAuthorize("@ss.hasPermi('system:log:export')")
    @Log(title = "流程审批日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceApprovalLog priceApprovalLog)
    {
        List<PriceApprovalLog> list = priceApprovalLogService.selectPriceApprovalLogList(priceApprovalLog);
        ExcelUtil<PriceApprovalLog> util = new ExcelUtil<PriceApprovalLog>(PriceApprovalLog.class);
        util.exportExcel(response, list, "流程审批日志数据");
    }

    /**
     * 获取流程审批日志详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:log:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceApprovalLogService.selectPriceApprovalLogById(id));
    }

    /**
     * 新增流程审批日志
     */
//    @PreAuthorize("@ss.hasPermi('system:log:add')")
    @Log(title = "流程审批日志", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceApprovalLog priceApprovalLog)
    {
        priceApprovalLog.setUserId(SecurityUtils.getUserId());
        priceApprovalLog.setCreateBy(SecurityUtils.getUsername());
        return toAjax(priceApprovalLogService.insertPriceApprovalLog(priceApprovalLog));
    }

    /**
     * 修改流程审批日志
     */
    @PreAuthorize("@ss.hasPermi('system:log:edit')")
    @Log(title = "流程审批日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceApprovalLog priceApprovalLog)
    {
        return toAjax(priceApprovalLogService.updatePriceApprovalLog(priceApprovalLog));
    }

    /**
     * 删除流程审批日志
     */
    @PreAuthorize("@ss.hasPermi('system:log:remove')")
    @Log(title = "流程审批日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceApprovalLogService.deletePriceApprovalLogByIds(ids));
    }




    @PostMapping("/detailApprovalTask")
    public AjaxResult detailApprovalTask(@RequestBody PriceApprovalLog priceApprovalLog){
        if (Objects.isNull(priceApprovalLog.getApprovalId())){
            return error("审批实例code为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getApprovalNo())){
            return error("审批编号为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getTaskId())){
            return error("审批任务id为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getDetailIdList())){
            return error("合同价格明细表id为空，请联系财务信息部李旗！");
        }
        return priceApprovalLogService.detailApprovalTask(priceApprovalLog);
    }

    @PostMapping("/rejectApprovalTask")
    public AjaxResult rejectApprovalTask(@RequestBody PriceApprovalLog priceApprovalLog){
        if (Objects.isNull(priceApprovalLog.getApprovalId())){
            return error("审批实例code为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getApprovalNo())){
            return error("审批编号为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getTaskId())){
            return error("审批任务id为空，请联系财务信息部李旗！");
        }else if (Objects.isNull(priceApprovalLog.getDetailIdList())){
            return error("合同价格明细数据为空，请联系财务信息部李旗！");
        }
        return priceApprovalLogService.rejectApprovalTask(priceApprovalLog);
    }


    /**
     * 获取审批结果、意见及意见汇总
     * @param detailId
     * @return
     */
    @GetMapping("/getApprovalComment")
    @Anonymous
    public AjaxResult getApprovalComment(String detailId){
        PriceContractApplicationSon priceApprovalLogs =  priceApprovalLogService.getApprovalComment(detailId);
        return AjaxResult.success(priceApprovalLogs);
    }
}
