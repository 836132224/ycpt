package com.ruoyi.approval.main.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.detail.vo.SysUserDetails;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.mapper.CostEstimationApprovalDetailsFlowMapper;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import com.ruoyi.resultprice.mapper.CostEstimationCalculationResultMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 成本测算审批主Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
@Slf4j
public class CostEstimationApprovalMainServiceImpl implements ICostEstimationApprovalMainService {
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
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private SysUserMapper sysUserMapper;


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
                costEstimationProduct.setDef2(String.valueOf(costEstimationApprovalDetails.getId()));
                costEstimationProductList.add(costEstimationProduct);
            }
        }
        //产品数据纳入对应审批主表中
//            estimationApprovalMain.setCostEstimationApprovalDetailsList(costEstimationApprovalDetailsList);
        costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
        return costEstimationApprovalMain;
    }

    /**
     * 查询成本测算审批主列表
     *
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主
     */
    @Override
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain) {
         String isManagerTmp = "false";
        costEstimationApprovalMain.getParams().put("loginName", SecurityUtils.getUsername());
        List<SysRole> sysRoleList = SecurityUtils.getLoginUser().getUser().getRoles();
        for (SysRole sysRole : sysRoleList) {
            String roleKey = sysRole.getRoleKey();
            if(roleKey.equals("admin") || roleKey.equals("systemManager")){
                costEstimationApprovalMain.getParams().put("isManager", "true");
                isManagerTmp = "true";
                break;
            }
        }
        final String isManager = isManagerTmp;
        List<CostEstimationApprovalMain> costEstimationApprovalMains = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        String approvalNode = String.valueOf(costEstimationApprovalMain.getParams().get("approvalNode"));
        boolean isFinalNode = "5".equals(approvalNode);

        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {
            Long id = estimationApprovalMain.getId();
            List<CostEstimationApprovalDetails> detailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(id));
            if (detailsList == null || detailsList.isEmpty()) {
                throw new RuntimeException("审批产品明细数据为空，请联系财务信息部殷瑜泰！");
            }

            List<CostEstimationProduct> productList = new ArrayList<>();
            for (CostEstimationApprovalDetails detail : detailsList) {
                Long productId = detail.getProductId();
                Long detailsId = detail.getId();
                CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(productId);

                if (isFinalNode) {
                    List<CostEstimationCalculationResult> resultList =
                            costEstimationCalculationResultMapper.selectCostEstimationCalculationResultList(
                                    new CostEstimationCalculationResult() {{
                                        setApprovalDetailsId(detailsId);
                                    }}
                            );
                    if (resultList != null && !resultList.isEmpty()) {
                        product.setDef5(JSON.toJSONString(resultList.get(0)));
                    }
                }

                List<CostEstimationApprovalDetailsFlow> flowList = (StringUtils.isNotBlank(approvalNode)&& !"null".equals(approvalNode))
                        ? costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowList(
                            new CostEstimationApprovalDetailsFlow() {{
                                setApprovalDetailsId(detailsId);
                                setApprovalNode(Long.valueOf(approvalNode));
                        //        costEstimationApprovalMain.getParams().put("isManager", isManager);
                        //        setParams(costEstimationApprovalMain.getParams());
                                if("false".equals(isManager)) {
                                    setLoginName(SecurityUtils.getUsername());
                                }
                            }}
                        )
                        : new ArrayList<>();

                if (flowList != null && !flowList.isEmpty()) {
                    for (CostEstimationApprovalDetailsFlow flow : flowList) {
                        CostEstimationProduct productCopy = new CostEstimationProduct();
                        BeanUtils.copyProperties(product, productCopy);
                        productCopy.setDef3(JSON.toJSONString(flow));
                        productList.add(productCopy);
                    }
                } else {
                    productList.add(product);
                }
            }
            estimationApprovalMain.setCostEstimationProductList(productList);
        }
        return costEstimationApprovalMains;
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

        if (costEstimationApprovalMain.getHasSecond().equals("0")) {
            sendRemindMessageAsync(commonSubject);
            //1、获取提交需求时间
            Date tomorrow = DateUtils.addDays(DateUtils.getNowDate(), 1);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String submitTime = sdf.format(tomorrow);

            //3、初始化产品名称
            StringBuilder productNames = new StringBuilder();
            //4、获取自定义审批编号
            long approvalNo = IdGenerator.generateTimestampWithRandom(4);
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
            costEstimationApprovalMain.setApprovalStatus("0");
            costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setId(newId);
            costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
            costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
            if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0) {
                throw new RuntimeException("该审批下产品列表为空，请联系财务信息部殷瑜泰！");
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
                    String productName = costEstimationProduct.getProductName();
                    productNames = productNames.append(productName);
                    costEstimationProductList.add(costEstimationProduct);
                    //查询产品的审批人数
                    List<CostEstimationApprovalDetailsFlow> flowList = new ArrayList<>();
                    if (subject.equals("0")) {
                        int xjNum = costEstimationApprovalDetailsMapper.countNumber();
                        if (xjNum <= 0) {
                            throw new RuntimeException("西巨审批人数初始化为0，请联系财务信息部殷瑜泰！");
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
                                throw new RuntimeException("西巨审批人数详情列表初始化为0，请联系财务信息部殷瑜泰！");
                            }
                            String roleKey = sysUserDetails.get(i).getRoleKey();
                            if (roleKey.equals("cost_formula")) {
                                flow.setApprovalNode(1L);
                            } else if (roleKey.equals("in_pack_quotation")) {
                                flow.setApprovalNode(2L);
                            } else if (roleKey.equals("cost_out_pack_quotation")) {
                                flow.setApprovalNode(3L);
                            } else if (roleKey.equals("cost_production_hours")) {
                                flow.setApprovalNode(4L);
                            } else {
                                flow.setApprovalNode(5L);
                            }
                            String userName = sysUserDetails.get(i).getUserName();
                            flow.setLoginName(userName);
                            flow.setCreateBy(SecurityUtils.getUsername());
                            flow.setUpdateBy(SecurityUtils.getUsername());
                            flow.setUpdateTime(DateUtils.getNowDate());
                            flowList.add(flow);
                        }
                        costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
                    } else if (subject.equals("1")) {
                        int sjNum = costEstimationApprovalDetailsMapper.countSJNumber();
                        if (sjNum <= 0) {
                            throw new RuntimeException("陕巨审批人数初始化为0，请联系财务信息部殷瑜泰！");
                        }
                        for (int i = 0; i < sjNum; i++) {
                            CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                            // 可以设置一些基础属性，例如审批ID、创建时间等
                            long flowId = SnowflakeIdGenerator.nextId();
                            flow.setId(flowId);
                            flow.setCreateTime(DateUtils.getNowDate());
                            flow.setApprovalDetailsId(detailId);
                            List<SysUserDetails> sysUserDetails = costEstimationApprovalDetailsMapper.selectSJUserDetails();
                            if (sysUserDetails == null || sysUserDetails.size() == 0) {
                                throw new RuntimeException("陕巨审批人数详情列表初始化为0，请联系财务信息部殷瑜泰！");
                            }
                            for (int j = 0; j < sysUserDetails.size(); j++) {
                                String roleKey = sysUserDetails.get(j).getRoleKey();
                                if (roleKey.equals("sj_cost_formula")) {
                                    flow.setApprovalNode(1L);
                                } else if (roleKey.equals("sj_in_pack_quotation")) {
                                    flow.setApprovalNode(2L);
                                } else if (roleKey.equals("sj_cost_out_pack_quotation")) {
                                    flow.setApprovalNode(3L);
                                } else if (roleKey.equals("sj_cost_production_hours")) {
                                    flow.setApprovalNode(4L);
                                } else {
                                    flow.setApprovalNode(5L);
                                }
                            }
                            String userName = sysUserDetails.get(i).getUserName();
                            flow.setLoginName(userName);
                            flow.setCreateBy(SecurityUtils.getUsername());
                            flow.setUpdateBy(SecurityUtils.getUsername());
                            flow.setUpdateTime(DateUtils.getNowDate());
                            flowList.add(flow);
                        }
                        costEstimationApprovalDetailsFlowMapper.batchInsert(flowList);
                    } else {
                        throw new RuntimeException("缺少产品主体，请联系财务信息部殷瑜泰！");
                    }
                }
                int i = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
                costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
                String userId = SecurityUtils.getUserId();

                JSONArray formData = new JSONArray();
                JSONObject typeObject = new JSONObject();
                typeObject.put("id", "widget17516075573900001");
                typeObject.put("name", "产品名称");
                typeObject.put("type", "input");
                typeObject.put("value", productNames);
                formData.add(typeObject);

                JSONObject submitTimeObject = new JSONObject();
                submitTimeObject.put("id", "widget17518663346710001");
                submitTimeObject.put("name", "需提交时间");
                submitTimeObject.put("type", "input");
                submitTimeObject.put("value", submitTime);
                formData.add(submitTimeObject);

                String form = JSONArray.toJSONString(formData);
                JSONObject jsonObject = feishuApprovalService.submitCBApproval(userId, form);
                //获取飞书审批id
                String instanceCode = jsonObject.getJSONObject("data").getString("instance_code");
                if (Objects.nonNull(instanceCode)) {
                    for (int k = 0; k < costEstimationProductList.size(); k++) {
                        costEstimationProductList.get(k).setApproveStatus(1L);
                    }
                    costEstimationProductMapper.updateBatch(costEstimationProductList);
                } else {
                    throw new RuntimeException("飞书审批提交失败，请联系财务信息部殷瑜泰！");
                }
                costEstimationApprovalMain.setApprovalId(instanceCode);
                //根据审批实例获取审批状态
                JSONObject approvalStatus = feishuApprovalService.getApprovalStatus(instanceCode);
                costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
                return i;
            }
        } else if (costEstimationApprovalMain.getHasSecond().equals("1")) {
            //4、获取自定义审批编号
            long approvalNo = IdGenerator.generateTimestampWithRandom(4);
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
            costEstimationApprovalMain.setApprovalStatus("0");
            costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
            costEstimationApprovalMain.setId(newId);
            costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
            costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
            if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0) {
                throw new RuntimeException("该审批下产品列表为空，请联系财务信息部殷瑜泰！");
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
                    costEstimationProductList.add(costEstimationProduct);
                    //查询产品的审批人数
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
                    flow.setLoginName("");
                    costEstimationApprovalDetailsFlowMapper.insertCostEstimationApprovalDetailsFlow(flow);
                }
                int i = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
                costEstimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
            }
        }
        return 1;
    }

    /**
     * 发送提醒消息
     */
    @Async
    public void sendRemindMessageAsync(String subject) {
        try {
            Date tomorrow = DateUtils.addDays(DateUtils.getNowDate(), 1);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String submitTime = sdf.format(tomorrow);

            if ("0".equals(subject)) {
                List<SysUserDetails> sysUserDetailsList = costEstimationApprovalDetailsMapper.selectUserDetails();
                for (SysUserDetails userDetails : sysUserDetailsList) {
                    String roleKey = userDetails.getRoleKey();
                    String nickName = userDetails.getNickName();

                    String msg;
                    String chatId;

                    switch (roleKey) {
                        case "cost_formula":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "处理配方确认！";
                            chatId = "37gadf6e";
                            break;
                        case "in_pack_quotation":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交内包材报价";
                            chatId = "3a5aae6d";
                            break;
                        case "cost_out_pack_quotation":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交外包材报价";
                            chatId = "87g8gdce";
                            break;
                        case "cost_production_hours":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交生产工时上报";
                            chatId = "37gadf6e";
                            break;
                        default:
                            continue; // 忽略未知角色
                    }

                    TextMessage message = new TextMessage(chatId, msg);
//                    materialArchiveService.sendMessage(message);
                }
            } else if ("1".equals(subject)) {
                List<SysUserDetails> sysUserDetailsList = costEstimationApprovalDetailsMapper.selectSJUserDetails();
                for (SysUserDetails userDetails : sysUserDetailsList) {
                    String roleKey = userDetails.getRoleKey();
                    String nickName = userDetails.getNickName();

                    String msg;
                    String chatId;

                    switch (roleKey) {
                        case "sj_cost_formula":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "处理配方确认！";
                            chatId = "37gadf6e";
                            break;
                        case "sj_in_pack_quotation":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交内包材报价";
                            chatId = "3a5aae6d";
                            break;
                        case "sj_cost_out_pack_quotation":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交外包材报价";
                            chatId = "87g8gdce";
                            break;
                        case "sj_cost_production_hours":
                            msg = nickName + "小伙伴," + "有新的成本测算待处理，请于" + submitTime + "提交生产工时上报";
                            chatId = "37gadf6e";
                            break;
                        default:
                            continue; // 忽略未知角色
                    }

                    TextMessage message = new TextMessage(chatId, msg);
//                    materialArchiveService.sendMessage(message);
                }
            } else {
                throw new RuntimeException("产品主体有误，请联系财务信息部殷瑜泰！");
            }
        } catch (Exception e) {
            // 日志记录即可，不抛出异常
            log.error("发送提醒消息失败", e);
        }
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
        return costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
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
}
