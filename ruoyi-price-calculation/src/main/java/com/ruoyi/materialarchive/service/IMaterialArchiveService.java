package com.ruoyi.materialarchive.service;

import com.ruoyi.materialarchive.domain.MaterialArchive;

import java.util.List;

/**
 * 物料档案Service接口
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
public interface IMaterialArchiveService 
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
     * 修改物料档案
     * 
     * @param materialArchive 物料档案
     * @return 结果
     */
    public int updateMaterialArchive(MaterialArchive materialArchive);

    /**
     * 批量删除物料档案
     * 
     * @param ids 需要删除的物料档案主键集合
     * @return 结果
     */
    public int deleteMaterialArchiveByIds(Long[] ids);

    /**
     * 删除物料档案信息
     * 
     * @param id 物料档案主键
     * @return 结果
     */
    public int deleteMaterialArchiveById(Long id);
}
