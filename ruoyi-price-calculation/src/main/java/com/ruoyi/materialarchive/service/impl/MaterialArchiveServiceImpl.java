package com.ruoyi.materialarchive.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 物料档案Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
@Service
public class MaterialArchiveServiceImpl implements IMaterialArchiveService
{
    @Autowired
    private MaterialArchiveMapper materialArchiveMapper;

    /**
     * 查询物料档案
     * 
     * @param id 物料档案主键
     * @return 物料档案
     */
    @Override
    public MaterialArchive selectMaterialArchiveById(Long id)
    {
        return materialArchiveMapper.selectMaterialArchiveById(id);
    }

    /**
     * 查询物料档案列表
     * 
     * @param materialArchive 物料档案
     * @return 物料档案
     */
    @Override
    public List<MaterialArchive> selectMaterialArchiveList(MaterialArchive materialArchive)
    {
        return materialArchiveMapper.selectMaterialArchiveList(materialArchive);
    }

    /**
     * 新增物料档案
     * 
     * @param materialArchive 物料档案
     * @return 结果
     */
    @Override
    public int insertMaterialArchive(MaterialArchive materialArchive)
    {
        materialArchive.setCreateTime(DateUtils.getNowDate());
        return materialArchiveMapper.insertMaterialArchive(materialArchive);
    }

    /**
     * 修改物料档案
     * 
     * @param materialArchive 物料档案
     * @return 结果
     */
    @Override
    public int updateMaterialArchive(MaterialArchive materialArchive)
    {
        materialArchive.setUpdateTime(DateUtils.getNowDate());
        return materialArchiveMapper.updateMaterialArchive(materialArchive);
    }

    /**
     * 批量删除物料档案
     * 
     * @param ids 需要删除的物料档案主键
     * @return 结果
     */
    @Override
    public int deleteMaterialArchiveByIds(Long[] ids)
    {
        return materialArchiveMapper.deleteMaterialArchiveByIds(ids);
    }

    /**
     * 删除物料档案信息
     * 
     * @param id 物料档案主键
     * @return 结果
     */
    @Override
    public int deleteMaterialArchiveById(Long id)
    {
        return materialArchiveMapper.deleteMaterialArchiveById(id);
    }
}
