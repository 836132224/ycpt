package com.ruoyi.flowable.controller;


import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.service.IWfProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

/**
 * 工作流流程管理
 *
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/workflow/process")
public class WfProcessController extends BaseController {

    private final IWfProcessService processService;

    /**
     *
     * 查询可发起流程列表
     *
     */
    @GetMapping(value = "/list")
    @PreAuthorize("@ss.hasPermi('workflow:process:startList')")
    public TableDataInfo startProcessList(ProcessQuery processQuery) {
        List<WfDefinitionVo> list = processService.selectPageStartProcessList(processQuery);
        return getDataTable(list);
    }



     /**
     * 获取待办列表
     */
     //@PreAuthorize("@ss.hasPermi('workflow:process:todoList')")
     @GetMapping(value = "/todoList")
     public TableDataInfo todoProcessList(ProcessQuery processQuery) {
         // 记录日志
         log.info("开始查询待办流程列表，参数：{}", processQuery);
         try {
             // 执行查询
             List<WfTaskVo> wfTaskVos = processService.selectPageTodoProcessList(processQuery);
             // 记录日志
             log.info("查询待办流程列表成功，结果数量：{}", wfTaskVos.size());
             // 返回分页数据
             return getDataTable(wfTaskVos);
         } catch (Exception e) {
             // 记录错误日志
             log.error("查询待办流程列表失败", e);
             // 返回空分页结果或抛出异常（根据业务需求决定）
             return getDataTable(Collections.emptyList());

         }
     }


//
//    /**
//     * 我拥有的流程
//     */
//    @PreAuthorize("@ss.hasPermi(workflow:process:ownList)")
//    @GetMapping(value = "/ownList")
//    public TableDataInfo<WfTaskVo> ownProcessList(ProcessQuery processQuery, PageQuery pageQuery) {
//        return processService.selectPageOwnProcessList(processQuery, pageQuery);
//    }
//

//
//    /**
//     * 获取待签列表
//     *
//     * @param processQuery 流程业务对象
//     * @param pageQuery 分页参数
//     */
//    @PreAuthorize("@ss.hasPermi(workflow:process:claimList)")
//    @GetMapping(value = "/claimList")
//    public TableDataInfo<WfTaskVo> claimProcessList(ProcessQuery processQuery, PageQuery pageQuery) {
//        return processService.selectPageClaimProcessList(processQuery, pageQuery);
//    }
//
//    /**
//     * 获取已办列表
//     *
//     * @param pageQuery 分页参数
//     */
//    @PreAuthorize("@ss.hasPermi(workflow:process:finishedList)")
//    @GetMapping(value = "/finishedList")
//    public TableDataInfo<WfTaskVo> finishedProcessList(ProcessQuery processQuery, PageQuery pageQuery) {
//        return processService.selectPageFinishedProcessList(processQuery, pageQuery);
//    }
//
//    /**
//     * 获取抄送列表
//     *
//     * @param copyBo 流程抄送对象
//     * @param pageQuery 分页参数
//     */
//    @PreAuthorize("@ss.hasPermi(workflow:process:copyList)")
//    @GetMapping(value = "/copyList")
//    public TableDataInfo<WfCopyVo> copyProcessList(WfCopyBo copyBo, PageQuery pageQuery) {
//        copyBo.setUserId(getUserId());
//        return copyService.selectPageList(copyBo, pageQuery);
//    }


}
