package com.ruoyi.contractfile.service;

import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;

import java.util.List;

/**
 * 合同价格申请附件Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
public interface IPriceContractApplicationMainFileService 
{
    /**
     * 查询合同价格申请附件
     * 
     * @param id 合同价格申请附件主键
     * @return 合同价格申请附件
     */
    public PriceContractApplicationMainFile selectPriceContractApplicationMainFileById(Long id);

    /**
     * 查询合同价格申请附件列表
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 合同价格申请附件集合
     */
    public List<PriceContractApplicationMainFile> selectPriceContractApplicationMainFileList(PriceContractApplicationMainFile priceContractApplicationMainFile);

    /**
     * 新增合同价格申请附件
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 结果
     */
    public int insertPriceContractApplicationMainFile(PriceContractApplicationMainFile priceContractApplicationMainFile);

    /**
     * 修改合同价格申请附件
     * 
     * @param priceContractApplicationMainFile 合同价格申请附件
     * @return 结果
     */
    public int updatePriceContractApplicationMainFile(PriceContractApplicationMainFile priceContractApplicationMainFile);

    /**
     * 批量删除合同价格申请附件
     * 
     * @param ids 需要删除的合同价格申请附件主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationMainFileByIds(Long[] ids);

    /**
     * 删除合同价格申请附件信息
     * 
     * @param id 合同价格申请附件主键
     * @return 结果
     */
    public int deletePriceContractApplicationMainFileById(Long id);
}
