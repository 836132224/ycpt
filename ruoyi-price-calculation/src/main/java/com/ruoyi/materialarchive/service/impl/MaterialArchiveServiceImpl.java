package com.ruoyi.materialarchive.service.impl;

import java.util.Collections;
import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 物料档案Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
@Service
@Slf4j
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


    /**
     * 导入物料档案数据
     *
     * @param materialArchiveList 物料档案数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importMaterialArchive(List<MaterialArchive> materialArchiveList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(materialArchiveList) || materialArchiveList.size() == 0)
        {
            throw new RuntimeException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (MaterialArchive materialArchive : materialArchiveList)
        {
            try
            {
                // 验证是否存在这个物料
                MaterialArchive existMaterial = materialArchiveMapper.selectMaterialArchiveByInventoryCode(materialArchive.getInventoryCode());
                if (existMaterial == null)
                {
                    materialArchive.setCreateBy(operName);
                    this.insertMaterialArchive(materialArchive);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、存货编码 " + materialArchive.getInventoryCode() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    materialArchive.setId(existMaterial.getId());
                    materialArchive.setUpdateBy(operName);
                    this.updateMaterialArchive(materialArchive);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、存货编码 " + materialArchive.getInventoryCode() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、存货编码 " + materialArchive.getInventoryCode() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、存货编码 " + materialArchive.getInventoryCode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new RuntimeException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public List<MaterialArchive> selectAll(String inventoryCode) {
        return materialArchiveMapper.selectAll(inventoryCode);
    }

    @Override
    public List<MaterialArchive> selectFromWdt(String inventoryCode) {
        return materialArchiveMapper.selectFromWdt(inventoryCode);
    }

    @Override
    public List<MaterialArchive> findTypeByBrand(String brand) {
        return materialArchiveMapper.findTypeByBrand(brand);
    }
}
