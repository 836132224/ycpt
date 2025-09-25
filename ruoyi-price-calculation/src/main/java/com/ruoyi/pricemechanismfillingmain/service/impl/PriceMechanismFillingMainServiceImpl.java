package com.ruoyi.pricemechanismfillingmain.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.mapper.PriceControlRuleMapper;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.MechanismExportDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityMaterialDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.untils.SequenceGenerator;
import com.ruoyi.untils.ValidationUtils;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Slf4j
public class PriceMechanismFillingMainServiceImpl implements IPriceMechanismFillingMainService {

    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @Autowired
    private PriceMechanismActivityMaterialMapper priceMechanismActivityMaterialMapper;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private CalculationServiceUtils calculationServiceUtils;

    @Autowired
    private SequenceGenerator sequenceGenerator;

    @Autowired
    private PriceControlRuleMapper priceControlRuleMapper;

    /**
     * 查询价格机制填报主列表
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 价格机制填报主集合
     */
//    @Override
//    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain) {
//        LoginUser loginUser = SecurityUtils.getLoginUser();
//        System.out.println("当前用户ID: " + loginUser.getUserId());
//        System.out.println("当前部门ID: " + loginUser.getDeptId());
////        System.out.println("角色信息: " + loginUser.getRoles());
//        return priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
//    }

    @Override
    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain) {

//        // 获取用户信息
//        LoginUser loginUser = SecurityUtils.getLoginUser();
//        Long userId = loginUser.getUserId();
//        Long deptId = loginUser.getDeptId();
//
//        List<String> roles = sysRoleService.selectRoleKeysByUserId(userId); // 使用统一的方法获取角色
//
//        // 设置查询条件
//        if (!hasAllDataPermission(roles, userId)) {
//            if (isDataManager(roles)) {
//                // 获取完整的部门ID层级结构
//                List<Long> deptIds = getCompleteDeptHierarchy(deptId);
//                priceMechanismFillingMain.setDeptIds(deptIds);
//                log.debug("查询部门范围: {}", deptIds); // 添加日志
//            } else {
//                priceMechanismFillingMain.setUserId(userId);
//            }
//        }
        //PageUtils.startPage();
        List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        return priceMechanismFillingMains;
    }

    // 判断是否有全部数据权限
    private boolean hasAllDataPermission(List<String> roles, Long userId) {
        return roles.contains("allDataManage") || userId == 1L;
    }

    // 判断是否是数据管理员
    private boolean isDataManager(List<String> roles) {
        return roles.contains("datamanager");
    }

    // 获取完整的部门层级结构（包含上级部门）
    private List<String> getCompleteDeptHierarchy(String deptId) {
        // 1. 获取当前部门完整信息
        SysDept currentDept = deptService.selectDeptById(deptId);
        if (currentDept == null) {
            return Collections.singletonList(deptId);
        }

        // 2. 获取所有部门数据（一次性查询提高性能）
        List<SysDept> allDepts = deptService.seleDeptNewList(new SysDept());

        // 3. 构建包含所有上级和下级部门的ID列表
        Set<String> deptIds = new HashSet<>();

        // 添加当前部门及其所有上级部门
        String tempDeptId = deptId;
        while (tempDeptId != null) {
            deptIds.add(tempDeptId);
            tempDeptId = getParentDeptId(tempDeptId, allDepts);
        }

        // 添加所有下级部门
        findChildDepts(deptId, allDepts, deptIds);

        return new ArrayList<>(deptIds);
    }

    // 获取父部门ID
    private String getParentDeptId(String deptId, List<SysDept> allDepts) {
        for (SysDept dept : allDepts) {
            if (dept.getDeptId().equals(deptId)) {
                return dept.getParentId();
            }
        }
        return null;
    }

    // 递归查找子部门（使用Set避免重复）
    private void findChildDepts(String parentId, List<SysDept> allDepts, Set<String> result) {
        for (SysDept dept : allDepts) {
            if (parentId.equals(dept.getParentId())) {
                result.add(dept.getDeptId());
                findChildDepts(dept.getDeptId(), allDepts, result);
            }
        }
    }

    /**
     * 查询价格机制填报主
     *
     * @param id 价格机制填报主ID
     * @return 价格机制填报主
     */
    @Override
    public PriceMechanismFillingMain selectPriceMechanismFillingMainById(String id) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(id);
        String mainId = priceMechanismFillingMain.getId();
        //创建时间
        Date createTime = priceMechanismFillingMain.getCreateTime();
        String promotionLevelName = priceMechanismFillingMain.getPromotionLevelName();
//        List<PriceMechanismActivity> activities = priceMechanismActivityMapper.selectMainIdAndCreateTime(mainId, createTime);
        List<PriceMechanismActivity> activities = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mainId);
        for (PriceMechanismActivity activity : activities) {
            //List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectNewDetail(activity.getId(), activity.getCreateTime(), promotionLevelName);
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectDetail(activity.getId(),promotionLevelName);
            for (PriceMechanismActivityMaterial material : materials) {
                BigDecimal promotionPriceControl = material.getPromotionPriceControl();
                BigDecimal materialPrice = material.getMaterialPrice();
                if (promotionPriceControl.equals(materialPrice)){
                    material.setPromotionPriceControl(null);
                }
            }
            activity.setMaterials(materials);
        }
        priceMechanismFillingMain.setActivities(activities);
        return priceMechanismFillingMain;
    }

    /**
     * 新增价格机制填报主
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 结果
     */
    @Override
    public int insertPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain) {
        return priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(priceMechanismFillingMain);
    }

    /**
     * 修改价格机制填报主
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 结果
     */
    @Override
    public int updatePriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain) {
        return priceMechanismFillingMainMapper.updatePriceMechanismFillingMain(priceMechanismFillingMain);
    }

    /**
     * 删除价格机制填报主
     *
     * @param id 价格机制填报主ID
     * @return 结果
     */
    @Override
    public int deletePriceMechanismFillingMainById(Long id) {
        return priceMechanismFillingMainMapper.deletePriceMechanismFillingMainById(id);
    }

    /**
     * 批量删除价格机制填报主
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deletePriceMechanismFillingMainByIds(Long[] ids) {
        return priceMechanismFillingMainMapper.deletePriceMechanismFillingMainByIds(ids);
    }


    /**
     * 机制填写数据新增
     *
     * @param requestDto
     * @return
     */
    @Override
    public PriceMechanismFillingMain insertPriceMechanism(PriceMechanismFillingRequestDto requestDto) {
        try {
            Integer mechanismType = requestDto.getMechanismType();
            String userId = SecurityUtils.getUserId();

            // 创建主表实体
            PriceMechanismFillingMain mainEntity = createMainEntity(requestDto, userId);

            // 处理不同类型的数据
            if (mechanismType == 1) {
                // 自播逻辑
                return handleSelfBroadcast(requestDto, mainEntity);
            } else {
                // 达播逻辑
                return handleExpertBroadcast(requestDto, mainEntity);
            }
        } catch (Exception e) {
            log.error("保存价格机制失败", e);
            throw new RuntimeException("保存价格机制失败", e);
        }
    }



    private PriceMechanismFillingMain handleSelfBroadcast(PriceMechanismFillingRequestDto requestDto,
                                    PriceMechanismFillingMain mainEntity) {

        //获取大促等级
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(mainEntity);

        if (CollectionUtils.isEmpty(requestDto.getActivities())) {
            return new PriceMechanismFillingMain();
        }
        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            PriceMechanismActivity activity = createActivityEntity(activityDto, mainEntity.getId());
            priceMechanismActivityMapper.insertPriceMechanismActivity(activity);

            if (CollectionUtils.isEmpty(activityDto.getMaterials())) {
                throw new RuntimeException("机制商品不能为空");
            }

            for (PriceMechanismActivityMaterialDto materialDto : activityDto.getMaterials()) {
                if (!validateMaterialBrand(mainEntity.getBrandDictionaryName(), materialDto)) {
                   throw new RuntimeException("机制商品品牌不匹配");
                }
                //获取物料编码
                String materialCode = materialDto.getMaterialCode();
                //根据物料编码和大促等级key查询二手控价信息
                PriceControlRule  priceControlRule = priceControlRuleMapper.selectByCodeAndPromotionLevel(materialCode, promotionLevelKey);
                //a价
                materialDto.setDef1(String.valueOf(priceControlRule.getaPriceControl()));
                //二手控价
                materialDto.setDef2(String.valueOf(priceControlRule.getPromotionPriceControl()));
                //超头单支控价
                materialDto.setDef3(String.valueOf(priceControlRule.getSupeHeadPriceControl()));
                //非超头单支控价
                materialDto.setDef4(String.valueOf(priceControlRule.getNotSupeHeadPriceControl()));
                PriceMechanismActivityMaterial material = createMaterialEntity(materialDto, activity.getId());
                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(material);
            }
        }
        String id = mainEntity.getId();
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(id);
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(id);
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String activityId = priceMechanismActivity.getId();
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(activityId);
            priceMechanismActivity.setMaterials(materials);
        }
        priceMechanismFillingMain.setActivities(priceMechanismActivityList);
        return priceMechanismFillingMain;
    }



    private PriceMechanismFillingMain handleExpertBroadcast(PriceMechanismFillingRequestDto requestDto,
                                      PriceMechanismFillingMain mainEntity) {
        //获取大促等级
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        // 计算ROI等业务逻辑
        calculateRoi(requestDto, mainEntity);

        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(mainEntity);

        if (CollectionUtils.isEmpty(requestDto.getActivities())) {
            throw new RuntimeException("机制商品不能为空");
        }

        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            PriceMechanismActivity activity = createActivityEntity(activityDto, mainEntity.getId());
            priceMechanismActivityMapper.insertPriceMechanismActivity(activity);
            if (CollectionUtils.isEmpty(activityDto.getMaterials())) {
                throw new RuntimeException("机制商品不能为空");
            }

            for (PriceMechanismActivityMaterialDto materialDto : activityDto.getMaterials()) {
                if (!validateMaterialBrand(mainEntity.getBrandDictionaryName(), materialDto)) {
                    throw new RuntimeException("机制商品品牌不匹配");
                }
                //获取物料编码
                String materialCode = materialDto.getMaterialCode();
                //根据物料编码和大促等级key查询二手控价信息
                PriceControlRule  priceControlRule = priceControlRuleMapper.selectByCodeAndPromotionLevel(materialCode, promotionLevelKey);
                //a价
                materialDto.setDef1(String.valueOf(priceControlRule.getaPriceControl()));
                //二手控价
                materialDto.setDef2(String.valueOf(priceControlRule.getPromotionPriceControl()));
                //超头单支控价
                materialDto.setDef3(String.valueOf(priceControlRule.getSupeHeadPriceControl()));
                //非超头单支控价
                materialDto.setDef4(String.valueOf(priceControlRule.getNotSupeHeadPriceControl()));

                PriceMechanismActivityMaterial material = createMaterialEntity(materialDto, activity.getId());
                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(material);
            }
        }
        String id = mainEntity.getId();
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(id);
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String activityId = priceMechanismActivity.getId();
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(activityId);
            priceMechanismActivity.setMaterials(materials);
        }
        mainEntity.setActivities(priceMechanismActivityList);
        return mainEntity;
    }

    private boolean validateMaterialBrand(String brandName, PriceMechanismActivityMaterialDto materialDto) {
        String materialPropertiesKey = materialDto.getMaterialPropertiesKey();
        if ("0".equals(materialPropertiesKey) || "2".equals(materialPropertiesKey)) {
            return brandName.equals(materialDto.getMaterialBrand());
        }
        return true;
    }

    private void calculateRoi(PriceMechanismFillingRequestDto requestDto,
                              PriceMechanismFillingMain mainEntity) {
        BigDecimal pitProductionEstimation = requestDto.getPitProductionEstimation();
        BigDecimal commissionRate = requestDto.getCommissionRate();
        BigDecimal pitFee = requestDto.getPitFee();
        BigDecimal dtoRoi = requestDto.getRoi();

        if (pitProductionEstimation == null || pitFee == null) {
            mainEntity.setRoi(BigDecimal.ZERO);
            return;
        }

        BigDecimal commissionRateDecimal = commissionRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        mainEntity.setCommissionRate(commissionRateDecimal);

        BigDecimal commissionAmount = pitProductionEstimation.multiply(commissionRateDecimal);
        BigDecimal denominator = pitFee.add(commissionAmount);

        if (denominator.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal calculatedRoi = pitProductionEstimation.divide(denominator, 2, RoundingMode.HALF_UP);
//            if (calculatedRoi.compareTo(dtoRoi) != 0) {
//                throw new RuntimeException("计算的ROI与前端提供的ROI不一致");
//            }
            mainEntity.setRoi(calculatedRoi);
        } else {
            mainEntity.setRoi(BigDecimal.ZERO);
        }
    }

    private PriceMechanismFillingMain createMainEntity(PriceMechanismFillingRequestDto dto, String userId) {
        PriceMechanismFillingMain main = new PriceMechanismFillingMain();
        BeanUtils.copyProperties(dto, main);
        main.setId(com.ruoyi.common.utils.SequenceGenerator.getNextSequenceId());
        main.setUserId(userId);
        main.setCreateBy(SecurityUtils.getUsername());
        main.setCreateTime(new Date());
        BigDecimal commissionRate = dto.getCommissionRate();
        if (commissionRate != null) {
            BigDecimal commissionRateDecimal = commissionRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            main.setCommissionRate(commissionRateDecimal);
        }
        main.setApprovalCreationTime(new Date());
        main.setDeptId(SecurityUtils.getDeptId());
        // 设置默认值
        main.setPlatformType("platform_options");
        main.setPromotionLevelValue("promotion_level");
        main.setExpertLevelType("expert_level");
        main.setCooperationFrequencyType("cooperation_frequency");
        main.setDiscountMethodsType("discount_methods");
        main.setBrandDictionaryType("brand_choice");
        main.setApprovalProcessId(dto.getApprovalProcessId());
        if(Objects.nonNull(main.getMechanismStatus()) && Objects.nonNull(main.getApprovalResult())){
            return main;
        } else {
            main.setMechanismStatus(0);
            main.setApprovalResult("未发起");
            return main;
        }
    }

    private PriceMechanismActivity createActivityEntity(PriceMechanismActivityDto dto, String mechanismId) {
        PriceMechanismActivity activity = new PriceMechanismActivity();
        BeanUtils.copyProperties(dto, activity);
        activity.setMechanismId(mechanismId);
        activity.setCreateBy(SecurityUtils.getUsername());
        activity.setCreateTime(new Date());
        StringBuilder sb = new StringBuilder();

        // 跨店满
        BigDecimal activityCrossStoreFull = activity.getActivityCrossStoreFull();
        BigDecimal activityCrossStoreReduction = activity.getActivityCrossStoreReduction();
        if (activityCrossStoreFull != null && activityCrossStoreReduction != null &&
                activityCrossStoreFull.compareTo(BigDecimal.ZERO) != 0 &&
                activityCrossStoreReduction.compareTo(BigDecimal.ZERO) != 0) {
            sb.append("【跨店满减】:满").append(activityCrossStoreFull).append("减").append(activityCrossStoreReduction).append(" ");
        }

        // 优惠券
        BigDecimal activityCoupon = activity.getActivityCoupon();
        if (activityCoupon != null && activityCoupon.compareTo(BigDecimal.ZERO) != 0) {
            sb.append("【优惠券】：").append(activityCoupon).append("元 ");
        }

        // 红包
        BigDecimal activityRedEnvelope = activity.getActivityRedEnvelope();
        if (activityRedEnvelope != null && activityRedEnvelope.compareTo(BigDecimal.ZERO) != 0) {
            sb.append("【红包】：").append(activityRedEnvelope).append("元 ");
        }

        // 充值购物金
        BigDecimal activityShoppingGoldRecharge = activity.getActivityShoppingGoldRecharge();
        BigDecimal activityShoppingGoldEarned = activity.getActivityShoppingGoldEarned();
        if (activityShoppingGoldRecharge != null && activityShoppingGoldEarned != null &&
                activityShoppingGoldRecharge.compareTo(BigDecimal.ZERO) != 0 &&
                activityShoppingGoldEarned.compareTo(BigDecimal.ZERO) != 0) {
            sb.append("【购物金】充").append(activityShoppingGoldRecharge).append("得").append(activityShoppingGoldEarned).append(" ");
        }

        // 是否为88VIP（0是88vip,1不是88vip），88vip在之前价格基础上再打95折
        Integer has88vip = activity.getHas88vip();
        if (has88vip != null && has88vip == 0) {
            sb.append("【88VIP】:95.00折 ");
        }

        // 设置拼接后的字符串到 activity 的某个字段（假设是 description）
        activity.setActivityDetails(sb.toString().trim());

        return activity;
    }


    private PriceMechanismActivityMaterial createMaterialEntity(PriceMechanismActivityMaterialDto dto, String activityId) {
        PriceMechanismActivityMaterial material = new PriceMechanismActivityMaterial();
        BeanUtils.copyProperties(dto, material);
        material.setId(UUID.randomUUID().toString().replace("-", ""));
        material.setActivityId(activityId);
        material.setCreateBy(SecurityUtils.getUsername());
        material.setCreateTime(new Date());
        return material;
    }


    @Override
    public PriceMechanismFillingMain getDetailData(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(mechanismId);
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        List<PriceMechanismActivity> list = new ArrayList<>();
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String id = priceMechanismActivity.getId();
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
            priceMechanismActivity.setMaterials(materials);
            list.add(priceMechanismActivity);
        }
        priceMechanismFillingMain.setActivities(list);
        BigDecimal commissionRate = priceMechanismFillingMain.getCommissionRate();
        if (commissionRate != null) {
            BigDecimal commissionRatePercentage = commissionRate.multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);
            priceMechanismFillingMain.setCommissionRate(commissionRatePercentage);
        }
        return priceMechanismFillingMain;
    }

    @Override
    public PriceMechanismFillingMain getDataNoId(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(mechanismId);
        SysUser user = SecurityUtils.getLoginUser().getUser();
        String nickName = user.getNickName();
        String phonenumber = user.getPhonenumber();
        priceMechanismFillingMain.setCreateBy(nickName);
        priceMechanismFillingMain.setUserName(nickName);
        priceMechanismFillingMain.setUserPhone(phonenumber);
        priceMechanismFillingMain.setId("");
        priceMechanismFillingMain.setMechanismStatus(2);
        priceMechanismFillingMain.setApprovalResult("未发起");
        priceMechanismFillingMain.setApprovalProcessId("");
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        List<PriceMechanismActivity> list = new ArrayList<>();
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String id = priceMechanismActivity.getId();
            String activityId = sequenceGenerator.getNextSequenceId();
            priceMechanismActivity.setId(activityId);
            priceMechanismActivity.setMechanismId("");
            priceMechanismActivity.setActivityCrossStoreFull(null);
            priceMechanismActivity.setActivityCrossStoreReduction(null);
            priceMechanismActivity.setActivityCoupon(null);
            priceMechanismActivity.setActivityRedEnvelope(null);
            priceMechanismActivity.setActivityShoppingGoldRecharge(null);
            priceMechanismActivity.setActivityShoppingGoldEarned(null);
            priceMechanismActivity.setHas88vip(1);
            priceMechanismActivity.setActivityDetails("");
            priceMechanismActivity.setPackageDiscountRate(null);
            priceMechanismActivity.setSecondHandStatus(null);
            priceMechanismActivity.setaPriceStatus(null);
            priceMechanismActivity.setSinglePriceStatus(null);
            priceMechanismActivity.setMinPurchasePrice(null);
            priceMechanismActivity.setLiveStreamingRevenueAfterTax(null);
            priceMechanismActivity.setLiveFinalEvaluationResult("");
            priceMechanismActivity.setLowestPostTaxIncome(null);
            priceMechanismActivity.setLowestFinalEvaluationResult("");
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
            List<PriceMechanismActivityMaterial> newMaterials = new ArrayList<>();
            for (PriceMechanismActivityMaterial material : materials) {
                material.setId(UUID.randomUUID().toString().replace("-", ""));
                material.setActivityId(activityId);
                newMaterials.add(material);
            }
            priceMechanismActivity.setMaterials(newMaterials);
            list.add(priceMechanismActivity);
        }
        BigDecimal commissionRate = priceMechanismFillingMain.getCommissionRate();
        BigDecimal commissionRatePercentage = commissionRate.multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);
        priceMechanismFillingMain.setCommissionRate(commissionRatePercentage);
        priceMechanismFillingMain.setActivities(list);
        return priceMechanismFillingMain;
    }

    /**
     * 根据专家名称和直播名称查询机制数据
     * @param expertName
     * @param liveName
     * @return
     */
    @Override
    public List<PriceMechanismFillingMain> getExpertNameAndLiveName(String expertName, String liveName) {
        if(Objects.isNull(expertName)){
            return priceMechanismFillingMainMapper.getLiveName(expertName, liveName);
        }else {
            return priceMechanismFillingMainMapper.getExpertName(expertName, liveName);
        }
    }

    @Override
    public Map<String, Object> getUserDetail() {
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        Map<String, Object> map = new HashMap<>();
        String userId = SecurityUtils.getUserId();
        priceMechanismFillingMain.setUserId(userId);
        //获取用户机制总数
        int total = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        priceMechanismFillingMain.setMechanismType(0);
        //获取达播个数
        int DbCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取自播个数
        priceMechanismFillingMain.setMechanismType(1);
        int ZbCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        priceMechanismFillingMain.setMechanismType(null);
        //获取已通过个数
        priceMechanismFillingMain.setMechanismStatus(3);
        int passCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取未通过个数
        priceMechanismFillingMain.setMechanismStatus(4);
        int rejectCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //删除个数
        priceMechanismFillingMain.setMechanismStatus(5);
        int delCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        int noPassCount = rejectCount + delCount;
        //获取未提交审批个数
        priceMechanismFillingMain.setMechanismStatus(0);
        int noSubmitCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取审批中个数
        priceMechanismFillingMain.setMechanismStatus(2);
        int submitCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        map.put("机制总数", total);
        map.put("达播个数", DbCount);
        map.put("自播个数", ZbCount);
        map.put("已通过个数", passCount);
        map.put("未通过个数", noPassCount);
        map.put("未提交审批个数", noSubmitCount);
        map.put("审批中个数", submitCount);
        return map;
    }

    @Override
    public List<MechanismExportDto> selectPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain) {
        MechanismExportDto mechanismExportDto = new MechanismExportDto();
        BeanUtils.copyProperties(priceMechanismFillingMain, mechanismExportDto);
        List<MechanismExportDto> mechanismExportDtoList = priceMechanismActivityMaterialMapper.selectExportList(mechanismExportDto);
        return mechanismExportDtoList;
    }

    @Override
    public PriceMechanismFillingMain insertApprovalPriceMechanism(PriceMechanismFillingRequestDto requestDto) {
        try {
            Integer mechanismType = requestDto.getMechanismType();
            String userId = SecurityUtils.getUserId();

            // 创建主表实体
            PriceMechanismFillingMain mainEntity = createMainEntity(requestDto, userId);

            // 处理不同类型的数据
            if (mechanismType == 1) {
                // 自播逻辑
                return handleApprovalSelfBroadcast(requestDto, mainEntity);
            } else {
                // 达播逻辑
                return handleApprovalExpertBroadcast(requestDto, mainEntity);
            }
        } catch (Exception e) {
            log.error("保存价格机制失败", e);
            throw new RuntimeException("保存价格机制失败", e);
        }
    }

    @Override
    public int updateEndTimeByInstanceId(PriceMechanismFillingMain priceMechanismFillingMain) {
        return priceMechanismFillingMainMapper.updateEndTimeByInstanceId(priceMechanismFillingMain);
    }

    /**
     * 计算毛利率
     * @return
     */
    @Override
    public int calGross() {
        //1、获取机制主数据
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        List<PriceMechanismFillingMain> mainList = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        for (PriceMechanismFillingMain mechanismFillingMain : mainList) {
            String mainId = mechanismFillingMain.getId();
            String promotionLevelKey = mechanismFillingMain.getPromotionLevelKey();
            Integer mechanismType = mechanismFillingMain.getMechanismType();
            List<PriceMechanismActivity> priceMechanismActivities = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mainId);
            for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivities) {
                //获取活动id
                String activityId = priceMechanismActivity.getId();
                //税后直播价
                BigDecimal livePrice = priceMechanismActivity.getLivePrice();
                //税后最低价
                BigDecimal lowestPrice = priceMechanismActivity.getMinPurchasePrice();
                List<PriceMechanismActivityMaterial> materials = new ArrayList<>();
                List<PriceMechanismActivityMaterial> materialList = priceMechanismActivityMaterialMapper.selectByForeignKey(activityId);
                for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : materialList) {
                    PriceMechanismActivityMaterial material = new PriceMechanismActivityMaterial();
                    String materialCode = priceMechanismActivityMaterial.getMaterialCode();
                    Integer materialNum = priceMechanismActivityMaterial.getMaterialNum();
                    String materialPropertiesKey = priceMechanismActivityMaterial.getMaterialPropertiesKey();
                    material.setMaterialCode(materialCode);
                    material.setMaterialNum(materialNum);
                    material.setMaterialPropertiesKey(materialPropertiesKey);
                    materials.add(material);
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("promotionLevel", promotionLevelKey);
                jsonObject.put("mechanismType", mechanismType);
                jsonObject.put("price", livePrice);
                jsonObject.put("materials", materials);
                //直播价毛利率
                Map<String, Object> liveGrossMargin = calculationServiceUtils.grossMargin(jsonObject.toJSONString());
                log.info("直播价毛利率:{}",liveGrossMargin);

                String liveValue = liveGrossMargin.get("value").toString();
                String liveStatus = liveGrossMargin.get("status").toString();
                jsonObject.put("price", lowestPrice);
                //最低价毛利率
                Map<String, Object> lowestGrossMargin = calculationServiceUtils.grossMargin(jsonObject.toJSONString());
                log.info("最低价毛利率:{}", lowestGrossMargin);
                String lowestValue = lowestGrossMargin.get("value").toString();
                String lowestStatus = lowestGrossMargin.get("status").toString();
                PriceMechanismActivity activity = new PriceMechanismActivity();
                activity.setId(activityId);
                activity.setLiveFinalEvaluationResult(liveStatus);
                activity.setDef1(liveValue);
                activity.setLowestFinalEvaluationResult(lowestStatus);
                activity.setDef2(lowestValue);
                if(!liveStatus.equals("error") && !lowestStatus.equals("error")
                        && !liveValue.equals("0") && !lowestValue.equals("0")){
                    int i = priceMechanismActivityMapper.updatePriceMechanismActivity(activity);
                    log.info("更新数据:{}", i+"行数据更新成功");
                }

            }
        }
        return 1;
    }

    private PriceMechanismFillingMain handleApprovalSelfBroadcast(PriceMechanismFillingRequestDto requestDto,
                                                          PriceMechanismFillingMain mainEntity) {

        //获取大促等级
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(mainEntity);

        if (CollectionUtils.isEmpty(requestDto.getActivities())) {
            return new PriceMechanismFillingMain();
        }
        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            PriceMechanismActivity activity = createActivityEntity(activityDto, mainEntity.getId());
            //顾客最低到手价
            BigDecimal minPurchasePrice = activity.getMinPurchasePrice();
            //套装折扣率
            BigDecimal packageDiscountRate = activity.getPackageDiscountRate();
            //直播价最终评定结果
            String liveFinalEvaluationResult = activity.getLiveFinalEvaluationResult();
            //最低价税后收入
            BigDecimal lowestPostTaxIncome = activity.getLowestPostTaxIncome();
            //最低价最终评定结果
            String lowestFinalEvaluationResult = activity.getLowestFinalEvaluationResult();
            //直播价税后收入
            BigDecimal liveStreamingRevenueAfterTax = activity.getLiveStreamingRevenueAfterTax();
            System.out.println("顾客最低到手价:"+minPurchasePrice);
            System.out.println("==============================");
            System.out.println("套装折扣率:"+packageDiscountRate);
            System.out.println("==============================");
            System.out.println("直播价最终评定结果:"+liveFinalEvaluationResult);
            System.out.println("==============================");
            System.out.println("最低价税后收入:"+lowestPostTaxIncome);
            System.out.println("==============================");
            System.out.println("最低价最终评定结果:"+lowestFinalEvaluationResult);
            System.out.println("==============================");
            System.out.println("直播价税后收入:"+liveStreamingRevenueAfterTax);

            // 校验字符串是否为空或空白
            if (ValidationUtils.isAnyBlank(
                    liveFinalEvaluationResult,
                    lowestFinalEvaluationResult)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：字符串字段不能为空");
            }

            // 校验数值是否为 null 或 0
            if (ValidationUtils.isAnyNullOrZero(
                    minPurchasePrice,
                    packageDiscountRate,
                    lowestPostTaxIncome,
                    liveStreamingRevenueAfterTax)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：数值字段必须大于 0");
            }

            if ((minPurchasePrice != null && minPurchasePrice.compareTo(BigDecimal.ZERO) <= 0) ||
                    (packageDiscountRate != null && packageDiscountRate.compareTo(BigDecimal.ZERO) <= 0) ||
                    (lowestPostTaxIncome != null && lowestPostTaxIncome.compareTo(BigDecimal.ZERO) <= 0) ||
                    (liveStreamingRevenueAfterTax != null && liveStreamingRevenueAfterTax.compareTo(BigDecimal.ZERO) <= 0)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：数值字段必须大于 0");
            }
            priceMechanismActivityMapper.insertPriceMechanismActivity(activity);

            if (CollectionUtils.isEmpty(activityDto.getMaterials())) {
                throw new RuntimeException("机制商品不能为空");
            }

            for (PriceMechanismActivityMaterialDto materialDto : activityDto.getMaterials()) {
                if (!validateMaterialBrand(mainEntity.getBrandDictionaryName(), materialDto)) {
                    throw new RuntimeException("机制商品品牌不匹配");
                }

                //获取物料编码
                String materialCode = materialDto.getMaterialCode();
                //根据物料编码和大促等级key查询二手控价信息
                PriceControlRule  priceControlRule = priceControlRuleMapper.selectByCodeAndPromotionLevel(materialCode, promotionLevelKey);
                //a价
                materialDto.setDef1(String.valueOf(priceControlRule.getaPriceControl()));
                //二手控价
                materialDto.setDef2(String.valueOf(priceControlRule.getPromotionPriceControl()));
                //超头单支控价
                materialDto.setDef3(String.valueOf(priceControlRule.getSupeHeadPriceControl()));
                //非超头单支控价
                materialDto.setDef4(String.valueOf(priceControlRule.getNotSupeHeadPriceControl()));
                PriceMechanismActivityMaterial material = createMaterialEntity(materialDto, activity.getId());
                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(material);
            }
        }
        String id = mainEntity.getId();
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(id);
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(id);
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String activityId = priceMechanismActivity.getId();
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(activityId);
            priceMechanismActivity.setMaterials(materials);
        }
        priceMechanismFillingMain.setActivities(priceMechanismActivityList);
        return priceMechanismFillingMain;
    }

    private PriceMechanismFillingMain handleApprovalExpertBroadcast(PriceMechanismFillingRequestDto requestDto,
                                                            PriceMechanismFillingMain mainEntity) {
        //获取大促等级
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        // 计算ROI等业务逻辑
        calculateRoi(requestDto, mainEntity);

        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(mainEntity);

        if (CollectionUtils.isEmpty(requestDto.getActivities())) {
            throw new RuntimeException("机制商品不能为空");
        }

        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            PriceMechanismActivity activity = createActivityEntity(activityDto, mainEntity.getId());
            //顾客最低到手价
            BigDecimal minPurchasePrice = activity.getMinPurchasePrice();
            //套装折扣率
            BigDecimal packageDiscountRate = activity.getPackageDiscountRate();
            //直播价最终评定结果
            String liveFinalEvaluationResult = activity.getLiveFinalEvaluationResult();
            //最低价税后收入
            BigDecimal lowestPostTaxIncome = activity.getLowestPostTaxIncome();
            //最低价最终评定结果
            String lowestFinalEvaluationResult = activity.getLowestFinalEvaluationResult();
            //直播价税后收入
            BigDecimal liveStreamingRevenueAfterTax = activity.getLiveStreamingRevenueAfterTax();
            System.out.println("顾客最低到手价:"+minPurchasePrice);
            System.out.println("==============================");
            System.out.println("套装折扣率:"+packageDiscountRate);
            System.out.println("==============================");
            System.out.println("直播价最终评定结果:"+liveFinalEvaluationResult);
            System.out.println("==============================");
            System.out.println("最低价税后收入:"+lowestPostTaxIncome);
            System.out.println("==============================");
            System.out.println("最低价最终评定结果:"+lowestFinalEvaluationResult);
            System.out.println("==============================");
            System.out.println("直播价税后收入:"+liveStreamingRevenueAfterTax);

            // 校验字符串是否为空或空白
            if (ValidationUtils.isAnyBlank(
                    liveFinalEvaluationResult,
                    lowestFinalEvaluationResult)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：字符串字段不能为空");
            }

            // 校验数值是否为 null 或 0
            if (ValidationUtils.isAnyNullOrZero(
                    minPurchasePrice,
                    packageDiscountRate,
                    lowestPostTaxIncome,
                    liveStreamingRevenueAfterTax)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：数值字段必须大于 0");
            }

            if ((minPurchasePrice != null && minPurchasePrice.compareTo(BigDecimal.ZERO) <= 0) ||
                    (packageDiscountRate != null && packageDiscountRate.compareTo(BigDecimal.ZERO) <= 0) ||
                    (lowestPostTaxIncome != null && lowestPostTaxIncome.compareTo(BigDecimal.ZERO) <= 0) ||
                    (liveStreamingRevenueAfterTax != null && liveStreamingRevenueAfterTax.compareTo(BigDecimal.ZERO) <= 0)) {
                throw new RuntimeException("请检查机制数据，存在不合理数据：数值字段必须大于 0");
            }
            priceMechanismActivityMapper.insertPriceMechanismActivity(activity);
            if (CollectionUtils.isEmpty(activityDto.getMaterials())) {
                throw new RuntimeException("机制商品不能为空");
            }

            for (PriceMechanismActivityMaterialDto materialDto : activityDto.getMaterials()) {
                if (!validateMaterialBrand(mainEntity.getBrandDictionaryName(), materialDto)) {
                    throw new RuntimeException("机制商品品牌不匹配");
                }
                //获取物料编码
                String materialCode = materialDto.getMaterialCode();
                //根据物料编码和大促等级key查询二手控价信息
                PriceControlRule  priceControlRule = priceControlRuleMapper.selectByCodeAndPromotionLevel(materialCode, promotionLevelKey);
                //a价
                materialDto.setDef1(String.valueOf(priceControlRule.getaPriceControl()));
                //二手控价
                materialDto.setDef2(String.valueOf(priceControlRule.getPromotionPriceControl()));
                //超头单支控价
                materialDto.setDef3(String.valueOf(priceControlRule.getSupeHeadPriceControl()));
                //非超头单支控价
                materialDto.setDef4(String.valueOf(priceControlRule.getNotSupeHeadPriceControl()));
                PriceMechanismActivityMaterial material = createMaterialEntity(materialDto, activity.getId());
                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(material);
            }
        }
        String id = mainEntity.getId();
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(id);
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String activityId = priceMechanismActivity.getId();
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(activityId);
            priceMechanismActivity.setMaterials(materials);
        }
        mainEntity.setActivities(priceMechanismActivityList);
        return mainEntity;
    }

    /**
     * 更新机制数据
     * @param priceMechanismFillingRequestDto
     * @return
     */
//    @Override
//    public int updateMechanismData(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
//        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
//        BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
//        int i = priceMechanismFillingMainMapper.updatePriceMechanismFillingMain(priceMechanismFillingMain);
//
//        List<PriceMechanismActivityDto> activities = priceMechanismFillingRequestDto.getActivities();
//        for (PriceMechanismActivityDto activityDto : activities) {
//            PriceMechanismActivity priceMechanismActivity = new PriceMechanismActivity();
//            BeanUtils.copyProperties(activityDto, priceMechanismActivity);
//            String id = priceMechanismActivity.getId();
//            priceMechanismActivityMaterialMapper.deletePriceMechanismActivityMaterialByForeignKey(id);
//            priceMechanismActivityMapper.deletePriceMechanismActivityByMechanismId(priceMechanismFillingMain.getId());
//            priceMechanismActivityMapper.insertPriceMechanismActivity(priceMechanismActivity);
//            List<PriceMechanismActivityMaterialDto> materials = activityDto.getMaterials();
//            for (PriceMechanismActivityMaterialDto materialDto : materials) {
//                PriceMechanismActivityMaterial priceMechanismActivityMaterial = new PriceMechanismActivityMaterial();
//                BeanUtils.copyProperties(materialDto, priceMechanismActivityMaterial);
//                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(priceMechanismActivityMaterial);
//            }
//        }
//        return i;
//    }

    @Override
    public int updateMechanismData(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        String promotionLevelKey = priceMechanismFillingRequestDto.getPromotionLevelKey();
        // 1. 更新机制主数据
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
        BigDecimal commissionRate = priceMechanismFillingMain.getCommissionRate();
        BigDecimal commissionRateDecimal = commissionRate.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        priceMechanismFillingMain.setCommissionRate(commissionRateDecimal);
        int mainUpdateResult = priceMechanismFillingMainMapper.updatePriceMechanismFillingMain(priceMechanismFillingMain);

        // 2. 根据机制主 ID 删除活动数据
        // 在删除活动数据之前，先删除关联的活动商品数据
        List<PriceMechanismActivity> existingActivities = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(priceMechanismFillingMain.getId());
        if (existingActivities != null && !existingActivities.isEmpty()) {
            for (PriceMechanismActivity activity : existingActivities) {
                // 3. 根据机制活动 ID 删除活动商品数据
                priceMechanismActivityMaterialMapper.deletePriceMechanismActivityMaterialByForeignKey(activity.getId());
            }
            // 删除活动数据
            priceMechanismActivityMapper.deletePriceMechanismActivityByMechanismId(priceMechanismFillingMain.getId());
        }

        // 4. 将新传入的活动数据插入到机制活动表
        List<PriceMechanismActivityDto> activities = priceMechanismFillingRequestDto.getActivities();
        if (activities != null && !activities.isEmpty()) {
            for (PriceMechanismActivityDto activityDto : activities) {
                PriceMechanismActivity priceMechanismActivity = new PriceMechanismActivity();
                BeanUtils.copyProperties(activityDto, priceMechanismActivity);

                StringBuilder sb = new StringBuilder();
                // 跨店满
                BigDecimal activityCrossStoreFull = priceMechanismActivity.getActivityCrossStoreFull();
                BigDecimal activityCrossStoreReduction = priceMechanismActivity.getActivityCrossStoreReduction();
                if (activityCrossStoreFull != null && activityCrossStoreReduction != null &&
                        activityCrossStoreFull.compareTo(BigDecimal.ZERO) != 0 &&
                        activityCrossStoreReduction.compareTo(BigDecimal.ZERO) != 0) {
                    sb.append("【跨店满减】:满").append(activityCrossStoreFull).append("减").append(activityCrossStoreReduction).append(" ");
                }

                // 优惠券
                BigDecimal activityCoupon = priceMechanismActivity.getActivityCoupon();
                if (activityCoupon != null && activityCoupon.compareTo(BigDecimal.ZERO) != 0) {
                    sb.append("【优惠券】：").append(activityCoupon).append("元 ");
                }

                // 红包
                BigDecimal activityRedEnvelope = priceMechanismActivity.getActivityRedEnvelope();
                if (activityRedEnvelope != null && activityRedEnvelope.compareTo(BigDecimal.ZERO) != 0) {
                    sb.append("【红包】：").append(activityRedEnvelope).append("元 ");
                }

                // 充值购物金
                BigDecimal activityShoppingGoldRecharge = priceMechanismActivity.getActivityShoppingGoldRecharge();
                BigDecimal activityShoppingGoldEarned = priceMechanismActivity.getActivityShoppingGoldEarned();
                if (activityShoppingGoldRecharge != null && activityShoppingGoldEarned != null &&
                        activityShoppingGoldRecharge.compareTo(BigDecimal.ZERO) != 0 &&
                        activityShoppingGoldEarned.compareTo(BigDecimal.ZERO) != 0) {
                    sb.append("【购物金】充").append(activityShoppingGoldRecharge).append("得").append(activityShoppingGoldEarned).append(" ");
                }

                // 是否为88VIP（0是88vip,1不是88vip），88vip在之前价格基础上再打95折
                Integer has88vip = priceMechanismActivity.getHas88vip();
                if (has88vip != null && has88vip == 0) {
                    sb.append("【88VIP】:95.00折 ");
                }
                priceMechanismActivity.setActivityDetails(sb.toString());
                priceMechanismActivity.setMechanismId(priceMechanismFillingMain.getId());
                priceMechanismActivityMapper.insertPriceMechanismActivity(priceMechanismActivity);

                // 5. 将新传入的活动商品数据插入到机制活动商品表
                List<PriceMechanismActivityMaterialDto> materials = activityDto.getMaterials();
                if (materials != null && !materials.isEmpty()) {
                    for (PriceMechanismActivityMaterialDto materialDto : materials) {
                        PriceMechanismActivityMaterial priceMechanismActivityMaterial = new PriceMechanismActivityMaterial();
                        BeanUtils.copyProperties(materialDto, priceMechanismActivityMaterial);

                        //获取物料编码
                        String materialCode = materialDto.getMaterialCode();
                        //根据物料编码和大促等级key查询二手控价信息
                        PriceControlRule  priceControlRule = priceControlRuleMapper.selectByCodeAndPromotionLevel(materialCode, promotionLevelKey);
                        //a价
                        priceMechanismActivityMaterial.setDef1(String.valueOf(priceControlRule.getaPriceControl()));
                        //二手控价
                        priceMechanismActivityMaterial.setDef2(String.valueOf(priceControlRule.getPromotionPriceControl()));
                        //超头单支控价
                        priceMechanismActivityMaterial.setDef3(String.valueOf(priceControlRule.getSupeHeadPriceControl()));
                        //非超头单支控价
                        priceMechanismActivityMaterial.setDef4(String.valueOf(priceControlRule.getNotSupeHeadPriceControl()));
                        priceMechanismActivityMaterial.setActivityId(priceMechanismActivity.getId());
                        priceMechanismActivityMaterial.setId(UUID.randomUUID().toString().replace("-", ""));
                        priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(priceMechanismActivityMaterial);
                    }
                }
            }
        }

        return mainUpdateResult;
    }


    @Override
    public int updateApprovalStatus(PriceMechanismFillingMain priceMechanismFillingMain) {
        int i = priceMechanismFillingMainMapper.updatePriceMechanismStatus(priceMechanismFillingMain);
        return i;
    }
}
