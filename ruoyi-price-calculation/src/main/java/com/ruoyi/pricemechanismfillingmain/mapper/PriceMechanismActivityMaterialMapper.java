package com.ruoyi.pricemechanismfillingmain.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.MechanismExportDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface PriceMechanismActivityMaterialMapper  {
    /**
     * 查询机制活动商品列表
     *
     * @param priceMechanismActivityMaterial 机制活动商品
     * @return 机制活动商品集合
     */
    public List<PriceMechanismActivityMaterial> selectPriceMechanismActivityMaterialList(PriceMechanismActivityMaterial priceMechanismActivityMaterial);

    /**
     * 查询机制活动商品
     *
     * @param id 机制活动商品ID
     * @return 机制活动商品
     */
    public PriceMechanismActivityMaterial selectPriceMechanismActivityMaterialById(Long id);

    /**
     * 新增机制活动商品
     *
     * @param priceMechanismActivityMaterial 机制活动商品
     * @return 结果
     */
    public int insertPriceMechanismActivityMaterial(PriceMechanismActivityMaterial priceMechanismActivityMaterial);

    /**
     * 修改机制活动商品
     *
     * @param priceMechanismActivityMaterial 机制活动商品
     * @return 结果
     */
    public int updatePriceMechanismActivityMaterial(PriceMechanismActivityMaterial priceMechanismActivityMaterial);

    /**
     * 删除机制活动商品
     *
     * @param id 机制活动商品ID
     * @return 结果
     */
    public int deletePriceMechanismActivityMaterialById(String id);

    /**
     * 批量删除机制活动商品
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePriceMechanismActivityMaterialByIds(Long[] ids);

    /**
     * 根据机制id获取机制商品列表
     * @param id
     * @return
     */
    List<PriceMechanismActivityMaterial> selectByForeignKey(String activityId);

    int  deletePriceMechanismActivityMaterialByForeignKey(String id);

    List<PriceMechanismActivityMaterial> selectDetail(@Param("activityId") String activityId,
                                                      @Param("promotionLevelName") String promotionLevelName);

    List<PriceMechanismActivityMaterial> selectNewDetail(@Param("activityId") String activityId,
                                                      @Param("createTime") Date createTime,
                                                      @Param("promotionLevelName") String promotionLevelName);

    // PriceMechanismActivityMaterialMapper.java
    List<PriceMechanismActivityMaterial> selectByActivityIds(@Param("activityIds") List<String> activityIds);

    @DataScope(deptAlias = "d",dataSourceAlias = "mysql_38.price_calculation.", userAlias = "u")
    List<MechanismExportDto> selectExportList(MechanismExportDto mechanismExportDto);

}
