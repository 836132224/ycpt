package com.ruoyi.approval.main.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.detail.vo.SysUserDetails;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.mapper.CostEstimationApprovalDetailsFlowMapper;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.domain.NodeMapping;
import com.ruoyi.approval.main.dto.ApprovalRequestDto;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.mapper.NodeMappingMapper;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.approval.main.vo.ApprovalProcessVo;
import com.ruoyi.common.AsynService;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.constant.FlowableStatus;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.FeishuApiException;
import com.ruoyi.common.flowable.dto.BotMessageDTO;
import com.ruoyi.common.flowable.dto.InstanceDTO;
import com.ruoyi.common.flowable.utils.FeishulApprovalUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.RedisSequenceGenerator;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.flowable.domain.WfCurrentTaskInfo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.service.IWfProcessService;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.TaskUtils;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.packprice.mapper.CostEstimationInPackPriceMapper;
import com.ruoyi.packprice.mapper.CostEstimationOutPackPriceMapper;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.mapper.PriceContractApplicationMainMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.domain.CostEstimationProductFile;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import com.ruoyi.resultprice.mapper.CostEstimationCalculationResultMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import com.ruoyi.utils.ApiWorkdayCalculator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.UserTask;
import org.flowable.common.engine.api.io.InputStreamProvider;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.ruoyi.common.utils.PageUtils.startPage;

/**
 * 成本测算审批主Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
@Slf4j
public class CostEstimationApprovalMainServiceImpl extends FlowServiceFactory implements ICostEstimationApprovalMainService {
    @Autowired
    private CostEstimationApprovalMainMapper costEstimationApprovalMainMapper;

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;

    @Autowired
    private CostEstimationApprovalDetailsFlowMapper costEstimationApprovalDetailsFlowMapper;

    @Autowired
    private CostEstimationCalculationResultMapper costEstimationCalculationResultMapper;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private SysUserRoleMapper sysUserRolesMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService detailsService;

    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @Autowired
    private PriceContractApplicationMainMapper priceContractApplicationMainMapper;

    private String feishuApiUrl = "https://open.feishu.cn/open-apis";

    @Autowired
    private NodeMappingMapper nodeMappingMapper;

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper costEstimationApprovalInstanceDetailMapper;

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisSequenceGenerator redisSequenceGenerator;

    @Autowired
    private AsynService asynService;

    @Autowired
    private CostEstimationInPackPriceMapper costEstimationInPackPriceMapper;

    @Autowired
    private CostEstimationOutPackPriceMapper costEstimationOutPackPriceMapper;

    @Autowired
    private IWfProcessService wfProcessService;

    @Autowired
    private IWfTaskService wfTaskService;

    @Resource
    private FeishulApprovalUtil feishulApprovalUtil;

    @Autowired
    private RedisCache redisCache;

    // 缓存流程节点信息，避免重复解析BPMN
    private final Map<String, List<Map<String, String>>> processNodeCache = new ConcurrentHashMap<>();

    @Value("${app.prefix-url}")
    private String prefixUrl;

    @Value("${app.costCalculationCode}")
    private String costCalculationCode;

    /**
     * 查询成本测算审批主
     *
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    @Override
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id) {
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainById(id);
        Long Id = costEstimationApprovalMain.getId();
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(Id));
        List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            Long productId = costEstimationApprovalDetails.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            if (Objects.nonNull(String.valueOf(costEstimationApprovalDetails.getId()))) {
                //costEstimationProduct.setDef2(String.valueOf(costEstimationApprovalDetails.getId()));
                costEstimationProductList.add(costEstimationProduct);
            }
        }
        //产品数据纳入对应审批主表中
//            estimationApprovalMain.setCostEstimationApprovalDetailsList(costEstimationApprovalDetailsList);
        costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
        return costEstimationApprovalMain;
    }

    /**
     * 查询成本测算审批主列表新
     *
     * @param costEstimationApprovalMain 成本测算审批
     * @return 成本测算审批
     */
    @Override
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainListNew(CostEstimationApprovalMain costEstimationApprovalMain) {
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        List<String> roleKeyList = sysRoleList.stream()
                .flatMap(s -> Arrays.stream(s.getRoleKey().split(","))).collect(Collectors.toList());
        if (roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("cost_result")) {
            costEstimationApprovalMain.getParams().put("isManager", "1");
        }
        if (roleKeyList.contains("admin") || roleKeyList.contains("systemManager") ) {
            costEstimationApprovalMain.getParams().put("isView", "1");
        }
        costEstimationApprovalMain.setUserName(TaskUtils.getUsername());
        //查看当前用户参与流程
        String currentUserId = TaskUtils.getUserId();
        costEstimationApprovalMain.setUserId(TaskUtils.getUserId());
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainListNew(costEstimationApprovalMain);
        for (CostEstimationApprovalMain main : list) {
            String approvalId = main.getApprovalId();
            List<WfCurrentTaskInfo> wfCurrentTaskInfos = wfTaskService.getCurrentTasksByProcessInstanceId(approvalId);
            // 设置任务ID和审批权限标识
            if (CollectionUtil.isNotEmpty(wfCurrentTaskInfos)) {
                // 流程处于活跃状态，设置当前任务ID（取第一个任务的ID）
                main.setTaskId(wfCurrentTaskInfos.get(0).getTaskId());
                // 判断当前用户是否具有审批权限
                boolean hasApprovalPermission = false;
                for (WfCurrentTaskInfo taskInfo : wfCurrentTaskInfos) {
                    List<String> assigneeIds = taskInfo.getUnifiedCandidateUserIds();
                    log.debug("流程任务处理人ID列表: {}, 当前用户ID: {}", assigneeIds, currentUserId);

                    if (assigneeIds != null && assigneeIds.contains(currentUserId)) {
                        hasApprovalPermission = true;
                        log.debug("用户在任务ID: {} 上具有审批权限，审批ID: {}", taskInfo.getTaskId(), approvalId);
                        break;
                    }
                }

                if (hasApprovalPermission) {
                    // 当前用户是某个任务的处理人，具备审批权限
                    main.setFlag("0");
                    log.debug("用户具有当前流程的审批权限，审批ID: {}", approvalId);
                } else {
                    // 当前用户不是任何任务的处理人，不具备审批权限
                    main.setFlag("1");
                    log.debug("用户不具备当前流程的审批权限，审批ID: {}", approvalId);
                }
            } else {
                // 流程已结束或不存在活跃任务
                main.setTaskId(null);
                // 流程结束，无审批权限
                main.setFlag("1");
                log.debug("流程已结束或无活跃任务，用户不具备审批权限，审批ID: {}", approvalId);
            }
        }
        return list;
    }

    @Override
    public Map<String, Object> selectTodoList(CostEstimationApprovalMain costEstimationApprovalMain) {
        Map<String, Object> result = new HashMap<>();
        //提交数量
        Integer cbCount = costEstimationApprovalMainMapper.submitCount(SecurityUtils.getUsername());
        result.put("成本测算系统已提交审批数", cbCount != null ? cbCount : 0);
        costEstimationApprovalMain.setUserId(TaskUtils.getUserId());
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainMapper.selectTodoList(costEstimationApprovalMain);
        for (CostEstimationApprovalMain main : list) {
            List<CostEstimationApprovalDetails> detailsList = main.getCostEstimationApprovalDetailsList();
            if (CollectionUtil.isNotEmpty(detailsList)) {
                main.setProductName(detailsList.get(0).getProductName());
            }
        }
        result.put("成本测算待审批数据", CollectionUtil.isNotEmpty(list) ? list : Collections.emptyList());
        return result;
    }

    /**
     * 查询成本测算审批主列表旧
     *
     * @param costEstimationApprovalMain 成本测算审批
     * @return 成本测算审批
     */
    @Override
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain) {
        String isManagerTmp = "false";
        String pmcaiwuStr = "";
        costEstimationApprovalMain.getParams().put("loginName", SecurityUtils.getUsername());

        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        String openIdStr = SecurityUtils.getLoginUser().getUser().getFeishuUserId() == null ? "" : SecurityUtils.getLoginUser().getUser().getFeishuUserId();

        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            pmcaiwuStr += roleKey;
        }

        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            if (roleKey.contains("admin") || roleKey.contains("systemManager") || roleKey.contains("cost_result")) {
                costEstimationApprovalMain.getParams().put("isManager", "true");
                isManagerTmp = "true";
                break;
            }
        }

        final String isManager = isManagerTmp;
        List<CostEstimationApprovalMain> costEstimationApprovalMains = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
//        if (!pmcaiwuStr.contains("pm")){
//            // 从costEstimationApprovalMains集合中移除approvalStatus为3的数据
//            costEstimationApprovalMains.removeIf(approvalMain -> {
//                String approvalStatus = approvalMain.getApprovalStatus();
//                return "3".equals(approvalStatus);
//            });
//        }

        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {
            //根据用户账号置换出用户名
            String loginName = estimationApprovalMain.getCreateBy();
            SysUser sysUser = sysUserMapper.selectUserByUserName(loginName);
            if (Objects.nonNull(sysUser)) {
                estimationApprovalMain.getParams().put("userName", sysUser.getNickName());
            }

            // 判断当前登录人是否具备审批权限
//            if (!openIdStr.isEmpty() && estimationApprovalMain.getOpenIds().contains(openIdStr)) {
//                // 具备审批权限
//                estimationApprovalMain.setFlag("0");
//            } else {
//                // 不具备审批权限
//                estimationApprovalMain.setFlag("1");
//            }
            // 判断当前登录人是否具备审批权限
            String openIds = estimationApprovalMain.getOpenIds();
            if (StringUtils.isNotEmpty(openIdStr) && StringUtils.isNotEmpty(openIds) && openIds.contains(openIdStr)) {
                // 具备审批权限
                estimationApprovalMain.setFlag("0");
            } else {
                // 不具备审批权限
                estimationApprovalMain.setFlag("1");
            }
            //审批人员openId 判断后置空，避免前端泄露信息
            estimationApprovalMain.setOpenIds("");

        }

//        if(pmcaiwuStr.contains("yumi,product_leader")){
//            costEstimationApprovalMain.getParams().put("approvalNode",6);
//        }


        String approvalNode = String.valueOf(costEstimationApprovalMain.getParams().get("approvalNode"));

        boolean isFinalNode = "5".equals(approvalNode) || "6".equals(approvalNode);
        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {

            Long id = estimationApprovalMain.getId();
            String approvalId = estimationApprovalMain.getApprovalId();

            if (Objects.nonNull(approvalId)) {
                List<InstanceNode> instanceDetails = detailsService.findByInstanceCode(approvalId);
                estimationApprovalMain.setInstanceDetails(instanceDetails);
            }

            List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(id));
            if (detailsList == null || detailsList.isEmpty()) {
                throw new RuntimeException("审批产品明细数据为空！");
            }
            List<CostEstimationProduct> productList = new ArrayList<>();
            for (CostEstimationApprovalDetails detail : detailsList) {
                Long productId = detail.getProductId();
                Long detailsId = detail.getId();
                CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(productId);

                if (!pmcaiwuStr.contains("pm") && "false".equals(isManager) && !pmcaiwuStr.contains("yumi,product_leader")
                        && !pmcaiwuStr.contains("pack_quotation")) {
                    product.setMsrp(null); //不显示产品的建议零售价
                    product.setEstimatedCost(null);//不显示产品的估算成本
                    product.setExpenseRatio(null);
                    product.setLaborRatio(null);
                    product.setPackagingRatio(null);
                }


                if (!pmcaiwuStr.contains("pm")
                        && !pmcaiwuStr.contains("pack_quotation")
                        && !pmcaiwuStr.contains("cost_result")
                        && !pmcaiwuStr.contains("production_hours")
                        && "false".equals(isManager)
                        && !pmcaiwuStr.contains("yumi,product_leader")) {
                    product.setCostEstimationProductFileList(new ArrayList<>());
                }
                List<CostEstimationApprovalDetailsFlow> flowList = new ArrayList<>();
                try {
                    flowList = (StringUtils.isNotBlank(approvalNode) && !"null".equals(approvalNode))
                            ? costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowList(
                            new CostEstimationApprovalDetailsFlow() {{
                                setApprovalDetailsId(detailsId);
                                setApprovalNode(Long.valueOf(approvalNode));
                                //        costEstimationApprovalMain.getParams().put("isManager", isManager);
                                //        setParams(costEstimationApprovalMain.getParams());
                                if ("false".equals(isManager) && ("5".equals(approvalNode) || "6".equals(approvalNode))) {
                                    setLoginName(SecurityUtils.getUsername());
                                }
                            }}
                    )
                            : new ArrayList<>();
                } catch (Exception e) {
                    e.printStackTrace();
                    log.info("审批状态不是数值,审批流数据置空跳过");
                }


                if (flowList != null && !flowList.isEmpty()) {
                    for (CostEstimationApprovalDetailsFlow flow : flowList) {
                        CostEstimationProduct productCopy = new CostEstimationProduct();
                        BeanUtils.copyProperties(product, productCopy);
                        productCopy.setDef3(JSON.toJSONString(flow));

                        if (isFinalNode) {
                            List<CostEstimationCalculationResult> resultList =
                                    costEstimationCalculationResultMapper.selectCostEstimationCalculationResultList(
                                            new CostEstimationCalculationResult() {{
                                                setApprovalDetailsId(flow.getId());
                                            }}
                                    );
                            if (resultList != null && !resultList.isEmpty()) {
                                productCopy.setDef5(JSON.toJSONString(resultList.get(0)));
                            }
                        }
                        if (pmcaiwuStr.contains("pack_quotation")) {
                            BigDecimal estimatedCost = productCopy.getEstimatedCost();
                            if (estimatedCost == null) {
                                estimatedCost = BigDecimal.valueOf(0);
                            }
                            String packagingRatio = defaultIfNull(productCopy.getPackagingRatio(), "0");
                            BigDecimal packaging = new BigDecimal(packagingRatio);
                            BigDecimal packagingValue = estimatedCost.multiply(packaging);
                            productCopy.setEstimatedCost(null);
                            productCopy.setMsrp(null);
                            productCopy.setExpenseRatio(null);
                            productCopy.setLaborRatio(null);
                            productCopy.setPackagingRatio(null);
                            productCopy.setPackagingValue(String.valueOf(packagingValue));
                        } else {
                            BigDecimal estimatedCost = productCopy.getEstimatedCost();
                            if (estimatedCost == null) {
                                estimatedCost = BigDecimal.valueOf(0);
                            }
                            String laborRatio = defaultIfNull(productCopy.getLaborRatio(), "0");
                            String packagingRatio = defaultIfNull(productCopy.getPackagingRatio(), "0");
                            String expenseRatio = defaultIfNull(productCopy.getExpenseRatio(), "0");
                            BigDecimal labor = new BigDecimal(laborRatio);
                            BigDecimal packaging = new BigDecimal(packagingRatio);
                            BigDecimal expense = new BigDecimal(expenseRatio);
                            BigDecimal laborValue = estimatedCost.multiply(labor);
                            BigDecimal packagingValue = estimatedCost.multiply(packaging);
                            BigDecimal expenseValue = estimatedCost.multiply(expense);
                            productCopy.setLaborValue(String.valueOf(laborValue));
                            productCopy.setPackagingValue(String.valueOf(packagingValue));
                            productCopy.setExpenseValue(String.valueOf(expenseValue));
                        }
                        productList.add(productCopy);
                    }
                } else {
                    productList.add(product);
                }
            }
            //根据产品列表中def3字段的json字符串中的def2字段进行排序
            productList.sort((p1, p2) -> {
                try {
                    String def3_1 = p1.getDef3();
                    String def3_2 = p2.getDef3();
                    if (StringUtils.isBlank(def3_1) || StringUtils.isBlank(def3_2)) {
                        return 0;
                    }
                    JSONObject obj1 = JSON.parseObject(def3_1);
                    JSONObject obj2 = JSON.parseObject(def3_2);
                    String def2_1 = obj1.getString("loginName");
                    String def2_2 = obj2.getString("loginName");
                    if (StringUtils.isBlank(def2_1) || StringUtils.isBlank(def2_2)) {
                        return 0;
                    }
                    return def2_1.compareTo(def2_2);
                } catch (Exception e) {
                    return 0;
                }
            });
            Set<Long> uniqueIds = productList.stream()
                    .map(CostEstimationProduct::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Set<String> uniqueLoginNames = productList.stream()
                    .map(product -> {
                        if (StringUtils.isNotBlank(product.getDef3())) {
                            JSONObject def3Json = JSON.parseObject(product.getDef3());
                            return def3Json.getString("loginName");
                        }
                        return null;
                    })
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());

            int uniqueIdCount = uniqueIds.size();
            log.info("唯一产品ID数量:" + uniqueIdCount);
            int uniqueLoginNameCount = uniqueLoginNames.size();
            log.info("唯一登录名数量:" + uniqueLoginNameCount);
            System.out.println("唯一登录名数量:" + uniqueLoginNameCount);
            for (int i = 0; i < productList.size(); i++) {
                productList.get(i).setDef4(String.valueOf(uniqueIdCount));
            }
            estimationApprovalMain.setCostEstimationApprovalDetailsList(detailsList);
            estimationApprovalMain.setCostEstimationProductList(productList);
        }
        return costEstimationApprovalMains;
    }


    private String defaultIfNull(String value, String defaultValue) {
        return value != null ? value : defaultValue;
    }


    public List<Map<String, Object>> selectCostEstimationApprovallistOfProductOld(Map<String, Object> map) {
        BaseEntity baseEntity = new BaseEntity();
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();

        String roleStr = "";
        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            roleStr += roleKey;
        }


        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            if (roleKey.contains("admin") || roleKey.contains("systemManager") || roleKey.contains("cost_result") || roleKey.contains("product_leader")) {
                map.put("username", "");
                break;
            } else {
                map.put("username", SecurityUtils.getUsername());
            }
        }
        // 零售价、成本
        boolean priceRoles = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") ||
                roleStr.contains("pm_leader") || roleStr.contains("product_leader") || roleStr.contains("yumi") | roleStr.contains("sj_cost_result") || roleStr.contains("cost_result");

        baseEntity.getParams().putAll(map);
        List<Map<String, Object>> list = costEstimationApprovalMainMapper.selectCostEstimationApprovallistOfProduct(baseEntity);

        //循环查询出产品对应的附件图片
        for (Map<String, Object> map1 : list) {

            if (!priceRoles) {
                map1.put("msrp", null);
                map1.put("msrpRange", null);
            }
            if (map1.get("productId")!=null){
                Long productId = Long.parseLong(map1.get("productId").toString());
                List<Map<String, Object>> costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductFileById(productId);
                if (costEstimationProduct != null) {
                    map1.put("fileList", costEstimationProduct);
                } else {
                    map1.put("fileList", new ApprovalProcessVo());
                }
            }
        }

        return list;
    }

    @Override
    public List<Map<String, Object>> selectCostEstimationApprovallistOfProduct(Map<String, Object> map) {
        BaseEntity baseEntity = new BaseEntity();
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        List<String> roleKeyList = sysRoleList.stream()
                .flatMap(s -> Arrays.stream(s.getRoleKey().split(","))).collect(Collectors.toList());
        if (roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("cost_result") || roleKeyList.contains("product_leader")) {
            map.put("username", "");
        } else {
            map.put("username", SecurityUtils.getUsername());
        }
        // 零售价、成本
        boolean priceRoles = sysRoleList.contains("admin") || sysRoleList.contains("systemManager") || sysRoleList.contains("pm")
                || sysRoleList.contains("pm_leader") || sysRoleList.contains("product_leader") || sysRoleList.contains("yumi") | sysRoleList.contains("sj_cost_result") || sysRoleList.contains("cost_result");

        baseEntity.getParams().putAll(map);
        List<Map<String, Object>> list;

        Object version = map.get("version");
        if (Objects.nonNull(version) && "0".equals(version.toString())) {
            list = costEstimationApprovalMainMapper.selectCostEstimationApprovallistOfProduct(baseEntity);
        } else {
            list = costEstimationApprovalMainMapper.selectCostEstimationApprovallistOfProductNew(baseEntity);
        }
        //循环查询出产品对应的附件图片
        for (Map<String, Object> map1 : list) {

            if (!priceRoles) {
                map1.put("msrp", null);
                map1.put("msrpRange", null);
            }

            if (map1.get("productId")!=null){
                Long productId = Long.parseLong(map1.get("productId").toString());
                List<Map<String, Object>> costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductFileById(productId);
                if (costEstimationProduct != null) {
                    map1.put("fileList", costEstimationProduct);
                } else {
                    map1.put("fileList", new ApprovalProcessVo());
                }
            }
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> selectCostEstimationApprovalcbReport(Map<String, Object> map) {

        BaseEntity baseEntity = new BaseEntity();

        StringBuffer sqlStr = new StringBuffer();
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        List<String> roleKeyList = sysRoleList.stream()
                .flatMap(s -> Arrays.stream(s.getRoleKey().split(","))).collect(Collectors.toList());
        if (roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("cost_result") || roleKeyList.contains("product_leader")) {
            map.put("username", "");
        } else {
            map.put("username", SecurityUtils.getUsername());
        }
        List<SysUser> sysUsers = sysUserMapper.selectSelfSonListByUserId(SecurityUtils.getUserId());


        //拼接权限SQL
        for (SysUser sysUser : sysUsers) {
            sqlStr.append(" OR FIND_IN_SET('" + sysUser.getUserName() + "', concat(b1.def16Name,',',b1.def18LoginName,',',b1.def20LoginName,',',b1.def22LoginName,',',b1.def24LoginName)) ");
        }
        map.put("sqlStr", sqlStr);

        baseEntity.getParams().putAll(map);

        if (!Boolean.TRUE.equals(map.get("noPage"))) {
            startPage();
        }
        List<Map<String, Object>> list;

        Object version = map.get("version");
        if (Objects.nonNull(version) && "0".equals(version.toString())) {
            list = costEstimationApprovalMainMapper.selectCostEstimationApprovalcbReport(baseEntity);
        } else {
            list = costEstimationApprovalMainMapper.selectCostEstimationApprovalcbReportNew(baseEntity);
        }
        //循环查询出产品对应的附件图片
        for (Map<String, Object> map1 : list) {
            if (map1.get("productId") == null || "".equals(map1.get("productId").toString())) {
                System.err.println(map1);
            }
            Long productId = Long.parseLong(map1.get("productId").toString());
            List<Map<String, Object>> costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductFileById(productId);
            if (costEstimationProduct != null) {
                map1.put("def14", costEstimationProduct);
            } else {
                map1.put("def14", new ApprovalProcessVo());
            }
        }


        // 零售价
        boolean priceRoles = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm") || roleKeyList.contains("pm_leader") || roleKeyList.contains("product_leader") || roleKeyList.contains("yumi") | roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result");
        //预估成本
        boolean costRoles = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm_leader") || roleKeyList.contains("product_leader") || roleKeyList.contains("yumi") | roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result");
        // 测算结果
        boolean resultRoles = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("product_leader") || roleKeyList.contains("yumi") || roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result");
        // 配方确认不需要包材图
        boolean formulaRoles = roleKeyList.contains("sj_cost_formula") || roleKeyList.contains("cost_formula");
        // 配方确认
        boolean formulaUsers = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm") || roleKeyList.contains("pm_leader") || roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result") || roleKeyList.contains("sj_cost_formula") || roleKeyList.contains("cost_formula");
        // 内包材
        boolean inpackUsers = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm") || roleKeyList.contains("pm_leader") || roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result") || roleKeyList.contains("sj_in_pack_quotation") || roleKeyList.contains("in_pack_quotation");
        // 外包材
        boolean outpackUsers = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm") || roleKeyList.contains("pm_leader") || roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result") || roleKeyList.contains("cost_out_pack_quotation") || roleKeyList.contains("sj_cost_out_pack_quotation");
        // 工时
        boolean hoursUsers = roleKeyList.contains("admin") || roleKeyList.contains("systemManager") || roleKeyList.contains("pm") || roleKeyList.contains("pm_leader") || roleKeyList.contains("sj_cost_result") || roleKeyList.contains("cost_result") || roleKeyList.contains("sj_cost_production_hours") || roleKeyList.contains("cost_production_hours");

        // 预估成本（开发阶段）和 备注权限
        boolean hasEstimatedCostDev = roleKeyList.contains("admin") || roleKeyList.contains("yumi") || roleKeyList.contains("cfo") || roleKeyList.contains("systemManager") || roleKeyList.contains("financialanalysismanager");


        //包材信息置空
        for (Map<String, Object> map1 : list) {
            // 零售价
            if (!priceRoles) {
                map1.put("def9", "");
            }
            // 预估成本
            if (!costRoles) {
                map1.put("def13", "");
            }
            // 预估成本（开发阶段）和 备注权限
            if (!hasEstimatedCostDev) {
                map1.put("estimatedCostDev", "");
                map1.put("estimatedCostDevRemark", "");
            }

            // 测算结果
            if (!resultRoles) {
                map1.put("def25", "");
                map1.put("def26", "");
                map1.put("def27", "");
                map1.put("def28", "");
                map1.put("def29", "");
                map1.put("def30", "");
                map1.put("def31", "");
                map1.put("def32", "");
                map1.put("def33", "");
                map1.put("def34", "");
                map1.put("def35", "");
                map1.put("def36", "");
                map1.put("def37", "");
                map1.put("def38", "");
                map1.put("def39", "");
            }

            //配方确认不需要包材图
            if (formulaRoles) {
                map1.put("def14", new ArrayList<>());
            }

            //配方确认
            if (!formulaUsers) {
                map1.put("def17", "");
                map1.put("def18", "");
            }

            //内包材
            if (!inpackUsers) {
                map1.put("def19", "");
                map1.put("def20", "");
            }

            //外包材
            if (!outpackUsers) {
                map1.put("def21", "");
                map1.put("def22", "");
            }

            //工时
            if (!hoursUsers) {
                map1.put("def23", "");
                map1.put("def24", "");
            }
            BigDecimal cost = safeBigDecimal(map1.get("def13"));
            BigDecimal expensenRatio = safeBigDecimal(map1.get("expensenRatio"));
            BigDecimal laborRatio = safeBigDecimal(map1.get("laborRatio"));
            BigDecimal packagingRatio = safeBigDecimal(map1.get("packagingRatio"));
            BigDecimal expensenValue = cost.multiply(expensenRatio);
            BigDecimal laborValue = cost.multiply(laborRatio);
            BigDecimal packagingValue = cost.multiply(packagingRatio);
            map1.put("expensenValue", expensenValue);
            map1.put("laborValue", laborValue);
            map1.put("packagingValue", packagingValue);
        }

        return list;
    }


    public List<Map<String, Object>> selectCostEstimationApprovalcbReportOld(Map<String, Object> map) {

        BaseEntity baseEntity = new BaseEntity();
        List<SysUser> sysUsers = new ArrayList<>();

        String sqlStr = "";
        List<String> roleStr = new ArrayList<>();
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            String[] spitRoleKeys = roleKey.split(",");
            for (String key : spitRoleKeys) {
                roleStr.add(key);
            }
        }

        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            if (roleKey.contains("admin") || roleKey.contains("systemManager") || roleKey.contains("cost_result") || roleKey.contains("product_leader")) {
                map.put("username", "");
                break;
            } else {
                map.put("username", SecurityUtils.getUsername());
            }
        }

//        for (SysRole sysRole : sysRoleList) {
//            String roleKey = sysRole.getRoleKey();
//            if (roleKey.contains("pm_leader")) {
//                //权限SQL拼接
//                map.put("isPmLeader", "true");
//                // 获取当前登录用户下的飞书下级列表
//                // sysUsers = sysUserMapper.selectFeishuSonListByUserId(SecurityUtils.getUserId());
//
//                //获取当前登录用户下的自定义下级列表
//
//
//                break;
//            }
//        }

        sysUsers = sysUserMapper.selectSelfSonListByUserId(SecurityUtils.getUserId());

        //拼接权限SQL
        for (SysUser sysUser : sysUsers) {
            sqlStr = sqlStr + " OR FIND_IN_SET('" + sysUser.getUserName() + "', concat(b1.def16Name,',',b1.def18LoginName,',',b1.def20LoginName,',',b1.def22LoginName,',',b1.def24LoginName)) ";
        }
        map.put("sqlStr", sqlStr);


        baseEntity.getParams().putAll(map);

        if (!Boolean.TRUE.equals(map.get("noPage"))) {
            startPage();
        }
        List<Map<String, Object>> list = costEstimationApprovalMainMapper.selectCostEstimationApprovalcbReport(baseEntity);

        //循环查询出产品对应的附件图片
        for (Map<String, Object> map1 : list) {
            if (map1.get("productId") == null || map1.get("productId").toString().equals("")) {
                System.err.println(map1);
            }
            Long productId = Long.parseLong(map1.get("productId").toString());
            List<Map<String, Object>> costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductFileById(productId);
            if (costEstimationProduct != null) {
                map1.put("def14", costEstimationProduct);
            } else {
                map1.put("def14", new ApprovalProcessVo());
            }
        }


        // 零售价
        boolean priceRoles = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") || roleStr.contains("pm_leader") || roleStr.contains("product_leader") || roleStr.contains("yumi") | roleStr.contains("sj_cost_result") || roleStr.contains("cost_result");
        //预估成本
        boolean costRoles = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm_leader") || roleStr.contains("product_leader") || roleStr.contains("yumi") | roleStr.contains("sj_cost_result") || roleStr.contains("cost_result");
        // 测算结果
        boolean resultRoles = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("product_leader") || roleStr.contains("yumi") || roleStr.contains("sj_cost_result") || roleStr.contains("cost_result");
        // 配方确认不需要包材图
        boolean formulaRoles = roleStr.contains("sj_cost_formula") || roleStr.contains("cost_formula");
        // 配方确认
        boolean formulaUsers = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") || roleStr.contains("pm_leader") || roleStr.contains("sj_cost_result") || roleStr.contains("cost_result") || roleStr.contains("sj_cost_formula") || roleStr.contains("cost_formula");
        // 内包材
        boolean inpackUsers = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") || roleStr.contains("pm_leader") || roleStr.contains("sj_cost_result") || roleStr.contains("cost_result") || roleStr.contains("sj_in_pack_quotation") || roleStr.contains("in_pack_quotation");
        // 外包材
        boolean outpackUsers = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") || roleStr.contains("pm_leader") || roleStr.contains("sj_cost_result") || roleStr.contains("cost_result") || roleStr.contains("cost_out_pack_quotation") || roleStr.contains("sj_cost_out_pack_quotation");
        // 工时
        boolean hoursUsers = roleStr.contains("admin") || roleStr.contains("systemManager") || roleStr.contains("pm") || roleStr.contains("pm_leader") || roleStr.contains("sj_cost_result") || roleStr.contains("cost_result") || roleStr.contains("sj_cost_production_hours") || roleStr.contains("cost_production_hours");

        // 预估成本（开发阶段）和 备注权限
        boolean hasEstimatedCostDev = roleStr.contains("admin") || roleStr.contains("yumi") || roleStr.contains("cfo") || roleStr.contains("systemManager") || roleStr.contains("financialanalysismanager");


        //包材信息置空
        for (Map<String, Object> map1 : list) {
            // 零售价
            if (!priceRoles) {
                map1.put("def9", "");
            }
            // 预估成本
            if (!costRoles) {
                map1.put("def13", "");
            }
            // 预估成本（开发阶段）和 备注权限
            if (!hasEstimatedCostDev) {
                map1.put("estimatedCostDev", "");
                map1.put("estimatedCostDevRemark", "");
            }

            // 测算结果
            if (!resultRoles) {
                map1.put("def25", "");
                map1.put("def26", "");
                map1.put("def27", "");
                map1.put("def28", "");
                map1.put("def29", "");
                map1.put("def30", "");
                map1.put("def31", "");
                map1.put("def32", "");
                map1.put("def33", "");
                map1.put("def34", "");
                map1.put("def35", "");
                map1.put("def36", "");
                map1.put("def37", "");
                map1.put("def38", "");
                map1.put("def39", "");
            }

            //配方确认不需要包材图
            if (formulaRoles) {
                map1.put("def14", new ArrayList<>());
            }

            //配方确认
            if (!formulaUsers) {
                map1.put("def17", "");
                map1.put("def18", "");
            }

            //内包材
            if (!inpackUsers) {
                map1.put("def19", "");
                map1.put("def20", "");
            }

            //外包材
            if (!outpackUsers) {
                map1.put("def21", "");
                map1.put("def22", "");
            }

            //工时
            if (!hoursUsers) {
                map1.put("def23", "");
                map1.put("def24", "");
            }
            BigDecimal cost = safeBigDecimal(map1.get("def13"));
            BigDecimal expensenRatio = safeBigDecimal(map1.get("expensenRatio"));
            BigDecimal laborRatio = safeBigDecimal(map1.get("laborRatio"));
            BigDecimal packagingRatio = safeBigDecimal(map1.get("packagingRatio"));
            BigDecimal expensenValue = cost.multiply(expensenRatio);
            BigDecimal laborValue = cost.multiply(laborRatio);
            BigDecimal packagingValue = cost.multiply(packagingRatio);
            map1.put("expensenValue", expensenValue);
            map1.put("laborValue", laborValue);
            map1.put("packagingValue", packagingValue);
        }

        return list;
    }


    private BigDecimal safeBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }


    /**
     * 新增成本测算审批主
     *
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain) {
        List<CostEstimationApprovalDetails> list = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        if (list == null || list.isEmpty()) {
            throw new RuntimeException("审批明细为空");
        }
        String commonSubject = null;
        for (CostEstimationApprovalDetails detail : list) {
            CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(detail.getProductId());
            if (product == null) {
                throw new RuntimeException("找不到产品名称：" + product.getProductName());
            }
            if (product.getApproveStatus() == 1) {
                throw new RuntimeException("产品名称：" + product.getProductName() + "已提交测算，请勿重复提交");
            }
            String subject = product.getSubject();
            if (commonSubject == null) {
                commonSubject = subject;
            } else if (!commonSubject.equals(subject)) {
                throw new RuntimeException("审批明细的产品主体不一致，请检查数据");
            }
        }

        //2、生成新的id
        long newId = IdGenerator.generateTimestampWithRandom(4);


        if ("0".equals(costEstimationApprovalMain.getHasSecond())) {
            String value = "";
            //1、获取提交需求时间
            Date createTime = DateUtils.getNowDate();
            LocalDateTime localDateTime = DateUtils.toLocalDateTime(createTime);
            LocalDateTime tomorrow = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
            Date submit = DateUtils.toDate(tomorrow);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String submitTime = sdf.format(submit);

            //3、初始化产品名称
            StringBuilder product = new StringBuilder();
            //4、获取自定义审批编号
//            PersistentSequenceGenerator persistentSequenceGenerator = new PersistentSequenceGenerator();
//            String approvalNo = persistentSequenceGenerator.generateId();

            //使用Redis 生成审批编号 -- 殷瑜泰 2025年7月30日11:06:10
            String approvalNo = redisSequenceGenerator.generateId();


            costEstimationApprovalMain.setApprovalNo(approvalNo);
            costEstimationApprovalMain.setApprovalStatus("0");
            costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setId(newId);
            costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());

            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
            if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0) {
                throw new RuntimeException("该审批下产品列表为空，请联系财务信息部李旗！");
            } else {
                List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
                for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                    // 1. 设置工作节点ID（单次设置即可）
                    SnowflakeIdGenerator.setWorkerId(1);
                    // 2. 直接生成ID
                    long detailId = IdGenerator.generateTimestampWithRandom(4);
                    costEstimationApprovalDetails.setId(detailId);
                    costEstimationApprovalDetails.setApprovalId(newId);
                    costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
                    costEstimationApprovalDetails.setCreateBy(SecurityUtils.getUsername());
                    costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
                    costEstimationApprovalDetails.setUpdateBy(SecurityUtils.getUsername());
                    CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(costEstimationApprovalDetails.getProductId());
                    if (Objects.isNull(costEstimationProduct)) {
                        throw new RuntimeException("审批产品列表数据有误，请联系财务信息部李旗！");
                    }
                    String subject = costEstimationProduct.getSubject();
                    costEstimationApprovalMain.setSubject(subject);
                    String productName = costEstimationProduct.getProductName();
                    String specs = costEstimationProduct.getSpecs();
                    String baseUnit = costEstimationProduct.getBaseUnit();
                    log.info("产品名称：" + productName + "规格：" + specs + "单位：" + baseUnit);
                    String specsAndUnit = productName + specs + baseUnit;
                    if (product.length() > 0) {
                        product.append(",");
                    }
                    product.append(specsAndUnit);
                    costEstimationProductList.add(costEstimationProduct);
                    // 在所有产品添加完成后，检查列表中是否存在不同审批分支的scene组合
                    boolean hasScene2 = costEstimationProductList.stream().anyMatch(p -> "2".equals(p.getScene()));
                    boolean hasScene3 = costEstimationProductList.stream().anyMatch(p -> "3".equals(p.getScene()));
                    boolean hasScene4 = costEstimationProductList.stream().anyMatch(p -> "4".equals(p.getScene()));

                    if (hasScene2 && (hasScene3 || hasScene4)) {
                        throw new RuntimeException("产品列表中的测算场景配置冲突：【新品开品阶段】不能与【新品中试阶段】或【老品迭代升级】同时存在" +
                                "，请调整后重新提交");
                    }

                    // todo: 根据产品的测算场景去划分是否要进行一下数据添加
                    // 1、如果测算场景是新品开品阶段-成本范围预估时，则只需添加一条人员确认信息，确认人员为赵永霞
                    //查询产品的审批人数
                    if (costEstimationProduct.getScene().equals("3") || costEstimationProduct.getScene().equals("4")) {
                        List<CostEstimationApprovalDetailsFlow> flowList = new ArrayList<>();
                        if (subject.equals("0")) {
                            int xjNum = costEstimationApprovalDetailsMapper.countNumber();
                            if (xjNum <= 0) {
                                throw new RuntimeException("西巨审批人数初始化为0，请联系财务信息部李旗！");
                            }
                            for (int i = 0; i < xjNum; i++) {
                                CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                                // 可以设置一些基础属性，例如审批ID、创建时间等
                                long flowId = SnowflakeIdGenerator.nextId();
                                flow.setId(flowId);
                                flow.setCreateTime(DateUtils.getNowDate());
                                flow.setApprovalDetailsId(detailId);
                                //西巨审批人详细信息
                                List<SysUserDetails> sysUserDetails = costEstimationApprovalDetailsMapper.selectUserDetails();
                                if (sysUserDetails == null || sysUserDetails.size() == 0) {
                                    throw new RuntimeException("西巨审批人数详情列表初始化为0，请联系财务信息部李旗！");
                                }
                                String roleKey = sysUserDetails.get(i).getRoleKey();
                                if (roleKey.contains("cost_formula")) {
                                    flow.setApprovalNode(1L);
                                } else if (roleKey.contains("in_pack_quotation")) {
                                    flow.setApprovalNode(2L);
                                } else if (roleKey.contains("cost_out_pack_quotation")) {
                                    flow.setApprovalNode(3L);
                                } else if (roleKey.contains("cost_production_hours")) {
                                    flow.setApprovalNode(4L);
                                } else if (roleKey.contains("cost_result")) {
                                    flow.setApprovalNode(5L);
                                } else {
                                    flow.setApprovalNode(6L);
                                }
                                String userName = sysUserDetails.get(i).getUserName();
                                flow.setLoginName(userName);
                                flow.setCreateBy(SecurityUtils.getUsername());
                                flow.setUpdateBy(SecurityUtils.getUsername());
                                flow.setUpdateTime(DateUtils.getNowDate());
                                flow.setApprovalStatus(0L);
                                NodeMapping nodeMapping = nodeMappingMapper.selectByBusinessNodeIdAndPhone(flow.getApprovalNode(), flow.getLoginName(), subject);
                                if (Objects.nonNull(nodeMapping)) {
                                    String feishuNodeId = nodeMapping.getFeishuNodeId();
                                    flow.setDef2(feishuNodeId);
                                }
                                flowList.add(flow);
                            }
                            costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
                        } else if (subject.equals("1")) {
                            int sjNum = costEstimationApprovalDetailsMapper.countSJNumber();
                            if (sjNum <= 0) {
                                throw new RuntimeException("陕巨审批人数初始化为0，请联系财务信息部李旗！");
                            }
                            for (int i = 0; i < sjNum; i++) {
                                CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                                // 可以设置一些基础属性，例如审批ID、创建时间等
                                long flowId = SnowflakeIdGenerator.nextId();
                                flow.setId(flowId);
                                flow.setCreateTime(DateUtils.getNowDate());
                                flow.setApprovalDetailsId(detailId);
                                //西巨审批人详细信息
                                List<SysUserDetails> sysUserDetails = costEstimationApprovalDetailsMapper.selectSJUserDetails();
                                if (sysUserDetails == null || sysUserDetails.size() == 0) {
                                    throw new RuntimeException("西巨审批人数详情列表初始化为0，请联系财务信息部李旗！");
                                }
                                String roleKey = sysUserDetails.get(i).getRoleKey();
                                if (roleKey.contains("sj_cost_formula")) {
                                    flow.setApprovalNode(1L);
                                } else if (roleKey.contains("sj_in_pack_quotation")) {
                                    flow.setApprovalNode(2L);
                                } else if (roleKey.contains("sj_cost_out_pack_quotation")) {
                                    flow.setApprovalNode(3L);
                                } else if (roleKey.contains("sj_cost_production_hours")) {
                                    flow.setApprovalNode(4L);
                                } else if (roleKey.contains("sj_cost_result")) {
                                    flow.setApprovalNode(5L);
                                } else {
                                    flow.setApprovalNode(6L);
                                }
                                String userName = sysUserDetails.get(i).getUserName();
                                flow.setLoginName(userName);
                                flow.setCreateBy(SecurityUtils.getUsername());
                                flow.setUpdateBy(SecurityUtils.getUsername());
                                flow.setUpdateTime(DateUtils.getNowDate());
                                flow.setApprovalStatus(0L);
                                NodeMapping nodeMapping = nodeMappingMapper.selectByBusinessNodeIdAndPhone(flow.getApprovalNode(), flow.getLoginName(), subject);
                                if (Objects.nonNull(nodeMapping)) {
                                    String feishuNodeId = nodeMapping.getFeishuNodeId();
                                    flow.setDef2(feishuNodeId);
                                }
                                flowList.add(flow);
                            }
                            costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
                        } else {
                            throw new RuntimeException("缺少产品主体，请联系财务信息部李旗！");
                        }
                    }
                }
                costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
                int i = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
                costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
                String userId = SecurityUtils.getUserId();
                boolean hasScene2 = costEstimationProductList.stream().anyMatch(p -> "2".equals(p.getScene()));
                if (hasScene2) {
                    String form = buildYXFormData(approvalNo, product, costEstimationApprovalMain.getSubject(), submitTime);
                    asynService.asyncYxSubmitApproval(userId, form, costEstimationApprovalMain);
                    return i;
                } else {
                    //提交审批至飞书
                    String form = buildFeishuFormData(approvalNo, product, costEstimationApprovalMain.getSubject(), submitTime);
                    asynService.asyncSubmitApproval(userId, form, costEstimationApprovalMain);
                    return i;
                }

            }
        } else if (costEstimationApprovalMain.getHasSecond().equals("1")) {
            //4、获取自定义审批编号
            String approvalNo = redisSequenceGenerator.generateId();

            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
            costEstimationApprovalMain.setApprovalStatus("1");
            costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setId(newId);
            costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
            costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
            if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0) {
                throw new RuntimeException("该审批下产品列表为空，请联系财务信息部李旗！");
            } else {
                List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
                for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                    // 1. 设置工作节点ID（单次设置即可）
                    SnowflakeIdGenerator.setWorkerId(1);
                    // 2. 直接生成ID
                    long detailId = IdGenerator.generateTimestampWithRandom(4);
                    costEstimationApprovalDetails.setId(detailId);
                    costEstimationApprovalDetails.setApprovalId(newId);
                    costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
                    costEstimationApprovalDetails.setCreateBy(SecurityUtils.getUsername());
                    costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
                    costEstimationApprovalDetails.setUpdateBy(SecurityUtils.getUsername());
                    CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(costEstimationApprovalDetails.getProductId());
                    if (Objects.isNull(costEstimationProduct)) {
                        throw new RuntimeException("审批产品列表数据有误，请联系财务信息部殷瑜泰！");
                    }
                    String subject = costEstimationProduct.getSubject();
                    costEstimationApprovalMain.setSubject(subject);
                    costEstimationProductList.add(costEstimationProduct);
                    //查询产品的审批人数
                    String roleKey = "sj_cost_result";
                    List<SysUser> sysUserList = sysUserMapper.selectByRoleKey(roleKey);
                    for (int i = 0; i < sysUserList.size(); i++) {
                        CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                        flow.setApprovalDetailsId(detailId);
                        long flowId = SnowflakeIdGenerator.nextId();
                        flow.setId(flowId);
                        flow.setCreateTime(DateUtils.getNowDate());
                        flow.setApprovalDetailsId(detailId);
                        flow.setApprovalNode(5L);
                        flow.setCreateBy(SecurityUtils.getUsername());
                        flow.setCreateTime(DateUtils.getNowDate());
                        flow.setUpdateTime(DateUtils.getNowDate());
                        flow.setUpdateBy(SecurityUtils.getUsername());
                        flow.setApprovalStatus(1L);

                        String userName = sysUserList.get(i).getUserName();
                        flow.setLoginName(userName);
                        costEstimationApprovalDetailsFlowMapper.insertCostEstimationApprovalDetailsFlow(flow);
                    }
                }
                int i = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
                costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
            }
        }
        return 1;
    }

    @Override
    public int submitCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain) {
        try {
            //1、参数校验
            checkParamIsNullOrEmpty(costEstimationApprovalMain);
            String approvalNo = redisSequenceGenerator.generateId();
            costEstimationApprovalMain.setApprovalNo(approvalNo);
            //2、封装审批数据
            Map<String, Object> variables = approvalData(costEstimationApprovalMain);
            //3、提交审批,获取审批实例id，审批流无异常再保存数据
            // todo Process_1765766998216 动态化
            String instanceId = wfProcessService.validateAndStartProcess("Process_1765766998216", variables);
            if (StringUtils.isEmpty(instanceId)) {
                log.error("工作流异常：{}", costEstimationApprovalMain.getApprovalNo());
                throw new RuntimeException("提交审批失败，请联系管理员！");
            }
            costEstimationApprovalMain.setApprovalId(instanceId);
            //4、保存审批主数据
            int i = insertMainData(costEstimationApprovalMain);
            //5、保存审批明细数据
            insertDetailData(costEstimationApprovalMain);
            //6、更新产品状态
            updateProductStatus(costEstimationApprovalMain);
            //7、创建飞书三方审批实例
            createFeishuInstance(costEstimationApprovalMain);
            return i;
        } catch (Exception e) {
            log.error("提交审批失败，审批编号：{}", costEstimationApprovalMain.getApprovalNo(), e);
            throw new RuntimeException("提交审批失败: " + e.getMessage(), e);
        }
    }

    /**
     * 创建飞书三方审批实例
     */
    private void createFeishuInstance(CostEstimationApprovalMain main) {
        StringBuffer approvalName = new StringBuffer("成本测算审批");
        String scene = main.getScene();
        if ("2".equals(scene)) {
            approvalName.insert(0,"【开品阶段】");
        }  else if ("3".equals(scene)){
            approvalName.insert(0,"【中试阶段】");
        }else{
            approvalName.insert(0,"【老品升级】");
        }

        InstanceDTO dto = new InstanceDTO();
        dto.setApprovalCode(costCalculationCode);
        dto.setTitle(approvalName.toString());
        dto.setInstanceId(main.getApprovalId());
        dto.setUserId(TaskUtils.getUserId());
        dto.setUserName(TaskUtils.getNickName());
        dto.setStatus(FlowableStatus.PENDING);
        dto.setStartTime(System.currentTimeMillis());
        String url= generateFeishuOAuthUrl2(main.getApprovalNo());
        dto.setPcUrl(url);

        //审批实例结束时间。未结束的审批为0
        dto.setEndTime(0L);
        // 表单数据
        Map<String, Object> formData = new HashMap<>();
        formData.put("审批编号", main.getApprovalNo());
        formData.put("产品名称", main.getProductName());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String submitTime = sdf.format(new Date());
        formData.put("需求提交时间", submitTime);
        dto.setFormData(formData);
        // 构建任务节点（当前节点）
        List<InstanceDTO.TaskNode> taskNodes = new ArrayList<>();
        // 获取当前任务
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(main.getApprovalId())
                .active()
                .list();

        for (Task task : tasks) {
            InstanceDTO.TaskNode taskNode = new InstanceDTO.TaskNode();
            taskNode.setId(task.getId());
            taskNode.setName(approvalName.toString());
            taskNode.setNodeType("APPROVE");
            taskNode.setCustomNodeId(task.getTaskDefinitionKey());
            // 设置审批人
            if (StringUtils.isNotBlank(task.getAssignee())) {
                taskNode.setUserId(task.getAssignee());
                taskNode.setStatus(FlowableStatus.PENDING);
            }
            taskNode.setStartTime(task.getCreateTime().getTime());
            taskNodes.add(taskNode);
        }
        dto.setTaskNodes(taskNodes);
        feishulApprovalUtil.syncInstance(dto);
        //9、发送消息给第一个审批人
        sendTaskNotifications(main,url,approvalName.toString());
        //流程变量
        runtimeService.setVariable(main.getApprovalId(), "stratUserId", dto.getUserId());
        runtimeService.setVariable(main.getApprovalId(), "pcUrl", dto.getPcUrl());
        runtimeService.setVariable(main.getApprovalId(), "approvalNo", main.getApprovalNo());
        runtimeService.setVariable(main.getApprovalId(), "approvalCode", costCalculationCode);
        runtimeService.setVariable(main.getApprovalId(), "productName", main.getProductName());
        runtimeService.setVariable(main.getApprovalId(), "submitTime", submitTime);
        runtimeService.setVariable(main.getApprovalId(), "uuid", IdUtil.fastSimpleUUID());
        runtimeService.setVariable(main.getApprovalId(), "approvalName", approvalName);
    }

    /**
     * 发送任务通知
     */
    private void sendTaskNotifications(CostEstimationApprovalMain main,String pcUrl,String approvalName) {
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(main.getApprovalId())
                .active()
                .list();

        for (Task task : tasks) {
            String assignee = task.getAssignee();
            if (StringUtils.isNotBlank(assignee)) {
                BotMessageDTO messageDTO = new BotMessageDTO();
                messageDTO.setUserId(assignee);
                messageDTO.setTitle(approvalName);
                String msg = "您有一个新的审批任务需要处理!\r\n审批编号:" + main.getApprovalNo() + "\r\n产品名称:" + main.getProductName();
                messageDTO.setContent(msg);
                messageDTO.setTaskUrl(pcUrl);
                feishulApprovalUtil.sendBotMessage(messageDTO);
            }
        }
    }

    private Map<String, Object> approvalData(CostEstimationApprovalMain costEstimationApprovalMain){
        String scene = costEstimationApprovalMain.getScene();
        String subject = costEstimationApprovalMain.getSubject();
        String username = SecurityUtils.getUsername();
        SysUser sysUser = sysUserMapper.selectUserByUserName(username);
        String userId = sysUser.getUserId();
        String deptId = SecurityUtils.getDeptId();
        Map<String, Object> variables = new HashMap<>();
        variables.put("field101", scene);
        variables.put("field102", costEstimationApprovalMain.getApprovalNo());
        variables.put("field105", subject);
        variables.put("field107", userId);
        variables.put("field108", deptId);
        variables.put("field113", costEstimationApprovalMain.getHasSecond());
        return variables;
    }

    /**
     * 更新产品状态
     */
    private void updateProductStatus(CostEstimationApprovalMain costEstimationApprovalMain) {
        List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        List<CostEstimationProduct> productList = new ArrayList<>();
        for (CostEstimationApprovalDetails detail : detailsList) {
            Long productId = detail.getProductId();
            CostEstimationProduct product = new CostEstimationProduct();
            product.setId(productId);
            product.setApproveStatus(1L);
            productList.add(product);
        }
        costEstimationProductMapper.updateBatch(productList);
    }

    /**
     * 插入审批明细数据
     * @param costEstimationApprovalMain
     */
    private void insertDetailData(CostEstimationApprovalMain costEstimationApprovalMain) {
        String commonSubject = null;
        List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        List<Long> idList = detailsList.stream().distinct().map(CostEstimationApprovalDetails::getProductId).collect(Collectors.toList());
        List<CostEstimationProduct> productList = costEstimationProductMapper.selectCostEstimationProductByIds(idList.toArray(new Long[idList.size()]));

        StringBuilder builder = new StringBuilder();
        for (CostEstimationApprovalDetails detail : detailsList) {
            Long productId = detail.getProductId();
            CostEstimationProduct product = new CostEstimationProduct();
            Optional<CostEstimationProduct> result = productList.stream().filter(p -> Objects.equals(productId, p.getId())).findFirst();
            if (result.isPresent()) {
                product = result.get();
                builder.append(product.getProductName()).append(",");
            } else {
                throw new RuntimeException("找不到产品名称：" + product.getProductName());
            }
            if (product.getApproveStatus() == 1) {
                throw new RuntimeException("产品名称：" + product.getProductName() + "已提交测算，请勿重复提交");
            }
            String subject = product.getSubject();
            if (commonSubject == null) {
                commonSubject = subject;
            } else if (!commonSubject.equals(subject)) {
                throw new RuntimeException("审批明细的产品主体不一致，请检查数据");
            }
            String def1 = detail.getDef1();
            String def2 = detail.getDef2();
            String def3 = detail.getDef3();
            String def4= detail.getDef4();
            String def5 = detail.getDef5();
            BeanUtils.copyProperties(product, detail);
            detail.setId(IdUtil.getSnowflakeNextId());
            detail.setEstimatedCendSalesDiscountRate(product.getDef2());
            detail.setDef1(StringUtils.isNotEmpty(def1) ? def1 : "");
            detail.setDef2(StringUtils.isNotEmpty(def2) ? def2 : "");
            detail.setDef3(StringUtils.isNotEmpty(def3) ? def3 : "");
            detail.setDef4(StringUtils.isNotEmpty(def4) ? def4 : "");
            detail.setDef5(StringUtils.isNotEmpty(def5) ? def5 : "");
            detail.setApprovalId(costEstimationApprovalMain.getId());
            detail.setCreateTime(DateUtils.getNowDate());
            detail.setCreateBy(SecurityUtils.getUsername());
            detail.setUpdateTime(DateUtils.getNowDate());
            detail.setUpdateBy(SecurityUtils.getUsername());
        }
        if (StringUtils.isNotBlank(builder)){
            costEstimationApprovalMain.setProductName(builder.substring(0,builder.length()-1));
        }
        costEstimationApprovalDetailsMapper.insertBatch(detailsList);
    }

    /**
     * 插入审批主数据
     * @param costEstimationApprovalMain
     */
    private int insertMainData(CostEstimationApprovalMain costEstimationApprovalMain) {
        long id = IdUtil.getSnowflakeNextId();
        costEstimationApprovalMain.setId(id);
        costEstimationApprovalMain.setApprovalStatus("0");
        costEstimationApprovalMain.setVersion("1");
        costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
        return costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
    }

    /**
     * 参数校验
     * @param costEstimationApprovalMain
     */
    private CostEstimationApprovalMain checkParamIsNullOrEmpty(CostEstimationApprovalMain costEstimationApprovalMain) {
        //校验审批主数据
        if (Objects.isNull(costEstimationApprovalMain)){
            throw new RuntimeException("参数不能为空！");
        }
        //获取审批明细数据
        List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        if (Objects.isNull(detailsList)){
            throw new RuntimeException("审批明细数据不能为空！");
        }
        List<CostEstimationProduct> productList = new ArrayList<>();
        String commonSubject = null;
        for (int i = 0; i < detailsList.size(); i++) {
            CostEstimationApprovalDetails details = detailsList.get(i);
            Long productId = details.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            if (Objects.isNull(costEstimationProduct)){
                throw new RuntimeException("找不到产品名称：" + costEstimationProduct.getProductName());
            }
            if (costEstimationProduct.getApproveStatus() == 1) {
                throw new RuntimeException("产品名称：" + costEstimationProduct.getProductName() + "已提交测算，请勿重复提交");
            }
            String subject = costEstimationProduct.getSubject();
            String scene = costEstimationProduct.getScene();
            if (commonSubject == null) {
                commonSubject = subject;
            } else if (!commonSubject.equals(subject)) {
                throw new RuntimeException("审批产品的生产公司不一致，请检查数据");
            } else if (!"0".equals(subject) && !"1".equals(subject)&& !"2".equals(subject)) {
                throw new RuntimeException("审批产品生产公司错误，请检查数据");
            }
            if (!"2".equals(scene) && !"3".equals(scene) && !"4".equals(scene)){
                throw new RuntimeException("审批产品测算场景错误，请检查数据");
            }
            costEstimationApprovalMain.setSubject(subject);
            costEstimationApprovalMain.setScene(scene);
            productList.add(costEstimationProduct);
        }
        // 在所有产品添加完成后，检查列表中是否存在不同审批分支的scene组合
        boolean hasScene2 = productList.stream().anyMatch(p -> "2".equals(p.getScene()));
        boolean hasScene3 = productList.stream().anyMatch(p -> "3".equals(p.getScene()));
        boolean hasScene4 = productList.stream().anyMatch(p -> "4".equals(p.getScene()));

        if (hasScene2 && (hasScene3 || hasScene4)) {
            throw new RuntimeException("产品列表中的测算场景配置冲突：【新品开品阶段】不能与【新品中试阶段】或【老品迭代升级】同时存在" +
                    "，请调整后重新提交");
        }

        return costEstimationApprovalMain;
    }


    /**
     * 构建YUMI审批表单
     *
     * @param approvalNo 审批编号
     * @param product    产品信息
     * @param subject    主体信息
     * @param submitTime 提交时间
     * @return 表单数据JSON字符串
     */
    private String buildFeishuFormData(String approvalNo, StringBuilder product, String subject, String submitTime) {
        JSONArray formData = new JSONArray();

        // 审批编号
        JSONObject num = new JSONObject();
        num.put("id", "widget17585290962910001");
        num.put("name", "审批编号");
        num.put("type", "input");
        num.put("value", approvalNo);
        formData.add(num);

        // 产品名称
        JSONObject typeObject = new JSONObject();
        typeObject.put("id", "widget17516075573900001");
        typeObject.put("name", "产品名称");
        typeObject.put("type", "input");
        typeObject.put("value", product.toString().replace(",", "\n"));
        formData.add(typeObject);

        // 生产公司
        JSONObject sub = new JSONObject();
        String value = "";
        if ("0".equals(subject)) {
            value = "mcwskrzs-rdnohj4qo1-0";
        } else if ("1".equals(subject)) {
            value = "mcwskrzs-fzuib1glic5-0";
        }

        sub.put("id", "widget17521159144240001");
        sub.put("name", "生产公司");
        sub.put("type", "radioV2");
        sub.put("value", value);
        formData.add(sub);

        // 需提交时间
        JSONObject submitTimeObject = new JSONObject();
        submitTimeObject.put("id", "widget17518663346710001");
        submitTimeObject.put("name", "需提交时间");
        submitTimeObject.put("type", "input");
        submitTimeObject.put("value", submitTime);
        formData.add(submitTimeObject);

        // 审批详情
        JSONObject detail = new JSONObject();
        String url = generateFeishuOAuthUrl(approvalNo);
        detail.put("id", "widget17531773591830001");
        detail.put("name", "审批详情");
        detail.put("type", "input");
        detail.put("value", url);
        formData.add(detail);

        return JSONArray.toJSONString(formData);
    }

    /**
     * 构建赵永霞审批表单
     *
     * @param approvalNo 审批编号
     * @param product    产品信息
     * @param subject    主体信息
     * @param submitTime 提交时间
     * @return 表单数据JSON字符串
     */
    private String buildYXFormData(String approvalNo, StringBuilder product, String subject, String submitTime) {
        JSONArray formData = new JSONArray();

        // 审批编号
        JSONObject num = new JSONObject();
        num.put("id", "widget17636401252590001");
        num.put("name", "审批编号");
        num.put("type", "input");
        num.put("value", approvalNo);
        formData.add(num);

        // 产品名称
        JSONObject typeObject = new JSONObject();
        typeObject.put("id", "widget17636406242060001");
        typeObject.put("name", "产品名称");
        typeObject.put("type", "input");
        typeObject.put("value", product.toString());
        formData.add(typeObject);

        // 生产公司
        JSONObject sub = new JSONObject();
        String value = "";
        if ("0".equals(subject)) {
            //西巨
            value = "mi7eanio-cfql0wox34f-0";
        } else if ("1".equals(subject)) {
            //陕巨
            value = "mi7eanio-mpid9cm4suf-0";
        }

        sub.put("id", "widget17636409670550001");
        sub.put("name", "生产公司");
        sub.put("type", "radioV2");
        sub.put("value", value);
        formData.add(sub);

        // 需提交时间
        JSONObject submitTimeObject = new JSONObject();
        submitTimeObject.put("id", "widget17636406339430001");
        submitTimeObject.put("name", "需提交时间");
        submitTimeObject.put("type", "input");
        submitTimeObject.put("value", submitTime);
        formData.add(submitTimeObject);

        // 审批详情
        JSONObject detail = new JSONObject();
        String url = generateFeishuOAuthUrl(approvalNo);
        detail.put("id", "widget17636406733470001");
        detail.put("name", "审批详情");
        detail.put("type", "input");
        detail.put("value", url);
        formData.add(detail);

        return JSONArray.toJSONString(formData);
    }


    @Override
    public void sendMsgByTime() {

        List<CostEstimationApprovalDetailsFlow> flowList = costEstimationApprovalDetailsFlowMapper.selectList();
        log.info("消息推送:{}", flowList);
        //2、筛选出配方确认、内包材报价、外包材报价、生产工时上报的数据
        List<CostEstimationApprovalDetailsFlow> filteredFlowList = flowList.stream()
                .filter(flow -> flow.getApprovalNode() != null &&
                        (flow.getApprovalNode() == 1 ||
                                flow.getApprovalNode() == 2 ||
                                flow.getApprovalNode() == 3 ||
                                flow.getApprovalNode() == 4))
                .collect(Collectors.toList());
        for (int i = 0; i < filteredFlowList.size(); i++) {
            CostEstimationApprovalDetailsFlow flow = filteredFlowList.get(i);
            Date createTime = flow.getCreateTime();
            String loginName = flow.getLoginName();
            SysUser sysUser = sysUserMapper.selectUserByUserName(loginName);
            //获取用户姓名
            String nickName = sysUser.getNickName();
            String userId = sysUser.getUserId();
            LocalDateTime localDateTime = DateUtils.toLocalDateTime(createTime);
            LocalDateTime tomorrow = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
            Date submit = DateUtils.toDate(tomorrow);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String submitTime = sdf.format(submit);
            Long detailId = flow.getApprovalDetailsId();
            CostEstimationApprovalDetails details = costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsById(detailId);
            Long approvalId = details.getApprovalId();
            CostEstimationApprovalMain main = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainById(approvalId);
            if (Objects.nonNull(main)) {  // 只处理main不为null的情况
                String approvalNo = main.getApprovalNo();
                //获取主审批状态
                String mainStatus = main.getApprovalStatus();
                //获取审批状态
                Long approvalStatus = flow.getApprovalStatus();
                if (approvalStatus == 0 && "0".equals(mainStatus)) {
                    Long approvalDetailsId = flow.getApprovalDetailsId();
                    String approvalDetail = String.valueOf(approvalDetailsId);
                    Long approvalNode = flow.getApprovalNode();
                    //根据明细id查询外包材和内包材
                    int inPackCount = costEstimationInPackPriceMapper.selectCostEstimationInPackPriceByDetailId(approvalDetail);
                    if (inPackCount <= 0 && approvalNode == 2) {
                        String msg = "曹林超小伙伴,您有新的成本测算内包材报价待填写,审批编号为:" + approvalNo + "。请于"
                                + submitTime + "前通过业财平台提交。点击链接：" + generateMsgUrlByTime(userId) +
                                "进入系统操作。注意：请勿在飞书审批中直接提交，否则结果无效。";
//                        materialArchiveService.sendMessage(new TextMessage("37gadf6e", msg));
                        materialArchiveService.sendMessage(new TextMessage("5da572c3", msg));
                    }
                    int outPackCount = costEstimationOutPackPriceMapper.selectCostEstimationInPackPriceByDetailId(approvalDetail);
                    if (outPackCount <= 0 && approvalNode == 3) {
                        String msg = "惠广义小伙伴,您有新的成本测算外包材报价待填写,审批编号为:" + approvalNo + "。请于"
                                + submitTime + "前通过业财平台提交。点击链接：" + generateMsgUrlByTime(userId) +
                                "进入系统操作。注意：请勿在飞书审批中直接提交，否则结果无效。";
//                        materialArchiveService.sendMessage(new TextMessage("37gadf6e", msg));
                        materialArchiveService.sendMessage(new TextMessage("774g35cb", msg));
                    }
                    if (approvalNode == 1) {
                        String msg = nickName + "小伙伴,您有新的成本测算配方确认待提交,审批编号为:" + approvalNo + "。请于"
                                + submitTime + "前通过业财平台提交。点击链接：" + generateMsgUrlByTime(userId) +
                                "进入系统操作。注意：请勿在飞书审批中直接提交，否则结果无效。";
//                        materialArchiveService.sendMessage(new TextMessage("37gadf6e", msg));
                        materialArchiveService.sendMessage(new TextMessage(userId, msg));

                    }
                    if (approvalNode == 4) {
                        String msg = nickName + "小伙伴,您有新的成本测算生产工时上报待提交,审批编号为:" + approvalNo + "。请于"
                                + submitTime + "前通过业财平台提交。点击链接：" + generateMsgUrlByTime(userId) +
                                "进入系统操作。注意：请勿在飞书审批中直接提交，否则结果无效。";
//                        materialArchiveService.sendMessage(new TextMessage("37gadf6e", msg));
                        materialArchiveService.sendMessage(new TextMessage(userId, msg));
                    }

                }
            }
        }
    }


    /**
     * 发送提醒消息
     */
    @Async
    public void sendRemindMessageAsync(String subject, String approvalNo) {
        try {
            // 计算截止时间（T+1工作日）
            String submitTime = calculateDeadlineTime();
            //生成消息推送的链接
            String url = generateMsgUrl(approvalNo);
            // 根据subject获取对应的用户列表
            List<SysUserDetails> sysUserDetailsList = getUserDetailsBySubject(subject);

            if (sysUserDetailsList == null || sysUserDetailsList.isEmpty()) {
                log.warn("未找到subject={}的用户列表", subject);
                return;
            }
            // 发送消息给每个用户
            for (SysUserDetails userDetails : sysUserDetailsList) {
                sendMessageToUser(userDetails, subject, submitTime, url);
            }
        } catch (Exception e) {
            log.error("发送提醒消息失败, subject={}", subject, e);
        }
    }

    public String generateMsgUrlByTime(String userId) {
        try {
            SysUser user = sysUserMapper.selectUserById(userId);
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));
            String token = tokenService.newCreateToken(loginUser);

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

    /**
     * 计算截止时间
     */
    private String calculateDeadlineTime() {
        Date nowDate = DateUtils.getNowDate();
        LocalDateTime localDateTime = DateUtils.toLocalDateTime(nowDate);
        LocalDateTime deadline = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
        Date submit = DateUtils.toDate(deadline);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(submit);
    }

    /**
     * 根据subject获取用户列表
     */
    private List<SysUserDetails> getUserDetailsBySubject(String subject) {
        if ("0".equals(subject)) {
            return costEstimationApprovalDetailsMapper.selectUserDetails();
        } else if ("1".equals(subject)) {
            return costEstimationApprovalDetailsMapper.selectSJUserDetails();
        } else {
            throw new RuntimeException("产品主体有误，请联系财务信息部殷瑜泰！");
        }
    }

    /**
     * 发送消息给单个用户
     */
    private void sendMessageToUser(SysUserDetails userDetails, String subject, String submitTime, String url) {
        String roleKey = userDetails.getRoleKey();
        String nickName = userDetails.getNickName();

        MessageConfig messageConfig = getMessageConfig(roleKey, nickName, subject);
        if (messageConfig == null) {
            log.debug("未找到roleKey={}的配置，跳过发送消息", roleKey);
            return;
        }

        String msg = buildMessageContent(nickName, submitTime, messageConfig.getNodeName(), url);
        TextMessage message = new TextMessage(messageConfig.getChatId(), msg);
        materialArchiveService.sendMessage(message);
    }


    /**
     * 获取消息配置
     */
    private MessageConfig getMessageConfig(String roleKey, String nickName, String subject) {
        MessageConfig config = new MessageConfig();

        switch (roleKey) {
            case "cost_formula":
            case "sj_cost_formula":
                config.setChatId(getFormulaChatId(nickName, subject));
                config.setNodeName("处理配方确认");
                break;
            case "in_pack_quotation":
                config.setChatId("5da572c3"); //西巨曹林超
                config.setNodeName("提交内包材报价");
                break;
            case "sj_in_pack_quotation":
                config.setChatId("774g35cb");   //陕巨惠广义
                config.setNodeName("提交内包材报价");
                break;
            //外包材报价
            case "cost_out_pack_quotation":
            case "sj_cost_out_pack_quotation":
                config.setChatId("774g35cb"); //陕巨、西巨惠广义
                config.setNodeName("提交外包材报价");
                break;
            case "cost_production_hours":
            case "sj_cost_production_hours":
                config.setChatId("84977721"); //严陆佳
                config.setNodeName("提交生产工时上报");
                break;
            default:
                return null;
        }

        return config;
    }

    /**
     * 获取配方确认的chatId
     */
    private String getFormulaChatId(String nickName, String subject) {
        // 西巨公司配方确认人员
        if ("0".equals(subject)) {
            switch (nickName) {
                case "杨潇":
                    return "6g48ffag";
                case "张瑞凡":
                    return "5b6e8e76";
                case "彭丹":
                    return "59bb36a7";
            }
        }
        // 陕巨公司配方确认人员
        else if ("1".equals(subject)) {
            switch (nickName) {
                case "李伟萌":
                    return "592cc6ce";
                case "张艳艳":
                    return "f83fd775";
            }
        }
        return "37gadf6e"; // 默认李旗的chatId
    }

    /**
     * 构建消息内容
     */
    private String buildMessageContent(String nickName, String submitTime, String action, String url) {
        return String.format("%s小伙伴，有新的成本测算需求待处理，请于%s前%s！点击链接：%s进行跳转",
                nickName, submitTime, action, url);
    }

    private String buildMessage(String nickName, String submitTime, String action, String url) {
        return String.format("%s小伙伴，有新的成本测算需求待处理，请于%s前%s！点击链接：%s进行跳转",
                nickName, submitTime, action, url);
    }

    /**
     * 消息配置内部类
     */
    private static class MessageConfig {
        private String chatId;
        private String nodeName;

        public String getChatId() {
            return chatId;
        }

        public void setChatId(String chatId) {
            this.chatId = chatId;
        }

        public String getNodeName() {
            return nodeName;
        }

        public void setNodeName(String nodeName) {
            this.nodeName = nodeName;
        }
    }


    @Override
    public String generateFeishuOAuthUrl(String approvalNo) {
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
                            String.format("https://yc.xajuzi.com/prod-api/approval/main/watchView?approvalNo=%s",
                                    approvalNo),
                            "UTF-8"
                    )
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

    public String generateFeishuOAuthUrl2(String approvalNo) {
        try {
            String appId = feishuConfig.getAppId();
            // 构建重定向URL（双层编码确保飞书URL安全）
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=" + appId + "&url=%s",
                    URLEncoder.encode(
                            String.format(
                                    prefixUrl + "cost/approval-item/approval/%s",
                                    approvalNo
                            ),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            return targetUrl;
        } catch (Exception e) {
            log.error("生成飞书授权链接失败", e);
            return null;
        }
    }

    public String buildAppLinkUrl(String userId) {
        try {
            SysUser user = sysUserMapper.selectUserById(userId);
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));

            String appId = feishuConfig.getAppId();
            String token = tokenService.createToken(loginUser); // 生成 Token


            List<SysUserDetails> sysUserDetails = costEstimationApprovalDetailsMapper.selectUserDetails();
            List<SysUserDetails> sysXjUserDetails = costEstimationApprovalDetailsMapper.selectSJUserDetails();
            sysUserDetails.addAll(sysXjUserDetails);

            for (SysUserDetails userDetail : sysUserDetails) {
                String roleKey = userDetail.getRoleKey();
                String redirectUrlWithToken = String.format(
                        "https://pricetest.xajuzi.com/prod-api/approval/main/watchView",
                        URLEncoder.encode(token, "UTF-8")
                );

                if (roleKey.contains("sj_cost_formula") || roleKey.contains("cost_formula")) {
                    // 1. 配方确认 OAuth URL（带 Token）
                    String baseOAuthUrl = String.format(
                            "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                            appId,
                            URLEncoder.encode(redirectUrlWithToken, "UTF-8")
                    );

                    String appLinkUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                            appId,
                            URLEncoder.encode(baseOAuthUrl, "UTF-8")
                    );
                    return appLinkUrl;
                } else if (roleKey.contains("in_pack_quotation") || roleKey.contains("sj_in_pack_quotation")) {
                    // 2. 内包材报价 OAuth URL（带 Token）
                    String baseOAuthUrl = String.format(
                            "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                            appId,
                            URLEncoder.encode(redirectUrlWithToken, "UTF-8")
                    );

                    String appLinkUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                            appId,
                            URLEncoder.encode(baseOAuthUrl, "UTF-8")
                    );
                    return appLinkUrl;
                } else if (roleKey.contains("cost_out_pack_quotation") || roleKey.contains("sj_cost_out_pack_quotation")) {
                    // 3. 外包材报价 OAuth URL（带 Token）
                    String baseOAuthUrl = String.format(
                            "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                            appId,
                            URLEncoder.encode(redirectUrlWithToken, "UTF-8")
                    );

                    String appLinkUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                            appId,
                            URLEncoder.encode(baseOAuthUrl, "UTF-8")
                    );
                    return appLinkUrl;
                } else if (roleKey.contains("sj_cost_production_hours") || roleKey.contains("cost_production_hours")) {
                    // 4. 生产工时上报 OAuth URL（带 Token）
                    String baseOAuthUrl = String.format(
                            "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                            appId,
                            URLEncoder.encode(redirectUrlWithToken, "UTF-8")
                    );

                    String appLinkUrl = String.format(
                            "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                            appId,
                            URLEncoder.encode(baseOAuthUrl, "UTF-8")
                    );
                    return appLinkUrl;
                }
            }

        } catch (Exception e) {
            log.error("生成飞书授权链接失败", e);
            return null;
        }
        return null;
    }


    /**
     * 修改成本测算审批主
     *
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain) {
        costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
        costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
        return costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
    }

    public int resetPackDef2(Map<String, Object> map) {

        return costEstimationApprovalMainMapper.resetPackDef2(map);
    }


    /**
     * 批量删除成本测算审批主
     *
     * @param ids 需要删除的成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainByIds(Long[] ids) {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainByIds(ids);
    }

    /**
     * 删除成本测算审批主信息
     *
     * @param id 成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainById(Long id) {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainById(id);
    }

    @Override
    public int updateBatch(List<CostEstimationApprovalMain> costEstimationApprovalMainList) {
        for (int i = 0; i < costEstimationApprovalMainList.size(); i++) {
            if (Objects.isNull(costEstimationApprovalMainList.get(i).getDelFlag())) {
                boolean result = costEstimationApprovalMainList.get(i).getApprovalStatus().equals("3");
                if (result) {
                    String approvalNo = costEstimationApprovalMainList.get(i).getApprovalNo();
                    CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectByApprovalNo(approvalNo);
                    String approvalId = costEstimationApprovalMain.getApprovalId();
                    String approvalCodeNew = feishuConfig.getApprovalCodeNew();
                    String userName = costEstimationApprovalMain.getCreateBy();
                    SysUser sysUser = sysUserMapper.selectUserByUserName(userName);
                    String userId = sysUser.getUserId();
                    boolean approvalResult = feishuApprovalService.cancelApprovalInstance(approvalCodeNew, approvalId, userId);
                    if (approvalResult) {
                        costEstimationApprovalMain.setApprovalStatus("3");
                        costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
                        Long id = costEstimationApprovalMain.getId();
                        String approvalNum = String.valueOf(id);
                        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(approvalNum);
                        if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0) {
                            throw new RuntimeException("没有找到对应的成本测算审批产品明细信息");
                        }
                        List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
                        for (int j = 0; j < costEstimationApprovalDetailsList.size(); j++) {
                            CostEstimationProduct costEstimationProduct = new CostEstimationProduct();
                            Long productId = costEstimationApprovalDetailsList.get(j).getProductId();
                            costEstimationProduct.setId(productId);
                            costEstimationProduct.setApproveStatus(0L);
                            costEstimationProductList.add(costEstimationProduct);
                        }
                        //根据审批产品明细数据查询审批明细id
                        CostEstimationApprovalDetails costEstimationApprovalDetails = new CostEstimationApprovalDetails();
                        costEstimationApprovalDetails.setApprovalId(costEstimationApprovalMain.getId());
                        List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsList(costEstimationApprovalDetails);
                        for (int j = 0; j < detailsList.size(); j++) {
                            Long detailId = detailsList.get(j).getId();
                            //删除人员确认表的审批撤回数据
                            costEstimationApprovalDetailsFlowMapper.deleteCostEstimationApprovalDetailsFlowById(detailId);
                        }

                        int updateResult = costEstimationProductMapper.updateBatch(costEstimationProductList);
                    } else {
                        throw new RuntimeException("撤回审批失败");
                    }
                }
            } else if (Objects.isNull(costEstimationApprovalMainList.get(i).getApprovalStatus())) {
                Long id = costEstimationApprovalMainList.get(i).getId();
                costEstimationApprovalDetailsMapper.deleteBatchByApprovalNo(String.valueOf(id));
                return costEstimationApprovalMainMapper.updateBatch(costEstimationApprovalMainList);
            }
            return costEstimationApprovalMainList.size();
        }
        return -1;
    }

    /**
     * 同意审批任务（支持多环节处理）
     *
     * @param taskId         审批任务ID
     * @param operatorOpenId 操作人open_id
     * @param approvalCode   审批意见
     * @param instanceCode   表单数据（可选）
     */
    @Override
    public void approveTask(String taskId, String operatorOpenId,
                            String approvalCode, String instanceCode) {
        // 1. 获取审批任务详情
//        JSONObject taskDetail = getTaskDetail(taskId);

        // 2. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("approval_code", approvalCode);
        body.put("instance_code", instanceCode);
        body.put("user_id", operatorOpenId);
        body.put("task_id", taskId);
        body.put("comment", "");

        // 3. 调用飞书同意审批接口
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + feishuApprovalService.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = "https://open.feishu.cn/open-apis/approval/v4/tasks/approve";
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );
        // 4. 处理响应
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("审批操作失败: " + response.getBody());
        }
    }


    public void rejectTask(String taskId, String operatorOpenId,
                           String approvalCode, String instanceCode) {
        // 1. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("approval_code", approvalCode);
        body.put("instance_code", instanceCode);
        body.put("user_id", operatorOpenId);
        body.put("task_id", taskId);
        body.put("comment", "");

        try {
            // 2. 调用飞书拒绝审批接口
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + feishuApprovalService.getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = "https://open.feishu.cn/open-apis/approval/v4/tasks/reject";
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );
            // 3. 处理响应
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("拒绝审批操作失败: " + response.getBody());
            }
        } catch (Exception e) {
            throw new RuntimeException("飞书审批任务已完成或者未找到飞书审批任务，如已完成，则不可重复审批，如未审批，请稍等");
        }

    }


    public ApprovalRequestDto selectApprovalParams(BaseEntity map) {
        return costEstimationApprovalDetailsFlowMapper.selectApprovalParams(map);
    }

    /**
     * 通过审批任务
     *
     * @param costEstimationApprovalDetails
     * @return
     */
    @Override
    public CostEstimationApprovalDetailsFlow approveTaskDetail(CostEstimationApprovalDetailsFlow costEstimationApprovalDetails) {
        Long id = costEstimationApprovalDetails.getId();
        CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowById(id);
        Long approvalDetailsId = costEstimationApprovalDetailsFlow.getApprovalDetailsId();
        CostEstimationApprovalDetails details = costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsById(approvalDetailsId);
        Long approvalId = details.getApprovalId();
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainById(approvalId);
        String instanceCode = costEstimationApprovalMain.getApprovalId();
        String approvalCode = feishuConfig.getApprovalCodeNew();
        //查询任务id
        String loginName = costEstimationApprovalDetailsFlow.getLoginName();
        SysUser sysUser = sysUserMapper.selectUserByUserName(loginName);
        String openId = sysUser.getFeishuUserId();
        String nodeId = costEstimationApprovalDetailsFlow.getDef2();
        CostEstimationApprovalTask task = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, nodeId);
        String taskId = task.getTaskId();
        approveTask(taskId, openId, approvalCode, instanceCode);
        return costEstimationApprovalDetailsFlow;
    }

    @Override
    public List<ApprovalProcessVo> getProcess(String instanceCode) {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        List<SysRole> roles = sysUser.getRoles();

        // 将Roles中的roles拼接成一个字符串使用，分割
        String roleKeys = roles.stream()
                .map(SysRole::getRoleKey)
                .collect(Collectors.joining(","));

        if (roleKeys.contains("admin") || roleKeys.contains("cost_result") || roleKeys.contains("sj_cost_result") || roleKeys.contains("product_leader") || roleKeys.contains("systemManager")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("已结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("0");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            //初始化测算结果反馈节点
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task1 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task1.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("0");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                process.add(newTask);
                process.add(zh);
            }
            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            // 如果不存在任何目标节点，则初始化一个新节点
            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }

            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f")
                        || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021")
                        || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("0");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                        process.add(processVo2);
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo2);
                    }
                }

            }
            List<ApprovalProcessVo> approvalProcessVos = ProcessMerger.mergeDuplicateNodes(process);
            ApprovalProcessVo processVoKJ = new ApprovalProcessVo();
            processVoKJ.setNodeName("测算结果反馈");
            processVoKJ.setStatus("未开始");
            processVoKJ.setFinishTime(null);
            processVoKJ.setNumber(6);
            approvalProcessVos.add(processVoKJ);
            ApprovalProcessVo processVoZH = new ApprovalProcessVo();
            processVoZH.setNodeName("知会相关人");
            processVoZH.setStatus("未开始");
            processVoZH.setFinishTime(null);
            processVoZH.setNumber(7);
            approvalProcessVos.add(processVoZH);
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        } else if (roleKeys.contains("pm") || roleKeys.contains("pm_leader")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("已结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("0");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task0 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task0.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("1");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                zh.setPermissionPage("1");
                process.add(newTask);
                process.add(zh);
            }

            //产品创新部总监
            List<String> manage = Arrays.asList(
                    "0c388a5dc81a7549aa6ddd11326ae5eb"
            );

            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }

            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f") || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021") || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("1");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                    }
                    process.add(processVo2);
                }

            }
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        } else if (roleKeys.contains("cost_formula") || roleKeys.contains("sj_cost_formula")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("已结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("1");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task0 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task0.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("1");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                zh.setPermissionPage("1");
                process.add(newTask);
                process.add(zh);
            }

            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            // 如果不存在任何目标节点，则初始化一个新节点
            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f") || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021") || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("0");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");

                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");

                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                    }
                    process.add(processVo2);
                }

            }
            List<ApprovalProcessVo> approvalProcessVos = ProcessMerger.mergeDuplicateNodes(process);
            ApprovalProcessVo processVoKJ = new ApprovalProcessVo();
            processVoKJ.setNodeName("测算结果反馈");
            processVoKJ.setStatus("未开始");
            processVoKJ.setFinishTime(null);
            processVoKJ.setNumber(6);
            approvalProcessVos.add(processVoKJ);
            ApprovalProcessVo processVoZH = new ApprovalProcessVo();
            processVoZH.setNodeName("知会相关人");
            processVoZH.setStatus("未开始");
            processVoZH.setFinishTime(null);
            processVoZH.setNumber(7);
            approvalProcessVos.add(processVoZH);
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        } else if (roleKeys.contains("sj_in_pack_quotation") || roleKeys.contains("in_pack_quotation")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("已结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("1");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task0 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task0.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("1");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                zh.setPermissionPage("1");
                process.add(newTask);
                process.add(zh);
            }

            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            // 如果不存在任何目标节点，则初始化一个新节点
            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f") || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021") || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("1");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                    }
                    process.add(processVo2);
                }

            }
            List<ApprovalProcessVo> approvalProcessVos = ProcessMerger.mergeDuplicateNodes(process);
            ApprovalProcessVo processVoKJ = new ApprovalProcessVo();
            processVoKJ.setNodeName("测算结果反馈");
            processVoKJ.setStatus("未开始");
            processVoKJ.setFinishTime(null);
            processVoKJ.setNumber(6);
            approvalProcessVos.add(processVoKJ);
            ApprovalProcessVo processVoZH = new ApprovalProcessVo();
            processVoZH.setNodeName("知会相关人");
            processVoZH.setStatus("未开始");
            processVoZH.setFinishTime(null);
            processVoZH.setNumber(7);
            approvalProcessVos.add(processVoZH);
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        } else if (roleKeys.contains("sj_cost_out_pack_quotation") || roleKeys.contains("cost_out_pack_quotation")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("已结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("1");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task0 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task0.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("1");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                zh.setPermissionPage("1");
                process.add(newTask);
                process.add(zh);
            }

            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            // 如果不存在任何目标节点，则初始化一个新节点
            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f") || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021") || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("1");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                        process.add(processVo2);
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo2);
                    }
                }

            }
            List<ApprovalProcessVo> approvalProcessVos = ProcessMerger.mergeDuplicateNodes(process);
            ApprovalProcessVo processVoKJ = new ApprovalProcessVo();
            processVoKJ.setNodeName("测算结果反馈");
            processVoKJ.setStatus("未开始");
            processVoKJ.setFinishTime(null);
            processVoKJ.setNumber(6);
            approvalProcessVos.add(processVoKJ);
            ApprovalProcessVo processVoZH = new ApprovalProcessVo();
            processVoZH.setNodeName("知会相关人");
            processVoZH.setStatus("未开始");
            processVoZH.setFinishTime(null);
            processVoZH.setNumber(7);
            approvalProcessVos.add(processVoZH);
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        } else if (roleKeys.contains("cost_production_hours") || roleKeys.contains("sj_cost_production_hours")) {
            List<ApprovalProcessVo> process = new ArrayList<>();
            ApprovalProcessVo processVo = new ApprovalProcessVo();
            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail task = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(task)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }
            String status = task.getStatus();
            processVo.setNodeName("提交测算需求");
            if (status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")) {
                processVo.setStatus("已完成");
                String s = DateUtils.formatTimestamp(Long.valueOf(task.getStartTime()));
                processVo.setFinishTime(s);
            } else if (status.equals("CANCELED")) {
                processVo.setStatus("已撤回");
//            processVo.setFinishTime(task.getEndTime());
            } else if (status.equals("DELETED")) {
                processVo.setStatus("结束");
//            processVo.setFinishTime(task.getEndTime());
            } else {
                processVo.setStatus("未开始");
            }
            processVo.setNumber(1);
            processVo.setPermissionPage("1");
            process.add(processVo);
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            boolean hasTargetNode = taskList.stream()
                    .anyMatch(task0 -> "6b2227da6427ffa6c487ef8c6664136c".equals(task0.getNodeId()));
            if (!hasTargetNode) {
                ApprovalProcessVo newTask = new ApprovalProcessVo();
                newTask.setNumber(6);
                newTask.setNodeName("测算结果反馈");
                newTask.setStatus("待审批");
                newTask.setPermissionPage("1");
                ApprovalProcessVo zh = new ApprovalProcessVo();
                zh.setNodeName("知会相关人");
                zh.setNumber(7);
                zh.setStatus("未开始");
                zh.setPermissionPage("1");
                process.add(newTask);
                process.add(zh);
            }

            //配方确认节点
            List<String> pf = Arrays.asList(
                    "9b19785156fe3b701637216dcc7c4b9f",
                    "f7eea384098171f7e08a7f349e3ef7ed",
                    "ebb36c30757c7f36a91a48754a832021",
                    "d982065bf06d3198b74f766811b9e137"
            );
            //内包材报价
            List<String> nbc = Arrays.asList(
                    "6e00898bece93d3e3c435bec4b1be91d",
                    "cd1e1af915495b8afa489df6ba6e5cff"
            );

            //外包材报价
            List<String> wbc = Arrays.asList(
                    "e7e9fee9397b0aa2dbeff982f4e04648",
                    "4f9701bb229774464594ad251600e091"
            );

            //生产工时上报
            List<String> scgs = Arrays.asList(
                    "2082ed2d2ed07e13a408987535d8a04b",
                    "c1032bd35f6cbc4f8178cd8e35804c26"
            );

            // 检查是否存在这些节点
            boolean hasAnyTargetNode1 = taskList.stream()
                    .anyMatch(task1 -> pf.contains(task1.getNodeId()));
            boolean hasAnyTargetNode2 = taskList.stream()
                    .anyMatch(task1 -> nbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode3 = taskList.stream()
                    .anyMatch(task1 -> wbc.contains(task1.getNodeId()));
            boolean hasAnyTargetNode4 = taskList.stream()
                    .anyMatch(task1 -> scgs.contains(task1.getNodeId()));

            // 如果不存在任何目标节点，则初始化一个新节点
            if (!hasAnyTargetNode1) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(2);
                newNode.setNodeName("配方确认");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }

            if (!hasAnyTargetNode2) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(3);
                newNode.setNodeName("内包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode3) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(4);
                newNode.setNodeName("外包材报价");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("1");
                // 添加到流程中
                process.add(newNode);
            }
            if (!hasAnyTargetNode4) {
                ApprovalProcessVo newNode = new ApprovalProcessVo();
                newNode.setNumber(5);
                newNode.setNodeName("生产工时上报");
                newNode.setStatus("待审批");
                newNode.setPermissionPage("0");
                // 添加到流程中
                process.add(newNode);
            }
            for (int i = 0; i < taskList.size(); i++) {
                ApprovalProcessVo processVo1 = new ApprovalProcessVo();
                String taskNode = taskList.get(i).getNodeId();
                if (taskNode.equals("9b19785156fe3b701637216dcc7c4b9f") || taskNode.equals("f7eea384098171f7e08a7f349e3ef7ed")
                        || taskNode.equals("ebb36c30757c7f36a91a48754a832021") || taskNode.equals("d982065bf06d3198b74f766811b9e137")) {
                    List<String> statusList = new ArrayList<>();
                    String status1 = taskList.get(i).getStatus();
                    statusList.add(status1);
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("已通过");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    processVo1.setNumber(2);
                    processVo1.setNodeName("配方确认");
                    processVo1.setPermissionPage("1");
                    process.add(processVo1);
                } else if (taskNode.equals("0c388a5dc81a7549aa6ddd11326ae5eb")) {
                    processVo1.setNodeName("产品创新部总监审批");
                    processVo1.setNumber(2);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                        process.add(processVo1);
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo1);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6e00898bece93d3e3c435bec4b1be91d") || taskNode.equals("cd1e1af915495b8afa489df6ba6e5cff")) {
                    processVo1.setNodeName("内包材报价");
                    processVo1.setNumber(3);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");

                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("e7e9fee9397b0aa2dbeff982f4e04648") || taskNode.equals("4f9701bb229774464594ad251600e091")) {
                    processVo1.setNodeName("外包材确认");
                    processVo1.setNumber(4);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("2082ed2d2ed07e13a408987535d8a04b") || taskNode.equals("c1032bd35f6cbc4f8178cd8e35804c26")) {
                    processVo1.setNodeName("生产工时上报");
                    processVo1.setNumber(5);
                    processVo1.setPermissionPage("0");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED")) {
                        processVo1.setStatus("结束");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    } else if (status1.equals("DONE")) {
                        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, taskNode);
                        String type = costEstimationApprovalTask.getType();
                        if (type.equals("ROLLBACK_SELECTED")) {
                            processVo1.setStatus("已驳回");
                        } else {
                            processVo1.setStatus("已通过");
                        }
                        String endTime = taskList.get(i).getEndTime();
                        processVo1.setFinishTime(endTime);
                    } else {
                        processVo1.setStatus("未开始");
                    }
                    process.add(processVo1);
                } else if (taskNode.equals("6b2227da6427ffa6c487ef8c6664136c")) {
                    processVo1.setNodeName("测算结果反馈");
                    processVo1.setNumber(6);
                    processVo1.setPermissionPage("1");
                    String status1 = taskList.get(i).getStatus();
                    if (status1.equals("PENDING")) {
                        processVo1.setStatus("进行中");
                    } else if (status1.equals("APPROVED") || status1.equals("DONE")) {
                        processVo1.setStatus("已通过");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());

                    } else if (status1.equals("REJECTED")) {
                        processVo1.setStatus("已驳回");
                        processVo1.setFinishTime(taskList.get(i).getEndTime());
                    } else if (status1.equals("CANCELED") || status1.equals("DELETED")) {
                        processVo1.setStatus("已撤销");
                    }
                    process.add(processVo1);
                    ApprovalProcessVo processVo2 = new ApprovalProcessVo();
                    processVo2.setNumber(7);
                    processVo2.setPermissionPage("1");
                    String statusZH = taskList.get(i).getStatus();
                    if (statusZH.equals("PENDING")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("未开始");
                        process.add(processVo2);
                    } else if (statusZH.equals("APPROVED") || statusZH.equals("REJECTED") || statusZH.equals("CANCELED") || statusZH.equals("DELETED")
                            || statusZH.equals("DONE")) {
                        processVo2.setNodeName("知会相关人");
                        processVo2.setStatus("结束");
                        processVo2.setFinishTime(taskList.get(i).getEndTime());
                        process.add(processVo2);
                    }
                }

            }
            List<ApprovalProcessVo> approvalProcessVos = ProcessMerger.mergeDuplicateNodes(process);
            ApprovalProcessVo processVoKJ = new ApprovalProcessVo();
            processVoKJ.setNodeName("测算结果反馈");
            processVoKJ.setStatus("未开始");
            processVoKJ.setFinishTime(null);
            processVoKJ.setNumber(6);
            approvalProcessVos.add(processVoKJ);
            ApprovalProcessVo processVoZH = new ApprovalProcessVo();
            processVoZH.setNodeName("知会相关人");
            processVoZH.setStatus("未开始");
            processVoZH.setFinishTime(null);
            processVoZH.setNumber(7);
            approvalProcessVos.add(processVoZH);
            List<ApprovalProcessVo> approvalProcessVoList = ProcessMerger.mergeDuplicateNodes(process);
//        List<CostEstimationApprovalInstanceDetail> instances = costEstimationApprovalInstanceDetailMapper.findByInstanceId(instanceCode);
            return approvalProcessVoList;
        }
        throw new RuntimeException("请获取访问权限");

    }


//    public static String convertStatus(String status) {
//        if (status == null) {
//            return "无状态";
//        }
//
//        switch (status.toUpperCase()) {
//            case "PENDING":     // 待审批
//                return "待审批";
//            case "RUNNING":     // 审批中
//                return "审批中";
//            case "READ":        // 已读
//                return "已读";
//            case "TRANSFERRED": // 已转交
//                return "已转交";
//
//            case "APPROVED":    // 已同意
//                return "已通过";
//            case "HIDDEN":      // 已隐藏
//                return "已隐藏";
//            case "REJECTED":    // 已拒绝或者已驳回
//            case "ROLLBACK_SELECTED":    // 已拒绝或者已驳回
//                return "已驳回";
//            case "CANCELED":    // 已撤销
//                return "已撤销";
//            case "DELETED":     // 已删除
//                return "已删除";
//            default:
//                return "未知状态(" + status + ")";
//        }
//    }

    @Override
    public int updateByInstanceCode(CostEstimationApprovalInstanceDetail instance) {
//        CostEstimationApprovalMain costEstimationApprovalMain = new CostEstimationApprovalMain();
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectByApprovalId(instance.getInstanceCode());
        if (Objects.nonNull(costEstimationApprovalMain)) {
            String approvalStatu = convertApprovalStatus(instance.getStatus());
            if (approvalStatu.equals("1") || approvalStatu.equals("2") || approvalStatu.equals("3")) {
                Long approvalNo = costEstimationApprovalMain.getId();
                List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(approvalNo));
                for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                    CostEstimationProduct costEstimationProduct = new CostEstimationProduct();
                    Long productId = costEstimationApprovalDetails.getProductId();
                    costEstimationProduct.setId(productId);
                    costEstimationProduct.setApproveStatus(0L);
                    costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);
                }
            }
            costEstimationApprovalMain.setApprovalStatus(approvalStatu);
            costEstimationApprovalMain.setApprovalId(instance.getInstanceCode());
            costEstimationApprovalMain.setUpdateTime(new Date());
            return costEstimationApprovalMainMapper.updateByInstanceCode(costEstimationApprovalMain);
        } else {
            return 1;
        }

    }

    @Override
    public List<Map<String, Object>> selectBipDW(@RequestParam(required = false) String name) {
        return costEstimationApprovalMainMapper.selectBipDW(name);
    }

    @Override
    public CostEstimationApprovalMain selectByInstanceCode(String instanceCode) {
        return costEstimationApprovalMainMapper.selectByInstanceCode(instanceCode);
    }

    @Override
    public void sendMsgToKj(BaseEntity entity) {
        String instanceCode = String.valueOf(entity.getParams().get("instanceCode"));
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectByInstanceCode(instanceCode);
        Long id = costEstimationApprovalMain.getId();
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(id));

        // 创建StringBuilder来拼接产品信息
        StringBuilder productInfoBuilder = new StringBuilder();

        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            Long productId = costEstimationApprovalDetails.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            //获取产品名称
            String productName = costEstimationProduct.getProductName();
            //获取产品规格
            String specs = costEstimationProduct.getSpecs();
            //获取产品单位
            String baseUnit = costEstimationProduct.getBaseUnit();
            // 将单个产品的名称、规格、单位无缝衔接
            String singleProductInfo = productName + specs + baseUnit;

            // 用逗号分隔多个产品的信息（最后一个不加逗号）
            if (productInfoBuilder.length() > 0) {
                productInfoBuilder.append(",");
            }
            productInfoBuilder.append(singleProductInfo);
        }

        // 将StringBuilder转换为String
        String approvalNo = costEstimationApprovalMain.getApprovalNo(); // 获取审批编号

        SysUser sysUser = sysUserMapper.selectUserByUserName(String.valueOf(entity.getParams().get("loginName")));
        List<SysRole> roles = sysUser.getRoles();
        List<String> roleKeyList = new ArrayList<>();
        for (SysRole role : roles) {
            String roleKey = role.getRoleKey();
            roleKeyList.add(roleKey);
        }
        //获取提交人角色
        String msg = "";
        if (roleKeyList.contains("cost_formula") || roleKeyList.contains("sj_cost_formula")) {
            msg = "配方确认";
        } else if (roleKeyList.contains("in_pack_quotation") || roleKeyList.contains("sj_in_pack_quotation")) {
            msg = "内包材报价";
        } else if (roleKeyList.contains("cost_out_pack_quotation") || roleKeyList.contains("sj_cost_out_pack_quotation")) {
            msg = "外包材报价";
        } else if (roleKeyList.contains("sj_cost_production_hours") || roles.contains("cost_production_hours")) {
            msg = "生产工时上报";
        }
        //获取提交人姓名
        String nickName = sysUser.getNickName();
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String submitTime = sdf.format(date);
        // 注意：这里假设asynService.sendMsgToKj方法只需要productNames参数
        // 如果还需要其他参数，请根据实际方法签名进行调整
        asynService.sendSubmitMsg(nickName, submitTime, productInfoBuilder, msg, approvalNo);
    }

    /**
     * 获取审批详情信息
     * <p>根据审批实例编号查询完整的审批详情信息，包括：</p>
     * <ol>
     *   <li>审批主数据信息</li>
     *   <li>流程状态和当前任务信息</li>
     *   <li>关联的产品详细信息</li>
     *   <li>当前用户的审批权限判断</li>
     *   <li>审批明细数据</li>
     * </ol>
     *
     * @param approvalNo 审批实例编号（必填）
     * @return CostEstimationApprovalMain 包含完整审批详情的实体对象
     *
     * @throws RuntimeException 当审批ID无效或审批数据不存在时抛出业务异常
     * @throws IllegalArgumentException 当审批ID为空时抛出参数异常
     *
     * @apiNote 该方法主要用于支撑前端审批页面的数据展示，通过流程引擎获取当前任务状态
     *          并动态判断用户的审批权限，确保数据安全性和业务逻辑正确性。
     */
    @Override
    public CostEstimationApprovalMain getApprovalFlowDetail(String approvalNo) {
        log.info("开始查询审批详情，审批编号: {}", approvalNo);

        // 参数验证
        if (StringUtils.isEmpty(approvalNo)) {
            log.error("查询审批详情失败：审批编号参数为空");
            throw new IllegalArgumentException("审批ID不能为空");
        }

        try {
            String currentUserId = SecurityUtils.getUserId().toString();
            log.debug("当前操作用户ID: {}", currentUserId);

            // 查询审批主数据
            CostEstimationApprovalMain main = costEstimationApprovalMainMapper.selectByApprovalNo(approvalNo);
            if (main == null) {
                log.error("未找到对应的审批数据，审批编号: {}", approvalNo);
                throw new RuntimeException("未找到对应的审批数据，审批编号: " + approvalNo);
            }
            // 设置审批权限
            setApprovalPermission(main, currentUserId);

            // 处理审批明细
            processApprovalDetails(main, currentUserId);

            return main;

        } catch (IllegalArgumentException e) {
            log.error("审批详情查询参数错误，审批编号: {}", approvalNo, e);
            throw e;
        } catch (Exception e) {
            log.error("查询审批详情失败，审批编号: {}", approvalNo, e);
            throw new RuntimeException("查询审批详情失败: " + e.getMessage(), e);
        }
    }

    /**
     * 设置审批权限标志
     */
    private void setApprovalPermission(CostEstimationApprovalMain main, String currentUserId) {
        List<WfCurrentTaskInfo> tasks = wfTaskService.getCurrentTasksByProcessInstanceId(main.getApprovalId());

        // 如果没有活跃任务，直接设置无权限状态
        if (CollectionUtil.isEmpty(tasks)) {
            main.setTaskId(null);
            main.setFlag("1");
            log.debug("流程已结束或无活跃任务，审批ID: {}", main.getApprovalNo());
            return;
        }

        // 查找用户有权限的任务
        Optional<WfCurrentTaskInfo> userTask = tasks.stream()
                .filter(task -> hasUserPermission(task, currentUserId))
                .findFirst();
        if (userTask.isPresent()) {
            WfCurrentTaskInfo task = userTask.get();
            main.setTaskId(task.getTaskId());
            main.setFlag("0");
            log.debug("用户在审批流程中具有审批权限，审批ID: {}, 任务ID: {}",
                    main.getApprovalNo(), task.getTaskId());
        } else {
            main.setTaskId(null);
            main.setFlag("1");
            log.debug("用户在当前流程任务中无审批权限，审批ID: {}", main.getApprovalNo());
        }
    }

    /**
     * 判断用户是否有任务处理权限
     */
    private boolean hasUserPermission(WfCurrentTaskInfo task, String currentUserId) {
        List<String> userIds = task.getUnifiedCandidateUserIds();
        log.debug("流程任务ID: {} 的处理人ID列表: {}", task.getTaskId(), userIds);
        return userIds.contains(currentUserId);
    }

    /**
     * 处理审批明细数据
     */
    private void processApprovalDetails(CostEstimationApprovalMain main, String currentUserId) {
        List<CostEstimationApprovalDetails> detailsList =
                costEstimationApprovalDetailsMapper.selectByMainId(main.getId());
        log.debug("查询到 {} 条审批明细数据，主表ID: {}", detailsList.size(), main.getId());
        // 判断是否管理员
        boolean isAdmin = isCurrentUserAdmin();
        Map<String, String> userMap = getSysUserInfo();
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(main.getApprovalId())
                .active()
                .list();
        Set<String> set =new HashSet<>();
        if (CollectionUtil.isNotEmpty(tasks)){
            set = tasks.stream().map(t -> t.getTaskDefinitionKey()).collect(Collectors.toSet());

            // 将 tasks 转换为 List<Map<String, String>>
            List<Map<String, String>> taskList = tasks.stream()
                    .map(task -> {
                        Map<String, String> taskMap = new HashMap<>();
                        taskMap.put("name", task.getName());                     // 存储任务名称
                        taskMap.put("taskDefinitionKey", task.getTaskDefinitionKey()); // 存储任务定义键
                        return taskMap;
                    })
                    .collect(Collectors.toList());
            // 将 List<Map<String, String>> 设置到 main 对象中
            main.getParams().put("approveNodes",taskList);
        }
        // 处理每个明细
        Set<String> finalSet = set;
        detailsList.forEach(detail -> {
            if (StringUtils.isEmpty(detail.getDef5())){
                findApprovalDetail(detail.getProductName(), detail.getSpecs())
                        .ifPresent(approvalDetail -> setCostFields(approvalDetail, detail));
            }
            // 设置流程节点信息
            setProcessNodeInfo(main.getApprovalId(),detail, currentUserId, isAdmin, userMap, finalSet);
        });

        // 填充文件附件
        List<Long> productIds = detailsList.stream()
                .map(CostEstimationApprovalDetails::getProductId)
                .distinct()
                .collect(Collectors.toList());

        if (!productIds.isEmpty()) {

            // 附件填充
            List<CostEstimationProductFile> allFiles = costEstimationProductMapper.selectCostEstimationProductFilesByIds(productIds);

            Map<Long, List<CostEstimationProductFile>> filesByProductId = allFiles.stream()
                    .collect(Collectors.groupingBy(CostEstimationProductFile::getProductId));

            // 获取产品信息
            List<CostEstimationProduct> costEstimationProducts = costEstimationProductMapper.selectCostEstimationProductsByIds(productIds);

            // 创建产品ID到产品对象的映射
            Map<Long, CostEstimationProduct> productMap = costEstimationProducts.stream()
                    .collect(Collectors.toMap(CostEstimationProduct::getId, Function.identity()));

            detailsList.forEach(detail -> {
                List<CostEstimationProductFile> files = filesByProductId.getOrDefault(detail.getProductId(), new ArrayList<>());
                detail.setCostEstimationProductFileList(files);

                // 填充产品的父级id
                CostEstimationProduct product = productMap.get(detail.getProductId());
                if (product != null && product.getParentId() != null) {
                    detail.setParentId(product.getParentId());
                }
            });
        }
        // 查询并设置测算结果
        setCalculationResults(detailsList);
        main.setCostEstimationApprovalDetailsList(detailsList);
    }

    // 封装查询逻辑
    private Optional<CostEstimationApprovalDetails> findApprovalDetail(
            String productName, String specs) {
        CostEstimationApprovalDetails query = new CostEstimationApprovalDetails();
        query.setProductName(productName);
        query.setSpecs(specs);

        List<CostEstimationApprovalDetails> result =
                costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsList(query);

        return CollectionUtil.isNotEmpty(result) && result.size() > 1 ?
                Optional.of(result.get(1)) : Optional.of(result.get(0));
    }


    //批量设置成本字段
    private void setCostFields(CostEstimationApprovalDetails source,
                               CostEstimationApprovalDetails target) {
        target.setMaterialCostUp(source.getMaterialCostUp());
        target.setMaterialCostUpRatio(source.getMaterialCostUpRatio());
        target.setPackagingCostUp(source.getPackagingCostUp());
        target.setPackagingCostUpRatio(source.getPackagingCostUpRatio());
        target.setLaborCostUp(source.getLaborCostUp());
        target.setLaborCostUpRatio(source.getLaborCostUpRatio());
        target.setDef5(source.getDef5());
    }
    /**
     * 判断当前用户是否为管理员
     */
    private boolean isCurrentUserAdmin() {
        Set<String> permissions = SecurityUtils.getLoginUser().getPermissions();
        List<String> roleKeys = SecurityUtils.getLoginUser().getUser().getRoles().stream()
                .map(SysRole::getRoleKey)
                .flatMap(key -> Arrays.stream(key.split(",")))
                .collect(Collectors.toList());

        return roleKeys.contains("admin") ||
                roleKeys.contains("systemManager") ||
                permissions.contains("cost:resultprice:list");
    }

    /**
     * 设置流程节点信息
     */
    private void setProcessNodeInfo(String approvalId,CostEstimationApprovalDetails detail, String currentUserId, boolean isAdmin, Map<String, String> userMap,Set<String> set) {
        List<Map<String, String>> processList = getProcessNodeList();
        JSONArray array = new JSONArray();
        processList.stream()
                .filter(map -> StringUtils.isNotBlank(getAssignee(map,approvalId)))
                .forEach(map -> {
                    String nodeName = getNodeName(detail.getSubject(), map.get("taskId"));
                    if (StringUtils.isEmpty(nodeName)) return;
                    String assignee = getAssignee(map,approvalId);
                    String isNow="0";
                    if (CollectionUtil.isNotEmpty(set) && set.contains(map.get("taskId"))) {
                        isNow = "1";
                    }
                    if ("委外".equals(nodeName)) {
                        setWwArray(detail, assignee, array, userMap,isNow);
                    } else {
                        JSONObject jsonObj = new JSONObject();
                        jsonObj.put("isNow", isNow);
                        jsonObj.put("name", nodeName);
                        jsonObj.put("userId", assignee);
                        Map<String, String> statusMap = getProcessStatus(detail, map.get("taskId"), assignee);
                        jsonObj.put("status", statusMap.get("status"));
                        jsonObj.put("remark", statusMap.get("remark"));
                        StringJoiner joiner = new StringJoiner(",");
                        for (String userId : assignee.split(",")) {
                            joiner.add(userMap.get(userId));
                        }
                        jsonObj.put("userName", joiner.toString());
                        // 只添加当前用户相关的节点或管理员可见的节点
                        if (assignee.contains(currentUserId) || isAdmin) {
                            array.add(jsonObj);
                        }
                    }
                });
        JSONArray arrayNew = new JSONArray();
        JSONArray arrayResult = new JSONArray();
        JSONArray jsonArray = new JSONArray();
        // 分离数据
        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if ("结果测算".equals(obj.get("name"))){
                arrayResult.add(obj);
            } else {
                arrayNew.add(obj);
            }
        }
        jsonArray.addAll(arrayNew);
        jsonArray.addAll(arrayResult);
        detail.setApprovalArray(jsonArray);
    }


    /**
     * 构建委外返回审批信息
     */
    private void setWwArray(CostEstimationApprovalDetails detail, String assignee, JSONArray array, Map<String, String> userMap,String isNow) {
        Map<String, String> statusMap = getWwProcessStatus(detail);
        String userId = statusMap.get("userId");
        StringJoiner joiner = new StringJoiner(",");
        for (String id : assignee.split(",")) {
            joiner.add(userMap.get(id));
        }
        String nickName = joiner.toString();
        if (StringUtils.isNotEmpty(userId) && !assignee.contains(userId)) {
            assignee = assignee + "," + userId;
            nickName = nickName + "," + statusMap.get("nickName");
        }
        JSONObject jsonObjYcl = new JSONObject();
        jsonObjYcl.put("name", "原材料报价");
        jsonObjYcl.put("userId", assignee);
        jsonObjYcl.put("userName", nickName);
        jsonObjYcl.put("isNow", isNow);
        jsonObjYcl.put("status1", statusMap.get("2"));
        jsonObjYcl.put("status2", statusMap.get("3"));
        array.add(jsonObjYcl);

        JSONObject jsonObjNb = new JSONObject();
        jsonObjNb.put("name", "外包材报价");
        jsonObjNb.put("userId", assignee);
        jsonObjNb.put("userName", nickName);
        jsonObjNb.put("isNow", isNow);
        array.add(jsonObjNb);

        JSONObject jsonObjWb = new JSONObject();
        jsonObjWb.put("name", "内包材报价");
        jsonObjWb.put("userId", assignee);
        jsonObjWb.put("userName", nickName);
        jsonObjWb.put("isNow", isNow);
        array.add(jsonObjWb);

        JSONObject jsonObjJgf = new JSONObject();
        jsonObjJgf.put("name", "加工费（含运费）报价");
        jsonObjJgf.put("userId", assignee);
        jsonObjJgf.put("userName", nickName);
        jsonObjJgf.put("isNow", isNow);
        jsonObjJgf.put("status", statusMap.get("4"));
        jsonObjJgf.put("price", statusMap.get("price"));
        array.add(jsonObjJgf);

    }

    /**
     * 获取处理人信息
     */
    private String getAssignee(Map<String, String> map,String approvalId) {
        Set<String> userId = new HashSet<>();
        String assignee = map.get("assignee");
        String ids = "${assignee}".equals(assignee) || StringUtils.isEmpty(assignee) ? map.get("candidateUsers") : assignee;
        for (String id : ids.split(",")) {
            if (!userId.contains(id)){
                userId.add(id);
            }
        }
        userId.removeAll(Collections.singleton(null));
        return String.join(",",userId);
    }

    /**
     * 获取用户信息
     */
    private Map<String, String> getSysUserInfo() {
        List<SysUser> sysUsers = sysUserMapper.selectUserList(new SysUser());
        return sysUsers.stream()
                .collect(Collectors.toMap(
                        SysUser::getUserId,
                        SysUser::getNickName,
                        (oldValue, newValue) -> oldValue));
    }

    /**
     * 获取节点名称
     */
    private String getNodeName(String subject, String taskId) {
        String name;
        if ("0".equals(subject)) {
            switch (taskId) {
                case "Activity_1xeomna":
                    name = "包装BOM确认";
                    break;
                case "Activity_09lc9n2":
                    name = "配方确认";
                    break;
                case "Activity_1eov58k":
                    name = "工时上报";
                    break;
                case "Activity_03a4vx3":
                    name = "内包材报价";
                    break;
                case "Activity_1v6pl30":
                    name = "外包材报价";
                    break;
                case "Activity_0c99a2z":
                    name = "结果测算";
                    break;
                default:
                    name = null;
            }
        } else if ("1".equals(subject)) {
            switch (taskId) {
                case "Activity_1dnke0v":
                    name = "配方确认";
                    break;
                case "Activity_0tclukp":
                    name = "包装BOM确认";
                    break;
                case "Activity_06xb23o":
                    name = "工时上报";
                    break;
                case "Activity_1kjogab":
                    name = "内包材报价";
                    break;
                case "Activity_11l1oaw":
                    name = "外包材报价";
                    break;
                case "Activity_0c99a2z":
                    name = "结果测算";
                    break;
                default:
                    name = null;
            }
        } else {
            switch (taskId) {
                case "Activity_0gwnmcp":
                    name = "委外";
                    break;
                case "Activity_0c99a2z":
                    name = "结果测算";
                    break;
                default:
                    name = null;
            }
        }
        return name;
    }

    /**
     * 判断是否为配方任务
     */
    private boolean isFormulaTask(String taskId, String subject) {
        if ("0".equals(subject)) {
            return "Activity_1xeomna".equals(taskId) || "Activity_09lc9n2".equals(taskId);
        }
        return "Activity_1dnke0v".equals(taskId) || "Activity_0tclukp".equals(taskId);
    }

    /**
     * 判断是否为工时任务
     */
    private boolean isWorkHourTask(String taskId, String subject) {
        return "0".equals(subject) ? "Activity_1eov58k".equals(taskId) : "Activity_06xb23o".equals(taskId);
    }

    /**
     * 获取工时和配方状态
     */
    private Map<String, String> getProcessStatus(CostEstimationApprovalDetails detail,String taskId,String assignee) {
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("status", "");
        statusMap.put("remark", "");
        if (CollectionUtil.isEmpty(detail.getCostEstimationApprovalDetailsProcessList())) {
            return statusMap;
        }
        if (isFormulaTask(taskId, detail.getSubject())) {
            findAndSetProcessStatus(detail, "1", assignee, statusMap);
        } else if (isWorkHourTask(taskId, detail.getSubject())) {
            findAndSetProcessStatus(detail, "0", assignee, statusMap);
        }
        return statusMap;
    }

    /**
     * 获取委外状态
     */
    private Map<String, String> getWwProcessStatus(CostEstimationApprovalDetails detail) {
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("2", "");
        statusMap.put("3", "");
        statusMap.put("4", "");
        statusMap.put("userId", "");
        statusMap.put("nickName", "");
        statusMap.put("price", "");
        if (CollectionUtil.isEmpty(detail.getCostEstimationApprovalDetailsProcessList())) {
            return statusMap;
        }
        detail.getCostEstimationApprovalDetailsProcessList().forEach(
                p -> {
                    statusMap.put(p.getType(), p.getStatus());
                    statusMap.put("userId", p.getUserId());
                    statusMap.put("nickName", p.getNickName());
                    if ("4".equals(p.getType())){
                        statusMap.put("price", p.getDef1());
                    }
                });
        return statusMap;
    }

    /**
     * 查找并设置流程状态
     */
    private void findAndSetProcessStatus(CostEstimationApprovalDetails detail,
                                         String processType, String assignee,
                                         Map<String, String> statusMap) {
        detail.getCostEstimationApprovalDetailsProcessList().stream()
                .filter(process -> processType.equals(process.getType()))
                .filter(process -> assignee.contains(process.getUserId()))
                .findFirst()
                .ifPresent(process -> {
                    statusMap.put("status", process.getStatus());
                    statusMap.put("remark", process.getRemark());
                });
    }

    /**
     * 设置测算结果
     */
    private void setCalculationResults(List<CostEstimationApprovalDetails> detailsList) {
        List<Long> detailIds = detailsList.stream()
                .map(CostEstimationApprovalDetails::getId)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(detailIds)) return;

        List<CostEstimationCalculationResult> results =
                costEstimationCalculationResultMapper.selectByApprovalDetailsIds(detailIds);

        Map<Long, CostEstimationCalculationResult> resultMap = results.stream()
                .collect(Collectors.toMap(
                        CostEstimationCalculationResult::getApprovalDetailsId,
                        Function.identity(),
                        (existing, replacement) -> existing
                ));

        detailsList.forEach(detail ->
                detail.setCalculationResult(resultMap.get(detail.getId()))
        );
    }

    private List<Map<String, String>> getProcessNodeList() {
        String modelId = costEstimationCalculationResultMapper.selectModelIdByModelKey("Process_1765782026676");
        if (StringUtils.isBlank(modelId)) {
            log.error("流程模型不存在");
            throw new IllegalArgumentException("流程模型不存在");
        }
        return processNodeCache.computeIfAbsent(modelId, this::getStartProcessList);
    }


    /**
     * 获取成本测算审批流全部节点信息
     *
     * @return
     */
    public List<Map<String, String>> getStartProcessList(String modelId) {
        try {
            // 获取流程定义的XML文件
            byte[] modelEditorSource = repositoryService.getModelEditorSource(modelId);
            if (modelEditorSource == null) {
                log.error("流程模型不存在");
                throw new IllegalArgumentException("流程模型不存在");
            }

            // 使用BpmnXMLConverter解析XML
            BpmnModel bpmnModel = new BpmnXMLConverter().convertToBpmnModel(
                    (InputStreamProvider) () -> new ByteArrayInputStream(modelEditorSource),
                    false,
                    false);

            // 收集所有用户任务节点及其审批人
            List<Map<String, String>> taskNodes = new ArrayList<>();
            for (Process process : bpmnModel.getProcesses()) {
                for (FlowElement element : process.getFlowElements()) {
                    if (element instanceof UserTask) {
                        UserTask userTask = (UserTask) element;
                        Map<String, String> taskInfo = new HashMap<>();
                        taskInfo.put("taskId", userTask.getId());
                        taskInfo.put("taskName", userTask.getName());
                        taskInfo.put("assignee", userTask.getAssignee());
                        taskInfo.put("candidateUsers", String.join(",", userTask.getCandidateUsers()));
                        taskInfo.put("candidateGroups", String.join(",", userTask.getCandidateGroups()));
                        taskNodes.add(taskInfo);
                    }
                }
            }

            return taskNodes;
        } catch (Exception e) {
            log.error("获取流程节点信息失败", e);
            throw new RuntimeException("获取流程节点信息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public CostEstimationApprovalMain getApprovalDetail(String approvalId) {

        //当前登录人的飞书用户ID
        String feishuUserId = SecurityUtils.getLoginUser().getUser().getFeishuUserId() == null ? "" : SecurityUtils.getLoginUser().getUser().getFeishuUserId();
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainMapper.selectByApprovalNo(approvalId);
        Long mainId = costEstimationApprovalMain.getId();
        //当前审批节点的openIds
        String openIds = costEstimationApprovalMain.getOpenIds();
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectByMainId(mainId);
        List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
        List<CostEstimationApprovalDetailsFlow> flowList = new ArrayList<>();

        //判断当前登录人是否具备权限
        if (!feishuUserId.isEmpty() && openIds.contains(feishuUserId)) {
            // 具备审批权限
            costEstimationApprovalMain.setFlag("0");
        } else {
            // 不具备审批权限
            costEstimationApprovalMain.setFlag("1");
        }
        // 清除openIds字段，避免泄露信息
        costEstimationApprovalMain.setOpenIds("");

        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            Long productId = costEstimationApprovalDetails.getProductId();
            Long detailsId = costEstimationApprovalDetails.getId();
            String products = String.valueOf(productId);
            costEstimationApprovalDetails.setProductIds(products);
            String id = String.valueOf(detailsId);
            //CostEstimationApprovalDetailsFlow flow = costEstimationApprovalDetailsFlowMapper.selectFlowByDetailIdAndLoginName(id, "13109534576");
//            if(flow == null){
//                throw new RuntimeException("该测算数据不存在该审批节点");
//            }
//            Long approvalStatus = flow.getApprovalStatus();
//            if(approvalStatus.equals(1L)){
//                //通过
//                costEstimationApprovalMain.setFlag("1");
//            }else {
//                //未通过
//                costEstimationApprovalMain.setFlag("0");
//            }
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            costEstimationProductList.add(costEstimationProduct);

            //flowList.add(flow);
        }
        // costEstimationApprovalMain.setFlowList(flowList);
        costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
        costEstimationApprovalMain.setCostEstimationApprovalDetailsList(costEstimationApprovalDetailsList);
        return costEstimationApprovalMain;
    }




    @Override
    public CostEstimationApprovalTask yumiApproval(CostEstimationApprovalMain costEstimationApprovalMain) {
        String instanceCode = costEstimationApprovalMain.getApprovalId();
        CostEstimationApprovalMain main = costEstimationApprovalMainMapper.selectByApprovalId(instanceCode);
        String approvalNo = main.getApprovalNo();


        //1、获取提交需求时间
        Date createTime = DateUtils.getNowDate();
        LocalDateTime localDateTime = DateUtils.toLocalDateTime(createTime);
        LocalDateTime tomorrow = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
        Date submit = DateUtils.toDate(tomorrow);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String submitTime = sdf.format(submit);
        //2、获取审批提交人
        String userName = main.getCreateBy();
        SysUser sysUser = sysUserMapper.selectUserByUserName(userName);
        String nickName = sysUser.getNickName();
        List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        StringBuilder product = new StringBuilder();
        for (CostEstimationApprovalDetails costEstimationApprovalDetails : detailsList) {
            Long productId = costEstimationApprovalDetails.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            String productName = costEstimationProduct.getProductName();
            product.append(productName);
        }
//        asynService.sendMsgToKj(nickName, submitTime, product, approvalNo);
//        sendRemindMessageAsync(main.getSubject(), approvalNo);
        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, "0c388a5dc81a7549aa6ddd11326ae5eb");
        return costEstimationApprovalTask;
    }

    /**
     * 赵永霞审批新品开品
     *
     * @param costEstimationApprovalMain
     * @return
     */
    @Override
    public CostEstimationApprovalTask zyxApproval(CostEstimationApprovalMain costEstimationApprovalMain) {
        String instanceCode = costEstimationApprovalMain.getApprovalId();
        CostEstimationApprovalTask costEstimationApprovalTask = costEstimationApprovalInstanceDetailMapper.selectTaskByInstanceIdAndNodeId(instanceCode, "198809b1afc3e9d3e009162bf8cba801");
        return costEstimationApprovalTask;
    }

    @Override
    public int batchUpate(CostEstimationApprovalMain costEstimationApprovalMain) {
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            Long productId = costEstimationApprovalDetails.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            String def5 = costEstimationApprovalDetails.getDef5();
            String def2 = costEstimationApprovalDetails.getDef2();
            String def3 = costEstimationApprovalDetails.getDef3();
            String def4 = costEstimationApprovalDetails.getDef4();
            // 去除首尾空格后转换
            BigDecimal decimal = new BigDecimal(def5.trim());

            //预估成本
            costEstimationProduct.setEstimatedCost(decimal);
            //工费占比
            costEstimationProduct.setExpenseRatio(def4);

            costEstimationProduct.setLaborRatio(def3);
            //包材占比
            costEstimationProduct.setPackagingRatio(def2);
            costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);


            costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetails(costEstimationApprovalDetails);
            Long detailId = costEstimationApprovalDetails.getId();
            CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
            flow.setApprovalDetailsId(detailId);
            flow.setLoginName("13109534576");
            flow.setApprovalStatus(1L);
            costEstimationApprovalDetailsFlowMapper.updateStatusByDetailIdAndLoginName(flow);
        }
        return 0;
    }

    @Override
    public void updateByApprovalId(CostEstimationApprovalMain costEstimationApprovalMain) {
        costEstimationApprovalMain.setUpdateTime(new Date());
        costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
        costEstimationApprovalMainMapper.updateByApprovalId(costEstimationApprovalMain);
    }

    //获取首页数据
//    @Override
//    public Map<String, Object> getIndexDetail() {
//        Map<String, Object> result = new HashMap<>();
//        String userId = SecurityUtils.getUserId();
//        String username = SecurityUtils.getUsername();
//
//        // 1. 获取用户信息
//        String openId = getOpenId(userId);
//
//        // 2. 获取各系统数据，确保数字格式正确
//        // 电商价格管理系统
//        Integer dsCount = priceMechanismFillingMainMapper.submitCount(username);
//        result.put("电商价格管理系统已提交机制数", dsCount != null ? dsCount : 0);
//        //查询当前用户的待审批事项
////            if(StringUtils.isNotBlank(openId)){
////                List<PriceMechanismFillingMain> dsWaitingList = priceMechanismFillingMainMapper.selectWaitingApproval(openId);
////               result.put("电商价格待审批数据", dsWaitingList);
////            }else {
////                result.put("电商价格待审批数据", new JSONArray());
////            }
//
//
//        // 成本测算系统
//        Integer cbCount = costEstimationApprovalMainMapper.submitCount(username);
//        List<CostEstimationApprovalMain> cbWaitingList = costEstimationApprovalMainMapper.selectWaitingApproval(openId);
//        for (int i = 0; i < cbWaitingList.size(); i++) {
//            Long id = cbWaitingList.get(i).getId();
//            // 根据主id查询产品明细信息
//            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectByMainId(id);
//
//            // 将产品名称用逗号拼接成一个字符串
//            String productNames = costEstimationApprovalDetailsList.stream()
//                    .map(detail -> {
//                        CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(detail.getProductId());
//                        return product != null ? product.getProductName() : "";
//                    })
//                    .filter(StringUtils::isNotBlank)
//                    .collect(Collectors.joining(","));
//            cbWaitingList.get(i).setProductName(productNames);
//        }
//        result.put("成本测算系统已提交审批数", cbCount != null ? cbCount : 0);
//        result.put("成本测算待审批数据", cbWaitingList != null ? cbWaitingList : Collections.emptyList());
//
//        // TOB销售价格管理系统
//        Integer tobCount = priceContractApplicationMainMapper.submitCount(username);
//        List<PriceContractApplicationMain> tobWaitingList = priceContractApplicationMainMapper.selectWaitingApproval(openId);
//        result.put("TOB销售价格管理系统已提交审批数", tobCount != null ? tobCount : 0);
//        result.put("TOB线下销售价格待审批数据", tobWaitingList != null ? tobWaitingList : Collections.emptyList());
//
//        // 3. 统一日志记录
//        log.info("用户{}首页数据: 电商价格机制数={}, 成本测算审批数={}, TOB审批数={}",
//                username,
//                result.get("电商价格管理系统已提交机制数"),
//                result.get("成本测算系统已提交审批数"),
//                result.get("TOB销售价格管理系统已提交审批数"));
//
//        return result;
//    }
    @Override
    public Map<String, Object> getIndexDetail() {
        Map<String, Object> result = new HashMap<>();
        String userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();

        // 1. 获取用户信息
        String openId = getOpenId(userId);

        // 2. 并行查询各系统数据
        CompletableFuture<Integer> dsCountFuture = CompletableFuture.supplyAsync(() ->
                priceMechanismFillingMainMapper.submitCount(username));

        CompletableFuture<Integer> cbCountFuture = CompletableFuture.supplyAsync(() ->
                costEstimationApprovalMainMapper.submitCount(username));

        CompletableFuture<List<CostEstimationApprovalMain>> cbWaitingListFuture =
                CompletableFuture.supplyAsync(() ->
                        costEstimationApprovalMainMapper.selectWaitingApproval(openId));

        CompletableFuture<Integer> tobCountFuture = CompletableFuture.supplyAsync(() ->
                priceContractApplicationMainMapper.submitCount(username));

        CompletableFuture<List<PriceContractApplicationMain>> tobWaitingListFuture =
                CompletableFuture.supplyAsync(() ->
                        priceContractApplicationMainMapper.selectWaitingApproval(openId));

        try {
            // 获取电商价格管理系统数据
            result.put("电商价格管理系统已提交机制数", dsCountFuture.get());

            // 获取成本测算系统数据
            Integer cbCount = cbCountFuture.get();
            List<CostEstimationApprovalMain> cbWaitingList = cbWaitingListFuture.get();

            // 批量获取产品信息 - 优化关键点
            if (cbWaitingList != null && !cbWaitingList.isEmpty()) {
                // 获取所有主表ID
                List<Long> mainIds = cbWaitingList.stream()
                        .map(CostEstimationApprovalMain::getId)
                        .collect(Collectors.toList());

                // 批量查询所有相关的审批明细
                List<CostEstimationApprovalDetails> allDetails =
                        costEstimationApprovalDetailsMapper.selectByMainIds(mainIds);

                // 批量查询所有相关的产品信息
                List<Long> productIds = allDetails.stream()
                        .map(CostEstimationApprovalDetails::getProductId)
                        .distinct()
                        .collect(Collectors.toList());

                List<CostEstimationProduct> products =
                        costEstimationProductMapper.selectCostEstimationProductsByIds(productIds);

                // 创建产品ID到产品名称的映射
                Map<Long, String> productMap = products.stream()
                        .filter(product -> product.getId() != null && product.getProductName() != null) // 过滤空值
                        .collect(Collectors.toMap(
                                CostEstimationProduct::getId,
                                CostEstimationProduct::getProductName,
                                (existing, replacement) -> existing
                        ));
                // 为每个审批主表设置产品名称
                for (CostEstimationApprovalMain main : cbWaitingList) {
                    List<CostEstimationApprovalDetails> details = allDetails.stream()
                            .filter(detail -> detail.getApprovalId().equals(main.getId()))
                            .collect(Collectors.toList());

                    String productNames = details.stream()
                            .map(detail -> productMap.get(detail.getProductId()))
                            .filter(Objects::nonNull)
                            .filter(StringUtils::isNotBlank)
                            .collect(Collectors.joining(","));

                    main.setProductName(productNames);
                }
            }

            result.put("成本测算系统已提交审批数", cbCount != null ? cbCount : 0);
            result.put("成本测算待审批数据", cbWaitingList != null ? cbWaitingList : Collections.emptyList());

            // 获取TOB销售价格管理系统数据
            result.put("TOB销售价格管理系统已提交审批数", tobCountFuture.get());
            result.put("TOB线下销售价格待审批数据", tobWaitingListFuture.get());

        } catch (Exception e) {
            log.error("获取首页数据失败", e);
            throw new RuntimeException("获取首页数据失败", e);
        }

        log.info("用户{}首页数据获取完成", username);
        return result;
    }


    @Override
    public List<ApprovalProcessVo> getNewProgress(String instanceCode) {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        List<SysRole> roles = sysUser.getRoles();

        // 将Roles中的roles拼接成一个字符串使用，分割
        String roleKeys = roles.stream()
                .map(SysRole::getRoleKey)
                .collect(Collectors.joining(","));

        if (roleKeys.contains("admin") || roleKeys.contains("cost_result") ||
                roleKeys.contains("sj_cost_result") || roleKeys.contains("product_leader") ||
                roleKeys.contains("systemManager")) {

            List<ApprovalProcessVo> process = new ArrayList<>();

            // 添加起始节点
            ApprovalProcessVo startNode = new ApprovalProcessVo();
            startNode.setNodeName("提交测算需求");
            startNode.setNumber(1);
            startNode.setPermissionPage("0");

            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail instance = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(instance)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }

            String instanceStatus = instance.getStatus();
            if (instanceStatus.equals("PENDING") || instanceStatus.equals("APPROVED") || instanceStatus.equals("REJECTED")) {
                startNode.setStatus("结束");
                String startTime = DateUtils.formatTimestamp(Long.valueOf(instance.getStartTime()));
                startNode.setFinishTime(startTime);
            } else if (instanceStatus.equals("CANCELED")) {
                startNode.setStatus("撤销");
            } else if (instanceStatus.equals("DELETED")) {
                startNode.setStatus("结束");
            } else {
                startNode.setStatus("待审批");
            }
            process.add(startNode);

            // 处理审批任务节点
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            log.info("taskList:{}", taskList);

            boolean hasUnfinishedTask = false;
            for (int i = 0; i < taskList.size(); i++) {
                CostEstimationApprovalTask approvalTask = taskList.get(i);
                ApprovalProcessVo taskNode = new ApprovalProcessVo();
                taskNode.setNodeName("财务主管审批");
                taskNode.setNumber(2 + i); // 起始节点为1，任务节点从2开始
                taskNode.setPermissionPage("0");

                String taskStatus = approvalTask.getStatus();
                if (taskStatus.equals("PENDING")) {
                    taskNode.setStatus("进行中");
                    hasUnfinishedTask = true;
                } else if (taskStatus.equals("APPROVED")) {
                    taskNode.setStatus("结束");
                    taskNode.setFinishTime(approvalTask.getEndTime());
                } else if (taskStatus.equals("REJECTED")) {
                    taskNode.setStatus("已驳回");
                    taskNode.setFinishTime(approvalTask.getEndTime());
                } else if (taskStatus.equals("CANCELED")) {
                    taskNode.setStatus("撤销");
                } else if (taskStatus.equals("DELETED")) {
                    taskNode.setStatus("结束");
                } else {
                    taskNode.setStatus("待审批");
                    hasUnfinishedTask = true;
                }

                process.add(taskNode);
            }

            // 添加结束节点
            ApprovalProcessVo endNode = new ApprovalProcessVo();
            endNode.setNodeName("流程结束");
            endNode.setNumber(process.size() + 1);
            endNode.setPermissionPage("0");

            // 判断流程是否结束：如果没有未完成任务且主流程状态为终态
            if (!hasUnfinishedTask &&
                    (instanceStatus.equals("APPROVED") || instanceStatus.equals("REJECTED") ||
                            instanceStatus.equals("CANCELED") || instanceStatus.equals("DELETED"))) {
                endNode.setStatus("结束");
            } else {
                endNode.setStatus("待审批");
            }

            process.add(endNode);
            return process;
        } else {
            // 用户没有权限查看审批进度
            List<ApprovalProcessVo> process = new ArrayList<>();

            // 添加起始节点
            ApprovalProcessVo startNode = new ApprovalProcessVo();
            startNode.setNodeName("提交测算需求");
            startNode.setNumber(1);
            startNode.setPermissionPage("0");

            //根据审批实例ID查询审批任务
            CostEstimationApprovalInstanceDetail instance = costEstimationApprovalInstanceDetailMapper.findByInstance(instanceCode);
            if (Objects.isNull(instance)) {
                throw new RuntimeException("飞书审批流程未生成，请1分钟后查看");
            }

            String instanceStatus = instance.getStatus();
            if (instanceStatus.equals("PENDING") || instanceStatus.equals("APPROVED") || instanceStatus.equals("REJECTED")) {
                startNode.setStatus("结束");
                String startTime = DateUtils.formatTimestamp(Long.valueOf(instance.getStartTime()));
                startNode.setFinishTime(startTime);
            } else if (instanceStatus.equals("CANCELED")) {
                startNode.setStatus("撤销");
            } else if (instanceStatus.equals("DELETED")) {
                startNode.setStatus("结束");
            } else {
                startNode.setStatus("待审批");
            }
            process.add(startNode);

            // 处理审批任务节点
            List<CostEstimationApprovalTask> taskList = costEstimationApprovalInstanceDetailMapper.findTaskByInstanceId(instanceCode);
            log.info("taskList:{}", taskList);

            boolean hasUnfinishedTask = false;
            for (int i = 0; i < taskList.size(); i++) {
                CostEstimationApprovalTask approvalTask = taskList.get(i);
                ApprovalProcessVo taskNode = new ApprovalProcessVo();
                taskNode.setNodeName("财务主管审批");
                taskNode.setNumber(1); // 起始节点为1，任务节点从2开始
                taskNode.setPermissionPage("1");

                String taskStatus = approvalTask.getStatus();
                if (taskStatus.equals("PENDING")) {
                    taskNode.setStatus("进行中");
                    hasUnfinishedTask = true;
                } else if (taskStatus.equals("APPROVED")) {
                    taskNode.setStatus("结束");
                    taskNode.setFinishTime(approvalTask.getEndTime());
                } else if (taskStatus.equals("REJECTED")) {
                    taskNode.setStatus("已驳回");
                    taskNode.setFinishTime(approvalTask.getEndTime());
                } else if (taskStatus.equals("CANCELED")) {
                    taskNode.setStatus("撤销");
                } else if (taskStatus.equals("DELETED")) {
                    taskNode.setStatus("结束");
                } else {
                    taskNode.setStatus("待审批");
                    hasUnfinishedTask = true;
                }

                process.add(taskNode);
            }

            // 添加结束节点
            ApprovalProcessVo endNode = new ApprovalProcessVo();
            endNode.setNodeName("流程结束");
            endNode.setNumber(2);
            endNode.setPermissionPage("0");

            // 判断流程是否结束：如果没有未完成任务且主流程状态为终态
            if (!hasUnfinishedTask &&
                    (instanceStatus.equals("APPROVED") || instanceStatus.equals("REJECTED") ||
                            instanceStatus.equals("CANCELED") || instanceStatus.equals("DELETED"))) {
                endNode.setStatus("结束");
            } else {
                endNode.setStatus("待审批");
            }

            process.add(endNode);
            return process;
        }
    }

    @Override
    public String selectCostEstimationApprovalMainByApprovalNo(String approvalNo) {
        //查询系统审批主数据
        CostEstimationApprovalMain main = costEstimationApprovalMainMapper.selectByApprovalNo(approvalNo);
        String approvalId = main.getApprovalId();
        if (StringUtils.isBlank(approvalId)) {
            throw new RuntimeException("审批异常，请联系财务信息部李旗");
        }
        CostEstimationApprovalInstanceDetail instance = costEstimationApprovalInstanceDetailMapper.findByInstance(approvalId);
        String approvalCode = instance.getApprovalCode();
        return approvalCode;
    }


    /**
     * 获取用户的飞书OpenID
     */

    private String getOpenId(String userId) {
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        return (sysUser != null && !sysUser.isAdmin()) ?
                (sysUser.getFeishuUserId() != null ? sysUser.getFeishuUserId() : "") : "";
    }


    public static String convertApprovalStatus(String status) {
        if (status == null) {
            return "无状态";
        }

        switch (status.toUpperCase()) {
            case "PENDING":     // 待审批
            case "RUNNING":     // 审批中
            case "READ":        // 已读
            case "TRANSFERRED": // 已转交
                return "0";

            case "APPROVED":    // 已同意
            case "HIDDEN":      // 已隐藏
                return "1";
            case "REJECTED":    // 已拒绝或者已驳回
                return "2";
            case "CANCELED":    // 已撤销
            case "DELETED":     // 已删除
                return "3";
            default:
                return "未知状态(" + status + ")";
        }
    }


    private String determineOverallStatus(List<String> statuses) {
        // 检查是否有任何一个状态为 "审批中"
        if (statuses.contains("审批中")) {
            return "进行中";
        }
        // 检查是否所有状态都为 "结束"
        if (statuses.stream().allMatch(status -> "结束".equals(status))) {
            return "结束";
        }
        // 默认返回 "未开始" 或其他适当的状态
        return "未开始";
    }


    /**
     * 获取审批任务详情（内部方法）
     *
     * @param taskId 审批任务ID
     * @return 任务详情JSON对象
     * @throws RuntimeException 当接口调用失败时抛出
     */
    private JSONObject getTaskDetail(String taskId) {
        // 1. 参数校验
        if (StringUtils.isBlank(taskId)) {
            throw new IllegalArgumentException("审批任务ID不能为空");
        }

        // 2. 获取访问凭证
        String accessToken = feishuApprovalService.getAccessToken();
        if (StringUtils.isBlank(accessToken)) {
            throw new RuntimeException("获取accessToken失败");
        }

        // 3. 构建请求URL和头
        String url = "https://open.feishu.cn/open-apis/approval/v4/tasks/get?task_id=" + taskId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            // 4. 调用飞书API
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class
            );

            // 5. 处理响应
            JSONObject result = JSON.parseObject(response.getBody());
            if (result.getInteger("code") != 0) {
                throw new RuntimeException("获取任务详情失败: " + result.getString("msg"));
            }

            return result.getJSONObject("data");

        } catch (HttpClientErrorException e) {
            // 处理4xx错误
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RuntimeException("审批任务不存在(task_id=" + taskId + ")");
            }
            throw new RuntimeException("调用飞书API异常: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("系统异常: " + e.getMessage());
        }
    }

    /**
     * 调用飞书API通用方法
     *
     * @param url         完整API地址
     * @param method      HTTP方法
     * @param requestBody 请求体对象（自动转为JSON）
     * @param accessToken 访问凭证
     * @return 飞书API的响应体
     * @throws FeishuApiException 飞书业务异常
     */
    public JSONObject callFeishuApi(String url, HttpMethod method,
                                    Object requestBody, String accessToken) throws FeishuApiException {

        // 1. 参数校验
        if (StringUtils.isBlank(url)) {
            throw new IllegalArgumentException("API地址不能为空");
        }
        if (StringUtils.isBlank(accessToken)) {
            throw new IllegalArgumentException("accessToken不能为空");
        }

        // 2. 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        // 3. 创建请求实体
        HttpEntity<?> requestEntity = requestBody != null ?
                new HttpEntity<>(JSON.toJSONString(requestBody), headers) :
                new HttpEntity<>(headers);

        // 4. 记录请求日志
        log.info("飞书API请求 => URL: {}, Method: {}, Body: {}",
                url, method, requestBody);

        try {
            // 5. 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    method,
                    requestEntity,
                    String.class
            );

            // 6. 处理响应
            JSONObject result = JSON.parseObject(response.getBody());
            log.info("飞书API响应 <= Code: {}, Body: {}",
                    response.getStatusCode(), result);

            // 7. 检查业务错误码
            if (result.containsKey("code") && result.getInteger("code") != 0) {
                throw new FeishuApiException(
                        result.getInteger("code"),
                        result.getString("msg")
                );
            }

            return result;

        } catch (HttpClientErrorException e) {
            // 8. 处理HTTP错误
            log.error("飞书API调用异常 => Status: {}, Body: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());

            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new FeishuApiException(99991661, "无效的accessToken");
            }
            throw new FeishuApiException(-1, "HTTP请求异常: " + e.getMessage());

        } catch (Exception e) {
            // 9. 其他异常处理
            log.error("飞书API调用系统异常", e);
            throw new FeishuApiException(-1, "系统异常: " + e.getMessage());
        }
    }

    public void saveApproval(String approvalCode) {
        JSONObject result = feishuApprovalService.searchApprovalInstancesByCode(approvalCode);
        // 获取 result.getJSONObject("data") 对象
        JSONObject approval = result.getJSONObject("data");

        // 获取 instance_list 数组
        JSONArray instanceList = approval.getJSONArray("instance_list");

        // 遍历数组，提取每个 instance 的 code 字段
        for (int i = 0; i < instanceList.size(); i++) {
            JSONObject item = instanceList.getJSONObject(i);
            JSONObject jsonObject = item.getJSONObject("instance");
            String code = jsonObject.getString("code");
            JSONObject approvalStatus = feishuApprovalService.getApprovalStatus(code);
            JSONObject data = approvalStatus.getJSONObject("data");
            // 提取主表数据
            CostEstimationApprovalInstanceDetail instance = new CostEstimationApprovalInstanceDetail();
            instance.setApprovalCode(data.getString("approval_code"));
            instance.setApprovalName(data.getString("approval_name"));
            instance.setDepartmentId(data.getString("department_id"));
            instance.setEndTime(DateUtils.formatTimestamp(data.getLong("end_time")));
            instance.setForm(data.getString("form"));
            instance.setInstanceCode(data.getString("instance_code"));
            instance.setOpenId(data.getString("open_id"));
            instance.setReverted(data.getBoolean("reverted"));
            instance.setSerialNumber(data.getString("serial_number"));
            instance.setStartTime(DateUtils.formatTimestamp(data.getLong("start_time")));
            instance.setStatus(data.getString("status"));
            instance.setUserId(data.getString("user_id"));

            // 插入主表
            detailsService.insertInstance(instance);

            // 插入任务列表
            JSONArray taskList = data.getJSONArray("task_list");
            for (int j = 0; j < taskList.size(); j++) {
                JSONObject taskJson = taskList.getJSONObject(j);
                CostEstimationApprovalTask task = new CostEstimationApprovalTask();
                task.setInstanceCode(instance.getInstanceCode());
                task.setTaskId(taskJson.getString("id"));
                task.setNodeId(taskJson.getString("node_id"));
                task.setNodeName(taskJson.getString("node_name"));
                task.setOpenId(taskJson.getString("open_id"));
                task.setStartTime(DateUtils.formatTimestamp(taskJson.getLong("start_time")));
                task.setEndTime(DateUtils.formatTimestamp(taskJson.getLong("end_time")));
                task.setStatus(taskJson.getString("status"));
                task.setType(taskJson.getString("type"));
                detailsService.insertTask(task);
            }

            // 插入时间线
            JSONArray timelineList = data.getJSONArray("timeline");
            for (int k = 0; k < timelineList.size(); k++) {
                JSONObject timeJson = timelineList.getJSONObject(k);
                CostEstimationApprovalTimeline timeline = new CostEstimationApprovalTimeline();
                timeline.setInstanceCode(instance.getInstanceCode());
                timeline.setCreateTime(DateUtils.formatTimestamp(timeJson.getLong("create_time")));
                timeline.setType(timeJson.getString("type"));
                timeline.setNodeKey(timeJson.getString("node_key"));
                timeline.setTaskId(timeJson.getString("task_id"));
                timeline.setOpenId(timeJson.getString("open_id"));
                timeline.setUserId(timeJson.getString("user_id"));
                detailsService.insertTimeline(timeline);
            }
            System.out.println("Instance Code: " + code);
            System.out.println("审批状态：" + approvalStatus);
        }
    }

    @Override
    public int updateStatus(CostEstimationApprovalMain main) {
        String status = main.getApprovalStatus();
        //根据不同状态修改表状态，当前通过为最后一节点状态变为已通过
        List<Task> activeTasks = taskService.createTaskQuery().processInstanceId(main.getApprovalId()).
                active().list();
        if ("1".equals(status) && CollectionUtil.isEmpty(activeTasks)) {
            status = "2";
        }
        //产品状态初始化
        if ("2".equals(status) || "3".equals(status) || "4".equals(status)) {
            CostEstimationApprovalMain approvalMain = costEstimationApprovalMainMapper.selectByApprovalId(main.getApprovalId());
            List<CostEstimationApprovalDetails> details = approvalMain.getCostEstimationApprovalDetailsList();
            if (CollectionUtil.isNotEmpty(details)) {
                List<CostEstimationProduct> list = new ArrayList<>();
                details.forEach(d -> {
                    CostEstimationProduct product = new CostEstimationProduct();
                    product.setId(d.getProductId());
                    product.setApproveStatus(0L);
                    list.add(product);
                });
                costEstimationProductMapper.updateBatch(list);
            }
        }
        main.setApprovalStatus(status);
        return costEstimationApprovalMainMapper.updateStatusByInstanceCode(main);
    }
}
