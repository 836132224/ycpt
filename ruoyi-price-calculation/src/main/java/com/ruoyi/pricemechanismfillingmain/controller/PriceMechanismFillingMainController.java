package com.ruoyi.pricemechanismfillingmain.controller;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.MechanismExportDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityMaterialDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityMaterialService;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import com.ruoyi.untils.SequenceGenerator;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/system/pricemechanismfillingmain")
@Slf4j
public class PriceMechanismFillingMainController extends BaseController {

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;

    @Autowired
    private IPriceMechanismActivityService priceMechanismActivityService;

    @Autowired
    private IPriceMechanismActivityMaterialService priceMechanismActivityMaterialService;

    @Autowired
    private FeishuApprovalService feishuApprovalService;


    @Autowired
    private SequenceGenerator sequenceGenerator;


    // 最大暂存数量常量
    private static final int MAX_TEMP_SAVE_COUNT = 3;


    @PostMapping("/calGross")
    @Anonymous
    public AjaxResult calGross() {
        int result = priceMechanismFillingMainService.calGross();
        return AjaxResult.success("计算成功");
    }


    /**
     * 获取用户详情信息
     *
     * @return 用户详情信息
     */
    @GetMapping("/getUserDetail")
    public AjaxResult getUserDetail() {
        Map<String, Object> userDetail = priceMechanismFillingMainService.getUserDetail();
        return AjaxResult.success(userDetail);
    }

    @GetMapping("/getInstanceDetail")
    @Anonymous
    public AjaxResult getInstanceDetail(String instanceCode) {
        JSONObject jsonObject = feishuApprovalService.searchApprovalInstances(instanceCode);
        String endTime = jsonObject.getJSONObject("data").getString("end_time");
        String finalTime = DateUtils.formatTimestamp(Long.parseLong(endTime));
        log.info("审批结束时间{}", finalTime);
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        priceMechanismFillingMain.setApprovalProcessId(instanceCode);
        priceMechanismFillingMain.setDef2(finalTime);
        priceMechanismFillingMainService.updateEndTimeByInstanceId(priceMechanismFillingMain);
        return AjaxResult.success(jsonObject);
    }

    /**
     * 根据名称和直播名称查询价格机制填报信息
     *
     * @param expertName 名称
     * @param liveName   直播名称
     * @return 价格机制填报信息列表
     */
    @GetMapping("/getExpertNameAndLiveName")
    public AjaxResult getExpertNameAndLiveName(String expertName, String liveName) {
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.getExpertNameAndLiveName(expertName, liveName);
        return AjaxResult.success(list);
    }


    /**
     * 查询价格机制填报主列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismFillingMain priceMechanismFillingMain) {
        //获取当前用户的userId
        startPage();
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        return getDataTable(list);
    }

    /**
     * 导出价格机制填报主列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:export')")
    @Log(title = "价格机制填报主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceMechanismFillingMain priceMechanismFillingMain) {
        List<MechanismExportDto> list = priceMechanismFillingMainService.selectPriceMechanismFillingMain(priceMechanismFillingMain);
        ExcelUtil<MechanismExportDto> util = new ExcelUtil<>(MechanismExportDto.class);
        util.exportExcel(response, list, "价格机制填报主数据");
    }

    /**
     * 获取价格机制填报主详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(priceMechanismFillingMainService.selectPriceMechanismFillingMainById(id));
    }

    /**
     * 生成新的价格机制ID
     *
     * @return 包含新ID的价格机制请求DTO
     */
    @GetMapping("/getId")
    public AjaxResult getId() {
        PriceMechanismFillingRequestDto priceMechanismFillingDto = new PriceMechanismFillingRequestDto();
        priceMechanismFillingDto.setId(sequenceGenerator.getNextSequenceId());
        return AjaxResult.success(priceMechanismFillingDto);
    }

    @GetMapping("/getMaxId")
    @Anonymous
    public AjaxResult getMaxId() {
        Integer maxId = priceMechanismActivityService.selectMaxIdToday();
        int result = (maxId != null) ? maxId : 0;
        return AjaxResult.success(result);
    }

    /**
     * 生成不带横线的UUID
     *
     * @return 生成的UUID字符串
     */
    private String generateUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }


    /**
     * 新增价格机制填报
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:add')")
    @Log(title = "价格机制填报主", businessType = BusinessType.INSERT)
    @PostMapping
    @RepeatSubmit(interval = 3000, message = "请求过于频繁,请勿重复提交")
    public AjaxResult add(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) throws ParseException, JsonProcessingException {
        // 数据校验
        checkRules(priceMechanismFillingRequestDto);
        List<PriceMechanismActivity> priceMechanismActivities = priceMechanismActivityService.calculatePriceMechanismActivity(priceMechanismFillingRequestDto);
        List<PriceMechanismActivityDto> activities = priceMechanismFillingRequestDto.getActivities();
        // 基于ID匹配的复制方式
        Map<String, PriceMechanismActivity> activityMap = priceMechanismActivities.stream()
                .collect(Collectors.toMap(PriceMechanismActivity::getId, activity -> activity));

        for (PriceMechanismActivityDto target : activities) {
            PriceMechanismActivity source = activityMap.get(target.getId());
            if (source != null) {
                target.setDef1(source.getDef1());
                target.setDef2(source.getDef2());
                target.setDef4(source.getDef4());
                target.setDef5(source.getDef5());
            }
        }
        priceMechanismFillingRequestDto.setActivities(activities);
        // 根据ID判断是更新还是新增
        if (isUpdateOperation(priceMechanismFillingRequestDto)) {
            return handleUpdateOperation(priceMechanismFillingRequestDto);
        } else {
            return handleAddOperation(priceMechanismFillingRequestDto);
        }
    }

    /**
     * 判断是否为更新操作
     *
     * @param dto 价格机制请求DTO
     * @return 是否为更新操作
     */
    private boolean isUpdateOperation(PriceMechanismFillingRequestDto dto) {
        return Objects.nonNull(dto.getId());
    }

    /**
     * 处理更新操作
     *
     * @param dto 价格机制请求DTO
     * @return 操作结果
     */
    private AjaxResult handleUpdateOperation(PriceMechanismFillingRequestDto dto) {
        int result = priceMechanismFillingMainService.updateMechanismData(dto);
        return result > 0
                ? AjaxResult.success("填报数据更新成功")
                : AjaxResult.error("填报数据更新失败,请联系技术人员处理");
    }

    /**
     * 处理新增操作
     *
     * @param dto 价格机制请求DTO
     * @return 操作结果
     */
    private AjaxResult handleAddOperation(PriceMechanismFillingRequestDto dto) throws JsonProcessingException {
        // 校验填报类型
        if (Objects.isNull(dto.getMechanismType())) {
            return AjaxResult.error("填报类型不能为空");
        }
        // 校验暂存数量
        if (hasReachedMaxTempSaveCount()) {
            return AjaxResult.error("您的填报暂存数量已经达到三次,请提交审批通过后重新填报");
        }
        // 执行新增操作
        PriceMechanismFillingMain result = priceMechanismFillingMainService.insertPriceMechanism(dto);
        return AjaxResult.success("填报数据暂存成功", result);
    }

    /**
     * 检查是否已达到最大暂存数量
     *
     * @return 是否已达到最大暂存数量
     */
    private boolean hasReachedMaxTempSaveCount() {
        PriceMechanismFillingMain query = new PriceMechanismFillingMain();
        query.setUserId(SecurityUtils.getUserId());
        query.setMechanismStatus(0); // 0表示暂存状态
        List<PriceMechanismFillingMain> tempSaves = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(query);
        return (tempSaves.size() >= MAX_TEMP_SAVE_COUNT && !SecurityUtils.isAdmin(SecurityUtils.getUserId()));
    }


    /**
     * 修改价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:edit')")
    @Log(title = "价格机制填报主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismFillingMain priceMechanismFillingMain) {
        return toAjax(priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain));
    }

    /**
     * 根据机制id更新机制填报数据
     */
    @PutMapping("/updateMechanismData")
    public AjaxResult updateMechanismData(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        // 数据校验
        checkRules(priceMechanismFillingRequestDto);

        // 执行更新操作
        return handleUpdateOperation(priceMechanismFillingRequestDto);
    }

    /**
     * 删除价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:remove')")
    @Log(title = "价格机制填报主", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(priceMechanismFillingMainService.deletePriceMechanismFillingMainByIds(ids));
    }

    /**
     * 获取详情数据
     * @param mechanismId
     * @return
     */
    /**
     * 根据机制ID获取详情数据
     *
     * @param mechanismId 机制ID
     * @return 价格机制填报详情
     */
    @GetMapping("/getDetailData")
    public AjaxResult getDetailData(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDetailData(mechanismId);
        return AjaxResult.success(priceMechanismFillingMain);
    }

    /**
     * 获取不包含ID的详情数据
     *
     * @param mechanismId 机制ID
     * @return 不包含ID的价格机制填报详情
     */
    @GetMapping("/getDataNoId")
    public AjaxResult getDataNoId(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDataNoId(mechanismId);
        return AjaxResult.success(priceMechanismFillingMain);
    }


    /**
     * 复制价格机制
     *
     * @param priceMechanismFillingRequestDto 价格机制请求DTO
     * @return 复制后的价格机制
     */
    @PostMapping("/copyMechanism")
    public AjaxResult copyMechanism(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        String mechanismId = priceMechanismFillingRequestDto.getId();
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDetailData(mechanismId);

        // 生成新ID并保存主表
        String newId = generateUUID();
        priceMechanismFillingMain.setId(newId);
        priceMechanismFillingMainService.insertPriceMechanismFillingMain(priceMechanismFillingMain);

        // 批量处理活动和物料
        batchCopyActivitiesAndMaterials(priceMechanismFillingMain.getActivities(), newId);

        return AjaxResult.success(priceMechanismFillingMain);
    }

    /**
     * 批量复制活动和物料
     *
     * @param activities     活动列表
     * @param newMechanismId 新机制ID
     */
    private void batchCopyActivitiesAndMaterials(List<PriceMechanismActivity> activities, String newMechanismId) {
        for (PriceMechanismActivity activity : activities) {
            // 生成新活动ID
            String acitvityId = sequenceGenerator.getNextSequenceId();
            activity.setId(acitvityId);
            activity.setMechanismId(newMechanismId);
            priceMechanismActivityService.insertPriceMechanismActivity(activity);

            // 批量处理物料
            batchCopyMaterials(activity.getMaterials(), acitvityId);
        }
    }

    /**
     * 批量复制物料
     *
     * @param materials     物料列表
     * @param newActivityId 新活动ID
     */
    private void batchCopyMaterials(List<PriceMechanismActivityMaterial> materials, String newActivityId) {
        for (PriceMechanismActivityMaterial material : materials) {
            material.setId(generateUUID());
            material.setActivityId(newActivityId);
            priceMechanismActivityMaterialService.add(material);
        }
    }


    // 产品形态常量
    private static final String PRODUCT_TYPE_SINGLE = "1"; // 单品机制
    private static final String PRODUCT_TYPE_SET = "2";    // 套组机制
    private static final String PRODUCT_TYPE_FLASH_SALE = "3"; // 秒杀品机制

    // 物料属性常量
    private static final String MATERIAL_PROPERTY_MAIN = "0"; // 主品
    private static final String MATERIAL_PROPERTY_GIFT = "1"; // 赠品

    /**
     * 校验价格机制规则
     *
     * @param priceMechanismFillingRequestDto 价格机制请求DTO
     * @throws RuntimeException 校验不通过时抛出异常
     */
    private void checkRules(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        List<PriceMechanismActivityDto> activities = priceMechanismFillingRequestDto.getActivities();
        for (PriceMechanismActivityDto activityDto : activities) {
            validateProductType(activityDto);
        }
    }

    /**
     * 校验产品形态规则
     *
     * @param activityDto 活动DTO
     * @throws RuntimeException 校验不通过时抛出异常
     */
    private void validateProductType(PriceMechanismActivityDto activityDto) {
        String productType = activityDto.getDef3();
        if (StringUtils.isEmpty(productType)) {
            throw new RuntimeException("产品形态不能为空");
        }

        List<PriceMechanismActivityMaterialDto> materials = activityDto.getMaterials();
        int mainProductCount = countMaterialByProperty(materials, MATERIAL_PROPERTY_MAIN);
        boolean hasGiftProduct = hasMaterialWithProperty(materials, MATERIAL_PROPERTY_GIFT);

        switch (productType) {
            case PRODUCT_TYPE_SINGLE:
                validateSingleProduct(mainProductCount);
                break;
            case PRODUCT_TYPE_SET:
                validateSetProduct(mainProductCount);
                break;
            case PRODUCT_TYPE_FLASH_SALE:
                validateFlashSaleProduct(hasGiftProduct);
                break;
            default:
                throw new RuntimeException("产品形态不合法");
        }
    }

    /**
     * 校验单品机制规则
     *
     * @param mainProductCount 主品数量
     * @throws RuntimeException 校验不通过时抛出异常
     */
    private void validateSingleProduct(int mainProductCount) {
        if (mainProductCount > 1) {
            throw new RuntimeException("单品机制中，货品属性为主品的条目数不能大于 1");
        }
    }

    /**
     * 校验套组机制规则
     *
     * @param mainProductCount 主品数量
     * @throws RuntimeException 校验不通过时抛出异常
     */
    private void validateSetProduct(int mainProductCount) {
        if (mainProductCount <= 1) {
            throw new RuntimeException("套组机制中，货品属性为主品的条目数必须大于 1");
        }
    }

    /**
     * 校验秒杀品机制规则
     *
     * @param hasGiftProduct 是否包含赠品
     * @throws RuntimeException 校验不通过时抛出异常
     */
    private void validateFlashSaleProduct(boolean hasGiftProduct) {
        if (hasGiftProduct) {
            throw new RuntimeException("秒杀品机制中，不能包含货品属性为赠品的商品");
        }
    }

    /**
     * 统计指定属性的物料数量
     *
     * @param materials 物料列表
     * @param property  物料属性
     * @return 数量
     */
    private int countMaterialByProperty(List<PriceMechanismActivityMaterialDto> materials, String property) {
        return (int) materials.stream()
                .filter(m -> property.equals(m.getMaterialPropertiesKey()))
                .count();
    }

    /**
     * 判断是否存在指定属性的物料
     *
     * @param materials 物料列表
     * @param property  物料属性
     * @return 是否存在
     */
    private boolean hasMaterialWithProperty(List<PriceMechanismActivityMaterialDto> materials, String property) {
        return materials.stream()
                .anyMatch(m -> property.equals(m.getMaterialPropertiesKey()));
    }


}
