package com.ruoyi.materialarchive.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import io.lettuce.core.dynamic.annotation.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物料档案Mapper接口
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
@DataSource(DataSourceType.SLAVE)
public interface MaterialArchiveMapper 
{
    /**
     * 查询物料档案
     * 
     * @param id 物料档案主键
     * @return 物料档案
     */
    public MaterialArchive selectMaterialArchiveById(Long id);

    /**
     * 查询物料档案列表
     * 
     * @param materialArchive 物料档案
     * @return 物料档案集合
     */
    public List<MaterialArchive> selectMaterialArchiveList(MaterialArchive materialArchive);

    /**
     * 新增物料档案
     * 
     * @param materialArchive 物料档案
     * @return 结果
     */
    public int insertMaterialArchive(MaterialArchive materialArchive);

    /**
     * 批量插入物料档案
     * @param materialArchives
     * @return
     */
    int insertMaterialArchiveBatch(@Param("list") List<MaterialArchive> materialArchives);

    /**
     * 修改物料档案
     * 
     * @param materialArchive 物料档案
     * @return 结果
     */
    public int updateMaterialArchive(MaterialArchive materialArchive);

    /**
     * 删除物料档案
     * 
     * @param id 物料档案主键
     * @return 结果
     */
    public int deleteMaterialArchiveById(Long id);

    /**
     * 批量删除物料档案
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMaterialArchiveByIds(Long[] ids);

    /**
     * 根据存货编码查询物料档案
     *
     * @param inventoryCode 存货编码
     * @return 物料档案
     */
    public MaterialArchive selectMaterialArchiveByInventoryCode(String inventoryCode);

    /**
     * 模糊查询物料档案数据
     * @return
     */
    List<MaterialArchive> selectAll(String inventoryCode);

    List<MaterialArchive> selectAllByCode(String inventoryCode);

    /**
     * 查询旺店通所有物料档案信息
     * @return
     */
    List<MaterialArchive> selectFromWdt(String inventoryCode);


    List<MaterialArchive> selectFromWdts(List<String> inventoryCodes);

    /**
     * 根据物料编码批量查询物料
     * @param inventoryCodes
     * @return
     */
    List<MaterialArchive> selectMaterialArchiveByInventoryCodes(List<String> inventoryCodes);

    /**
     * 根据品牌查询物料档案
     * @return
     */
    List<MaterialArchive> findTypeByBrand(String brand);

    List<MaterialArchive> selectNewMaterialArchiveList(MaterialArchive materialArchive);

    /**
     * 更新删除状态
     * @param ids
     * @return
     */
    int updateDelflag(Long[] ids);

    /**
     * 批量更新物料档案
     * @param updateMaterialArchives
     * @return
     */
    int updateMaterialArchiveBatch(List<MaterialArchive> updateMaterialArchives);

    BigDecimal selectUnitPrice(String inventoryCode);
}
