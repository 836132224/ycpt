package com.ruoyi.materialarchive.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.feishu.domain.messageEntity.BaseFeishuMessage;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    private static final String FEISHU_API_BASE = "https://open.feishu.cn/open-apis";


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
    @DataScope(deptAlias = "d",dataSourceAlias = "mysql_38.price_calculation.", userAlias = "u")
    public List<MaterialArchive> selectMaterialArchiveList(MaterialArchive materialArchive)
    {
        return materialArchiveMapper.selectMaterialArchiveList(materialArchive);
    }

    @Override
    public List<MaterialArchive> selectNewMaterialArchiveList(MaterialArchive materialArchive) {
        return materialArchiveMapper.selectNewMaterialArchiveList(materialArchive);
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
//    @Override
//    public String importMaterialArchive(List<MaterialArchive> materialArchiveList, Boolean isUpdateSupport, String operName)
//    {
//
//        if (StringUtils.isNull(materialArchiveList) || materialArchiveList.size() == 0)
//        {
//            throw new RuntimeException("导入数据不能为空！");
//        }
//        int successNum = 0;
//        int failureNum = 0;
//        StringBuilder successMsg = new StringBuilder();
//        StringBuilder failureMsg = new StringBuilder();
//
//        for (MaterialArchive materialArchive : materialArchiveList)
//        {
//            try
//            {
//                //验证导入的物料是否存在旺店通物料表中
//                List<MaterialArchive> materialArchives = materialArchiveMapper.selectFromWdt(materialArchive.getInventoryCode());
//                if (materialArchives.size() == 0)
//                {
//                    throw new RuntimeException("物料编码:"+materialArchive.getInventoryCode() +"导入物料在旺店通不存在");
//                }
//                // 验证是否存在这个物料
//                MaterialArchive existMaterial = materialArchiveMapper.selectMaterialArchiveByInventoryCode(materialArchive.getInventoryCode());
//                if (existMaterial == null)
//                {
//                    materialArchive.setCreateBy(operName);
//                    this.insertMaterialArchive(materialArchive);
//                    successNum++;
//                    successMsg.append("<br/>" + successNum + "、存货编码 " + materialArchive.getInventoryCode() + " 导入成功");
//                }
//                else if (isUpdateSupport)
//                {
//                    materialArchive.setId(existMaterial.getId());
//                    materialArchive.setUpdateBy(operName);
//                    this.updateMaterialArchive(materialArchive);
//                    successNum++;
//                    successMsg.append("<br/>" + successNum + "、存货编码 " + materialArchive.getInventoryCode() + " 更新成功");
//                }
//                else
//                {
//                    failureNum++;
//                    failureMsg.append("<br/>" + failureNum + "、存货编码 " + materialArchive.getInventoryCode() + " 已存在");
//                }
//            }
//            catch (Exception e)
//            {
//                failureNum++;
//                String msg = "<br/>" + failureNum + "、存货编码 " + materialArchive.getInventoryCode() + " 导入失败：";
//                failureMsg.append(msg + e.getMessage());
//                log.error(msg, e);
//            }
//        }
//        if (failureNum > 0)
//        {
//            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
//            throw new RuntimeException(failureMsg.toString());
//        }
//        else
//        {
//            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
//        }
//        return successMsg.toString();
//    }



    @Override
    public String importMaterialArchive(List<MaterialArchive> materialArchiveList, Boolean isUpdateSupport, String operName) {
        // 1. 参数校验
        if (CollectionUtils.isEmpty(materialArchiveList)) {
            throw new RuntimeException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        // 2. 提取所有物料编码并去重
        List<String> inventoryCodes = materialArchiveList.stream()
                .map(MaterialArchive::getInventoryCode)
                .distinct()
                .collect(Collectors.toList());

        // 3. 查询本地数据库中已存在的物料档案
        Map<String, MaterialArchive> existingMaterialsMap = materialArchiveMapper.selectMaterialArchiveByInventoryCodes(inventoryCodes)
                .stream()
                .collect(Collectors.toMap(MaterialArchive::getInventoryCode, Function.identity()));

        // 4. 验证导入的物料是否存在旺店通物料表中
        List<MaterialArchive> wdtMaterials = materialArchiveMapper.selectFromWdts(inventoryCodes);
        if (wdtMaterials.isEmpty()) {
            throw new RuntimeException("导入物料在旺店通不存在");
        }

        // 构建旺店通物料编码集合
        Set<String> wdtInventoryCodes = wdtMaterials.stream()
                .map(MaterialArchive::getInventoryCode)
                .collect(Collectors.toSet());

        // 5. 处理每条导入数据
        for (MaterialArchive materialArchive : materialArchiveList) {
            String inventoryCode = materialArchive.getInventoryCode();

            try {
                // 5.1 校验旺店通是否存在
                if (!wdtInventoryCodes.contains(inventoryCode)) {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、存货编码 ").append(inventoryCode).append(" 在旺店通中不存在");
                    continue;
                }

                // 5.2 检查本地是否已存在
                MaterialArchive existMaterial = existingMaterialsMap.get(inventoryCode);

                if (existMaterial == null) {
                    // 不存在则新增
                    materialArchive.setCreateBy(operName);
                    this.insertMaterialArchive(materialArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、存货编码 ").append(inventoryCode).append(" 导入成功");
                } else if (Boolean.TRUE.equals(isUpdateSupport)) {
                    // 存在且允许更新
                    materialArchive.setId(existMaterial.getId());
                    materialArchive.setUpdateBy(operName);
                    this.updateMaterialArchive(materialArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、存货编码 ").append(inventoryCode).append(" 更新成功");
                } else {
                    // 存在但不允许更新
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、存货编码 ").append(inventoryCode).append(" 已存在且未开启更新支持");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、存货编码 " + inventoryCode + " 导入失败：";
                failureMsg.append(msg).append(e.getMessage());
                log.error(msg, e);
            }
        }

        // 6. 返回处理结果
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new RuntimeException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public String importNewMaterialArchive(List<MaterialArchive> materialArchiveList, boolean updateSupport, String operName) {
        if (CollectionUtils.isEmpty(materialArchiveList)) {
            throw new ServiceException("导入物料档案数据不能为空！");
        }

        // 获取当前用户的权限
        boolean hasFullImportPermission = SecurityUtils.hasPermi("materialarchive:materialarchive:import");
        boolean hasEbAnalyPermission = SecurityUtils.hasPermi("materialarchive:materialarchive:importEbAnaly");

        if (!hasFullImportPermission && !hasEbAnalyPermission) {
            throw new ServiceException("没有导入权限，请联系管理员授权");
        }

        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        List<String> inventoryCodes = materialArchiveList.stream()
                .map(MaterialArchive::getInventoryCode)
                .distinct()
                .collect(Collectors.toList());

        List<MaterialArchive> materialArchives = materialArchiveMapper.selectMaterialArchiveByInventoryCodes(inventoryCodes);
        if(materialArchives.size() == 0){
            throw new ServiceException("导入物料在旺店通不存在");
        }

        for (MaterialArchive materialArchive : materialArchives) {
            try {
                // 权限校验和数据处理
                MaterialArchive importData = processImportData(materialArchive, hasFullImportPermission);
                // 检查是否允许更新
                if (importData.getId() != null) {
                    importData.setUpdateBy(operName);
                    materialArchiveMapper.updateMaterialArchive(importData);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、物料 " + importData.getInventoryName() + " 更新成功");
                } else {
                    importData.setCreateBy(operName);
                    materialArchiveMapper.insertMaterialArchive(importData);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、物料 " + importData.getInventoryName() + " 导入成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、物料 " + materialArchive.getInventoryName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }

        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }

        return successMsg.toString();
    }

    /**
     * 根据权限处理导入数据
     */
    private MaterialArchive processImportData(MaterialArchive data, boolean hasFullImportPermission) {
        MaterialArchive result = new MaterialArchive();

        // 复制允许导入的字段
        result.setId(data.getId());
        result.setInventorySubject(data.getInventorySubject());
        result.setInventoryCode(data.getInventoryCode());
        result.setInventoryName(data.getInventoryName());
        result.setInventoryShortName(data.getInventoryShortName());
        result.setInventorySpec(data.getInventorySpec());
        result.setBrand(data.getBrand());
        result.setUnitPrice(data.getUnitPrice());
        result.setTaxRate(data.getTaxRate());
        result.setBrandKey(data.getBrandKey());

        // 只有完整权限才能导入产品和存货成本
        if (hasFullImportPermission) {
            result.setProduct(data.getProduct());
            result.setInventoryCost(data.getInventoryCost());
        } else {
            // 对于importEbAnaly权限，从数据库中获取原有数据的产品和存货成本
            if (data.getId() != null) {
                MaterialArchive existingData = materialArchiveMapper.selectMaterialArchiveById(data.getId());
            }
        }

        return result;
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


    @Override
    public AjaxResult sendMessage(BaseFeishuMessage message) {

        try {
            String accessToken = feishuApprovalService.getAccessToken();
            if (StringUtils.isEmpty(accessToken)) {
                return AjaxResult.error("获取飞书access_token失败");
            }

            String url = FEISHU_API_BASE + "/message/v4/send/";
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + accessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");

            JSONObject requestBody = new JSONObject();
            requestBody.put("user_id", message.getReceive_id());
            requestBody.put("msg_type", message.getMsg_type().getType());
            requestBody.put("content", message.getContent());

            String response = HttpUtils.sendPost(url, requestBody.toJSONString(), headers);
            JSONObject responseJson = JSON.parseObject(response);

            if (responseJson.getIntValue("code") == 0) {
                return AjaxResult.success("消息发送成功", responseJson.getString("data"));
            } else {
                return AjaxResult.error("消息发送失败: " + responseJson.getString("msg"));
            }
        } catch (Exception e) {
            return AjaxResult.error("消息发送异常: " + e.getMessage());
        }
    }

    @Override
    public int updateDelFlag(Long[] ids) {
       return materialArchiveMapper.updateDelflag(ids);
    }
}
