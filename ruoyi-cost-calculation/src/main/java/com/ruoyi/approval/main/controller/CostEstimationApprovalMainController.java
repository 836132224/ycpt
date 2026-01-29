package com.ruoyi.approval.main.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.dto.ApprovalRequestDto;
import com.ruoyi.approval.main.dto.ReportCbDto;
import com.ruoyi.approval.main.dto.ReportCbYgDto;
import com.ruoyi.approval.main.dto.ReportPackQuoteDto;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.approval.main.vo.ApprovalProcessVo;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.service.ICostEstimationProductService;
import com.ruoyi.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 成本测算主表controller
 *
 * @author 李旗
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/approval/main")
@Slf4j
public class CostEstimationApprovalMainController extends BaseController {

    @Autowired
    private ICostEstimationApprovalMainService costEstimationApprovalMainService;

    @Autowired
    private FeishuConfig config;

    @Autowired
    private ICostEstimationApprovalDetailsFlowService costEstimationApprovalDetailsFlowService;

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private ICostEstimationProductService costEstimationProductService;

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService detailsService;

    @Autowired
    private RedisCache redisCache;

    @Value("${app.prefix-url}")
    private String prefixUrl;
    /**
     * 获取首页数据详情
     */
    @GetMapping("/getIndexDetail")
    public AjaxResult getIndexDetail() {
        Map<String, Object> indexDetail = costEstimationApprovalMainService.getIndexDetail();
        return AjaxResult.success(indexDetail);
    }


    @GetMapping("/test")
    @Anonymous
    public AjaxResult test(String openId) {
        SysUser sysUser = sysUserService.selectRoles(openId);
        List<SysRole> roles = sysUser.getRoles();
        List<String> roleKeyList = new ArrayList<>();
        for (SysRole role : roles) {
            String roleKey = role.getRoleKey();
            String[] roleKeys = roleKey.split(",");
            for (String key : roleKeys) {
                roleKeyList.add(key);
            }
        }
        if (roleKeyList.contains("yumi,product_leader")) {
            log.info("包含yumi,product_leader");
        } else {
            log.info("不包含yumi,product_leader");
        }

        System.out.println(roleKeyList.contains("financialanalysismanager"));
        return AjaxResult.success(sysUser);
    }


    @GetMapping("/watchView")
    @Anonymous
    public String handleFeishuCallback(@RequestParam("code") String code,
                                       @RequestParam(defaultValue = "approvalNo",required = false) String approvalNo,
                                       @RequestParam(required = false) String apRprovalNo,
                                       HttpServletResponse response) throws IOException {
         approvalNo = StringUtils.isNotEmpty(approvalNo) ? approvalNo : apRprovalNo;

        // 1. 禁用浏览器缓存
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try {
            // 1. 使用 code 获取 access_token
            String tenantAccessToken = feishuAuthService.getAccessToken(code);

            // 2. 使用 access_token 获取当前用户 openId
            UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
            String openId = userInfo.getOpen_id();
            log.info("用户openId: {}", openId);

            // 3. 查询用户信息
//            SysUser user = sysUserService.selectUserByFeishuUserId(openId);
            SysUser user = sysUserService.selectRoles(openId);
            log.info("用户信息：{}", user);
            List<SysRole> roles = user.getRoles();
            log.info("角色集合：{}", roles);
            List<String> roleKeys = new ArrayList<>();
            for (SysRole role : roles) {
                String roleKey = role.getRoleKey();
                String[] spitRoleKeys = roleKey.split(",");
                for (String key : spitRoleKeys) {
                    roleKeys.add(key);
                }
            }
            log.info("角色Key：{}", roleKeys);
            LoginUser loginUser = new LoginUser();
            if (Objects.nonNull(user)) {
                // 4. 将token返回给前端
                loginUser.setUser(user);
                loginUser.setDeptId(user.getDeptId());
                loginUser.setUserId(user.getUserId());
                loginUser.setPermissions(permissionService.getMenuPermission(user));
            }
            String userName = user.getUserName();
            log.info("用户名: {}", userName);
            if (roleKeys.contains("yumi") || roleKeys.contains("product_leader") || roleKeys.contains("admin")) {
                // 4. 构建重定向URL（双层编码确保飞书URL安全）
                String targetUrl = String.format(
                        "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                        URLEncoder.encode(
                                String.format(
                                        "https://yc.xajuzi.com/cost/apportion-item/apportion/%s",
                                        approvalNo
                                ),
                                StandardCharsets.UTF_8.toString()
                        )
                );
                log.debug("准备重定向到: {}", targetUrl);
                response.sendRedirect(targetUrl);
            }
            else if (roleKeys.contains("financialanalysismanager")) {
                log.info("财务分析主管");
                //根据审批编号查询审批主数据
                String approvalCode = costEstimationApprovalMainService.selectCostEstimationApprovalMainByApprovalNo(approvalNo);
                // 财务分析主管跳转结果测算页面
                if (config.getApprovalCodeNew().equals(approvalCode) ) {
                    // 4. 构建重定向URL（双层编码确保飞书URL安全）
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/resultprice?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                } else {
                    // 4. 构建重定向URL（双层编码确保飞书URL安全）
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/apportion-item/apportion/%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    log.debug("准备重定向到: {}", targetUrl);
                    response.sendRedirect(targetUrl);
                }
            }
            else if(roleKeys.contains("cost_financial_manager") || roleKeys.contains("cost_financial_cfo")){
                //根据审批编号查询审批主数据
                String approvalCode = costEstimationApprovalMainService.selectCostEstimationApprovalMainByApprovalNo(approvalNo);
                if (config.getApprovalCodeNew().equals(approvalCode) ){
                    log.info("CFO、财务管理部经理");
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/resultprice?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }else{
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    //测算基本信息页面
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/calculation?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
            }
            else {
                String roleKey = roleKeys.get(0);
                //配方确认
                if (roleKey.equals("cost_formula") || roleKey.equals("sj_cost_formula")) {
                    //配方确认页面
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/formula?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
                else if (roleKey.equals("cost_production_hours") || roleKey.equals("sj_cost_production_hours")) {
                    //生产工时上报
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/productionHours?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
                else if (roleKey.equals("sj_in_pack_quotation") || roleKey.equals("in_pack_quotation")) {
                    //内包材审批
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/inpackprice?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
                else if (roleKey.equals("cost_out_pack_quotation") || roleKey.equals("sj_cost_out_pack_quotation")) {
                    //外包材审批
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/outpackprice?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
                else {
                    //其他人员跳转测算基本信息页面
                    String targetUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                            URLEncoder.encode(
                                    //测算基本信息页面
                                    String.format(
                                            "https://yc.xajuzi.com/cost/costoldVersion/calculation?approvalNo=%s",
                                            approvalNo
                                    ),
                                    StandardCharsets.UTF_8.toString()
                            )
                    );
                    response.sendRedirect(targetUrl);
                }
            }

//            String targetUrl = String.format("https://pricetest.xajuzi.com/index?token=%s", encodedToken);
            // 5. 执行重定向
            return "success";
        } catch (Exception e) {
            log.error("处理飞书回调失败", e);
            response.sendRedirect("/error");
        }
        return "fail";
    }


    @GetMapping("/messageView")
    @Anonymous
    public String jumpMessageView(@RequestParam("code") String code,
                                  HttpServletResponse response) throws IOException {
        // 1. 禁用浏览器缓存
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try {
            // 1. 使用 code 获取 access_token
            String tenantAccessToken = feishuAuthService.getAccessToken(code);
            log.info("tenantAccessToken: {}", tenantAccessToken);
            // 2. 使用 access_token 获取当前用户 openId
            UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
            String openId = userInfo.getOpen_id();
            log.info("用户openId: {}", openId);

            // 3. 查询用户信息
            SysUser user = sysUserService.selectUserByFeishuUserId(openId);
            LoginUser loginUser = new LoginUser();
            if (Objects.nonNull(user)) {
                // 4. 将token返回给前端
                loginUser.setUser(user);
                loginUser.setDeptId(user.getDeptId());
                loginUser.setUserId(user.getUserId());
                loginUser.setPermissions(permissionService.getMenuPermission(user));
            }
            log.info("登录用户信息：{}", user);
            String token = tokenService.createToken(loginUser);
            String url = "";
            List<String> roleKeys = sysUserService.selectRoleKeyByUserId(user.getUserId());
            log.debug("用户角色权限：{}", roleKeys);
            if (roleKeys.contains("sj_cost_formula") || roleKeys.contains("cost_formula")) {
                url = "https://yc.xajuzi.com/cost/formula";
            } else if (roleKeys.contains("sj_in_pack_quotation") || roleKeys.contains("in_pack_quotation")) {
                url = "https://yc.xajuzi.com/cost/inpackprice";
            } else if (roleKeys.contains("sj_out_pack_quotation") || roleKeys.contains("out_pack_quotation")) {
                url = "https://yc.xajuzi.com/cost/outpackprice";
            } else if (roleKeys.contains("sj_cost_production_hours") || roleKeys.contains("cost_production_hours")) {
                url = "https://yc.xajuzi.com/cost/productionHours";
            } else {
                url = "https://yc.xajuzi.com/index";
            }
            log.info("跳转地址：{}", url);
            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8.toString());
            // 4. 构建重定向URL（双层编码确保飞书URL安全）
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                    URLEncoder.encode(
                            url,
                            StandardCharsets.UTF_8.toString()
                    )
            );
            // 5. 执行重定向
            log.debug("准备重定向到: {}", targetUrl);
            response.sendRedirect(targetUrl);
            return "success";
        } catch (Exception e) {
            log.error("处理飞书回调失败", e);
            response.sendRedirect("/error");
        }
        return "fail";
    }


    @GetMapping("/openPc")
    @Anonymous
    public String openPc(@RequestParam("approvalNo") String approvalNo,
                         HttpServletResponse response) throws IOException {

        // 禁用浏览器缓存
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 1. 使用 code 获取 access_token
        /*String tenantAccessToken = feishuAuthService.getAccessToken(code);
        log.info("tenantAccessToken: {}", tenantAccessToken);
        // 2. 使用 access_token 获取当前用户 openId
        UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
        String openId = userInfo.getOpen_id();
        log.info("用户openId: {}", openId);

        // 3. 查询用户信息
        SysUser user = sysUserService.selectUserByFeishuUserId(openId);
        LoginUser loginUser = new LoginUser();
        if (Objects.nonNull(user)) {
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));
        }

        log.info("登录用户信息：{}", user);
        // 4. 将token返回给前端
        String token = tokenService.createToken(loginUser);
        redisCache.setCacheObject("feishu_auth",token);*/
        try {
            // 构建重定向URL（双层编码确保飞书URL安全）
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=" + config.getAppId() + "&url=%s",
                    URLEncoder.encode(
                            String.format(
                                    prefixUrl + "cost/approval-item/approval/%s",
                                    approvalNo
                            ),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            // 5. 执行重定向
            log.debug("准备重定向到: {}", targetUrl);
            response.sendRedirect(targetUrl);
            return "success";
        } catch (Exception e) {
            log.error("处理飞书回调失败", e);
            response.sendRedirect("/error");
        }
        return "fail";
    }

    /**
     * 审批通过接口
     *
     * @param dto 包含审批任务ID、操作人等信息
     */
    @PostMapping("/approve")
    public AjaxResult approve(@RequestBody ApprovalRequestDto dto) {
        try {
            costEstimationApprovalMainService.approveTask(dto.getTaskId(), dto.getOperatorOpenId(), dto.getApprovalCode(),
                    dto.getInstanceCode());
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error("审批失败: " + e.getMessage());
        }
    }

    /**
     * 审批提交接口
     *
     * @param entity
     * @return
     */
    @PreAuthorize("@ss.hasPermi('approval:main:pass')")
    @PostMapping("/approvePass")
    @RepeatSubmit(interval = 2000, message = "请求过于频繁,请勿重复提交")
    public AjaxResult approvePass(@RequestBody BaseEntity entity) {
        try {
            // 1. 置换成审批所需必要参数
            ApprovalRequestDto dto = costEstimationApprovalMainService.selectApprovalParams(entity);
            if (dto == null) {
                return AjaxResult.error("审批参数错误");
            }

            // 2. 更新审批状态 (核心业务逻辑)
            List<CostEstimationApprovalDetailsFlow> costEstimationApprovalDetailsFlows =
                    costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowListFor1(entity);

            log.info("查询到 {} 条审批详情记录需要更新状态", costEstimationApprovalDetailsFlows.size());
            int updatedCount = 0;
            for (CostEstimationApprovalDetailsFlow flow : costEstimationApprovalDetailsFlows) {
                // 1表示通过
                flow.setApprovalStatus(1L);
                log.debug("准备更新flow字段值: {}", flow);
                int result = costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(flow);
                if (result > 0) {
                    updatedCount++;
                }
                log.debug("更新审批详情状态:id={}, result={}", flow.getId(), result);
            }
            log.info("成功更新 {} 条审批详情记录状态", updatedCount);

            costEstimationApprovalMainService.sendMsgToKj(entity);

            CostEstimationApprovalMain costEstimationApprovalMain = new CostEstimationApprovalMain();
            costEstimationApprovalMain.setApprovalId(entity.getParams().get("instanceCode").toString());
            costEstimationApprovalMain.getParams().put("useDataScope", "false");
            List<CostEstimationApprovalMain> costEstimationApprovalMains =
                    costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
            log.info("查询到 {} 条主审批记录需要更新状态", costEstimationApprovalMains.size());
            int mainUpdatedCount = 0;
            for (CostEstimationApprovalMain main : costEstimationApprovalMains) {
                //更新主表状态
                //审批进行中
                main.setDef5("1");
                int result = costEstimationApprovalMainService.updateCostEstimationApprovalMain(main);
                if (result > 0) {
                    mainUpdatedCount++;
                }
                log.debug("更新主审批状态:id={}, result={}", main.getId(), result);
            }
            log.info("成功更新 {} 条主审批记录状态", mainUpdatedCount);

            // 3. 异步调用飞书审批接口 (非核心业务逻辑)
            //    即使这一步失败，也不会影响上面已经完成的业务逻辑
            asyncApproveTask(dto);

            return AjaxResult.success("审批处理成功，业务状态已更新");
        } catch (Exception e) {
            // 主业务逻辑发生异常时才返回错误
            log.error("审批处理失败", e);
            return AjaxResult.error("审批处理失败: " + e.getMessage());
        }
    }

    /**
     * 异步调用飞书审批接口
     * @param dto 审批参数
     */
    @Async
    public void asyncApproveTask(ApprovalRequestDto dto) {
        try {
            dto.setApprovalCode(config.getApprovalCodeNew());
            costEstimationApprovalMainService.approveTask(
                    dto.getTaskId(),
                    dto.getOperatorOpenId(),
                    dto.getApprovalCode(),
                    dto.getInstanceCode()
            );
            log.info("飞书审批调用成功: taskId={}", dto.getTaskId());
        } catch (Exception e) {
            // 记录日志，但不抛出异常，避免影响主流程
            log.error("调用飞书审批接口失败: taskId={}, errorMessage={}", dto.getTaskId(), e.getMessage(), e);
            // 可以考虑在这里增加重试机制或者发送告警通知
        }
    }


    @GetMapping("/resetPackDef2")
    public AjaxResult resetPackDef2(@RequestParam Map<String, Object> params) {
        costEstimationApprovalMainService.resetPackDef2(params);
        return AjaxResult.success();
    }


    @PostMapping("/yumiApproval")
    public AjaxResult yumiApproval(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain) {
        if (Objects.isNull(costEstimationApprovalMain)) {
            return AjaxResult.error("审批参数不能为空");
        }
        costEstimationApprovalMain.setApprovalCode(config.getApprovalCodeNew());

        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalMainService.yumiApproval(costEstimationApprovalMain);
        String taskId = costEstimationApprovalTask.getTaskId();
        String openId = costEstimationApprovalTask.getOpenId();
        String approvalCodeNew = config.getApprovalCodeNew();
        String instanceCode = costEstimationApprovalTask.getInstanceCode();
        int result = costEstimationApprovalMainService.batchUpate(costEstimationApprovalMain);

        //标记审批状态为yumi通过
        costEstimationApprovalMain.setDef2("1");
        costEstimationApprovalMainService.updateByApprovalId(costEstimationApprovalMain);

        costEstimationApprovalMainService.approveTask(taskId, openId, approvalCodeNew, instanceCode);
        return AjaxResult.success();
    }


    @PostMapping("/zyxApproval")
    public AjaxResult zyxApproval(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain) {
        if (Objects.isNull(costEstimationApprovalMain)) {
            return AjaxResult.error("审批参数不能为空");
        }
        String type = costEstimationApprovalMain.getType();
        if (StringUtils.isEmpty(type)) {
            return AjaxResult.error("请选择同意或拒绝");
        }

        costEstimationApprovalMain.setApprovalCode(config.getApprovalCodeNewCB());
        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalMainService.zyxApproval(costEstimationApprovalMain);
        String taskId = costEstimationApprovalTask.getTaskId();
        String openId = costEstimationApprovalTask.getOpenId();
        String approvalCodeNew = config.getApprovalCodeNewCB();
        String instanceCode = costEstimationApprovalTask.getInstanceCode();
        String status = costEstimationApprovalTask.getStatus();
        if (!"PENDING".equals(status)) {
            throw new RuntimeException("此流程已提交，无需重复审批");
        }
        // type为0时，调用审批通过接口
        if ("0".equals(type)) {
            costEstimationApprovalMainService.approveTask(taskId, openId, approvalCodeNew, instanceCode);
            costEstimationApprovalMain.setApprovalStatus("1");
            int updateResult = costEstimationProductService.updateProductStatus(costEstimationApprovalMain);
            if (updateResult > 0) {
                return AjaxResult.success();
            } else {
                return AjaxResult.error("审批失败,请联系财务信息部李旗");
            }
            // type为1时，调用审批拒绝接口
        } else if ("1".equals(type)) {
            costEstimationApprovalMainService.rejectTask(taskId, openId, approvalCodeNew, instanceCode);
            costEstimationApprovalMain.setApprovalStatus("2");
            int updateResult = costEstimationProductService.updateProductStatus(costEstimationApprovalMain);
            if (updateResult > 0) {
                return AjaxResult.success();
            } else {
                return AjaxResult.error("审批失败,请联系财务信息部李旗");
            }
        } else {
            return AjaxResult.error("请选择同意或拒绝");
        }


    }


    /**
     * 根据审批实例编号查询进度条
     *
     * @param instanceCode
     * @return
     */
    @GetMapping("/getProcess")
    public AjaxResult getProcess(String instanceCode) {
        if (StringUtils.isEmpty(instanceCode)) {
            return AjaxResult.error("请输入审批实例编号");
        }
        CostEstimationApprovalInstanceDetail detail = detailsService.selectApprovalData(instanceCode);
        String approvalCode = detail.getApprovalCode();
        if (config.getApprovalCodeNew().equals(approvalCode)) {
            List<ApprovalProcessVo> process = costEstimationApprovalMainService.getProcess(instanceCode);
            // 使用 Java 8 Stream API 进行排序
            List<ApprovalProcessVo> sortedProcess = process.stream()
                    .sorted(Comparator.comparingInt(ApprovalProcessVo::getNumber))
                    .collect(Collectors.toList());
            return AjaxResult.success(sortedProcess);
        } else {
            List<ApprovalProcessVo> process = costEstimationApprovalMainService.getNewProgress(instanceCode);
            return AjaxResult.success(process);
        }


    }

    @PostMapping("/approvalTask")
    @Anonymous
    public AjaxResult approvalTaskDetail(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow) {
        CostEstimationApprovalDetailsFlow detail = costEstimationApprovalMainService.approveTaskDetail(costEstimationApprovalDetailsFlow);
        return AjaxResult.success(detail);
    }

    /**
     * 会计提交接口
     *
     * @param main 审批编号
     */
    @PostMapping("/kjSubmit")
    @Anonymous
    public AjaxResult kjSubmit(@RequestBody CostEstimationApprovalMain main) {
        String approvalNo = main.getApprovalNo();
        String url = costEstimationApprovalMainService.generateFeishuOAuthUrl(approvalNo);
        TextMessage message = new TextMessage("27agc1f9", "赵永霞小伙伴，您收到了一条刘欢提交的成本测算结果通知，审批编号：" + approvalNo + ",点击链接进行跳转" + url);
        materialArchiveService.sendMessage(message);
        return AjaxResult.success(message);
    }

    /**
     * 查询成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalMain costEstimationApprovalMain) {
        startPage();
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        return getDataTable(list);
    }

    /**
     * 查询成本测算审批主列表新版
     */
    @GetMapping("/newList")
    public TableDataInfo newList(CostEstimationApprovalMain costEstimationApprovalMain) {
        startPage();
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainListNew(costEstimationApprovalMain);
        return getDataTable(list);
    }

    /**
     * 代办列表
     */
    @GetMapping("/todoList")
    public AjaxResult todoList(CostEstimationApprovalMain costEstimationApprovalMain) {
        return success(costEstimationApprovalMainService.selectTodoList(costEstimationApprovalMain));
    }


    @PreAuthorize("@ss.hasPermi('approval:main:listOfProduct')")
    @GetMapping("/listOfProduct")
    public TableDataInfo listOfProduct(@RequestParam Map<String, Object> map) {
        startPage();
        log.info("listOfProduct:{}", map);
        List<Map<String, Object>> list = costEstimationApprovalMainService.selectCostEstimationApprovallistOfProduct(map);

        return getDataTable(list);
    }

    /**
     * 包材报价统计报表下载导出
     *
     * @param map
     * @return
     */

    @PreAuthorize("@ss.hasPermi('approval:main:listOfProduct')")
    @PostMapping("/listOfProductDown")
    public void listOfProductDown(@RequestParam Map<String, Object> map, HttpServletResponse response) {

        log.info("listOfProductDown:{}", map);
        // 1. 将Map转换为JSON字符串
        List<Map<String, Object>> list = costEstimationApprovalMainService.selectCostEstimationApprovallistOfProduct(map);
        // 2. 使用JSON.toJSONString将目标DTO列表转换为JSON字符串
        String jsonString = JSON.toJSONString(list);
        // 3. 反序列化为目标DTO列表
        List<ReportPackQuoteDto> targetList = JSON.parseObject(jsonString, new TypeReference<List<ReportPackQuoteDto>>() {
        });
        // 4. 使用ExcelUtil导出数据
        ExcelUtil<ReportPackQuoteDto> util = new ExcelUtil<ReportPackQuoteDto>(ReportPackQuoteDto.class);
        util.exportExcel(response, targetList, "下载数据");
    }


    @PreAuthorize("@ss.hasPermi('approval:main:cbReport')")
    @GetMapping("/cbReport")
    public TableDataInfo cbReport(@RequestParam Map<String, Object> map) {

        log.info("cbReport:{}", map);
        List<Map<String, Object>> list = costEstimationApprovalMainService.selectCostEstimationApprovalcbReport(map);
        return getDataTable(list);
    }


    @PreAuthorize("@ss.hasPermi('approval:main:cbReport')")
    @PostMapping("/cbReportDown")
    public void cbReportDown(@RequestParam Map<String, Object> map, HttpServletResponse response) {
        log.info("cbReport:{}", map);
        map.put("noPage", true);

        // 1. 将Map转换为JSON字符串
        List<Map<String, Object>> list = costEstimationApprovalMainService.selectCostEstimationApprovalcbReport(map);
        // 2. 使用JSON.toJSONString将目标DTO列表转换为JSON字符串
        String jsonString = JSON.toJSONString(list);
        // 3. 反序列化为目标DTO列表
        if ("0".equals(map.get("scene"))) {
            List<ReportCbYgDto> targetList = JSON.parseObject(jsonString, new TypeReference<List<ReportCbYgDto>>() {
            });
            //使用ExcelUtil导出数据
            ExcelUtil<ReportCbYgDto> util = new ExcelUtil<>(ReportCbYgDto.class);
            util.exportExcel(response, targetList, "下载数据");
        } else {
            List<ReportCbDto> targetList = JSON.parseObject(jsonString, new TypeReference<List<ReportCbDto>>() {
            });
            //使用ExcelUtil导出数据
            ExcelUtil<ReportCbDto> util = new ExcelUtil<ReportCbDto>(ReportCbDto.class);
            util.exportExcel(response, targetList, "下载数据");
        }
    }


    /**
     * 查询BIP计量单位数据
     *
     * @return
     */
    @GetMapping("/getBipDW")
    @Anonymous
    public AjaxResult getBipDW(String name) {
        List<Map<String, Object>> list = costEstimationApprovalMainService.selectBipDW(name);
        return AjaxResult.success(list);
    }


    /**
     * 导出成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:export')")
    @Log(title = "成本测算审批主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalMain costEstimationApprovalMain) {
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        ExcelUtil<CostEstimationApprovalMain> util = new ExcelUtil<CostEstimationApprovalMain>(CostEstimationApprovalMain.class);
        util.exportExcel(response, list, "成本测算审批主数据");
    }

    /**
     * 获取审批详情信息
     * <p>根据审批实例ID查询完整的审批详情，包括主数据、流程状态、产品信息以及当前用户的审批权限</p>
     *
     * @param approvalNo 审批实例编号（必填）
     * @return AjaxResult 包含审批详情数据的响应结果
     *         - 成功：返回包含审批详情数据的成功响应
     *         - 失败：返回错误信息
     *
     * @apiNote 该方法主要用于前端审批页面展示，包含：
     *          1. 审批主数据信息
     *          2. 审批流程状态和当前任务信息
     *          3. 关联的产品信息列表
     *          4. 当前用户的审批权限标识
     *
     * @throws RuntimeException 当审批ID为空或审批数据不存在时抛出异常
     */
    @GetMapping(value = "/flowable/getApprovalDetail")
    public AjaxResult getApprovalFlowableDetail(String approvalNo) {
        // 参数校验
        if (StringUtils.isEmpty(approvalNo)) {
            log.error("获取审批详情失败：审批编号不能为空");
            return AjaxResult.error("审批编号不能为空");
        }
        try {
            log.info("开始查询审批详情，审批编号: {}", approvalNo);
            CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainService.getApprovalFlowDetail(approvalNo);
            log.info("查询审批详情成功，审批编号: {}", approvalNo);
            return AjaxResult.success(costEstimationApprovalMain);
        } catch (Exception e) {
            log.error("查询审批详情异常，审批编号: {}", approvalNo, e);
            return AjaxResult.error("查询审批详情失败: " + e.getMessage());
        }
    }


    @GetMapping(value = "/getApprovalDetail")
    public AjaxResult getApprovalDetail(String approvalId) {
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainService.getApprovalDetail(approvalId);
        return AjaxResult.success(costEstimationApprovalMain);



    }






    /**
     * 获取成本测算审批主详细信息
     */
//    @PreAuthorize("@ss.hasPermi('approval:main:query')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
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
    @RepeatSubmit(interval = 2000, message = "请求过于频繁,请勿重复提交")
    public AjaxResult add(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain) {
        return toAjax(costEstimationApprovalMainService.submitCostEstimationApprovalMain(costEstimationApprovalMain));
    }

    /**
     * 修改成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:edit')")
    @Log(title = "成本测算审批主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain) {
        return toAjax(costEstimationApprovalMainService.updateCostEstimationApprovalMain(costEstimationApprovalMain));
    }


    @PutMapping("/editBatch")
    public AjaxResult editBatch(@RequestBody List<CostEstimationApprovalMain> costEstimationApprovalMainList) {
        int i = costEstimationApprovalMainService.updateBatch(costEstimationApprovalMainList);
        if (i == -1) {
            return AjaxResult.error("撤销失败");
        } else {
            return AjaxResult.success("撤销成功", i);
        }
    }

    @PutMapping("/updateStatus")
    @Log(title = "根据流程ID修改流程状态", businessType = BusinessType.UPDATE)
    public AjaxResult updateStatus(@RequestBody CostEstimationApprovalMain main) {
        return toAjax(costEstimationApprovalMainService.updateStatus(main));
    }

    @PostMapping("/sendMsg")
    @Anonymous
    public AjaxResult sendMsg() {
        costEstimationApprovalMainService.sendMsgByTime();
        return AjaxResult.success("发送成功");
    }


    /**
     * 删除成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:remove')")
    @Log(title = "成本测算审批主", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(costEstimationApprovalMainService.deleteCostEstimationApprovalMainByIds(ids));
    }


}
