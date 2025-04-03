package com.ruoyi.pricemechanismfillingmain.service.impl;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityMaterialDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class PriceMechanismFillingMainServiceImpl implements IPriceMechanismFillingMainService {

    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @Autowired
    private PriceMechanismActivityMaterialMapper priceMechanismActivityMaterialMapper;

    /**
     * 查询价格机制填报主列表
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 价格机制填报主集合
     */
    @Override
    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain) {
        return priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
    }

    /**
     * 查询价格机制填报主
     *
     * @param id 价格机制填报主ID
     * @return 价格机制填报主
     */
    @Override
    public PriceMechanismFillingMain selectPriceMechanismFillingMainById(String id) {
        return priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(id);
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

    @Override
    public int insertPriceMechanism(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
//        Long userId = SecurityUtils.getUserId();
        Long userId = 1L;
        //机制主表数据填充
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        priceMechanismFillingMain.setId(UUID.randomUUID().toString().replace("-",""));
//        priceMechanismFillingMain.setUserName(SecurityUtils.getUsername());
        //填报人id
        priceMechanismFillingMain.setUserId(userId);
        BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
        //坑产预估
        BigDecimal pitProductionEstimation = priceMechanismFillingRequestDto.getPitProductionEstimation();
        //佣金比例
        BigDecimal commissionRate = priceMechanismFillingRequestDto.getCommissionRate();

        // 将佣金比例从整数转换为百分数（小数形式）
        BigDecimal commissionRateDecimal = commissionRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        priceMechanismFillingMain.setCommissionRate(commissionRateDecimal);
        // 坑位费
        BigDecimal pitFee = priceMechanismFillingRequestDto.getPitFee();
        BigDecimal dtoRoi = priceMechanismFillingRequestDto.getRoi();

        // 计算 ROI
        if (pitProductionEstimation != null && commissionRateDecimal != null && pitFee != null) {
            BigDecimal commissionAmount = pitProductionEstimation.multiply(commissionRate.divide(BigDecimal.valueOf(100)));
            BigDecimal denominator = pitFee.add(commissionAmount);
            if (denominator.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal roi = pitProductionEstimation.divide(denominator, 2, RoundingMode.HALF_UP);
                // 比较计算的ROI和从前端获取的ROI
                if (roi.compareTo(dtoRoi) == 0) {
                    priceMechanismFillingMain.setRoi(roi);
                } else {
                    return -1;
                }
            } else {
                priceMechanismFillingMain.setRoi(BigDecimal.ZERO);
            }
        } else {
            priceMechanismFillingMain.setRoi(BigDecimal.ZERO);
        }
        priceMechanismFillingMain.setPlatformType("platform_options");
        priceMechanismFillingMain.setPromotionLevelValue("promotion_level");
        priceMechanismFillingMain.setExpertLevelType("expert_level");
        priceMechanismFillingMain.setCooperationFrequencyType("cooperation_frequency");
        priceMechanismFillingMain.setDiscountMethodsType("discount_methods");
        priceMechanismFillingMain.setBrandDictionaryType("brand_choice");
        priceMechanismFillingMain.setApprovalProcessId("0");
        priceMechanismFillingMain.setMechanismStatus(0);
        priceMechanismFillingMain.setCreateTime(new Date());
        priceMechanismFillingMain.setApprovalCreationTime(new Date());
//        priceMechanismFillingMain.setCreateBy(SecurityUtils.getUsername());
        priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(priceMechanismFillingMain);
        // 机制活动数据填充
        List<PriceMechanismActivityDto> activities = priceMechanismFillingRequestDto.getActivities();
        if (activities != null) {
            for (PriceMechanismActivityDto activityDto : activities) {
                PriceMechanismActivity priceMechanismActivity = new PriceMechanismActivity();
                BeanUtils.copyProperties(activityDto, priceMechanismActivity);
                priceMechanismActivity.setMechanismId(priceMechanismFillingMain.getId());
                priceMechanismActivity.setCreateTime(new Date());
                priceMechanismActivity.setMechanismId(priceMechanismFillingMain.getId());
//                priceMechanismActivity.setCreateBy(SecurityUtils.getUsername());
                priceMechanismActivity.setId(UUID.randomUUID().toString().replace("-",""));
                priceMechanismActivity.setMechanismId(priceMechanismFillingMain.getId());
                priceMechanismActivityMapper.insertPriceMechanismActivity(priceMechanismActivity);


                // 机制活动商品数据填充
                List<PriceMechanismActivityMaterialDto> materials = activityDto.getMaterials();
                if (materials != null) {
                    for (PriceMechanismActivityMaterialDto materialDto : materials) {
                        //获取活动主表品牌key
                        String brandDictionaryName = priceMechanismFillingMain.getBrandDictionaryName();
                        PriceMechanismActivityMaterial priceMechanismActivityMaterial = new PriceMechanismActivityMaterial();
                        BeanUtils.copyProperties(materialDto, priceMechanismActivityMaterial);
                        priceMechanismActivityMaterial.setActivityId(priceMechanismActivity.getId());
                        priceMechanismActivityMaterial.setCreateTime(new Date());
                        priceMechanismActivityMaterial.setId(UUID.randomUUID().toString().replace("-",""));
                        priceMechanismActivityMaterial.setActivityId(priceMechanismActivity.getId());
//                        priceMechanismActivityMaterial.setCreateBy(SecurityUtils.getUsername());


                        //获取物料属性key
                        String materialPropertiesKey = materialDto.getMaterialPropertiesKey();
                        if(materialPropertiesKey.equals("0") || materialPropertiesKey.equals("2")){
                            if(brandDictionaryName.equals(materialDto.getMaterialBrand())){
                                priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(priceMechanismActivityMaterial);
                            }else {
                                return -2;
                            }
                        } else{
                            priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(priceMechanismActivityMaterial);
                        }
                    }
                }
            }
        }
        return 1;
    }
}
