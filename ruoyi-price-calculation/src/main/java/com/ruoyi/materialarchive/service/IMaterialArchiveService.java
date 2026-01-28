package com.ruoyi.materialarchive.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.feishu.domain.messageEntity.BaseFeishuMessage;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.List;

/**
 * 物料档案Service接口
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
@EnableAsync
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

    public List<MaterialArchive> selectNewMaterialArchiveList(MaterialArchive materialArchive);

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


    /**
     * 导入物料档案数据
     * @param materialArchiveList
     * @param isUpdateSupport
     * @param operName
     * @return
     */
//    public String importMaterialArchive(List<MaterialArchive> materialArchiveList, Boolean isUpdateSupport, String operName);

    /**
     * 导入物料档案数据
     *
     * @param materialArchiveList 物料档案列表
     * @param updateSupport 是否更新支持
     * @param operName 操作人
     * @return 结果消息
     */
    String importNewMaterialArchive(List<MaterialArchive> materialArchiveList, boolean updateSupport, String operName);


    /**
     * 根据物料编码查询数据信息
     * @param inventoryCode
     * @return
     */
    List<MaterialArchive> selectAll(String inventoryCode);

    List<MaterialArchive> selectAllByCode(String inventoryCode);





    /**
     * 查询旺店通物料档案信息
     * @return
     */
    List<MaterialArchive> selectFromWdt(String inventoryCode);

    /**
     * 根据品牌查询物料档案信息
     * @param brand
     * @return
     */
    List<MaterialArchive> findTypeByBrand(String brand);

    /**
     * 发送飞书消息
     * @param message
     * @return
     */
    @Async
    AjaxResult sendMessage(BaseFeishuMessage message);

    /**
     * 更新物料档案删除状态
     * @param ids
     * @return
     */
    int updateDelFlag(Long[] ids);


}
