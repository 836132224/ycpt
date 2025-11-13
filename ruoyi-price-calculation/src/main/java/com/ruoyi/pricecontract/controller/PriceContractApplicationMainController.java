package com.ruoyi.pricecontract.controller;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approvallog.service.IPriceApprovalLogService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.dto.PriceContractApplicationExportDTO;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import com.ruoyi.pricecontractfreegift.service.IPriceContractFreeGiftService;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractgrandson.service.IPriceContractApplicationGrandsonService;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;
import com.ruoyi.pricegrossprotect.service.IPriceGrossprotectPercentMappingService;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysDictTypeService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.untils.SequenceGenerator;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.ruoyi.framework.datasource.DynamicDataSourceContextHolder.log;

/**
 * 合同价格申请主表Controller
 *
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@RestController
@RequestMapping("/pricecontract/main")
public class PriceContractApplicationMainController extends BaseController {
    @Autowired
    private IPriceContractApplicationMainService priceContractApplicationMainService;

    @Autowired
    private IPriceContractApplicationMainFileService priceContractApplicationMainFileService;

    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    @Autowired
    private IPriceContractApplicationGrandsonService priceContractApplicationGrandsonService;

    @Autowired
    private IPriceControlRuleService priceControlRuleService;

    @Autowired
    private IPriceContractFreeGiftService priceContractFreeGiftService;

    @Autowired
    private FeishuApprovalService feishuApprovalService;


    @Autowired
    private SequenceGenerator sequenceGenerator;

    @Autowired
    private ISysDictTypeService sysDictTypeService;

    @Autowired
    private ISysDictDataService sysDictDataService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private CalculationServiceUtils calculationServiceUtils;

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private MaterialArchiveMapper materialArchiveMapper;

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private IPriceApprovalLogService priceApprovalLogService;

    @Autowired
    private IPriceGrossprotectPercentMappingService priceGrossprotectPercentMappingService;

    @Autowired
    private FeishuConfig feishuConfig;


    @GetMapping("/watchView")
    @Anonymous
    public void handleFeishuCallback(@RequestParam("applicationMainId") String applicationMainId,
                                     @RequestParam("code") String code,
                                     HttpServletResponse response) throws IOException {
        try {
            // 1. 使用 code 获取 access_token
            String tenantAccessToken = feishuAuthService.getAccessToken(code);

            // 2. 使用 access_token 获取当前用户 openId
            UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
            String openId = userInfo.getOpen_id();

            // 3. 查询用户信息
            SysUser user = sysUserService.selectUserByFeishuUserId(openId);
            LoginUser loginUser = new LoginUser();
            if (Objects.nonNull(user)) {
                // 4. 将token返回给前端
                loginUser.setUser(user);
                loginUser.setDeptId(user.getDeptId());
                loginUser.setUserId(user.getUserId());
                loginUser.setPermissions(permissionService.getMenuPermission(user));
                SysUser u = loginUser.getUser();
                System.out.println("登录用户信息：" + u);
            }
            String token = tokenService.createToken(loginUser);

            // 对每个参数单独编码
            String id = URLEncoder.encode(applicationMainId, StandardCharsets.UTF_8.toString());

            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8.toString());
//            String targetUrl = String.format(
//                    "https://yc.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
//                    encodedMechanismId, encodedActiveType, encodedToken
//            );
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format("https://yc.xajuzi.com/pricecontract/mechanism-item/mechanism/%s",
                                    id),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            System.out.println("飞书回调处理成功，跳转到飞书审批详情页：" + targetUrl);
            // 6. 重定向到飞书审批详情页
            response.sendRedirect(targetUrl);
        } catch (Exception e) {
            log.error("处理飞书回调失败", e);
            response.sendRedirect("/error");
        }
    }


    /**
     * 查询合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain) {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserService.selectUserById(userId);
        String openId = sysUser.getFeishuUserId();

        startPage();
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);

        if (list.isEmpty()) {
            return getDataTable(list);
        }

        // 批量获取所有需要的数据
        List<Long> mainIds = list.stream()
                .map(PriceContractApplicationMain::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 批量获取所有审批实例编号
        List<String> instanceCodes = list.stream()
                .map(PriceContractApplicationMain::getDef1)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询审批任务信息（非管理员用户）
        Map<String, List<CostEstimationApprovalTaskDto>> taskMap = new HashMap<>();
        if (!SecurityUtils.isAdmin(userId) && !instanceCodes.isEmpty()) {
            for (String instanceCode : instanceCodes) {
                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(instanceCode);
                taskMap.put(instanceCode, taskList);
            }
        }

        // 批量查询附件信息
        Map<Long, List<PriceContractApplicationMainFile>> fileMap = new HashMap<>();
        if (!mainIds.isEmpty()) {
            PriceContractApplicationMainFile fileQuery = new PriceContractApplicationMainFile();
            List<PriceContractApplicationMainFile> allFiles = priceContractApplicationMainFileService
                    .selectPriceContractApplicationMainFileList(fileQuery);

            fileMap = allFiles.stream()
                    .filter(file -> file.getContractApplicationMainId() != null)
                    .collect(Collectors.groupingBy(PriceContractApplicationMainFile::getContractApplicationMainId));
        }

        // 批量查询子表数据
        Map<Long, List<PriceContractApplicationSon>> sonMap = new HashMap<>();
        if (!mainIds.isEmpty()) {
            PriceContractApplicationSon sonQuery = new PriceContractApplicationSon();
            List<PriceContractApplicationSon> allSons = priceContractApplicationSonService
                    .selectPriceContractApplicationSonList(sonQuery);

            sonMap = allSons.stream()
                    .filter(son -> son.getContractApplicationMainId() != null)
                    .collect(Collectors.groupingBy(PriceContractApplicationSon::getContractApplicationMainId));
        }

        // 批量获取子表ID列表用于后续查询
        List<Long> sonIds = sonMap.values().stream()
                .flatMap(List::stream)
                .map(PriceContractApplicationSon::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 批量查询审批意见
        Map<Long, PriceContractApplicationSon> approvalCommentMap = new HashMap<>();
        if (!sonIds.isEmpty()) {
            for (Long sonId : sonIds) {
                try {
                    PriceContractApplicationSon approvalComment = priceApprovalLogService
                            .getApprovalComment(String.valueOf(sonId));
                    approvalCommentMap.put(sonId, approvalComment);
                } catch (Exception e) {
                    log.warn("获取审批意见失败，sonId: {}", sonId, e);
                }
            }
        }

        // 批量查询孙表数据
        Map<Long, List<PriceContractApplicationGrandson>> grandsonMap = new HashMap<>();
        Map<Long, List<PriceContractApplicationGrandson>> giftMap = new HashMap<>();
        if (!sonIds.isEmpty()) {
            PriceContractApplicationGrandson grandsonQuery = new PriceContractApplicationGrandson();
            List<PriceContractApplicationGrandson> allGrandsons = priceContractApplicationGrandsonService
                    .selectPriceContractApplicationGrandsonList(grandsonQuery);

            // 按sonId分组主商品
            grandsonMap = allGrandsons.stream()
                    .filter(g -> g.getSonId() != null && Objects.equals(g.getParentId(), 0L))
                    .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getSonId));

            // 按parentId分组赠品/货返品
            giftMap = allGrandsons.stream()
                    .filter(g -> g.getParentId() != null && !Objects.equals(g.getParentId(), 0L))
                    .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getParentId));
        }

        // 处理主表数据
        for (PriceContractApplicationMain main : list) {
            // 处理审批任务逻辑
            if (!SecurityUtils.isAdmin(userId)) {
                String instanceCode = main.getDef1();
                List<CostEstimationApprovalTaskDto> taskList = taskMap.getOrDefault(instanceCode, Collections.emptyList());
                boolean hasPendingTask = false;
                String taskId = null;

                if (!taskList.isEmpty()) {
                    for (CostEstimationApprovalTaskDto taskDto : taskList) {
                        if (openId.equals(taskDto.getOpenId()) && "PENDING".equals(taskDto.getStatus())) {
                            hasPendingTask = true;
                            taskId = taskDto.getTaskId();
                            break;
                        }
                    }
                }

                main.setDef2(hasPendingTask ? "1" : "0");
                main.setDef3(taskId);
            } else {
                main.setDef2("0");
            }

            // 填充附件信息
            List<PriceContractApplicationMainFile> files = fileMap.getOrDefault(main.getId(), Collections.emptyList());
            main.setPriceContractApplicationMainFiles(files);

            // 填充子表数据
            List<PriceContractApplicationSon> sons = sonMap.getOrDefault(main.getId(), Collections.emptyList());

            // 填充子表的详细信息
            for (PriceContractApplicationSon son : sons) {
                Long sonId = son.getId();
                if (sonId == null) continue;

                // 填充审批意见
                PriceContractApplicationSon approvalComment = approvalCommentMap.get(sonId);
                if (approvalComment != null) {
                    son.setPriceApprovalLog(approvalComment.getPriceApprovalLog());
                    son.setCommentList(approvalComment.getCommentList());
                    son.setPriceApprovalLogs(approvalComment.getPriceApprovalLogs());
                    son.setFlag(approvalComment.getFlag());
                }

                // 填充商品明细
                List<PriceContractApplicationGrandson> grandsons = grandsonMap.getOrDefault(sonId, Collections.emptyList());

                // 填充每个主商品的赠品/货返品信息
                for (PriceContractApplicationGrandson grandson : grandsons) {
                    List<PriceContractApplicationGrandson> gifts = giftMap.getOrDefault(grandson.getId(), Collections.emptyList());
                    grandson.setPriceContractApplicationGrandsons(gifts);
                }

                son.setPriceContractApplicationGrandsons(grandsons);
            }

            // 对子项按照flag进行排序：flag为1的放前面，为0的放后面
            if (!sons.isEmpty()) {
                sons.sort((son1, son2) -> {
                    String flag1 = son1.getFlag() != null ? son1.getFlag() : "0";
                    String flag2 = son2.getFlag() != null ? son2.getFlag() : "0";
                    // flag为1的排在前面（降序），为0的排在后面
                    return flag2.compareTo(flag1);
                });
            }

            main.setPriceContractApplicationSons(sons);
        }

        return getDataTable(list);
    }


//    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
//    @GetMapping("/list")
//    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain) {
//        String userId = SecurityUtils.getUserId();
//        SysUser sysUser = sysUserService.selectUserById(userId);
//        String openId = sysUser.getFeishuUserId();
//
//        startPage();
//        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
//        for (PriceContractApplicationMain main : list) {
//            if (!SecurityUtils.isAdmin(userId)) {
//                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(main.getDef1());
//                if (taskList != null && taskList.size() > 0) {
//                    for (int i = 0; i < taskList.size(); i++) {
//                        CostEstimationApprovalTaskDto costEstimationApprovalTaskDto = taskList.get(i);
//                        String taskDtoOpenId = costEstimationApprovalTaskDto.getOpenId();
//                        // 如果当前用户的openId等于任务节点的openId并且任务节点状态为PENDING，则设置def2为1
//                        if (taskDtoOpenId.equals(openId) && costEstimationApprovalTaskDto.getStatus().equals("PENDING")) {
//                            main.setDef2("1");
//                            main.setDef3(costEstimationApprovalTaskDto.getTaskId());
//                            break;
//                        } else {
//                            main.setDef2("0");
//                        }
//                    }
//                } else {
//                    main.setDef2("0");
//                }
//            }
//            // 填充附件信息
//            PriceContractApplicationMainFile priceContractApplicationMainFile = new PriceContractApplicationMainFile();
//            priceContractApplicationMainFile.setContractApplicationMainId(main.getId());
//            main.setPriceContractApplicationMainFiles(priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile));
//
//            // 查询子表数据
//            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
//            priceContractApplicationSon.setContractApplicationMainId(main.getId());
//            List<PriceContractApplicationSon> priceContractApplicationSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
//
//            // 填充子表的商品明细信息
//            for (PriceContractApplicationSon son : priceContractApplicationSons) {
//                PriceContractApplicationSon approvalComment = priceApprovalLogService.getApprovalComment(String.valueOf(son.getId()));
//                // 查询主商品明细
//                PriceContractApplicationGrandson priceContractApplicationGrandson = new PriceContractApplicationGrandson();
//                priceContractApplicationGrandson.setSonId(son.getId());
//                priceContractApplicationGrandson.setParentId(0L);
//                List<PriceContractApplicationGrandson> grandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
//                // 填充每个主商品的赠品/货返品信息
//                for (PriceContractApplicationGrandson grandson : grandsons) {
//                    PriceContractApplicationGrandson giftQuery = new PriceContractApplicationGrandson();
//                    giftQuery.setParentId(grandson.getId());
//                    List<PriceContractApplicationGrandson> gifts = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(giftQuery);
//                    grandson.setPriceContractApplicationGrandsons(gifts);
//                }
//                PriceApprovalLog priceApprovalLog = approvalComment.getPriceApprovalLog();
//                List<String> commentList = approvalComment.getCommentList();
//                //获取机制审批意见集合
//                List<PriceApprovalLog> priceApprovalLogs = approvalComment.getPriceApprovalLogs();
//                son.setPriceApprovalLog(priceApprovalLog);
//                son.setCommentList(commentList);
//                son.setPriceContractApplicationGrandsons(grandsons);
//                son.setPriceApprovalLogs(priceApprovalLogs);
//                son.setFlag(approvalComment.getFlag());
//            }
//
//            // 【新增】对子项按照flag进行排序：flag为1的放前面，为0的放后面
//            if (priceContractApplicationSons != null && !priceContractApplicationSons.isEmpty()) {
//                priceContractApplicationSons.sort((son1, son2) -> {
//                    String flag1 = son1.getFlag() != null ? son1.getFlag() : "0";
//                    String flag2 = son2.getFlag() != null ? son2.getFlag() : "0";
//                    // flag为1的排在前面（降序），为0的排在后面
//                    return flag2.compareTo(flag1);
//                });
//            }
//
//            main.setPriceContractApplicationSons(priceContractApplicationSons);
//        }
//        return getDataTable(list);
//    }


//    @GetMapping("/sonList")
//    public TableDataInfo list(PriceContractApplicationGrandson priceContractApplicationGrandson) {
//        String userId = SecurityUtils.getUserId();
//        SysUser sysUser = sysUserService.selectUserById(userId);
//        String openId = sysUser.getFeishuUserId();
//        startPage();
//        List<PriceContractApplicationGrandson> grandsonList = priceContractApplicationGrandsonService.selectdetailList(priceContractApplicationGrandson);
//        for (int i = 0; i < grandsonList.size(); i++) {
//            PriceContractApplicationGrandson grandson = grandsonList.get(i);
//            Long sonId = grandson.getSonId();
//            //根据id查询所有孙表数据并过滤出所有主品的名称
//            PriceContractApplicationGrandson sunzi = new PriceContractApplicationGrandson();
//            sunzi.setSonId(sonId);
//            sunzi.setProductNature("1");
//            List<PriceContractApplicationGrandson> grandList = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(sunzi);
//
//            // 获取所有主品名称并用&连接
//            StringBuffer productNames = new StringBuffer();
//            if (grandList != null && !grandList.isEmpty()) {
//                for (int j = 0; j < grandList.size(); j++) {
//                    PriceContractApplicationGrandson grandsons = grandList.get(j);
//                    if (!SecurityUtils.isAdmin(userId)) {
//                        List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(grandsons.getMainDef1());
//                        if (taskList != null && taskList.size() > 0) {
//                            for (int k = 0; k < taskList.size(); k++) {
//                                CostEstimationApprovalTaskDto costEstimationApprovalTaskDto = taskList.get(k);
//                                String taskDtoOpenId = costEstimationApprovalTaskDto.getOpenId();
//                                // 如果当前用户的openId等于任务节点的openId并且任务节点状态为PENDING，则设置def2为1
//                                if (taskDtoOpenId.equals(openId) && costEstimationApprovalTaskDto.getStatus().equals("PENDING")) {
//                                    grandson.setMainDef2("1");
//                                    grandson.setMainDef3(costEstimationApprovalTaskDto.getTaskId());
//                                    break;
//                                } else {
//                                    grandson.setMainDef2("0");
//                                }
//                            }
//                        } else {
//                            grandson.setMainDef2("0");
//                        }
//                    }
//                    // 只处理主品（productNature为"1"表示主品）
//                    if ("1".equals(grandsons.getProductNature())) {
//                        if (productNames.length() > 0) {
//                            productNames.append("&");
//                        }
//                        productNames.append(grandsons.getProductName());
//                    }
//                }
//                String mainProductNames = productNames.toString();
//                grandson.setDef1(mainProductNames);
//            }
//        }
//
//        return getDataTable(grandsonList);
//    }

    @GetMapping("/sonList")
    public TableDataInfo list(PriceContractApplicationGrandson queryParam) {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserService.selectUserById(userId);
        String openId = sysUser.getFeishuUserId();
        boolean isAdmin = SecurityUtils.isAdmin(userId);

        startPage(); // 如果分页是在数据库层面执行的，需要保留

        // 1. 查询主要的孙表数据列表 (基础数据)
        List<PriceContractApplicationGrandson> grandsonList = priceContractApplicationGrandsonService.selectdetailList(queryParam);

        if (grandsonList.isEmpty()) {
            return getDataTable(grandsonList);
        }

        // 2. 批量收集关联查询所需的关键ID
        // 收集所有 sonId 用于查询主品列表
        Set<Long> sonIds = grandsonList.stream()
                .map(PriceContractApplicationGrandson::getSonId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 收集所有需要检查审批任务的 instanceCode (假设 grandson.getMainDef1() 存储的是 instanceCode)
        Set<String> instanceCodesForApprovalCheck = new HashSet<>();
        if (!isAdmin) {
            instanceCodesForApprovalCheck = grandsonList.stream()
                    // 注意：这里用的是 grandson.getMainDef1()，它来自孙表数据，
                    // 但逻辑上似乎应该用 grandson.getMainId() 对应的主表的 def1 字段。
                    // 这里按原代码逻辑处理，但可能需要确认数据模型。
                    // 如果 grandson.getMainDef1() 是审批实例码，则此逻辑正确。
                    .map(PriceContractApplicationGrandson::getMainDef1)
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.toSet());
        }

        // 3. 批量查询关联数据
        // a. 批量查询所有相关的主品 (productNature = "1")
        Map<Long, List<PriceContractApplicationGrandson>> mainProductsBySonId = new HashMap<>();
        if (!sonIds.isEmpty()) {
            // 假设 Service 和 Mapper 已支持根据 sonId 列表和 productNature 批量查询
            // 示例方法签名: List<PriceContractApplicationGrandson> selectBySonIdsAndNature(@Param("sonIds") List<Long> sonIds, @Param("productNature") String productNature);
            List<PriceContractApplicationGrandson> allMainProducts = priceContractApplicationGrandsonService
                    .selectBySonIdsAndNature(new ArrayList<>(sonIds), "1");

            // 按 sonId 分组
            mainProductsBySonId = allMainProducts.stream()
                    .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getSonId));
        }

        // b. 批量查询审批任务信息 (非管理员)
        Map<String, List<CostEstimationApprovalTaskDto>> tasksByInstanceCode = new HashMap<>();
        if (!isAdmin && !instanceCodesForApprovalCheck.isEmpty()) {
            // 假设 selectInstanceDetail 本身不支持批量，这里仍需循环调用
            // 如果 Feishu API 或 Service 支持批量查询，则应优化此处
            for (String instanceCode : instanceCodesForApprovalCheck) {
                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(instanceCode);
                tasksByInstanceCode.put(instanceCode, taskList);
            }
        }

        // 4. 在内存中处理数据，填充到 grandsonList
        for (PriceContractApplicationGrandson grandson : grandsonList) {
            Long currentSonId = grandson.getSonId();
            String currentInstanceCode = grandson.getMainDef1(); // 假设存储的是 instanceCode

            // a. 处理审批任务逻辑 (非管理员)
            // 注意：这里的逻辑依赖于 grandson.getMainDef1() 是否正确地存储了审批实例码。
            // 如果不是，需要通过 grandson.getMainId() 查询主表获取 def1(instanceCode)。
            if (!isAdmin && StringUtils.isNotEmpty(currentInstanceCode)) {
                List<CostEstimationApprovalTaskDto> taskList = tasksByInstanceCode.getOrDefault(currentInstanceCode, Collections.emptyList());
                boolean hasPendingTask = false;
                String taskIdForPending = null;

                // 在当前 grandson 对应的审批任务中查找是否有待处理的
                for (CostEstimationApprovalTaskDto taskDto : taskList) {
                    if (openId.equals(taskDto.getOpenId()) && "PENDING".equals(taskDto.getStatus())) {
                        hasPendingTask = true;
                        taskIdForPending = taskDto.getTaskId();
                        break; // 找到即可退出循环
                    }
                }

                grandson.setMainDef2(hasPendingTask ? "1" : "0");
                grandson.setMainDef3(taskIdForPending); // 如果没有待处理，taskId 为 null 或 ""
            } else {
                grandson.setMainDef2("0"); // 管理员或无 instanceCode 时不显示待办
            }

            // b. 处理主品名称拼接逻辑
            List<PriceContractApplicationGrandson> mainProductsForCurrentSon = mainProductsBySonId.getOrDefault(currentSonId, Collections.emptyList());

            // 使用 Java Stream 和 Collectors.joining 优化字符串拼接
            String mainProductNames = mainProductsForCurrentSon.stream()
                    .map(PriceContractApplicationGrandson::getProductName)
                    .filter(Objects::nonNull) // 防止 productName 为 null
                    .collect(Collectors.joining("&"));

            grandson.setDef1(mainProductNames); // 设置拼接后的主品名称
        }

        return getDataTable(grandsonList);
    }


    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationGrandson priceContractApplicationGrandson){
        // startPage();
        List<PriceContractApplicationGrandson> grandsonList = priceContractApplicationGrandsonService.selectdetailList(priceContractApplicationGrandson);
        for (int i = 0; i < grandsonList.size(); i++) {
            PriceContractApplicationGrandson grandson = grandsonList.get(i);
            Long sonId = grandson.getSonId();
            //根据id查询所有孙表数据并过滤出所有主品的名称
            PriceContractApplicationGrandson sunzi = new PriceContractApplicationGrandson();
            sunzi.setSonId(sonId);
            sunzi.setProductNature("1");
            List<PriceContractApplicationGrandson> grandList = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(sunzi);

            // 获取所有主品名称并用&连接
            StringBuffer productNames = new StringBuffer();
            if (grandList != null && !grandList.isEmpty()) {
                for (int j = 0; j < grandList.size(); j++) {
                    PriceContractApplicationGrandson grandsons = grandList.get(j);
                    // 只处理主品（productNature为"1"表示主品）
                    if ("1".equals(grandsons.getProductNature())) {
                        if (productNames.length() > 0) {
                            productNames.append("&");
                        }
                        productNames.append(grandsons.getProductName());
                    }
                }
                String mainProductNames = productNames.toString();
                grandson.setActivityName(mainProductNames);
            }
        }

        ExcelUtil<PriceContractApplicationGrandson> util = new ExcelUtil<PriceContractApplicationGrandson>(PriceContractApplicationGrandson.class);
        util.exportExcel(response, grandsonList, "合同价格申请主表数据");
    }

    /**
     * 导出合同价格申请主表列表
     */
//    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
//    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, PriceContractApplicationMain priceContractApplicationMain)
//    {
//        String userId = SecurityUtils.getUserId();
//        SysUser sysUser = sysUserService.selectUserById(userId);
//        String openId = sysUser.getFeishuUserId();
//
//        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
//        for (PriceContractApplicationMain main : list) {
//            if (!SecurityUtils.isAdmin(userId)){
//                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(main.getDef1());
//                if (taskList != null && taskList.size() > 0){
//                    for (int i = 0; i < taskList.size(); i++) {
//                        CostEstimationApprovalTaskDto costEstimationApprovalTaskDto = taskList.get(i);
//                        String taskDtoOpenId = costEstimationApprovalTaskDto.getOpenId();
//                        // 如果当前用户的openId等于任务节点的openId并且任务节点状态为PENDING，则设置def2为1
//                        if (taskDtoOpenId.equals(openId) && costEstimationApprovalTaskDto.getStatus().equals("PENDING")){
//                            main.setDef2("1");
//                            main.setDef3(costEstimationApprovalTaskDto.getTaskId());
//                            break;
//                        }else {
//                            main.setDef2("0");
//                        }
//                    }
//                }else {
//                    main.setDef2("0");
//                }
//            }
//            // 填充附件信息
//            PriceContractApplicationMainFile priceContractApplicationMainFile = new PriceContractApplicationMainFile();
//            priceContractApplicationMainFile.setContractApplicationMainId(main.getId());
//            main.setPriceContractApplicationMainFiles(priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile));
//
//            // 查询子表数据
//            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
//            priceContractApplicationSon.setContractApplicationMainId(main.getId());
//            List<PriceContractApplicationSon> priceContractApplicationSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
//
//            // 填充子表的商品明细信息
//            for (PriceContractApplicationSon son : priceContractApplicationSons) {
//                PriceContractApplicationSon approvalComment = priceApprovalLogService.getApprovalComment(String.valueOf(son.getId()));
//                // 查询主商品明细
//                PriceContractApplicationGrandson priceContractApplicationGrandson = new PriceContractApplicationGrandson();
//                priceContractApplicationGrandson.setSonId(son.getId());
//                priceContractApplicationGrandson.setParentId(0L);
//                List<PriceContractApplicationGrandson> grandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
//                // 填充每个主商品的赠品/货返品信息
//                for (PriceContractApplicationGrandson grandson : grandsons) {
//                    PriceContractApplicationGrandson giftQuery = new PriceContractApplicationGrandson();
//                    giftQuery.setParentId(grandson.getId());
//                    List<PriceContractApplicationGrandson> gifts = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(giftQuery);
//                    grandson.setPriceContractApplicationGrandsons(gifts);
//                }
//                PriceApprovalLog priceApprovalLog = approvalComment.getPriceApprovalLog();
//                List<String> commentList = approvalComment.getCommentList();
//                son.setPriceApprovalLog(priceApprovalLog);
//                son.setCommentList(commentList);
//                son.setPriceContractApplicationGrandsons(grandsons);
//            }
//            main.setPriceContractApplicationSons(priceContractApplicationSons);
//        }
//
//        ExcelUtil<PriceContractApplicationMain> util = new ExcelUtil<PriceContractApplicationMain>(PriceContractApplicationMain.class);
//        util.exportExcel(response, list, "合同价格申请主表数据");
//    }
//    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
//    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, PriceContractApplicationMain priceContractApplicationMain) {
//        // 复用列表查询逻辑，确保筛选条件完全一致
//        String userId = SecurityUtils.getUserId();
//        SysUser sysUser = sysUserService.selectUserById(userId);
//        String openId = sysUser.getFeishuUserId();
//
//        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
//        List<PriceContractApplicationExportDTO> exportList = new ArrayList<>();
//
//        for (PriceContractApplicationMain main : list) {
//            if (!SecurityUtils.isAdmin(userId)) {
//                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(main.getDef1());
//                if (taskList != null && taskList.size() > 0) {
//                    for (int i = 0; i < taskList.size(); i++) {
//                        CostEstimationApprovalTaskDto costEstimationApprovalTaskDto = taskList.get(i);
//                        String taskDtoOpenId = costEstimationApprovalTaskDto.getOpenId();
//                        // 如果当前用户的openId等于任务节点的openId并且任务节点状态为PENDING，则设置def2为1
//                        if (taskDtoOpenId.equals(openId) && costEstimationApprovalTaskDto.getStatus().equals("PENDING")) {
//                            main.setDef2("1");
//                            main.setDef3(costEstimationApprovalTaskDto.getTaskId());
//                            break;
//                        } else {
//                            main.setDef2("0");
//                        }
//                    }
//                } else {
//                    main.setDef2("0");
//                }
//            }
//            // 填充附件信息
//            PriceContractApplicationMainFile priceContractApplicationMainFile = new PriceContractApplicationMainFile();
//            priceContractApplicationMainFile.setContractApplicationMainId(main.getId());
//            main.setPriceContractApplicationMainFiles(priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile));
//
//            // 查询子表数据
//            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
//            priceContractApplicationSon.setContractApplicationMainId(main.getId());
//            List<PriceContractApplicationSon> priceContractApplicationSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
//
//            // 填充子表的商品明细信息
//            for (PriceContractApplicationSon son : priceContractApplicationSons) {
//                try {
//                    PriceContractApplicationSon approvalComment = priceApprovalLogService.getApprovalComment(String.valueOf(son.getId()));
//                    if (approvalComment != null) {
//                        PriceApprovalLog priceApprovalLog = approvalComment.getPriceApprovalLog();
//                        List<String> commentList = approvalComment.getCommentList();
//                        son.setPriceApprovalLog(priceApprovalLog);
//                        son.setCommentList(commentList);
//                    }
//                } catch (Exception e) {
//                    log.warn("获取审批意见失败，sonId: {}", son.getId(), e);
//                }
//
//                // 查询主商品明细
//                PriceContractApplicationGrandson priceContractApplicationGrandson = new PriceContractApplicationGrandson();
//                priceContractApplicationGrandson.setSonId(son.getId());
//                priceContractApplicationGrandson.setParentId(0L);
//                List<PriceContractApplicationGrandson> grandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
//
//                // 填充每个主商品的赠品/货返品信息
//                for (PriceContractApplicationGrandson grandson : grandsons) {
//                    PriceContractApplicationGrandson giftQuery = new PriceContractApplicationGrandson();
//                    giftQuery.setParentId(grandson.getId());
//                    List<PriceContractApplicationGrandson> gifts = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(giftQuery);
//                    grandson.setPriceContractApplicationGrandsons(gifts);
//                }
//
//                son.setPriceContractApplicationGrandsons(grandsons);
//            }
//            main.setPriceContractApplicationSons(priceContractApplicationSons);
//
//            // 使用完整填充后的数据进行导出
//            List<PriceContractApplicationSon> sons = main.getPriceContractApplicationSons();
//            if (sons != null) {
//                for (PriceContractApplicationSon son : sons) {
//                    List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
//                    if (grandsons != null) {
//                        convertToExportDTO(exportList, main, son, grandsons);
//                    }
//                }
//            }
//        }
//
//        ExcelUtil<PriceContractApplicationExportDTO> util = new ExcelUtil<>(PriceContractApplicationExportDTO.class);
//        util.exportExcel(response, exportList, "合同价格申请主表数据");
//    }


    /**
     * 将数据转换为导出DTO
     */
    private void convertToExportDTO(List<PriceContractApplicationExportDTO> exportList,
                                    PriceContractApplicationMain main,
                                    PriceContractApplicationSon son,
                                    List<PriceContractApplicationGrandson> grandsons) {
        // 处理主商品
        for (PriceContractApplicationGrandson grandson : grandsons) {
            PriceContractApplicationExportDTO dto = createBaseExportDTO(main, son, grandson, "主品");
            exportList.add(dto);

            // 处理赠品和货返品
            List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
            if (gifts != null && !gifts.isEmpty()) {
                for (PriceContractApplicationGrandson gift : gifts) {
                    PriceContractApplicationExportDTO giftDto = createBaseExportDTO(main, son, gift,
                            "2".equals(gift.getProductNature()) ? "赠品" : "货返品");
                    exportList.add(giftDto);
                }
            }
        }
    }

    /**
     * 创建基础导出DTO对象
     */
    private PriceContractApplicationExportDTO createBaseExportDTO(PriceContractApplicationMain main,
                                                                  PriceContractApplicationSon son,
                                                                  PriceContractApplicationGrandson grandson,
                                                                  String productNatureLabel) {

        PriceContractApplicationExportDTO dto = new PriceContractApplicationExportDTO();


        // 主表信息
        SysUser sysUser = sysUserService.selectUserByUserName(main.getCreateBy());
        String nickName = sysUser.getNickName();
        dto.setUserName(nickName);
        String deptName = sysUser.getDept().getDeptName();
        dto.setDeptName(deptName);
        dto.setApproveNo(main.getApproveNo());
        dto.setCustomerCode(son.getCustomerCode());
        dto.setCustomerName(son.getCustomerName());
        dto.setChannel(main.getChannel());
        dto.setTerminalSalesArea(main.getTerminalSalesArea());
        dto.setBusinessBackground(main.getBusinessBackground());
        String status = main.getFinalJudgmentResult();
        if (status.equals("") || Objects.isNull(status)) {
            status = "未发起";
        } else if (status.equals("0")) {
            status = "审批中";
        } else if (status.equals("1")) {
            status = "已通过";
        } else if (status.equals("2")) {
            status = "已拒绝";
        } else if (status.equals("3")) {
            status = "已取消";
        } else if (status.equals("4")) {
            status = "已删除";
        }
        dto.setFinalJudgmentResult(status);
        // 子表信息
        BeanUtils.copyProperties(son, dto);
        dto.setSonAppliedSupplyPrice(son.getAppliedSupplyPrice());
        dto.setSonAppliedSupplyDiscount(son.getAppliedSupplyDiscount());

        // 孙表信息
        BeanUtils.copyProperties(grandson, dto);
        return dto;
    }


    /**
     * 获取合同价格申请主表详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(priceContractApplicationMainService.selectPriceContractApplicationMainById(id));
    }

    /**
     * 新增合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:add')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationMain priceContractApplicationMain) {
        return toAjax(priceContractApplicationMainService.insertPriceContractApplicationMain(priceContractApplicationMain));
    }


    // @PreAuthorize("@ss.hasPermi('pricecontract:main:add')")
    @Log(title = "合同价格数据提交", businessType = BusinessType.INSERT)
    @PostMapping("/detail")
    public AjaxResult addDetails(@RequestBody PriceContractApplicationMain priceContractApplicationMain) {

        // 计算价格
        priceContractApplicationMain = this.calculate(priceContractApplicationMain, true);


        String type = priceContractApplicationMain.getType();
        if (Objects.isNull(type)) {
            return AjaxResult.error("保存或者提交功能缺少必要字段，请联系财务信息部罗莹莹！");
        }
        // 主表ID生成
        long applicationMainId = IdUtil.getSnowflakeNextId();
        Map<String, Object> params = new HashMap<>();
        //审批编号
        String pricecontractMainSeq = sequenceGenerator.getNextSequenceIdOfKey("pricecontract_main_seq");
        //设置审批编号
        priceContractApplicationMain.setApproveNo(pricecontractMainSeq);
        //渠道
        String channel = priceContractApplicationMain.getChannel();
        SysDictData channelDict = new SysDictData();
        channelDict.setDictType("price_contract_channel");
        List<SysDictData> channelList = sysDictDataService.selectDictDataList(channelDict);
        // 使用Stream API优化字典查找
        String channelLabel = channelList.stream()
                .filter(data -> channel.equals(data.getDictValue()))
                .map(SysDictData::getDictLabel)
                .findFirst()
                .orElse(channel); // 如果没找到，使用原始值

        //终端销售区域
        String terminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();
        SysDictData areaDict = new SysDictData();
        areaDict.setDictType("price_contract_terminal_sales_area");
        List<SysDictData> areaList = sysDictDataService.selectDictDataList(areaDict);
        // 使用Stream API优化字典查找
        String areaLabel = areaList.stream()
                .filter(data -> terminalSalesArea.equals(data.getDictValue()))
                .map(SysDictData::getDictLabel)
                .findFirst()
                .orElse(terminalSalesArea); // 如果没找到，使用原始值

        //跳转页面链接
//        String url = "www.baidu.com";
        String url = priceContractApplicationMainService.genertateUrl(applicationMainId);
        params.put("approvalNo", pricecontractMainSeq);
        params.put("channel", channelLabel);
        params.put("terminalSalesArea", areaLabel);
        params.put("url", url);
        if (type.equals("1")) {
            JSONObject jsonObject = feishuApprovalService.submitFormData(params);
            // 获取返回码，0表示成功
            int code = jsonObject.getIntValue("code");
            if (code != 0) {
                String errorMsg = jsonObject.getString("msg");
                return AjaxResult.error("提交审批失败：" + (errorMsg != null ? errorMsg : "未知错误"));
            }

            // 提取数据部分
            JSONObject data = jsonObject.getJSONObject("data");
            if (data == null) {
                return AjaxResult.error("提交审批失败：返回数据为空");
            }

            String instanceCode = data.getString("instance_code");
            if (StringUtils.isEmpty(instanceCode)) {
                return AjaxResult.error("提交审批失败：审批实例编码为空");
            }

            priceContractApplicationMain.setDef1(instanceCode);
            //设置审批创建时间
            Date nowDate = DateUtils.getNowDate();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String now = sdf.format(nowDate);
            priceContractApplicationMain.setDef4(now);
            priceContractApplicationMain.setFinalJudgmentResult("0");

        }else{
            priceContractApplicationMain.setFinalJudgmentResult("-1");
        }


        // 上传附件列表
        List<PriceContractApplicationMainFile> mainFiles = priceContractApplicationMain.getPriceContractApplicationMainFiles();
        if (mainFiles != null && !mainFiles.isEmpty()) {
            for (PriceContractApplicationMainFile file : mainFiles) {
                file.setContractApplicationMainId(applicationMainId);
                priceContractApplicationMainFileService.insertPriceContractApplicationMainFile(file);
            }
        }

        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {
                long sonId = IdUtil.getSnowflakeNextId();
                son.setId(sonId);
                son.setContractApplicationMainId(applicationMainId);
                son.setGrossMargin((BigDecimal) son.getParams().get("grossMargin"));

                //新客户自动保存
                insertCustomer(son,priceContractApplicationMain.getChannel());

                // 商品明细列表
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                if (grandsons != null && !grandsons.isEmpty()) {
                    for (PriceContractApplicationGrandson grandson : grandsons) {
                        long grandsonId = IdUtil.getSnowflakeNextId();
                        grandson.setId(grandsonId);
                        grandson.setSonId(sonId);
                        grandson.setMainId(applicationMainId);
                        priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(grandson);

                        // 商品明细赠品/货返品
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            for (PriceContractApplicationGrandson gift : gifts) {
                                long giftId = IdUtil.getSnowflakeNextId();
                                gift.setId(giftId);
                                gift.setSonId(sonId);
                                gift.setMainId(applicationMainId);
                                gift.setParentId(grandsonId);
                                priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(gift);
                            }
                        }
                    }
                }

                // 机制列表插入操作
                priceContractApplicationSonService.insertPriceContractApplicationSon(son);
            }
        }

        priceContractApplicationMain.setId(applicationMainId);
        //执行主表数据插入操作

        priceContractApplicationMainService.insertPriceContractApplicationMain(priceContractApplicationMain);

        //更新A价评估结果
        // priceContractApplicationSonService.selectPriceContractApplicationSonList();
        /// priceContractApplicationSonService(applicationMainId);
        //更新二手价评估结果
        //更新毛利率评估结果

        return AjaxResult.success(String.valueOf(applicationMainId));

    }

    public void insertCustomer(PriceContractApplicationSon son,String channel){
        //新客户自动保存
        String customerCode = son.getCustomerCode();
        if (Objects.isNull(customerCode) && channel.equals("3") && Objects.nonNull(son.getChannelPartnerGrossMarginGuarantee())
        && Objects.nonNull(son.getDistributorGrossMarginGuarantee())){
            PriceGrossprotectPercentMapping priceGrossprotectPercentMapping = new PriceGrossprotectPercentMapping();
            String customerCodeNew = IdUtils.simpleUUID().substring(0, 8);
            priceGrossprotectPercentMapping.setCustomerCode(customerCodeNew);
            priceGrossprotectPercentMapping.setCustomerName(son.getCustomerName());
            priceGrossprotectPercentMapping.setCustomerSimpleName(son.getCustomerName());
            priceGrossprotectPercentMapping.setChannelGrossPercent(son.getChannelPartnerGrossMarginGuarantee());
            priceGrossprotectPercentMapping.setDealerGrossPercent(son.getDistributorGrossMarginGuarantee());
            priceGrossprotectPercentMapping.setCreateBy(SecurityUtils.getUsername());
            priceGrossprotectPercentMapping.setCreateTime(DateUtils.getNowDate());
            //新增客户发送消息给白羽
            TextMessage textMessage = new TextMessage("d38e7f2a", "【白羽】，您收到了一条毛保比例映射客户信息,客户名称：【"+ son.getCustomerName() +"】请及时处理！");
            materialArchiveService.sendMessage(textMessage);
            priceGrossprotectPercentMappingService.insertPriceGrossprotectPercentMapping(priceGrossprotectPercentMapping);
        }
    }



    @Log(title = "合同价格数据更新", businessType = BusinessType.UPDATE)
    @PutMapping("/updateDetail")
    @Anonymous
    public AjaxResult updateDetail(@RequestBody PriceContractApplicationMain priceContractApplicationMain) {

        priceContractApplicationMain = this.calculate(priceContractApplicationMain, true);

        try {
            String type = priceContractApplicationMain.getType();
            if (Objects.isNull(type)) {
                return AjaxResult.error("更新或者提交功能缺少必要字段，请联系财务信息部罗莹莹！");
            }
            Long id = priceContractApplicationMain.getId();
            if (Objects.isNull(id)) {
                return AjaxResult.error("请选择要编辑的数据");
            }

            // 先记录原始数据，用于调试
            log.info("开始更新合同价格数据，ID: {}, 类型: {}", id, type);

            Map<String, Object> params = new HashMap<>();
            String approvalNo = priceContractApplicationMain.getApproveNo();
            //渠道
            String channel = priceContractApplicationMain.getChannel();
            SysDictData channelDict = new SysDictData();
            channelDict.setDictType("price_contract_channel");
            List<SysDictData> channelList = sysDictDataService.selectDictDataList(channelDict);
            // 使用Stream API优化字典查找
            String channelLabel = channelList.stream()
                    .filter(data -> channel.equals(data.getDictValue()))
                    .map(SysDictData::getDictLabel)
                    .findFirst()
                    .orElse(channel); // 如果没找到，使用原始值

            //终端销售区域
            String terminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();
            SysDictData areaDict = new SysDictData();
            areaDict.setDictType("price_contract_terminal_sales_area");
            List<SysDictData> areaList = sysDictDataService.selectDictDataList(areaDict);
            // 使用Stream API优化字典查找
            String areaLabel = areaList.stream()
                    .filter(data -> terminalSalesArea.equals(data.getDictValue()))
                    .map(SysDictData::getDictLabel)
                    .findFirst()
                    .orElse(terminalSalesArea); // 如果没找到，使用原始值
            Long mainId = priceContractApplicationMain.getId();
            //跳转页面链接
            String url = priceContractApplicationMainService.genertateUrl(mainId);
            params.put("approvalNo", approvalNo);
            params.put("channel", channelLabel);
            params.put("terminalSalesArea", areaLabel);
            params.put("url", url);

            if ("1".equals(type)) {
                JSONObject jsonObject = feishuApprovalService.submitFormData(params);
                // 获取返回码，0表示成功
                int code = jsonObject.getIntValue("code");
                if (code != 0) {
                    String errorMsg = jsonObject.getString("msg");
                    return AjaxResult.error("提交审批失败：" + (errorMsg != null ? errorMsg : "未知错误"));
                }

                // 提取数据部分
                JSONObject data = jsonObject.getJSONObject("data");
                if (data == null) {
                    return AjaxResult.error("提交审批失败：返回数据为空");
                }

                String instanceCode = data.getString("instance_code");
                if (StringUtils.isEmpty(instanceCode)) {
                    return AjaxResult.error("提交审批失败：审批实例编码为空");
                }

                priceContractApplicationMain.setDef1(instanceCode);
                //设置审批创建时间
                Date now = DateUtils.getNowDate();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String nowTime = sdf.format(now);
                priceContractApplicationMain.setDef4(nowTime);
                priceContractApplicationMain.setFinalJudgmentResult("0");
            }else {
                priceContractApplicationMain.setFinalJudgmentResult("-1");
            }

            // 调试日志：记录接收到的数据
            log.info("附件数据: {}", priceContractApplicationMain.getPriceContractApplicationMainFiles() != null ?
                    priceContractApplicationMain.getPriceContractApplicationMainFiles().size() : "null");
            log.info("机制子表数据: {}", priceContractApplicationMain.getPriceContractApplicationSons() != null ?
                    priceContractApplicationMain.getPriceContractApplicationSons().size() : "null");

            // 上传附件列表 - 只处理有数据的情况，空数据不处理
            List<PriceContractApplicationMainFile> mainFiles = priceContractApplicationMain.getPriceContractApplicationMainFiles();
            if (mainFiles != null && !mainFiles.isEmpty()) {
                log.info("开始处理附件，数量: {}", mainFiles.size());
                // 先查询现有的附件列表
                PriceContractApplicationMainFile fileQuery = new PriceContractApplicationMainFile();
                fileQuery.setContractApplicationMainId(id);
                List<PriceContractApplicationMainFile> existingFiles = priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(fileQuery);
                List<Long> existingFileIds = existingFiles.stream().map(PriceContractApplicationMainFile::getId).filter(Objects::nonNull).collect(Collectors.toList());
                List<Long> updatedFileIds = new ArrayList<>();

                for (PriceContractApplicationMainFile file : mainFiles) {
                    file.setContractApplicationMainId(id);
                    // 不处理sort字段

                    if (file.getId() != null && file.getId() > 0) {
                        // 更新现有附件
                        priceContractApplicationMainFileService.updatePriceContractApplicationMainFile(file);
                        updatedFileIds.add(file.getId());
                        log.info("更新附件 ID: {}", file.getId());
                    } else {
                        // 新增附件
                        priceContractApplicationMainFileService.insertPriceContractApplicationMainFile(file);
                        if (file.getId() != null) {
                            updatedFileIds.add(file.getId());
                        }
                        log.info("新增附件");
                    }
                }

                // 删除未更新的旧附件
                existingFileIds.removeAll(updatedFileIds);
                if (!existingFileIds.isEmpty()) {
                    log.info("删除未更新的附件，数量: {}", existingFileIds.size());
                    priceContractApplicationMainFileService.deletePriceContractApplicationMainFileByIds(existingFileIds.toArray(new Long[0]));
                }
            } else {
                log.info("附件数据为空或null，跳过附件处理");
                // 完全跳过附件处理，保持原附件不变
            }

            // 机制子列表 - 关键修复：只处理有数据的情况
            List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
            if (sons != null && !sons.isEmpty()) {
                log.info("开始处理机制子表，数量: {}", sons.size());
                // 先查询现有的机制子列表
                PriceContractApplicationSon sonQuery = new PriceContractApplicationSon();
                sonQuery.setContractApplicationMainId(id);
                List<PriceContractApplicationSon> existingSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(sonQuery);
                List<Long> existingSonIds = existingSons.stream().map(PriceContractApplicationSon::getId).filter(Objects::nonNull).collect(Collectors.toList());
                List<Long> updatedSonIds = new ArrayList<>();

                for (int i = 0; i < sons.size(); i++) {
                    PriceContractApplicationSon son = sons.get(i);
                    son.setContractApplicationMainId(id);

                    son.setGrossMargin((BigDecimal) son.getParams().get("grossMargin"));
                    // 不处理sort字段
                    insertCustomer(son,priceContractApplicationMain.getChannel());
                    // 调试日志
                    log.info("处理机制子表[{}]: ID={}, 商品明细数量: {}", i, son.getId(),
                            son.getPriceContractApplicationGrandsons() != null ? son.getPriceContractApplicationGrandsons().size() : "null");

                    if (son.getId() != null && son.getId() > 0) {
                        // 更新现有机制子表数据
                        son.setGrossMarginEvaluation(null);
                        priceContractApplicationSonService.updatePriceContractApplicationSon(son);
                        updatedSonIds.add(son.getId());
                        log.info("更新机制子表 ID: {}", son.getId());

                        // 处理商品明细列表
                        handleGrandsonData(son, i);
                    } else {
                        // 新增机制子表数据
                        son.setGrossMarginEvaluation(null);
                        priceContractApplicationSonService.insertPriceContractApplicationSon(son);
                        // 处理商品明细列表
                        handleGrandsonData(son, i);
                        if (son.getId() != null) {
                            updatedSonIds.add(son.getId());
                        }
                        log.info("新增机制子表，新ID: {}", son.getId());
                    }
                }

                // 删除未更新的旧机制子表数据
                existingSonIds.removeAll(updatedSonIds);
                if (!existingSonIds.isEmpty()) {
                    log.info("删除未更新的机制子表，数量: {}", existingSonIds.size());
                    priceContractApplicationSonService.deletePriceContractApplicationSonByIds(existingSonIds.toArray(new Long[0]));
                }
            } else {
                log.info("机制子表数据为空或null，跳过机制子表处理");
                // 关键修复：完全跳过机制子表处理，保持原机制子表不变
                // 不执行任何删除操作！
            }

            //执行主表数据更新操作
            log.info("更新主表数据");
            priceContractApplicationMainService.updatePriceContractApplicationMain(priceContractApplicationMain);

            log.info("合同价格数据更新完成，ID: {}", id);
            return AjaxResult.success(String.valueOf(id));

        } catch (Exception e) {
            log.error("更新合同价格数据时发生错误", e);
            return AjaxResult.error("更新失败：" + e.getMessage());
        }
    }

    /**
     * 撤销审批
     * @param jsonObject
     * @return
     */
    @PostMapping("/cancelApproval")
    public AjaxResult cancelApproval(@RequestBody JSONObject jsonObject){
        String instanceCode = jsonObject.getString("instanceCode");
        if (Objects.isNull(instanceCode)){
            return AjaxResult.error("请传入审批实例编号");
        }
//        PriceContractApplicationMain main = priceContractApplicationMainService.selectMainPrice(instanceCode);
//        String userName = main.getCreateBy();
//        SysUser sysUser = sysUserService.selectUserByUserName(userName);
//        String createBy = sysUser.getUserId();
//        log.info("撤销审批，用户ID: {}", createBy);
//        if (!createBy.equals(SecurityUtils.getUserId())){
//            return AjaxResult.error("您没有权限撤销此审批");
//        }

        List<CostEstimationApprovalTaskDto> costEstimationApprovalTaskDtos = priceContractApplicationMainService.selectByInstanceCode(instanceCode);

        if (costEstimationApprovalTaskDtos.size() > 1){
            throw new  RuntimeException("当前审批任务已经被审批,无法撤销");
        }
        String approvalCode = feishuConfig.getApprovalCodeXX();
        String userId = SecurityUtils.getUserId();
        boolean result = feishuApprovalService.cancelApprovalInstance(approvalCode, instanceCode, userId);
        PriceContractApplicationMain priceContractApplicationMain = new PriceContractApplicationMain();
        priceContractApplicationMain.setDef1(instanceCode);
        //机制状态为已撤回
        priceContractApplicationMain.setFinalJudgmentResult("6");
        priceContractApplicationMainService.updateStatusByDef1(priceContractApplicationMain);
        if (result){
            return AjaxResult.success("撤销成功");
        }else {
            return AjaxResult.error("撤销失败");
        }
    }

    /**
     * 处理商品明细数据（包括新增、更新和删除）
     */
    private void handleGrandsonData(PriceContractApplicationSon son, int sonIndex) {
        Long sonId = son.getId();
        Long mainId = son.getContractApplicationMainId();

        List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();

        // 关键修复：只有明确传递了商品明细数据时才处理
        if (grandsons != null) {
            log.info("处理商品明细，sonId: {}, 明细数量: {}", sonId, grandsons.size());

            if (!grandsons.isEmpty()) {
                // 查询现有的商品明细列表
                PriceContractApplicationGrandson grandsonQuery = new PriceContractApplicationGrandson();
                grandsonQuery.setSonId(sonId);
                List<PriceContractApplicationGrandson> existingGrandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(grandsonQuery);
                List<Long> existingGrandsonIds = existingGrandsons.stream().map(PriceContractApplicationGrandson::getId).filter(Objects::nonNull).collect(Collectors.toList());
                List<Long> updatedGrandsonIds = new ArrayList<>();

                for (int j = 0; j < grandsons.size(); j++) {
                    PriceContractApplicationGrandson grandson = grandsons.get(j);
                    grandson.setSonId(sonId);
                    grandson.setMainId(mainId);
                    // 设置父ID为0，表示为主商品
                    grandson.setParentId(0L);
                    // 不处理sort字段

                    if (grandson.getId() != null && grandson.getId() > 0) {
                        // 更新现有商品明细
                        priceContractApplicationGrandsonService.updatePriceContractApplicationGrandson(grandson);
                        updatedGrandsonIds.add(grandson.getId());
                        log.info("更新商品明细 ID: {}", grandson.getId());
                    } else {
                        // 新增商品明细
                        priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(grandson);
                        if (grandson.getId() != null) {
                            updatedGrandsonIds.add(grandson.getId());
                        }
                        log.info("新增商品明细");
                    }

                    // 处理商品明细赠品/货返品
                    handleGiftData(grandson, j);
                }

                // 删除未更新的旧商品明细数据
                existingGrandsonIds.removeAll(updatedGrandsonIds);
                if (!existingGrandsonIds.isEmpty()) {
                    log.info("删除未更新的商品明细，数量: {}", existingGrandsonIds.size());
                    priceContractApplicationGrandsonService.deletePriceContractApplicationGrandsonByIds(existingGrandsonIds.toArray(new Long[0]));
                }
            } else {
                log.info("商品明细为空数组，但sonId {} 的商品明细保持不变", sonId);
                // 关键修复：空数组也不删除，保持原商品明细不变
            }
        } else {
            log.info("商品明细为null，sonId {} 的商品明细保持不变", sonId);
            // 如果grandsons为null，表示前端没有传递这个字段，不进行任何删除操作
        }
    }

    /**
     * 处理赠品/货返品数据（包括新增、更新和删除）
     */
    private void handleGiftData(PriceContractApplicationGrandson grandson, int giftIndex) {
        Long grandsonId = grandson.getId();
        Long sonId = grandson.getSonId();
        Long mainId = grandson.getMainId();

        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();

        // 关键修复：只有明确传递了赠品数据时才处理
        if (gifts != null) {
            log.info("处理赠品数据，grandsonId: {}, 赠品数量: {}", grandsonId, gifts.size());

            if (!gifts.isEmpty()) {
                // 查询现有的赠品列表
                PriceContractApplicationGrandson giftQuery = new PriceContractApplicationGrandson();
                giftQuery.setParentId(grandsonId);
                List<PriceContractApplicationGrandson> existingGifts = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(giftQuery);
                List<Long> existingGiftIds = existingGifts.stream().map(PriceContractApplicationGrandson::getId).filter(Objects::nonNull).collect(Collectors.toList());
                List<Long> updatedGiftIds = new ArrayList<>();

                for (int k = 0; k < gifts.size(); k++) {
                    PriceContractApplicationGrandson gift = gifts.get(k);
                    gift.setSonId(sonId);
                    gift.setMainId(mainId);
                    gift.setParentId(grandsonId);
                    // 不处理sort字段

                    if (gift.getId() != null && gift.getId() > 0) {
                        // 更新现有赠品/货返品
                        priceContractApplicationGrandsonService.updatePriceContractApplicationGrandson(gift);
                        updatedGiftIds.add(gift.getId());
                    } else {
                        // 新增赠品/货返品
                        priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(gift);
                        if (gift.getId() != null) {
                            updatedGiftIds.add(gift.getId());
                        }
                    }
                }

                // 删除未更新的旧赠品数据
                existingGiftIds.removeAll(updatedGiftIds);
                if (!existingGiftIds.isEmpty()) {
                    priceContractApplicationGrandsonService.deletePriceContractApplicationGrandsonByIds(existingGiftIds.toArray(new Long[0]));
                }
            } else {
                log.info("赠品为空数组，但grandsonId {} 的赠品保持不变", grandsonId);
                // 关键修复：空数组也不删除，保持原赠品不变
            }
        } else {
            log.info("赠品为null，grandsonId {} 的赠品保持不变", grandsonId);
            // 如果gifts为null，表示前端没有传递这个字段，不进行任何删除操作
        }
    }


    @PostMapping("/calculate")
    public PriceContractApplicationMain calculateDetails(@RequestBody PriceContractApplicationMain priceContractApplicationMain) {
        return this.calculate(priceContractApplicationMain, false);
    }


    /**
     * 修改合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:edit')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationMain priceContractApplicationMain) {
        return toAjax(priceContractApplicationMainService.updatePriceContractApplicationMain(priceContractApplicationMain));
    }

    /**
     * 删除合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:remove')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(priceContractApplicationMainService.deletePriceContractApplicationMainByIds(ids));
    }


    /**
     * 合同申请提报计算方法
     *
     * @param priceContractApplicationMain
     * @return
     */
    private PriceContractApplicationMain calculate(PriceContractApplicationMain priceContractApplicationMain, boolean HasGross) {

        // 获取主表渠道和终端销售区域
        String mainChannel = priceContractApplicationMain.getChannel();
        String mainTerminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();




        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {

                //businessScenario 业务场景
                String businessScenarioStr  = son.getBusinessScenario();



                // 商品明细列表（主品+赠品）
                List<PriceContractApplicationGrandson> allMaterials = new ArrayList<>();
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                if (grandsons != null && !grandsons.isEmpty()) {
                    allMaterials.addAll(grandsons);
                    grandsons.forEach(grandson -> {
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            allMaterials.addAll(gifts);
                        }
                    });
                }

                // 获取A价、二手价、产品统一标准名称、最小生产单位
                for (PriceContractApplicationGrandson material : allMaterials) {
                    PriceControlRule priceControlRule = new PriceControlRule();
                    priceControlRule.setMaterialCode(material.getProductCode());
                    PriceControlRule rule = priceControlRuleService.selectPriceControlRuleList(priceControlRule).stream().findFirst().orElse(null);
                    material.setPriceA(rule != null ? rule.getaPriceControl() : BigDecimal.ZERO);
                    material.setSecondHandPrice(rule != null ? rule.getPromotionPriceControl() : BigDecimal.ZERO);
                    material.setMaterialNameTy(rule != null && rule.getMaterialNameTy() != null ? rule.getMaterialNameTy() : "");
                    BigDecimal minNumber = (rule == null || rule.getMinNumber() == null || rule.getMinNumber().compareTo(BigDecimal.ZERO) == 0) ? BigDecimal.ONE : rule.getMinNumber();
                    material.setMinNumber(minNumber);
                    //二手价 、 存货成本物料档案信息
                    // MaterialArchive materialArchive = materialArchiveService.selectAll(material.getProductCode()).stream().findFirst().orElse(null);
                    MaterialArchive materialArchive = materialArchiveMapper.selectAll(material.getProductCode()).stream().findFirst().orElse(null);

                    if (materialArchive != null && materialArchive.getInventoryCost() != null && !StringUtils.isBlank(materialArchive.getInventoryCost().toString())) {
                        //设置存货成本
                        material.setInventoryCost(materialArchive.getInventoryCost());
                    } else {
                        throw new IllegalArgumentException("商品:" + materialArchive.getInventoryCost() + "未检索到物料成本,请联系赵永霞进行维护");
                    }


                }

                // 分类主品、赠品、货返品
                List<PriceContractApplicationGrandson> mainMaterials = allMaterials.stream()
                        .filter(item -> "1".equals(item.getProductNature()))
                        .collect(Collectors.toList());
                List<PriceContractApplicationGrandson> giftMaterials = allMaterials.stream()
                        .filter(item -> "2".equals(item.getProductNature()))
                        .collect(Collectors.toList());
                List<PriceContractApplicationGrandson> returnOfgoodsMaterials = allMaterials.stream()
                        .filter(item -> "3".equals(item.getProductNature()))
                        .collect(Collectors.toList());

                //返货比例
                BigDecimal rebateGoodsRatio = son.getRebateGoodsRatio() == null ? BigDecimal.ZERO : son.getRebateGoodsRatio();

                // 所有主品 申请供货单价*数量 之和
                BigDecimal totalAppliedSupplyPriceNum = mainMaterials.stream()
                        .map(item -> item.getAppliedSupplyPrice().multiply(item.getQuantity()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                // 设置子表的申请供货价
                son.setAppliedSupplyPrice(totalAppliedSupplyPriceNum);

                //申请单位供货价
                BigDecimal appliedSupplyPrice = son.getAppliedSupplyPrice() == null ? BigDecimal.ZERO : son.getAppliedSupplyPrice();


                // 货返品数量计算
                for (PriceContractApplicationGrandson returnOfgoodsMaterial : returnOfgoodsMaterials) {
                    String productCode = returnOfgoodsMaterial.getProductCode();
                    PriceContractFreeGift priceContractFreeGift = new PriceContractFreeGift();
                    priceContractFreeGift.setProductBarcode(productCode);
                    priceContractFreeGift.setCustomerCode(son.getCustomerCode());
                    PriceContractFreeGift freeGift = priceContractFreeGiftService.selectPriceContractFreeGiftList(priceContractFreeGift).stream().findFirst().orElse(null);
                    if (freeGift == null || returnOfgoodsMaterials.isEmpty() || freeGift.getPrice() == null || freeGift.getPrice().compareTo(BigDecimal.ZERO) == 0) {
                        throw new RuntimeException("货品编码为：" + productCode + "的货品未检索到赠品价值,请联系赵永霞维护!");
                    }

                    BigDecimal returnOfgoodsPrice = freeGift.getPrice();
                    BigDecimal returnOfgoodsNum = appliedSupplyPrice.multiply(rebateGoodsRatio)
                            .divide(returnOfgoodsPrice, 2, RoundingMode.HALF_UP);
                    returnOfgoodsMaterial.setQuantity(returnOfgoodsNum);
                }

                // 主品中零售价最高的物料
                PriceContractApplicationGrandson maxPriceMaterial = mainMaterials.stream()
                        .filter(Objects::nonNull)
                        .max(Comparator.comparing(PriceContractApplicationGrandson::getRetailPrice, Comparator.nullsFirst(BigDecimal::compareTo)))
                        .orElse(null);

                // 非同品赠品二手价小计
                BigDecimal giftSecondHandPrice = giftMaterials.stream()
                        .filter(gift -> !maxPriceMaterial.getMaterialNameTy().equals(gift.getMaterialNameTy()))
                        .map(PriceContractApplicationGrandson::getSecondHandPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 非同品赠品（二手价*数量）小计
                BigDecimal giftSecondHandPriceSubtotal = giftMaterials.stream()
                        .filter(gift -> !maxPriceMaterial.getMaterialNameTy().equals(gift.getMaterialNameTy()))
                        .map(gift -> gift.getSecondHandPrice().multiply(gift.getQuantity()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 同品数量小计
                BigDecimal sameProductNum = mainMaterials.stream()
                        .filter(main -> maxPriceMaterial.getMaterialNameTy().equals(main.getMaterialNameTy()))
                        .map(PriceContractApplicationGrandson::getQuantity)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 所有物料 成本单价* 数量 之和
                BigDecimal totalCost = allMaterials.stream()
                        .map(item -> item.getInventoryCost().multiply(item.getQuantity()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);


                // 取各类参数
                //原供货价
                BigDecimal originalSupplyPrice = son.getOriginalSupplyPrice() == null ? BigDecimal.ZERO : son.getOriginalSupplyPrice();

                //配赠比例
                BigDecimal incentiveRatio = son.getIncentiveRatio() == null ? BigDecimal.ZERO : son.getIncentiveRatio();

                //返现金额
                BigDecimal rebateCashAmount = son.getRebateCashAmount() == null ? BigDecimal.ZERO : son.getRebateCashAmount();
                //经销商毛保比例
                BigDecimal distributorGrossMarginGuarantee = son.getDistributorGrossMarginGuarantee() == null ? BigDecimal.ZERO : son.getDistributorGrossMarginGuarantee();
                //渠道商毛保比例
                BigDecimal channelPartnerGrossMarginGuarantee = son.getChannelPartnerGrossMarginGuarantee() == null? BigDecimal.ZERO : son.getChannelPartnerGrossMarginGuarantee();

                //A价评估结果
                String priceAEvaluation = son.getPriceAEvaluation();
                //二手价评估结果
                String secondHandPriceEvaluation = son.getSecondHandPriceEvaluation();
                //申请终端销售价-大促
                BigDecimal appliedPromoRetailPrice = son.getAppliedPromoRetailPrice() == null ? BigDecimal.ZERO : son.getAppliedPromoRetailPrice();

                BigDecimal mainMaterialNum = mainMaterials.stream().map(PriceContractApplicationGrandson::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);


                // 所有商品零售价求和
                BigDecimal retailPriceSum = allMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

                // 所有商品 零售价 * 数量 求和
                BigDecimal totalRetailPriceNum = allMaterials.stream().map(item -> item.getRetailPrice().multiply(item.getQuantity())).reduce(BigDecimal.ZERO, BigDecimal::add);


                // 所有商品A价求和
                BigDecimal priceASum = allMaterials.stream().map(PriceContractApplicationGrandson::getPriceA).reduce(BigDecimal.ZERO, BigDecimal::add);

                // 所有商品A价*数量求和
                BigDecimal totalPriceANum = allMaterials.stream().map(item -> item.getPriceA().multiply(item.getQuantity())).reduce(BigDecimal.ZERO, BigDecimal::add);


                BigDecimal secondHandPriceSum = allMaterials.stream().map(PriceContractApplicationGrandson::getSecondHandPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

                //所有商品 二手价*数量 求和
                BigDecimal totalSecondHandPriceNum = allMaterials.stream().map(item -> item.getSecondHandPrice().multiply(item.getQuantity())).reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal totalSpecCoefficientJdNum = allMaterials.stream().map(item -> item.getQuantity().multiply(item.getMinNumber())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sameMainProductSpecCoefficientNum = mainMaterials.stream()
                        .filter(item -> maxPriceMaterial.getMaterialNameTy().equals(item.getMaterialNameTy()))
                        .map(item -> item.getQuantity().multiply(item.getMinNumber()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sameGiftProductSpecCoefficientNum = giftMaterials.stream()
                        .filter(item -> maxPriceMaterial.getMaterialNameTy().equals(item.getMaterialNameTy()))
                        .map(item -> item.getQuantity().multiply(item.getMinNumber()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal mainRetailPriceSum = mainMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal giftRetailPriceSum = giftMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

                // 设置二手价小计
                son.setSecondHandPriceSum(totalSecondHandPriceNum);


                // 供货底价相关计算
                BigDecimal mainMaterialminNumber = maxPriceMaterial.getMinNumber();
                BigDecimal supplyBasePrice;
                BigDecimal supplyBasePriceRatio;
                BigDecimal minPriceForGmgTemp;

                switch (mainChannel) {
                    case "1": // 分销
                        // 【申请供货价-①非同品赠品二手价*数量-申请供货价*返货比例-返现金额】
                        // ①非同品赠品二手价:【不包含原品,可通过物料档案""产品标准名称""判断】
                        supplyBasePrice = appliedSupplyPrice.subtract(giftSecondHandPriceSubtotal)
                                .subtract(appliedSupplyPrice.multiply(rebateGoodsRatio))
                                .subtract(rebateCashAmount).setScale(2, RoundingMode.HALF_UP);

//                        supplyBasePrice = appliedSupplyPrice.multiply(mainMaterialNum)
//                                .subtract(giftSecondHandPriceSubtotal)
//                                .subtract(appliedSupplyPrice.multiply(mainMaterialNum).multiply(rebateGoodsRatio))
//                                .subtract(rebateCashAmount)
//                                .divide(sameProductNum, 2, RoundingMode.HALF_UP)
//                                .multiply(mainMaterialminNumber)
//                                .setScale(2, RoundingMode.HALF_UP);

                        supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);
                        minPriceForGmgTemp = mainTerminalSalesArea.equals("1")
                                ? supplyBasePrice.divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP)
                                .divide(BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee), 2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;

                        break;
                    case "2": // 京东

                        // 京东①-④ 京东限制只能单主品【申请供货价-非同品赠品的单位二手价*其数量】
                        if("1".equals(businessScenarioStr) || "2".equals(businessScenarioStr) || "3".equals(businessScenarioStr) || "4".equals(businessScenarioStr)){
                            supplyBasePrice = appliedSupplyPrice.subtract(giftSecondHandPriceSubtotal).setScale(2, RoundingMode.HALF_UP);
                        } else if("5".equals(businessScenarioStr) || "6".equals(businessScenarioStr) || "7".equals(businessScenarioStr)){
                            // 京东⑤-⑦ 申请供货价
                            supplyBasePrice = appliedSupplyPrice.setScale(2, RoundingMode.HALF_UP);
                        } else {
                            throw new RuntimeException("当前业务场景：" + businessScenarioStr + "未维护供计算公式,请联系财务信息部李旗!");
                        }


//                        supplyBasePrice = appliedSupplyPrice.multiply(mainMaterialNum)
//                                .subtract(giftSecondHandPriceSubtotal)
//                                .divide(sameMainProductSpecCoefficientNum.add(sameGiftProductSpecCoefficientNum), 2, RoundingMode.HALF_UP)
//                                .multiply(mainMaterialminNumber)
//                                .setScale(2, RoundingMode.HALF_UP);

                        supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);

                        minPriceForGmgTemp = supplyBasePrice.divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP);
                        break;
                    case "3": // CS/KA
                        // 供货价/（1+配赠比例+返货比例）
                        supplyBasePrice = appliedSupplyPrice.divide(BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio), 10, RoundingMode.HALF_UP)
                                .setScale(2, RoundingMode.HALF_UP);

                        // 防止除零异常
                        BigDecimal totalRetailPrice = retailPriceSum.add(giftRetailPriceSum);
                        if (totalRetailPrice != null && totalRetailPrice.compareTo(BigDecimal.ZERO) != 0) {
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);
                        } else {
                            supplyBasePriceRatio = BigDecimal.ZERO;
                        }

                        // 防止除零异常
                        BigDecimal distributorFactor = BigDecimal.ONE.subtract(distributorGrossMarginGuarantee);
                        BigDecimal channelPartnerFactor = BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee);
                        if (distributorFactor != null && distributorFactor.compareTo(BigDecimal.ZERO) != 0 &&
                                channelPartnerFactor != null && channelPartnerFactor.compareTo(BigDecimal.ZERO) != 0) {
                            minPriceForGmgTemp = ((supplyBasePrice.divide(distributorFactor, 10, RoundingMode.HALF_UP))
                                    .divide(channelPartnerFactor, 10, RoundingMode.HALF_UP))
                                    .setScale(2, RoundingMode.HALF_UP);
                        } else {
                            minPriceForGmgTemp = BigDecimal.ZERO;
                        }
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护供计算公式,请联系财务信息部李旗!");
                }

                son.setSupplyFloorPrice(supplyBasePrice);
                son.setSupplyFloorDiscountRate(supplyBasePriceRatio);
                son.setMinPriceForGmg(minPriceForGmgTemp);

                // A价评估结果
                priceAEvaluation = appliedPromoRetailPrice.compareTo(totalPriceANum) >= 0 ? "1" : "2";
                son.setPriceAEvaluation(priceAEvaluation);

                // 二手价评估结果
                switch (mainChannel) {
                    case "1":
                    case "2":
                        //secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(secondHandPriceSum) >= 0 ? "1" : "2";
                        //break;
                    case "3":
                        secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(totalSecondHandPriceNum) >= 0 ? "1" : "2";
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护二手价评估计算公式,请联系财务信息部李旗!");
                }
                son.setSecondHandPriceEvaluation(secondHandPriceEvaluation);

                // 原供货折扣
                //son.setOriginalSupplyDiscount(originalSupplyPrice.divide(retailPriceSum, 4, RoundingMode.HALF_UP));
                //申请供货折扣
                son.setAppliedSupplyDiscount(appliedSupplyPrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));


                // 毛利率计算

                // 获取系统配置系数
                Map<Long, BigDecimal> configCoefficients = new HashMap<>();
                SysDictData sysDictData = new SysDictData();
                sysDictData.setDictType("grossprofit_rules");
                List<SysDictData> sysDictDataList = sysDictDataService.selectDictDataList(sysDictData);

                for (SysDictData sysDictData1 : sysDictDataList) {
                    configCoefficients.put(sysDictData1.getDictCode(), calculationServiceUtils.convertToBigDecimal(sysDictData1.getDictValue()));
                }
                // 获取系统配置系数
                // 税率费比
                BigDecimal taxRateCoefficient = configCoefficients.get(158L);
                BigDecimal tax = BigDecimal.valueOf(0.13);
                // 线下运输费费比
                BigDecimal transportationCostRatio = configCoefficients.get(220L);
                // 毛利率
                BigDecimal grossProfitMargin = BigDecimal.ZERO;

                switch (mainChannel) {
                    case "1":
                        // 分销
                        //  毛利率=（收入-成本）/收入
                        // ①收入=（申请单位供货价*数量-返现金额）/（1+税率）
                        BigDecimal income = (appliedSupplyPrice.subtract(rebateCashAmount)).divide(BigDecimal.ONE.add(tax), 2, RoundingMode.HALF_UP);
                        // ②成本= 产品成本+运输费+税费 = 成本单价*数量(含赠品及货返品)+收入*运输费费比（0.6%）+收入*税费费比（1.3%）
                        BigDecimal cost = totalCost.add(income.multiply(transportationCostRatio)).add(income.multiply(taxRateCoefficient));
                        // 毛利率=（收入-成本）/收入
                        grossProfitMargin = income.subtract(cost).divide(income, 4, RoundingMode.HALF_UP);
                        break;
                    case "2":
                        // 京东
                        break;
                    case "3":
                        // CS/KA
                        //毛利率=（收入-成本）/收入
                        //①收入=申请供货单价*数量合计/（1+税率）
                        BigDecimal incomeKa = appliedSupplyPrice.divide(BigDecimal.ONE.add(tax), 2, RoundingMode.HALF_UP);
                        log.info("税率：{}", tax);
                        //②成本=产品成本+运输费+税费= 成本单价*数量*（1+配赠比例+返利比例）+收入*运输费费比+收入*税费费比
                        BigDecimal costKa = totalCost.multiply(BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio)).add(incomeKa.multiply(transportationCostRatio)).add(incomeKa.multiply(taxRateCoefficient));
                        //毛利率=（收入-成本）/收入
                        grossProfitMargin = incomeKa.subtract(costKa).divide(incomeKa, 4, RoundingMode.HALF_UP);
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护二手价评估计算公式,请联系财务信息部李旗!");
                }
                logger.info("毛利率：" + grossProfitMargin);

                //设置毛利率
                if (HasGross) {
                    son.setGrossMargin(grossProfitMargin);
                    son.getParams().put("grossMargin", grossProfitMargin);
                } else {
                    son.setGrossMargin(null);
                    son.getParams().put("grossMargin", null);
                }
            }
        }

        return priceContractApplicationMain;

    }

}
