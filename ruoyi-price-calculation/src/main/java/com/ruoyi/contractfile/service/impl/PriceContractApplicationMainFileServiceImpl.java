package com.ruoyi.contractfile.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.mapper.PriceContractApplicationMainFileMapper;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 合同价格申请附件Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@Service
public class PriceContractApplicationMainFileServiceImpl implements IPriceContractApplicationMainFileService 
{
    @Autowired
    private PriceContractApplicationMainFileMapper priceContractApplicationMainFileMapper;


    /**
     * 查询合同价格申请附件
     * 
     * @param id 合同价格申请附件主键
     * @return 合同价格申请附件
     */
    @Override
    public PriceContractApplicationMainFile selectPriceContractApplicationMainFileById(Long id)
    {
        return priceContractApplicationMainFileMapper.selectPriceContractApplicationMainFileById(id);
    }

    /**
     * 查询合同价格申请附件列表
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 合同价格申请附件
     */
    @Override
    public List<PriceContractApplicationMainFile> selectPriceContractApplicationMainFileList(PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        return priceContractApplicationMainFileMapper.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile);
    }

    /**
     * 新增合同价格申请附件
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 结果
     */
    @Override
    public int insertPriceContractApplicationMainFile(PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        // 设置创建人和创建时间
        priceContractApplicationMainFile.setCreateBy(SecurityUtils.getUsername());
        priceContractApplicationMainFile.setCreateTime(DateUtils.getNowDate());
        // 设置更新人和更新时间
        priceContractApplicationMainFile.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationMainFile.setUpdateTime(DateUtils.getNowDate());

        //设置主键id,雪花 id生成
        if (priceContractApplicationMainFile.getId() == null || priceContractApplicationMainFile.getId().equals(0L)) {
            priceContractApplicationMainFile.setId(IdUtil.getSnowflakeNextId());
        }

        // 插入合同价格申请附件
        return priceContractApplicationMainFileMapper.insertPriceContractApplicationMainFile(priceContractApplicationMainFile);
    }

    /**
     * 修改合同价格申请附件
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 结果
     */
    @Override
    public int updatePriceContractApplicationMainFile(PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        priceContractApplicationMainFile.setCreateBy(SecurityUtils.getUsername());
        priceContractApplicationMainFile.setUpdateTime(DateUtils.getNowDate());

        return priceContractApplicationMainFileMapper.updatePriceContractApplicationMainFile(priceContractApplicationMainFile);
    }

    /**
     * 批量删除合同价格申请附件
     * 
     * @param ids 需要删除的合同价格申请附件主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationMainFileByIds(Long[] ids)
    {
        return priceContractApplicationMainFileMapper.deletePriceContractApplicationMainFileByIds(ids);
    }

    /**
     * 删除合同价格申请附件信息
     * 
     * @param id 合同价格申请附件主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationMainFileById(Long id)
    {
        return priceContractApplicationMainFileMapper.deletePriceContractApplicationMainFileById(id);
    }
}
