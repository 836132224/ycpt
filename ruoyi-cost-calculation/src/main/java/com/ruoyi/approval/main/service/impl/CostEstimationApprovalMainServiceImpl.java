package com.ruoyi.approval.main.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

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
import com.ruoyi.approval.main.vo.CostEstimationApprovalDetailsVo;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 成本测算审批主Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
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
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private FeishuConfig feishuConfig;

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
            CostEstimationApprovalDetailsVo costEstimationApprovalDetailsVo = new CostEstimationApprovalDetailsVo();
            Long productId = costEstimationApprovalDetails.getProductId();
            CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
            BeanUtils.copyProperties(costEstimationProduct, costEstimationApprovalDetailsVo);
            costEstimationProductList.add(costEstimationProduct);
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
        List<CostEstimationApprovalMain> costEstimationApprovalMains = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {
            //获取审批编号
            Long id = estimationApprovalMain.getId();
            //根据审批编号查询审批详情数据列表
            List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(String.valueOf(id));
            List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
            for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                CostEstimationApprovalDetailsVo costEstimationApprovalDetailsVo = new CostEstimationApprovalDetailsVo();

                Long productId = costEstimationApprovalDetails.getProductId();
                CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
                BeanUtils.copyProperties(costEstimationProduct, costEstimationApprovalDetailsVo);
                costEstimationProductList.add(costEstimationProduct);
            }
            //产品数据纳入对应审批主表中
            estimationApprovalMain.setCostEstimationProductList(costEstimationProductList);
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

        StringBuilder productNames = new StringBuilder();
        Date tomorrow = DateUtils.addDays(DateUtils.getNowDate(), 1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        long newId = IdGenerator.generateTimestampWithRandom(4);

        String submitTime = sdf.format(tomorrow);
        // 1. 设置工作节点ID（单次设置即可）
        SnowflakeIdGenerator.setWorkerId(1);
        // 2. 直接生成ID
        long id = SnowflakeIdGenerator.nextId();
        System.out.println("雪花id: " + id);
        long approvalNo = IdGenerator.generateTimestampWithRandom(4);
        if (costEstimationApprovalMain.getHasSecond().equals("1")) {
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
        } else {
            costEstimationApprovalMain.setApprovalNo(String.valueOf(approvalNo));
        }
        costEstimationApprovalMain.setApprovalStatus("0");
        costEstimationApprovalMain.setCreateBy(SecurityUtils.getUsername());
        costEstimationApprovalMain.setUpdateBy(SecurityUtils.getUsername());
        costEstimationApprovalMain.setId(newId);
        costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
        costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
        costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        if(costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0){
            throw new RuntimeException("该审批下产品列表为空，请联系财务信息部殷瑜泰！");
        }else {
            List<CostEstimationProduct> costEstimationProductList = new ArrayList<>();
            for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                // 1. 设置工作节点ID（单次设置即可）
                SnowflakeIdGenerator.setWorkerId(1);
                // 2. 直接生成ID
                long detailId = IdGenerator.generateTimestampWithRandom(4);
                System.out.println("雪花id: " + id);
                costEstimationApprovalDetails.setId(detailId);
                costEstimationApprovalDetails.setApprovalId(newId);
                costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
                costEstimationApprovalDetails.setCreateBy(SecurityUtils.getUsername());
                costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
                costEstimationApprovalDetails.setUpdateBy(SecurityUtils.getUsername());
                CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(costEstimationApprovalDetails.getProductId());
                if(Objects.isNull(costEstimationProduct)){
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
                    if(xjNum <= 0){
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
                        if (sysUserDetails == null || sysUserDetails.size() == 0){
                            throw new RuntimeException("西巨审批人数详情列表初始化为0，请联系财务信息部殷瑜泰！");
                        }
                        for (int j = 0; j < sysUserDetails.size(); j++) {
                            String roleKey = sysUserDetails.get(j).getRoleKey();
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
                    if(sjNum <= 0){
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
                        if (sysUserDetails == null || sysUserDetails.size() == 0){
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

//            String[] openIds = {"ou_4fe6aa1cf1a7382e9ebc2c6511b14027", "ou_012e432c174dd7ba874f75d6994350f6",
//                    "ou_43fc0f01e452f09ac6bb29ad76d1d826"};
//
//            JSONObject contactObject = new JSONObject();
//            contactObject.put("id", "widget17518697905600001");
//            contactObject.put("name", "联系人");
//            contactObject.put("type", "contact");
//            contactObject.put("value", openIds);
//            contactObject.put("open_ids", openIds);
//            formData.add(contactObject);

            String form = JSONArray.toJSONString(formData);
            JSONObject jsonObject = feishuApprovalService.submitCBApproval(userId, form);
            //获取飞书审批id
            String instanceCode = jsonObject.getJSONObject("data").getString("instance_code");
            if (Objects.nonNull(instanceCode)) {
                for (int k = 0; k < costEstimationProductList.size(); k++) {
                    costEstimationProductList.get(k).setApproveStatus(1L);
                }
                costEstimationProductMapper.updateBatch(costEstimationProductList);
            }else {
                throw new RuntimeException("飞书审批提交失败，请联系财务信息部殷瑜泰！");
            }
            costEstimationApprovalMain.setApprovalId(instanceCode);
            //根据审批实例获取审批状态
            JSONObject approvalStatus = feishuApprovalService.getApprovalStatus(instanceCode);
            costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
            return i;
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
                        if(costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.size() == 0){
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
                costEstimationApprovalDetailsMapper.deleteBatchByApprovalNo(costEstimationApprovalMainList.get(i).getApprovalNo());
                return costEstimationApprovalMainMapper.updateBatch(costEstimationApprovalMainList);
            }
            return costEstimationApprovalMainList.size();
        }
        return -1;
    }
}
