package com.ruoyi.pricemechanismfillingmain.service.impl;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityMaterialDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysRoleService;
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
        // 获取当前登录用户信息
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long userId = loginUser.getUserId();
        Long deptId = loginUser.getDeptId();

        System.out.println("当前用户ID: " + userId);
        System.out.println("当前部门ID: " + deptId);

        // 获取用户角色列表（使用Spring工具类获取代理对象，避免自调用问题）
        List<String> roles = sysRoleService.selectRoleKeysByUserId(userId);
//        List<String> roles = SpringUtils.getAopProxy(this).getUserRoles(userId);
        System.out.println("角色信息: " + roles);

        if(roles.contains("allDataManage") || userId == 1L){
            List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
            for (PriceMechanismFillingMain mechanismFillingMain : priceMechanismFillingMains) {
                BigDecimal commissionRate = mechanismFillingMain.getCommissionRate();
                if (commissionRate != null) {
                    BigDecimal commissionRatePercentage = commissionRate.multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);
                    mechanismFillingMain.setCommissionRate(commissionRatePercentage);
                }
            }
            return priceMechanismFillingMains;
        }
        // 判断是否为部门管理员（根据你的实际角色标识调整）
        boolean isDeptAdmin = roles.contains("datamanager") || roles.contains("admin");

        // 创建新的查询对象，避免修改原始参数
        PriceMechanismFillingMain queryParams = new PriceMechanismFillingMain();
        BeanUtils.copyProperties(priceMechanismFillingMain, queryParams);

        // 添加数据权限过滤条件
        if (!isDeptAdmin) {
            // 普通用户只能查看自己的数据
            queryParams.setUserId(userId); // 假设使用create_by字段记录创建人
        } else {
            // 部门管理员可以查看本部门及下级部门数据
            List<Long> subDeptIds = getSubDepartmentIds(deptId);
            queryParams.setDeptIds(subDeptIds);
        }

        List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(queryParams);
        for (PriceMechanismFillingMain mechanismFillingMain : priceMechanismFillingMains) {
            BigDecimal commissionRate = mechanismFillingMain.getCommissionRate();
            if (commissionRate != null) {
                BigDecimal commissionRatePercentage = commissionRate.multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);
                mechanismFillingMain.setCommissionRate(commissionRatePercentage);
            }
        }
        return priceMechanismFillingMains;
    }

    // 获取用户角色列表方法
    public List<String> getUserRoles(Long userId) {
        return sysRoleService.selectRoleKeysByUserId(userId);
    }

    // 获取部门及其所有子部门ID
    private List<Long> getSubDepartmentIds(Long deptId) {
        // 使用若依的部门服务查询子部门
        SysDept dept = new SysDept();
        dept.setDeptId(deptId);
        List<SysDept> depts = deptService.selectDeptList(dept);

        // 构建部门ID列表（包含自身）
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);

        // 递归查找所有子部门
        findChildDepts(deptId, depts, deptIds);

        return deptIds;
    }

    // 递归查找子部门
    private void findChildDepts(Long parentId, List<SysDept> allDepts, List<Long> result) {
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
        List<PriceMechanismActivity> activities = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mainId);
        for (PriceMechanismActivity activity : activities) {
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(activity.getId());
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
            Long userId = SecurityUtils.getUserId();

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
        // 计算ROI等业务逻辑
        calculateRoi(requestDto, mainEntity);

        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(mainEntity);

        if (CollectionUtils.isEmpty(requestDto.getActivities())) {
            throw new RuntimeException("机制商品不能为空");
        }

        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            PriceMechanismActivity activity = createActivityEntity(activityDto, mainEntity.getId());
            activity.setActivityShoppingGoldRecharge(null); // 特殊处理
            priceMechanismActivityMapper.insertPriceMechanismActivity(activity);

            if (CollectionUtils.isEmpty(activityDto.getMaterials())) {
                throw new RuntimeException("机制商品不能为空");
            }

            for (PriceMechanismActivityMaterialDto materialDto : activityDto.getMaterials()) {
                if (!validateMaterialBrand(mainEntity.getBrandDictionaryName(), materialDto)) {
                    throw new RuntimeException("机制商品品牌不匹配");
                }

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

    private PriceMechanismFillingMain createMainEntity(PriceMechanismFillingRequestDto dto, Long userId) {
        PriceMechanismFillingMain main = new PriceMechanismFillingMain();
        BeanUtils.copyProperties(dto, main);
        main.setId(UUID.randomUUID().toString().replace("-", ""));
        main.setUserId(userId);
        main.setCreateBy(SecurityUtils.getUsername());
        main.setCreateTime(new Date());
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
        activity.setId(UUID.randomUUID().toString().replace("-", ""));
        activity.setMechanismId(mechanismId);
        activity.setCreateBy(SecurityUtils.getUsername());
        activity.setCreateTime(new Date());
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

        priceMechanismFillingMain.setId("");
        priceMechanismFillingMain.setMechanismStatus(2);
        priceMechanismFillingMain.setApprovalResult("未发起");
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        List<PriceMechanismActivity> list = new ArrayList<>();
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String id = priceMechanismActivity.getId();
            String newId = UUID.randomUUID().toString().replace("-", "");
            priceMechanismActivity.setId(newId);
            priceMechanismActivity.setMechanismId("");
            List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
            List<PriceMechanismActivityMaterial> newMaterials = new ArrayList<>();
            for (PriceMechanismActivityMaterial material : materials) {
                material.setId(UUID.randomUUID().toString().replace("-", ""));
                material.setActivityId(newId);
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
       return priceMechanismFillingMainMapper.getExpertNameAndLiveName(expertName, liveName);
    }

    @Override
    public Map<String, Object> getUserDetail() {
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        Map<String, Object> map = new HashMap<>();
        Long userId = SecurityUtils.getUserId();
        priceMechanismFillingMain.setUserId(userId);
        //获取用户机制总数
        int total = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        priceMechanismFillingMain.setMechanismType(0);
        //获取达播个数
        int DbCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取自播个数
        priceMechanismFillingMain.setMechanismType(1);
        int ZbCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取已通过个数
        priceMechanismFillingMain.setMechanismStatus(3);
        int passCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取未通过个数
        priceMechanismFillingMain.setMechanismStatus(4);
        int noPassCount = priceMechanismFillingMainMapper.totalByUserId(priceMechanismFillingMain);
        //获取未提交审批个数
        priceMechanismFillingMain.setMechanismStatus(4);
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
        // 1. 更新机制主数据
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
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
                priceMechanismActivity.setMechanismId(priceMechanismFillingMain.getId());
                priceMechanismActivityMapper.insertPriceMechanismActivity(priceMechanismActivity);

                // 5. 将新传入的活动商品数据插入到机制活动商品表
                List<PriceMechanismActivityMaterialDto> materials = activityDto.getMaterials();
                if (materials != null && !materials.isEmpty()) {
                    for (PriceMechanismActivityMaterialDto materialDto : materials) {
                        PriceMechanismActivityMaterial priceMechanismActivityMaterial = new PriceMechanismActivityMaterial();
                        BeanUtils.copyProperties(materialDto, priceMechanismActivityMaterial);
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
    public int updateApprovalStatus(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        //更新审批状态为审批中
        priceMechanismFillingRequestDto.setMechanismStatus(2);
        priceMechanismFillingRequestDto.setApprovalResult("进行中");
        int i = priceMechanismFillingMainMapper.updateApprovalStatus(priceMechanismFillingRequestDto);
        return i;
    }
}
