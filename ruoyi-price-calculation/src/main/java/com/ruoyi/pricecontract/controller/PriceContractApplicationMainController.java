package com.ruoyi.pricecontract.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.approvallog.service.IPriceApprovalLogService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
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
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.untils.SequenceGenerator;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.mapping.Environment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * TOB价格管理系统Controller层
 *
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@RestController
@RequestMapping("/pricecontract/main")
@Slf4j
public class PriceContractApplicationMainController extends BaseController {
    // 定义常量
    private static final String MAIN_KEY = "main";
    private static final String GIFT_KEY = "gift";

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
    private IPriceApprovalLogService priceApprovalLogService;

    @Autowired
    private IPriceGrossprotectPercentMappingService priceGrossprotectPercentMappingService;

    //飞书配置类注入
    @Autowired
    private FeishuConfig feishuConfig;

    /**
     * 审批详情接口
     *
     * @param applicationMainId
     * @param response
     * @throws IOException
     */
    @GetMapping("/watchView")
    @Anonymous
    public void handleFeishuCallback(@RequestParam("applicationMainId") String applicationMainId,
                                     HttpServletResponse response) throws IOException {
        try {
            // 1、对URL的参数进行编码
            String id = URLEncoder.encode(applicationMainId, StandardCharsets.UTF_8.toString());
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format("https://yc.xajuzi.com/pricecontract/mechanism-item/mechanism/%s",
                                    id),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            log.info("飞书回调地址：{}", targetUrl);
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
//    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
//    @GetMapping("/list")
//    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain) {
//        String userId = SecurityUtils.getUserId();
//        SysUser sysUser = sysUserService.selectUserById(userId);
//        String openId = sysUser.getFeishuUserId();
//
//        startPage();
//        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
//
//        if (list.isEmpty()) {
//            return getDataTable(list);
//        }
//        // 批量获取所有需要的数据
//        List<Long> mainIds = list.stream()
//                .map(PriceContractApplicationMain::getId)
//                .filter(Objects::nonNull)
//                .collect(Collectors.toList());
//
//        // 批量获取所有审批实例编号
//        List<String> instanceCodes = list.stream()
//                .map(PriceContractApplicationMain::getDef1)
//                .filter(StringUtils::isNotEmpty)
//                .distinct()
//                .collect(Collectors.toList());
//
//        // 批量查询审批任务信息（非管理员用户）
//        Map<String, List<CostEstimationApprovalTaskDto>> taskMap = new HashMap<>();
//        if (!SecurityUtils.isAdmin(userId) && !instanceCodes.isEmpty()) {
//            for (String instanceCode : instanceCodes) {
//                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(instanceCode);
//                taskMap.put(instanceCode, taskList);
//            }
//        }
//
//        // 批量查询附件信息
//        Map<Long, List<PriceContractApplicationMainFile>> fileMap = new HashMap<>();
//        if (!mainIds.isEmpty()) {
//            PriceContractApplicationMainFile fileQuery = new PriceContractApplicationMainFile();
//            List<PriceContractApplicationMainFile> allFiles = priceContractApplicationMainFileService
//                    .selectPriceContractApplicationMainFileList(fileQuery);
//
//            fileMap = allFiles.stream()
//                    .filter(file -> file.getContractApplicationMainId() != null)
//                    .collect(Collectors.groupingBy(PriceContractApplicationMainFile::getContractApplicationMainId));
//        }
//
//        // 批量查询子表数据
//        Map<Long, List<PriceContractApplicationSon>> sonMap = new HashMap<>();
//        if (!mainIds.isEmpty()) {
//            PriceContractApplicationSon sonQuery = new PriceContractApplicationSon();
//            if (priceContractApplicationMain.getCustomerName() != null) {
//                sonQuery.setCustomerName(priceContractApplicationMain.getCustomerName());
//            }
//            List<PriceContractApplicationSon> allSons = priceContractApplicationSonService
//                    .selectPriceContractApplicationSonList(sonQuery);
//            //批量获取客户编码
//            List<String> customerCodes = allSons.stream()
//                    .map(PriceContractApplicationSon::getCustomerCode)
//                    .filter(Objects::nonNull)
//                    .collect(Collectors.toList());
//
//            //毛保比例
//            List<PriceGrossprotectPercentMapping> mappings = priceGrossprotectPercentMappingService.selectBatchByCustomerCodes(customerCodes);
//            // 将毛保比例数据转换为Map，便于快速查找
//            Map<String, PriceGrossprotectPercentMapping> mappingMap = mappings.stream()
//                    .collect(Collectors.toMap(PriceGrossprotectPercentMapping::getCustomerCode,
//                            mapping -> mapping,
//                            (existing, replacement) -> existing));
//
//            // 遍历所有子表数据，设置对应的毛保比例
//            for (PriceContractApplicationSon son : allSons) {
//                String customerCode = son.getCustomerCode();
//                if (StringUtils.isNotEmpty(customerCode)) {
//                    PriceGrossprotectPercentMapping mapping = mappingMap.get(customerCode);
//                    if (mapping != null) {
//                        // 设置渠道商毛保比例
//                        son.setChannelPartnerGrossMarginGuaranteeOriginal(mapping.getChannelGrossPercent());
//                        // 设置经销商毛保比例
//                        son.setDistributorGrossMarginGuaranteeOriginal(mapping.getDealerGrossPercent());
//                    }
//                } else {
//                    // 渠道商毛保比例
//                    son.setChannelPartnerGrossMarginGuaranteeOriginal(BigDecimal.ZERO);
//                    // 经销商毛保比例
//                    son.setDistributorGrossMarginGuaranteeOriginal(BigDecimal.ZERO);
//                }
//            }
//
//
//            sonMap = allSons.stream()
//                    .filter(son -> son.getContractApplicationMainId() != null)
//                    .collect(Collectors.groupingBy(PriceContractApplicationSon::getContractApplicationMainId));
//        }
//
//        // 批量获取子表ID列表用于后续查询
//        List<Long> sonIds = sonMap.values().stream()
//                .flatMap(List::stream)
//                .map(PriceContractApplicationSon::getId)
//                .filter(Objects::nonNull)
//                .collect(Collectors.toList());
//
//        // 批量查询审批意见
//        Map<Long, PriceContractApplicationSon> approvalCommentMap = new HashMap<>();
//        if (!sonIds.isEmpty()) {
//            for (Long sonId : sonIds) {
//                try {
//                    PriceContractApplicationSon approvalComment = priceApprovalLogService
//                            .getApprovalComment(String.valueOf(sonId));
//                    approvalCommentMap.put(sonId, approvalComment);
//                } catch (Exception e) {
//                    log.warn("获取审批意见失败，sonId: {}", sonId, e);
//                }
//            }
//        }
//
//        // 批量查询孙表数据
//        Map<Long, List<PriceContractApplicationGrandson>> grandsonMap = new HashMap<>();
//        Map<Long, List<PriceContractApplicationGrandson>> giftMap = new HashMap<>();
//        if (!sonIds.isEmpty()) {
//            PriceContractApplicationGrandson grandsonQuery = new PriceContractApplicationGrandson();
//            if (priceContractApplicationMain.getProductCode() != null) {
//                grandsonQuery.setProductCode(priceContractApplicationMain.getProductCode());
//            }
//            if (priceContractApplicationMain.getProductName() != null) {
//                grandsonQuery.setProductName(priceContractApplicationMain.getProductName());
//            }
//            List<PriceContractApplicationGrandson> allGrandsons = priceContractApplicationGrandsonService
//                    .selectPriceContractApplicationGrandsonList(grandsonQuery);
//
//            // 按sonId分组主商品
//            grandsonMap = allGrandsons.stream()
//                    .filter(g -> g.getSonId() != null && Objects.equals(g.getParentId(), 0L))
//                    .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getSonId));
//
//            // 按parentId分组赠品/货返品
//            giftMap = allGrandsons.stream()
//                    .filter(g -> g.getParentId() != null && !Objects.equals(g.getParentId(), 0L))
//                    .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getParentId));
//        }
//
//        // 处理主表数据
//        for (PriceContractApplicationMain main : list) {
//            // 处理审批任务逻辑
//            if (!SecurityUtils.isAdmin(userId)) {
//                String instanceCode = main.getDef1();
//                List<CostEstimationApprovalTaskDto> taskList = taskMap.getOrDefault(instanceCode, Collections.emptyList());
//                boolean hasPendingTask = false;
//                String taskId = null;
//
//                if (!taskList.isEmpty()) {
//                    for (CostEstimationApprovalTaskDto taskDto : taskList) {
//                        if (openId.equals(taskDto.getOpenId()) && "PENDING".equals(taskDto.getStatus())) {
//                            hasPendingTask = true;
//                            taskId = taskDto.getTaskId();
//                            break;
//                        }
//                    }
//                }
//
//                main.setDef2(hasPendingTask ? "1" : "0");
//                main.setDef3(taskId);
//            } else {
//                main.setDef2("0");
//            }
//
//            // 填充附件信息
//            List<PriceContractApplicationMainFile> files = fileMap.getOrDefault(main.getId(), Collections.emptyList());
//            main.setPriceContractApplicationMainFiles(files);
//
//            // 填充子表数据
//            List<PriceContractApplicationSon> sons = sonMap.getOrDefault(main.getId(), Collections.emptyList());
//
//            // 填充子表的详细信息
//            for (PriceContractApplicationSon son : sons) {
//                Long sonId = son.getId();
//                if (sonId == null) continue;
//
//                // 填充审批意见
//                PriceContractApplicationSon approvalComment = approvalCommentMap.get(sonId);
//                if (approvalComment != null) {
//                    son.setPriceApprovalLog(approvalComment.getPriceApprovalLog());
//                    son.setCommentList(approvalComment.getCommentList());
//                    son.setPriceApprovalLogs(approvalComment.getPriceApprovalLogs());
//                    son.setFlag(approvalComment.getFlag());
//                }
//
//                // 填充商品明细
//                List<PriceContractApplicationGrandson> grandsons = grandsonMap.getOrDefault(sonId, Collections.emptyList());
//
//                // 填充每个主商品的赠品/货返品信息
//                for (PriceContractApplicationGrandson grandson : grandsons) {
//                    List<PriceContractApplicationGrandson> gifts = giftMap.getOrDefault(grandson.getId(), Collections.emptyList());
//                    grandson.setPriceContractApplicationGrandsons(gifts);
//                }
//
//                son.setPriceContractApplicationGrandsons(grandsons);
//            }
//
//            // 对子项按照flag进行排序：flag为1的放前面，为0的放后面
//            if (!sons.isEmpty()) {
//                sons.sort((son1, son2) -> {
//                    String flag1 = son1.getFlag() != null ? son1.getFlag() : "0";
//                    String flag2 = son2.getFlag() != null ? son2.getFlag() : "0";
//                    // flag为1的排在前面（降序），为0的排在后面
//                    return flag2.compareTo(flag1);
//                });
//            }
//
//            main.setPriceContractApplicationSons(sons);
//        }
//        return getDataTable(list);
//    }

    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain) {
        // 1. 获取当前用户上下文信息（一次性获取）
        UserInfoContext userContext = getCurrentUserContext();

        // 2. 查询主表数据并分页
        startPage();
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        if (list.isEmpty()) {
            return getDataTable(list);
        }

        // 3. 准备ID集合
        List<Long> mainIds = list.stream().map(PriceContractApplicationMain::getId).filter(Objects::nonNull).collect(Collectors.toList());
        // 4. 批量加载关联数据 (避免N+1，并行加载不相关的数据)

        // 4.1 审批任务信息 (非管理员)
        Map<String, List<CostEstimationApprovalTaskDto>> taskMap = Collections.emptyMap();
        if (!userContext.isAdmin && CollUtil.isNotEmpty(mainIds)) {
            List<String> instanceCodes = list.stream()
                    .map(PriceContractApplicationMain::getDef1)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .collect(Collectors.toList());
            taskMap = loadApprovalTasks(instanceCodes);
        }

        // 4.2 附件信息
        Map<Long, List<PriceContractApplicationMainFile>> fileMap = loadFilesByMainIds(mainIds);
        String customerName = priceContractApplicationMain != null ?
                priceContractApplicationMain.getCustomerName() : null;
        // 4.3 子表信息 (包含毛保比例计算逻辑)
        Map<Long, List<PriceContractApplicationSon>> sonMap = loadSonsWithGrossMargin(mainIds, customerName);

        // 4.4 审批意见 (基于SonId)
        List<Long> sonIds = sonMap.values().stream().flatMap(List::stream).map(PriceContractApplicationSon::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, PriceContractApplicationSon> approvalCommentMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(sonIds)) {
            approvalCommentMap = loadApprovalComments(sonIds);
        }

        // 4.5 孙表信息 (主商品与赠品)
        Map<Long, List<PriceContractApplicationGrandson>> grandsonMap = Collections.emptyMap();
        Map<Long, List<PriceContractApplicationGrandson>> giftMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(sonIds)) {
            String productCode = (priceContractApplicationMain != null &&
                    priceContractApplicationMain.getProductCode() != null) ?
                    priceContractApplicationMain.getProductCode() : null;
            String productName = (priceContractApplicationMain != null &&
                    priceContractApplicationMain.getProductName() != null) ?
                    priceContractApplicationMain.getProductName() : null;
            // 注意：这里不再使用主表的 productCode/name 作为过滤条件，因为它们属于不同的业务维度
            Map<String, Map<Long, List<PriceContractApplicationGrandson>>> grandsonMaps = loadGrandsonsBySonIds(sonIds,
                    productCode, productName);
            grandsonMap = grandsonMaps.get("main");
            giftMap = grandsonMaps.get("gift");
        }

        // 5. 组装数据
        for (PriceContractApplicationMain main : list) {
            // 5.1 设置审批状态
            setApprovalStatus(main, taskMap, userContext);

            // 5.2 设置附件
            main.setPriceContractApplicationMainFiles(fileMap.getOrDefault(main.getId(), Collections.emptyList()));

            // 5.3 设置子表及孙表
            List<PriceContractApplicationSon> sons = sonMap.getOrDefault(main.getId(), Collections.emptyList());
            fillSonDetails(sons, approvalCommentMap, grandsonMap, giftMap);

            // 5.4 排序：flag为1的排前面
            sons.sort((s1, s2) -> {
                String f1 = s1.getFlag() != null ? s1.getFlag() : "0";
                String f2 = s2.getFlag() != null ? s2.getFlag() : "0";
                return f2.compareTo(f1); // 降序
            });

            main.setPriceContractApplicationSons(sons);
        }

        return getDataTable(list);
    }

// ==================== 私有辅助方法 ====================

    /**
     * 获取当前用户上下文
     */
    private UserInfoContext getCurrentUserContext() {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserService.selectUserById(userId);
        return new UserInfoContext(userId, sysUser.getFeishuUserId(), SecurityUtils.isAdmin(userId));
    }

    /**
     * 批量加载审批任务
     */
    private Map<String, List<CostEstimationApprovalTaskDto>> loadApprovalTasks(List<String> instanceCodes) {
        Map<String, List<CostEstimationApprovalTaskDto>> taskMap = new HashMap<>();
        if (CollUtil.isEmpty(instanceCodes)) {
            return taskMap;
        }
        // 如果service支持批量查询最好，如果只能单个查，保持逻辑但建议后续优化service层
        for (String instanceCode : instanceCodes) {
            try {
                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(instanceCode);
                taskMap.put(instanceCode, taskList);
            } catch (Exception e) {
                log.warn("查询审批实例失败, instanceCode: {}", instanceCode, e);
            }
        }
        return taskMap;
    }

    /**
     * 批量加载附件
     */
    private Map<Long, List<PriceContractApplicationMainFile>> loadFilesByMainIds(List<Long> mainIds) {
        if (CollUtil.isEmpty(mainIds)) return Collections.emptyMap();

        // 建议：Service层增加 selectListByMainIds(List<Long> mainIds) 方法以提高性能
        PriceContractApplicationMainFile fileQuery = new PriceContractApplicationMainFile();
        List<PriceContractApplicationMainFile> allFiles = priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(fileQuery);

        return allFiles.stream()
                .filter(file -> file.getContractApplicationMainId() != null && mainIds.contains(file.getContractApplicationMainId()))
                .collect(Collectors.groupingBy(PriceContractApplicationMainFile::getContractApplicationMainId));
    }

    /**
     * 批量加载子表并计算毛保比例
     */
    private Map<Long, List<PriceContractApplicationSon>> loadSonsWithGrossMargin(List<Long> mainIds,
                                                                                 String customer) {
        if (CollUtil.isEmpty(mainIds)) return Collections.emptyMap();

        PriceContractApplicationSon sonQuery = new PriceContractApplicationSon();
        sonQuery.setCustomerName(customer);
        // 这里假设是查询所有关联的子表
        List<PriceContractApplicationSon> allSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(sonQuery);

        // 过滤出属于当前主表ID的子表
        List<PriceContractApplicationSon> filteredSons = allSons.stream()
                .filter(son -> son.getContractApplicationMainId() != null && mainIds.contains(son.getContractApplicationMainId()))
                .collect(Collectors.toList());

        if (filteredSons.isEmpty()) {
            return Collections.emptyMap();
        }
        //获取所有的客户名称
        List<String> customerNames = filteredSons.stream()
                .map(PriceContractApplicationSon::getCustomerName)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        Map<String, PriceGrossprotectPercentMapping> customerNameMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(customerNames)) {
            List<PriceGrossprotectPercentMapping> mappings = priceGrossprotectPercentMappingService.selectBatchByCustomerNames(customerNames);
            customerNameMap = mappings.stream().collect(Collectors.toMap(
                    PriceGrossprotectPercentMapping::getCustomerName,
                    Function.identity(),
                    (v1, v2) -> v1));
        }

        // 设置毛保比例
        for (PriceContractApplicationSon son : filteredSons) {
            String customerName = son.getCustomerName();
            PriceGrossprotectPercentMapping mapping = customerNameMap.get(customerName);

            BigDecimal channelPercent = (mapping != null && mapping.getChannelGrossPercent() != null)
                    ? mapping.getChannelGrossPercent() : BigDecimal.ZERO;
            BigDecimal dealerPercent = (mapping != null && mapping.getDealerGrossPercent() != null)
                    ? mapping.getDealerGrossPercent() : BigDecimal.ZERO;

            son.setChannelPartnerGrossMarginGuaranteeOriginal(channelPercent);
            son.setDistributorGrossMarginGuaranteeOriginal(dealerPercent);
        }

        return filteredSons.stream()
                .collect(Collectors.groupingBy(PriceContractApplicationSon::getContractApplicationMainId));
    }

    /**
     * 批量加载审批意见
     */
    private Map<Long, PriceContractApplicationSon> loadApprovalComments(List<Long> sonIds) {
        Map<Long, PriceContractApplicationSon> map = new HashMap<>();
        for (Long sonId : sonIds) {
            try {
                PriceContractApplicationSon comment = priceApprovalLogService.getApprovalComment(String.valueOf(sonId));
                if (comment != null) {
                    map.put(sonId, comment);
                }
            } catch (Exception e) {
                log.warn("获取审批意见失败，sonId: {}", sonId, e);
            }
        }
        return map;
    }

    /**
     * 批量加载孙表及赠品
     */
    private Map<String, Map<Long, List<PriceContractApplicationGrandson>>> loadGrandsonsBySonIds(List<Long> sonIds,
                                                                                                 String productCode,
                                                                                                 String productName) {
        PriceContractApplicationGrandson grandsonQuery = new PriceContractApplicationGrandson();
        // 同样，不建议在此处使用主表传过来的 productCode 过滤孙表，确保数据完整性
        grandsonQuery.setProductCode(productCode);
        grandsonQuery.setProductName(productName);
        List<PriceContractApplicationGrandson> allGrandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(grandsonQuery);

        // 过滤出属于当前SonId的数据
        List<PriceContractApplicationGrandson> filteredGrandsons = allGrandsons.stream()
                .filter(g -> g.getSonId() != null && sonIds.contains(g.getSonId()))
                .collect(Collectors.toList());
        // 分组：主商品和赠品
        Map<Long, List<PriceContractApplicationGrandson>> mainMap = new HashMap<>();
        Map<Long, List<PriceContractApplicationGrandson>> giftMap = new HashMap<>();

        for (PriceContractApplicationGrandson grandson : filteredGrandsons) {
            if (grandson != null) {
                if (grandson.getParentId() != null && Objects.equals(grandson.getParentId(), 0L)) {
                    // 主商品：parentId为0
                    Long sonId = grandson.getSonId();
                    if (sonId != null) {
                        mainMap.computeIfAbsent(sonId, k -> new ArrayList<>()).add(grandson);
                    }
                } else if (grandson.getParentId() != null && !Objects.equals(grandson.getParentId(), 0L)) {
                    // 赠品：parentId不为null且不为0
                    Long parentId = grandson.getParentId();
                    giftMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(grandson);
                }
            }
        }

        Map<String, Map<Long, List<PriceContractApplicationGrandson>>> result = new HashMap<>();
        result.put(MAIN_KEY, mainMap);
        result.put(GIFT_KEY, giftMap);
        return result;
    }

    /**
     * 设置审批状态
     */
    private void setApprovalStatus(PriceContractApplicationMain main,
                                   Map<String, List<CostEstimationApprovalTaskDto>> taskMap,
                                   UserInfoContext userContext) {
        if (userContext.isAdmin) {
            main.setDef2("0");
            return;
        }

        String instanceCode = main.getDef1();
        List<CostEstimationApprovalTaskDto> tasks = taskMap.getOrDefault(instanceCode, Collections.emptyList());

        boolean hasPendingTask = tasks.stream()
                .anyMatch(task -> userContext.openId.equals(task.getOpenId()) && "PENDING".equals(task.getStatus()));

        String taskId = tasks.stream()
                .filter(task -> userContext.openId.equals(task.getOpenId()) && "PENDING".equals(task.getStatus()))
                .map(CostEstimationApprovalTaskDto::getTaskId)
                .findFirst()
                .orElse(null);

        main.setDef2(hasPendingTask ? "1" : "0");
        main.setDef3(taskId);
    }

    /**
     * 填充子表详细信息
     */
    private void fillSonDetails(List<PriceContractApplicationSon> sons,
                                Map<Long, PriceContractApplicationSon> approvalCommentMap,
                                Map<Long, List<PriceContractApplicationGrandson>> grandsonMap,
                                Map<Long, List<PriceContractApplicationGrandson>> giftMap) {
        for (PriceContractApplicationSon son : sons) {
            Long sonId = son.getId();
            if (sonId == null) continue;

            // 审批意见
            PriceContractApplicationSon comment = approvalCommentMap.get(sonId);
            if (comment != null) {
                son.setPriceApprovalLog(comment.getPriceApprovalLog());
                son.setCommentList(comment.getCommentList());
                son.setPriceApprovalLogs(comment.getPriceApprovalLogs());
                son.setFlag(comment.getFlag());
            }

            // 孙商品
            List<PriceContractApplicationGrandson> grandsons = grandsonMap.getOrDefault(sonId, Collections.emptyList());
            for (PriceContractApplicationGrandson grandson : grandsons) {
                List<PriceContractApplicationGrandson> gifts = giftMap.getOrDefault(grandson.getId(), Collections.emptyList());
                grandson.setPriceContractApplicationGrandsons(gifts);
            }
            son.setPriceContractApplicationGrandsons(grandsons);
        }
    }

    /**
     * 内部类：用户上下文，减少参数传递
     */
    @Data
    @AllArgsConstructor
    private static class UserInfoContext {
        private String userId;
        private String openId;
        private boolean isAdmin;
    }



    @GetMapping("/sonList")
    public TableDataInfo list(PriceContractApplicationGrandson queryParam) {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserService.selectUserById(userId);
        String openId = sysUser.getFeishuUserId();
        boolean isAdmin = SecurityUtils.isAdmin(userId);

        //根据筛选条件查询其sonId
        List<Long> queryResult = priceContractApplicationGrandsonService.selectSonIdList(queryParam);

        // 如果没有符合条件的sonId，直接返回空结果
        if (queryResult.isEmpty()) {
            return getDataTable(Collections.emptyList());
        }
        startPage();
        // 1. 查询主要的孙表数据列表 (基础数据)，只查询sonId在queryResult中的数据
        List<PriceContractApplicationGrandson> grandsonList = priceContractApplicationGrandsonService.selectdetailList(queryParam);

        if (grandsonList.isEmpty()) {
            return getDataTable(grandsonList);
        }

        // 根据 approveNo 对数据进行分组，并为每组内的数据添加序号（不受分页影响）
        Map<String, List<PriceContractApplicationGrandson>> groupedByApproveNo = grandsonList.stream()
                .collect(Collectors.groupingBy(PriceContractApplicationGrandson::getApproveNo));

        // 为每组内的数据添加序号（基于数据库中的完整顺序）
        for (Map.Entry<String, List<PriceContractApplicationGrandson>> entry : groupedByApproveNo.entrySet()) {
            List<PriceContractApplicationGrandson> groupList = entry.getValue();
            // 为当前组的每一个元素设置序号 (从 1 开始)
            for (int i = 0; i < groupList.size(); i++) {
                // 使用 serialNum 字段存储序号
                groupList.get(i).setSerialNum(String.valueOf(i + 1));
            }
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
                    // 如果 grandson.getMainDef1() 是审批实例码，则此逻辑正确。
                    .map(PriceContractApplicationGrandson::getMainDef1)
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.toSet());
        }

        // 3. 批量查询关联数据
        // a. 批量查询所有相关的主品 (productNature = "1")
        Map<Long, List<PriceContractApplicationGrandson>> mainProductsBySonId = new HashMap<>();
        if (!sonIds.isEmpty()) {
            //  Service 和 Mapper 已支持根据 sonId 列表和 productNature 批量查询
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
            //获取明细id
            Long detailId = grandson.getSonId();
            String finalJudgmentResult = grandson.getFinalJudgmentResult();
            if (finalJudgmentResult != null && "0".equals(finalJudgmentResult)){
                grandson.setMechainsmStatus("0");
            }else {
                //根据机制id查询审批日志表，如果机制的审批结果全部为已通过，则为通过，如果机制的审批结果包含已拒绝，则为拒绝。
                PriceApprovalLog priceApprovalLog = new PriceApprovalLog();
                priceApprovalLog.setDetailId(detailId);
                List<PriceApprovalLog> approvalLogList = priceApprovalLogService.selectPriceApprovalLogList(priceApprovalLog);
                // 这是机制的审批日志集合
                boolean hasRejected = false;
                boolean hasApproved = false;

                for (PriceApprovalLog approvalLog : approvalLogList) {
                    //机制审批结果
                    String judgmentResult = approvalLog.getJudgmentResult();
                    if ("2".equals(judgmentResult)) { // 假设"2"代表已拒绝
                        hasRejected = true;
                        break; // 发现拒绝结果，直接跳出循环
                    } else if ("1".equals(judgmentResult)) { // 假设"1"代表已通过
                        hasApproved = true;
                    }
                }

                // 设置机制状态：如果存在拒绝则为拒绝状态，否则为通过状态
                if (hasRejected) {
                    grandson.setMechainsmStatus("2"); // 拒绝状态
                } else if (hasApproved) {
                    grandson.setMechainsmStatus("1"); // 通过状态
                } else {
                    grandson.setMechainsmStatus(""); // 无审批记录时显示为空值
                }

            }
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
        //获取所有的客户编码
        List<String> customerNames = grandsonList.stream().
                map(PriceContractApplicationGrandson::getCustomerName)
                .distinct().collect(Collectors.toList());
        List<PriceGrossprotectPercentMapping> mappings = priceGrossprotectPercentMappingService.selectBatchByCustomerNames(customerNames);

        // 将毛保比例数据转换为Map，便于快速查找
        Map<String, PriceGrossprotectPercentMapping> mappingMap = mappings.stream()
                .collect(Collectors.toMap(PriceGrossprotectPercentMapping::getCustomerName,
                        mapping -> mapping,
                        (existing, replacement) -> existing));

        // 遍历所有子表数据，设置对应的毛保比例
        for (PriceContractApplicationGrandson grandson : grandsonList) {
            String customerName = grandson.getCustomerName();
            if (StringUtils.isNotEmpty(customerName)) {
                PriceGrossprotectPercentMapping mapping = mappingMap.get(customerName);
                if (mapping != null) {
                    // 设置渠道商毛保比例
                    grandson.setChannelPartnerGrossMarginGuaranteeOriginal(mapping.getChannelGrossPercent());
                    // 设置经销商毛保比例
                    grandson.setDistributorGrossMarginGuaranteeOriginal(mapping.getDealerGrossPercent());
                }
            } else {
                // 渠道商毛保比例
                grandson.setChannelPartnerGrossMarginGuaranteeOriginal(BigDecimal.ZERO);
                // 经销商毛保比例
                grandson.setDistributorGrossMarginGuaranteeOriginal(BigDecimal.ZERO);
            }
        }
        String mechainsmStatus = queryParam.getMechainsmStatus();
        // 最后根据机制审批结果进行筛选
        if (mechainsmStatus != null && !mechainsmStatus.trim().isEmpty()) {
            grandsonList = grandsonList.stream()
                    .filter(grandson -> mechainsmStatus.equals(grandson.getMechainsmStatus()))
                    .collect(Collectors.toList());
        }
        return getDataTable(grandsonList);
    }


//    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
//    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, PriceContractApplicationGrandson priceContractApplicationGrandson) {
//        // startPage();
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
//                    // 只处理主品（productNature为"1"表示主品）
//                    if ("1".equals(grandsons.getProductNature())) {
//                        if (productNames.length() > 0) {
//                            productNames.append("&");
//                        }
//                        productNames.append(grandsons.getProductName());
//                    }
//                }
//                String mainProductNames = productNames.toString();
//                grandson.setActivityName(mainProductNames);
//            }
//        }
//
//        ExcelUtil<PriceContractApplicationGrandson> util = new ExcelUtil<PriceContractApplicationGrandson>(PriceContractApplicationGrandson.class);
//        util.exportExcel(response, grandsonList, "合同价格申请主表数据");
//    }

    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationGrandson priceContractApplicationGrandson) {
        List<PriceContractApplicationGrandson> grandsonList = priceContractApplicationGrandsonService.selectdetailList(priceContractApplicationGrandson);

        if (grandsonList == null || grandsonList.isEmpty()) {
            ExcelUtil<PriceContractApplicationGrandson> util = new ExcelUtil<>(PriceContractApplicationGrandson.class);
            util.exportExcel(response, new ArrayList<>(), "合同价格申请主表数据");
            return;
        }

        for (int i = 0; i < grandsonList.size(); i++) {
            PriceContractApplicationGrandson grandson = grandsonList.get(i);
            //获取明细id
            Long detailId = grandson.getSonId();
            String finalJudgmentResult = grandson.getFinalJudgmentResult();
            if (finalJudgmentResult != null && "0".equals(finalJudgmentResult)){
                grandson.setMechainsmStatus("0");
            }else {
                //根据机制id查询审批日志表，如果机制的审批结果全部为已通过，则为通过，如果机制的审批结果包含已拒绝，则为拒绝。
                PriceApprovalLog priceApprovalLog = new PriceApprovalLog();
                priceApprovalLog.setDetailId(detailId);
                List<PriceApprovalLog> approvalLogList = priceApprovalLogService.selectPriceApprovalLogList(priceApprovalLog);
                // 这是机制的审批日志集合
                boolean hasRejected = false;
                boolean hasApproved = false;

                for (PriceApprovalLog approvalLog : approvalLogList) {
                    //机制审批结果
                    String judgmentResult = approvalLog.getJudgmentResult();
                    if ("2".equals(judgmentResult)) { // 假设"2"代表已拒绝
                        hasRejected = true;
                        break; // 发现拒绝结果，直接跳出循环
                    } else if ("1".equals(judgmentResult)) { // 假设"1"代表已通过
                        hasApproved = true;
                    }
                }

                // 设置机制状态：如果存在拒绝则为拒绝状态，否则为通过状态
                if (hasRejected) {
                    grandson.setMechainsmStatus("2"); // 拒绝状态
                } else if (hasApproved) {
                    grandson.setMechainsmStatus("1"); // 通过状态
                } else {
                    grandson.setMechainsmStatus("0"); // 无审批记录或待审批状态
                }

            }
        }

        // 使用现有的查询方法，但只查询一次
        List<Long> allSonIds = grandsonList.stream()
                .map(PriceContractApplicationGrandson::getSonId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (!allSonIds.isEmpty()) {
            // 一次查询所有主品数据
            PriceContractApplicationGrandson query = new PriceContractApplicationGrandson();
            query.setProductNature("1");
            List<PriceContractApplicationGrandson> allMainProducts =
                    priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(query);

            // 过滤出相关的数据并按sonId分组
            Map<Long, List<String>> mainProductNamesBySonId = allMainProducts.stream()
                    .filter(item -> allSonIds.contains(item.getSonId()) && item.getProductName() != null)
                    .collect(Collectors.groupingBy(
                            PriceContractApplicationGrandson::getSonId,
                            Collectors.mapping(PriceContractApplicationGrandson::getProductName, Collectors.toList())
                    ));

            // 设置活动名称
            for (PriceContractApplicationGrandson grandson : grandsonList) {
                Long sonId = grandson.getSonId();
                if (sonId != null) {
                    List<String> productNames = mainProductNamesBySonId.get(sonId);
                    if (productNames != null && !productNames.isEmpty()) {
                        grandson.setActivityName(String.join("&", productNames));
                    }
                }
            }
        }

        ExcelUtil<PriceContractApplicationGrandson> util = new ExcelUtil<>(PriceContractApplicationGrandson.class);
        util.exportExcel(response, grandsonList, "合同价格申请主表数据");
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

        // 数据验证前置
        List<String> validationErrors = validateContractData(priceContractApplicationMain);
        if (!validationErrors.isEmpty()) {
            String errorMsg = String.join("", validationErrors);
            errorMsg = errorMsg + "<p>以上二手价为空或者为0,请联系李姝璇维护</p>";
            String newMsg = "<p>" + errorMsg + "</p>";
            return AjaxResult.error(newMsg);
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
            //TODO:异常判断需优化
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
            //审批时间的时区差异
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String now = sdf.format(nowDate);
            priceContractApplicationMain.setDef4(now);
            priceContractApplicationMain.setFinalJudgmentResult("0");

        } else {
            priceContractApplicationMain.setFinalJudgmentResult("-1");
        }


        // 上传附件列表
        List<PriceContractApplicationMainFile> mainFiles = priceContractApplicationMain.getPriceContractApplicationMainFiles();
        if (Objects.nonNull(mainFiles) && !mainFiles.isEmpty()) {
            for (PriceContractApplicationMainFile file : mainFiles) {
                file.setContractApplicationMainId(applicationMainId);
                priceContractApplicationMainFileService.insertPriceContractApplicationMainFile(file);
            }
        }

        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (Objects.nonNull(sons) && !sons.isEmpty()) {
            try {
                for (PriceContractApplicationSon son : sons) {
                    try {
                        // 机制子表数据处理
                        long sonId = IdUtil.getSnowflakeNextId();
                        son.setId(sonId);
                        son.setContractApplicationMainId(applicationMainId);
                        son.setGrossMargin((BigDecimal) son.getParams().get("grossMargin"));

                        // 新客户自动保存
                        insertCustomer(son, priceContractApplicationMain.getChannel());

                        // 商品明细列表处理
                        List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                        if (grandsons != null && !grandsons.isEmpty()) {
                            for (PriceContractApplicationGrandson grandson : grandsons) {
                                try {
                                    long grandsonId = IdUtil.getSnowflakeNextId();
                                    grandson.setId(grandsonId);
                                    grandson.setSonId(sonId);
                                    grandson.setMainId(applicationMainId);

                                    // 插入商品明细
                                    int result = priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(grandson);
                                    if (result <= 0) {
                                        log.warn("商品明细插入失败，sonId: {}, grandsonId: {}", sonId, grandsonId);
                                    }
                                    // 商品明细赠品/货返品处理
                                    List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                                    if (gifts != null && !gifts.isEmpty()) {
                                        for (PriceContractApplicationGrandson gift : gifts) {
                                            try {
                                                long giftId = IdUtil.getSnowflakeNextId();
                                                gift.setId(giftId);
                                                gift.setSonId(sonId);
                                                gift.setMainId(applicationMainId);
                                                gift.setParentId(grandsonId);

                                                int giftResult = priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(gift);
                                                if (giftResult <= 0) {
                                                    log.warn("赠品/货返品插入失败，giftId: {}", giftId);
                                                }
                                            } catch (Exception e) {
                                                log.error("处理赠品/货返品数据异常，gift: {}", gift, e);
                                                throw new RuntimeException("赠品数据处理失败: " + e.getMessage(), e);
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    log.error("处理商品明细数据异常，grandson: {}", grandson, e);
                                    throw new RuntimeException("商品明细处理失败: " + e.getMessage(), e);
                                }
                            }
                        }

                        // 机制列表插入操作
                        int sonResult = priceContractApplicationSonService.insertPriceContractApplicationSon(son);
                        if (sonResult <= 0) {
                            log.warn("机制子表插入失败，sonId: {}", sonId);
                        }

                    } catch (Exception e) {
                        log.error("处理机制子表数据异常，son: {}", son, e);
                        throw new RuntimeException("机制数据处理失败: " + e.getMessage(), e);
                    }
                }
            } catch (Exception e) {
                log.error("处理所有机制子表数据时发生异常", e);
                throw new RuntimeException("数据保存失败: " + e.getMessage(), e);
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

    /**
     * 验证合同数据的有效性
     * @param priceContractApplicationMain 合同申请主表数据
     * @return 验证错误列表
     */
    private List<String> validateContractData(PriceContractApplicationMain priceContractApplicationMain) {
        List<String> validationErrors = new ArrayList<>();

        // 验证机制子列表数据
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (Objects.nonNull(sons) && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {
                // 验证商品明细列表数据
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                String incentiveType = son.getIncentiveType();
                //如果配赠类型为指定品配置，则必须添加赠品
                if ("2".equals(incentiveType)){
                    //grandsons中必须有产品性质为2的数据
                    if (grandsons.stream().noneMatch(g -> "2".equals(g.getProductNature()))) {
                        throw new RuntimeException("请添加赠品");
                    }
                }
                if (grandsons != null && !grandsons.isEmpty()) {
                    for (PriceContractApplicationGrandson grandson : grandsons) {
                        BigDecimal secondHandPrice = grandson.getSecondHandPrice();
                        String productName = grandson.getProductName();
                        String productCode = grandson.getProductCode();
                        String productSpec = grandson.getProductSpec();

                        if (Objects.isNull(secondHandPrice) || secondHandPrice.compareTo(BigDecimal.ZERO) <= 0) {
                            validationErrors.add("<p>【" + productCode + "】" + " " + productName + " " + productSpec + "</p>");
                        }

                        // 验证赠品/货返品数据
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            for (PriceContractApplicationGrandson gift : gifts) {
                                BigDecimal giftSecondHandPrice = gift.getSecondHandPrice();
                                String giftProductName = gift.getProductName();
                                String giftProductCode = gift.getProductCode();
                                String giftProductSpec = gift.getProductSpec();

                                if (Objects.isNull(giftSecondHandPrice) || giftSecondHandPrice.compareTo(BigDecimal.ZERO) <= 0) {
                                    validationErrors.add("<p>【" + giftProductCode + "】" + " " + giftProductName + " " + giftProductSpec + "</p>");
                                }
                            }
                        }
                    }
                }
            }
        }

        return validationErrors;
    }


    public void insertCustomer(PriceContractApplicationSon son, String channel) {
        //新客户自动保存
        String customerCode = son.getCustomerCode();
        if (Objects.isNull(customerCode) && channel.equals("3") && Objects.nonNull(son.getChannelPartnerGrossMarginGuarantee())
                && Objects.nonNull(son.getDistributorGrossMarginGuarantee())) {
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
            TextMessage textMessage = new TextMessage("37gadf6e", "【白羽】，" +
                        "您收到了一条毛保比例映射客户信息,客户名称：【" + son.getCustomerName() + "】请及时处理！");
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
            } else {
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
            List<String> errorMessagesList = new ArrayList<>();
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
                    insertCustomer(son, priceContractApplicationMain.getChannel());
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
                        List<String> errorMessages = handleGrandsonData(son, i);
                        errorMessagesList.addAll(errorMessages);
                    } else {
                        // 新增机制子表数据
                        son.setGrossMarginEvaluation(null);
                        priceContractApplicationSonService.insertPriceContractApplicationSon(son);
                        // 处理商品明细列表
                        List<String> errorMessages = handleGrandsonData(son, i);
                        errorMessagesList.addAll(errorMessages);
                        if (son.getId() != null) {
                            updatedSonIds.add(son.getId());
                        }
                        log.info("新增机制子表，新ID: {}", son.getId());
                    }
                }
                if (!errorMessagesList.isEmpty()){
                    String errorMsg = String.join("\n", errorMessagesList);
                    errorMsg = errorMsg + ",请联系李姝璇维护";
                    return AjaxResult.error(errorMsg);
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
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("/cancelApproval")
    public AjaxResult cancelApproval(@RequestBody JSONObject jsonObject) {
        String instanceCode = jsonObject.getString("instanceCode");
        if (Objects.isNull(instanceCode)) {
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

        if (costEstimationApprovalTaskDtos.size() > 1) {
            throw new RuntimeException("当前审批任务已经被审批,无法撤销");
        }
        String approvalCode = feishuConfig.getApprovalCodeXX();
        String userId = SecurityUtils.getUserId();
        boolean result = feishuApprovalService.cancelApprovalInstance(approvalCode, instanceCode, userId);
        PriceContractApplicationMain priceContractApplicationMain = new PriceContractApplicationMain();
        priceContractApplicationMain.setDef1(instanceCode);
        //机制状态为已撤回
        priceContractApplicationMain.setFinalJudgmentResult("6");
        priceContractApplicationMainService.updateStatusByDef1(priceContractApplicationMain);
        if (result) {
            return AjaxResult.success("撤销成功");
        } else {
            return AjaxResult.error("撤销失败");
        }
    }

    /**
     * 处理商品明细数据（包括新增、更新和删除）
     */
    private List<String> handleGrandsonData(PriceContractApplicationSon son, int sonIndex) {
        Long sonId = son.getId();
        Long mainId = son.getContractApplicationMainId();
        List<String> errorMessages = new ArrayList<>();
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
                    BigDecimal secondHandPrice = grandson.getSecondHandPrice();
                    String productName = grandson.getProductName();
                    String productCode = grandson.getProductCode();
                    String productSpec = grandson.getProductSpec();
                    if (Objects.isNull(secondHandPrice) || secondHandPrice.compareTo(BigDecimal.ZERO) <= 0) {
                        errorMessages.add(productCode + " " + productName + " " + productSpec + "的二手价为空或者为0");
                    }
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
        return errorMessages;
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
     * 删除合同价格及机制和商品数据
     */
//    @PreAuthorize("@ss.hasPermi('pricecontract:main:remove')")
//    @Log(title = "合同价格申请主表", businessType = BusinessType.DELETE)
    @PutMapping("/delete")
    @Anonymous
    public AjaxResult remove(@RequestBody List<String> ids) {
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
                String businessScenarioStr = son.getBusinessScenario();

                // 商品明细列表（主品+赠品）
                List<PriceContractApplicationGrandson> allMaterials = new ArrayList<>();
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                String incentiveType = son.getIncentiveType();
                //如果配赠类型为指定品配置，则必须添加赠品
                if ("2".equals(incentiveType)){
                    //grandsons中必须有产品性质为2的数据
                    if (grandsons.stream().noneMatch(g -> "2".equals(g.getProductNature()))) {
                        throw new RuntimeException("请添加赠品");
                    }
                }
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
                    // 判断货返品是否与任意一个主品相同（基于产品编码）
                    Optional<PriceContractApplicationGrandson> sameMainProduct = mainMaterials.stream()
                            .filter(mainMaterial ->
                                    mainMaterial.getProductCode() != null &&
                                            mainMaterial.getProductCode().equals(returnOfgoodsMaterial.getProductCode())
                            )
                            .findFirst();
                    if (sameMainProduct.isPresent()) {
                        // 如果与主品相同，则数量 = 【主品1的申请单位供货价*数量+主品2的申请单位供货价*数量】 * 返货比例 / 对应主品的申请单位供货价
                        PriceContractApplicationGrandson mainProduct = sameMainProduct.get();
                        BigDecimal mainProductAppliedUnitPrice = mainProduct.getAppliedSupplyPrice() == null ? BigDecimal.ONE : mainProduct.getAppliedSupplyPrice();
                        // 防止除零异常
                        if (mainProductAppliedUnitPrice.compareTo(BigDecimal.ZERO) == 0) {
                            mainProductAppliedUnitPrice = BigDecimal.ONE;
                        }
                        // 计算逻辑：(申请供货价 * 返货比例) / 对应主品的申请单位供货价
                        BigDecimal returnOfgoodsNum = appliedSupplyPrice.multiply(son.getRebateGoodsRatio())
                                .divide(mainProductAppliedUnitPrice, 2, RoundingMode.HALF_UP);
                        returnOfgoodsMaterial.setQuantity(returnOfgoodsNum);
                    } else {
                        //A.货返品"产品编码"不同于本机制主品对应编码时=[(主品1的申请单位供货价*数量+主品2的申请单位供货价*数量)*返货比例)]/货返品价值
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

                // 所有主品成本单价 * 数量 之和
                BigDecimal mainProductTotalCost = mainMaterials.stream()
                        .map(item -> item.getInventoryCost().multiply(item.getQuantity()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 所有货返品成本单价* 数量 之和
                BigDecimal returnOfGoodsTotalCost = returnOfgoodsMaterials.stream()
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
                BigDecimal channelPartnerGrossMarginGuarantee = son.getChannelPartnerGrossMarginGuarantee() == null ? BigDecimal.ZERO : son.getChannelPartnerGrossMarginGuarantee();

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

                // 所有主品二手价求和
                BigDecimal mainTotalSecondHandPriceNum = mainMaterials.stream().map(item -> item.getSecondHandPrice().multiply(item.getQuantity())).reduce(BigDecimal.ZERO, BigDecimal::add);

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
                    case "1":
                        // 分销
                        // 配赠类型：原品配赠
                        if ("1".equals(incentiveType)) {
                            // 原品配赠
                            // (申请供货价-申请供货价*返货比例-返现金额)/(1+配赠比例)
//                            supplyBasePrice = appliedSupplyPrice
//                                    .subtract(appliedSupplyPrice.multiply(rebateGoodsRatio))
//                                    .subtract(rebateCashAmount)
//                                    .subtract(appliedSupplyPrice.multiply(son.getAnnualRebateRate()))
//                                    .divide(BigDecimal.ONE.add(incentiveRatio), 2, RoundingMode.HALF_UP);
                            // 供货底价 = (申请供货价-返现金额)
                            supplyBasePrice = appliedSupplyPrice.subtract(rebateCashAmount);
                            //供货底价折扣率
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);
                            // 满足毛保要求的最低价格
                            minPriceForGmgTemp = calculateMinPriceForGmg(
                                    supplyBasePrice, mainTerminalSalesArea,
                                    distributorGrossMarginGuarantee, channelPartnerGrossMarginGuarantee
                            );
                        } else if ("2".equals(incentiveType)) {
                            // 配赠类型：指定品牌配赠
                            // 【申请供货价-①非同品赠品二手价*数量-申请供货价*返货比例-返现金额】
                            // ①非同品赠品二手价:【不包含原品,可通过物料档案""产品标准名称""判断】
//                            supplyBasePrice = appliedSupplyPrice
//                                    .subtract(giftSecondHandPriceSubtotal)
//                                    .subtract(appliedSupplyPrice.multiply(rebateGoodsRatio))
//                                    .subtract(rebateCashAmount)
//                                    .subtract(appliedSupplyPrice.multiply(son.getAnnualRebateRate()))
//                                    .setScale(2, RoundingMode.HALF_UP);
                            // 供货底价 = (申请供货价-返现金额)
                            supplyBasePrice = appliedSupplyPrice.subtract(rebateCashAmount);
                            //供货底价折扣率
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);

                            // 满足毛保要求的最低价格
                            minPriceForGmgTemp = calculateMinPriceForGmg(
                                    supplyBasePrice, mainTerminalSalesArea,
                                    distributorGrossMarginGuarantee, channelPartnerGrossMarginGuarantee
                            );
                        } else if ("4".equals(incentiveType)) {
                            // 配赠类型:无
                            //申请供货价-申请供货价*返货比例-返现金额
//                            supplyBasePrice = appliedSupplyPrice
//                                    .subtract(appliedSupplyPrice.multiply(rebateGoodsRatio))
//                                    .subtract(rebateCashAmount)
//                                    .subtract(appliedSupplyPrice.multiply(son.getAnnualRebateRate()))
//                                    .setScale(2, RoundingMode.HALF_UP);
                            // 供货底价 = (申请供货价-返现金额)
                            supplyBasePrice = appliedSupplyPrice.subtract(rebateCashAmount);
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);

                            // 满足毛保要求的最低价格
                            minPriceForGmgTemp = calculateMinPriceForGmg(
                                    supplyBasePrice, mainTerminalSalesArea,
                                    distributorGrossMarginGuarantee, channelPartnerGrossMarginGuarantee
                            );
                        } else {
                            throw new RuntimeException("当前配赠类型：" + incentiveType + "未维护供计算公式,请联系财务信息部李旗!");
                        }
                        break;

                    case "2": // 京东
                        // 京东①-④ 京东限制只能单主品【申请供货价-非同品赠品的单位二手价*其数量】（最初版本）
                        if ("1".equals(businessScenarioStr) || "2".equals(businessScenarioStr) ||
                                "3".equals(businessScenarioStr) || "4".equals(businessScenarioStr)) {
//                            supplyBasePrice = appliedSupplyPrice.subtract(giftSecondHandPriceSubtotal).setScale(2, RoundingMode.HALF_UP);
                            //供货底价=申请供货价（赵永霞修改）
                            supplyBasePrice = appliedSupplyPrice;
                        } else if ("5".equals(businessScenarioStr) || "6".equals(businessScenarioStr) || "7".equals(businessScenarioStr)) {
                            // 京东⑤-⑦ 申请供货价
                            supplyBasePrice = appliedSupplyPrice.setScale(2, RoundingMode.HALF_UP);
                        } else {
                            throw new RuntimeException("当前业务场景：" + businessScenarioStr + "未维护供计算公式,请联系财务信息部李旗!");
                        }

                        supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);
                        minPriceForGmgTemp = supplyBasePrice.divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP);
                        break;

                    case "3": // CS/KA
                        // 供货价/（1+配赠比例+返货比例）
                        supplyBasePrice = appliedSupplyPrice
                                .divide(BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio), 10, RoundingMode.HALF_UP)
                                .setScale(2, RoundingMode.HALF_UP);

                        // 防止除零异常
                        BigDecimal totalRetailPrice = retailPriceSum.add(giftRetailPriceSum);
                        if (totalRetailPrice.compareTo(BigDecimal.ZERO) != 0) {
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP);
                        } else {
                            supplyBasePriceRatio = BigDecimal.ZERO;
                        }

                        // 防止除零异常
                        BigDecimal distributorFactor = BigDecimal.ONE.subtract(distributorGrossMarginGuarantee);
                        BigDecimal channelPartnerFactor = BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee);
                        if (distributorFactor.compareTo(BigDecimal.ZERO) != 0 && channelPartnerFactor.compareTo(BigDecimal.ZERO) != 0) {
                            minPriceForGmgTemp = supplyBasePrice
                                    .divide(distributorFactor, 10, RoundingMode.HALF_UP)
                                    .divide(channelPartnerFactor, 10, RoundingMode.HALF_UP)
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



                // 原供货折扣
                //son.setOriginalSupplyDiscount(originalSupplyPrice.divide(retailPriceSum, 4, RoundingMode.HALF_UP));
                //申请供货折扣
//                son.setAppliedSupplyDiscount(appliedSupplyPrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));

                if (totalRetailPriceNum.compareTo(BigDecimal.ZERO) != 0) {
                    son.setAppliedSupplyDiscount(appliedSupplyPrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));
                } else {
                    son.setAppliedSupplyDiscount(BigDecimal.ZERO); // 当零售价总和为0时，设置折扣为0
                }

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
                BigDecimal annualRebateRate = son.getAnnualRebateRate();
                if (Objects.isNull(annualRebateRate)) {
                    annualRebateRate = BigDecimal.ZERO;
                }
                switch (mainChannel) {
                    case "1":
                        // 分销
                        // 毛利率 =（收入 - 成本）/ 收入
                        // ①收入 =（申请单位供货价 * 数量 - 返现金额）/（1 + 税率）
                        BigDecimal income = appliedSupplyPrice.subtract(rebateCashAmount)
                                .divide(BigDecimal.ONE.add(tax), 2, RoundingMode.HALF_UP);

                        // 动态部分成本：运输费 + 税费
                        BigDecimal variableCost;
                        if ("1".equals(incentiveType)) {
                            // 配赠类型：原品配赠
                            // 成本 = 产品成本 + 运输费 + 税费
                            // = (主品成本单价 * 数量 * (1 + 配赠比例) + 货返品成本单价 * 数量) + 收入 * 运输费费比（0.6%）+ 收入 * 税费费比（1.3%）
                            BigDecimal productCost = mainProductTotalCost.multiply(BigDecimal.ONE.add(incentiveRatio))
                                    .add(returnOfGoodsTotalCost).add(mainProductTotalCost.multiply(annualRebateRate));
                            variableCost = income.multiply(transportationCostRatio.add(taxRateCoefficient));
                            grossProfitMargin = income.subtract(productCost.add(variableCost))
                                    .divide(income, 4, RoundingMode.HALF_UP);

                        } else if ("2".equals(incentiveType) || "4".equals(incentiveType)) {
                            // 配赠类型：指定品牌配赠 或 无
                            // 成本 = 产品成本 + 运输费 + 税费
                            // = 成本单价 * 数量(含赠品及货返品) + 收入 * 运输费费比（0.6%）+ 收入 * 税费费比（1.3%）
                            variableCost = income.multiply(transportationCostRatio.add(taxRateCoefficient));
                            grossProfitMargin = income.subtract(totalCost.add(variableCost).
                                            add(mainProductTotalCost.multiply(annualRebateRate)))
                                    .divide(income, 4, RoundingMode.HALF_UP);

                        } else {
                            throw new RuntimeException("当前配赠类型：" + incentiveType + "未维护供计算公式,请联系财务信息部李旗!");
                        }
                        break;

                    case "2":
                        // 京东
                        // TODO: 补充逻辑或保持空实现
                        break;

                    case "3":
                        // CS/KA
                        // 毛利率 =（收入 - 成本）/ 收入
                        // ①收入 = 申请供货单价 * 数量合计 /（1 + 税率）
                        BigDecimal incomeKa = appliedSupplyPrice.divide(BigDecimal.ONE.add(tax), 2, RoundingMode.HALF_UP);
                        log.info("税率：{}", tax);

                        // ②成本 = 产品成本 + 运输费 + 税费
                        // = 成本单价 * 数量 *（1 + 配赠比例 + 返利比例）+ 收入 * 运输费费比 + 收入 * 税费费比
                        BigDecimal fixedCostKa = totalCost.multiply(BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio));
                        BigDecimal variableCostKa = incomeKa.multiply(transportationCostRatio.add(taxRateCoefficient));
                        grossProfitMargin = incomeKa.subtract(fixedCostKa.add(variableCostKa))
                                .divide(incomeKa, 4, RoundingMode.HALF_UP);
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
                //获取满足毛保要求的最低价格
                BigDecimal minPriceForGmg = Optional.ofNullable(son.getMinPriceForGmg()).orElse(BigDecimal.ZERO);
                BigDecimal sonSecondHandPriceSum = BigDecimal.ZERO;
                //1、分销; 2、京东; 3、CS/KA
                if ("2".equals(mainChannel) || "3".equals(mainChannel)) {
                    //机制二手价合计 （CS/KA、京东）
                    sonSecondHandPriceSum = Optional.ofNullable(son.getSecondHandPriceSum()).orElse(BigDecimal.ZERO);
                    son.setSecondHandPriceSum(sonSecondHandPriceSum);
                } else if ("1".equals(mainChannel)) {
                    //机制二手价合计 （分销）
                    //机制二手价合计 = 原二手价合计 + (年框货返比例 × 所有主品二手价*数量之和)
                    sonSecondHandPriceSum = Optional.ofNullable(son.getSecondHandPriceSum())
                            .orElse(BigDecimal.ZERO).add(annualRebateRate.multiply(mainTotalSecondHandPriceNum));
                    log.info("原二手价合计：{}", sonSecondHandPriceSum);
                    log.info("年度返利比例：{}", annualRebateRate);
                    log.info("所有主品二手价*数量之和：{}", mainTotalSecondHandPriceNum);
                    son.setSecondHandPriceSum(sonSecondHandPriceSum);
                }
                //最低价与二手价差额
                BigDecimal difference = minPriceForGmg.subtract(sonSecondHandPriceSum).setScale(2, RoundingMode.HALF_UP);
                son.setDef2(String.valueOf(difference));

                // 二手价评估结果
                switch (mainChannel) {
                    case "1":
                    case "2":
                        //secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(secondHandPriceSum) >= 0 ? "1" : "2";
                        //break;
                    case "3":
                        secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(sonSecondHandPriceSum) >= 0 ? "1" : "2";
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护二手价评估计算公式,请联系财务信息部李旗!");
                }
                son.setSecondHandPriceEvaluation(secondHandPriceEvaluation);

                if (totalRetailPriceNum.compareTo(BigDecimal.ZERO) != 0) {
                    son.setAppliedSupplyDiscount(appliedSupplyPrice.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));
                } else {
                    son.setAppliedSupplyDiscount(BigDecimal.ZERO); // 当零售价总和为0时，设置折扣为0
                }



                // 京东新增货品类别场景
                String def3 = son.getDef3();
                // 礼盒
                if(StringUtils.isNotEmpty(def3) && "1".equals(def3)) {
                    // 申请供货价
                    Object appliedSupplyPrice1 = son.getParams().get("appliedSupplyPrice");

                    if(appliedSupplyPrice1 == null){
                      throw new RuntimeException("货品类型为礼盒的机制,申请供货价不能为空!");
                    }

                    BigDecimal appliedSupplyPrice2  =  BigDecimal.valueOf(Double.parseDouble(appliedSupplyPrice1.toString()));
                    // appliedSupplyPrice 格式转换为 BigDecimal

                    // 申请供货价
                    son.setAppliedSupplyPrice(appliedSupplyPrice2);
                    // 供货底价
                    son.setSupplyFloorPrice(appliedSupplyPrice2);
                    if (totalRetailPriceNum.compareTo(BigDecimal.ZERO) != 0) {
                        // 申请单位供货折扣率
                        son.setAppliedSupplyDiscount(appliedSupplyPrice2.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));
                        // 供货底价折扣率
                        son.setSupplyFloorDiscountRate(appliedSupplyPrice2.divide(totalRetailPriceNum, 4, RoundingMode.HALF_UP));
                    } else {
                        son.setAppliedSupplyDiscount(BigDecimal.ZERO);
                        son.setSupplyFloorDiscountRate(BigDecimal.ZERO);
                    }
                    //满足毛保要求的最低价格
                    son.setMinPriceForGmg(appliedSupplyPrice2.divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP));

                    //最低价与二手价差额
                    BigDecimal difference1 =  son.getMinPriceForGmg().subtract(sonSecondHandPriceSum).setScale(2, RoundingMode.HALF_UP);
                    son.setDef2(String.valueOf(difference1));
                    // 二手价评估结果
                    secondHandPriceEvaluation = son.getMinPriceForGmg().compareTo(sonSecondHandPriceSum) >= 0 ? "1" : "2";
                    son.setSecondHandPriceEvaluation(secondHandPriceEvaluation);

                }
            }
        }


        return priceContractApplicationMain;
    }

    // 提取公共方法：计算最低GMG价格
    private BigDecimal calculateMinPriceForGmg(BigDecimal supplyBasePrice, String mainTerminalSalesArea,
                                               BigDecimal distributorGrossMarginGuarantee, BigDecimal channelPartnerGrossMarginGuarantee) {
        if ("1".equals(mainTerminalSalesArea)) {
            return supplyBasePrice
                    .divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP)
                    .divide(BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee), 2, RoundingMode.HALF_UP);
        } else {
            return BigDecimal.ZERO;
        }
    }

}
