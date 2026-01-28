package com.ruoyi.pricecontractson.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合同价格申请子Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@DataSource(DataSourceType.SLAVE)
public interface PriceContractApplicationSonMapper 
{
    /**
     * 查询合同价格申请子
     * 
     * @param id 合同价格申请子主键
     * @return 合同价格申请子
     */
    public PriceContractApplicationSon selectPriceContractApplicationSonById(Long id);

    /**
     * 查询合同价格申请子列表
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 合同价格申请子集合
     */
    public List<PriceContractApplicationSon> selectPriceContractApplicationSonList(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 新增合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    public int insertPriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 修改合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    public int updatePriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon);

    /**
     * 删除合同价格申请子
     * 
     * @param id 合同价格申请子主键
     * @return 结果
     */
    public int deletePriceContractApplicationSonById(Long id);

    /**
     * 批量删除合同价格申请子
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationSonByIds(Long[] ids);

    List<PriceContractApplicationSon> selectByMainId(@Param("contractApplicationMainId") Long contractApplicationMainId);

    /**
     * 批量删除机制数据
     * @param contractApplicationMainIds
     * @return
     */
    int updateBatch(@Param("contractApplicationMainIds") List<String> contractApplicationMainIds);
}
