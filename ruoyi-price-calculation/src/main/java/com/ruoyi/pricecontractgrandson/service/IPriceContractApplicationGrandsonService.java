package com.ruoyi.pricecontractgrandson.service;

import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合同价格申请商品明细Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-20
 */
public interface IPriceContractApplicationGrandsonService 
{
    /**
     * 查询合同价格申请商品明细
     * 
     * @param id 合同价格申请商品明细主键
     * @return 合同价格申请商品明细
     */
    public PriceContractApplicationGrandson selectPriceContractApplicationGrandsonById(Long id);

    /**
     * 查询合同价格申请商品明细列表
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 合同价格申请商品明细集合
     */
    public List<PriceContractApplicationGrandson> selectPriceContractApplicationGrandsonList(PriceContractApplicationGrandson priceContractApplicationGrandson);

    /**
     * 新增合同价格申请商品明细
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 结果
     */
    public int insertPriceContractApplicationGrandson(PriceContractApplicationGrandson priceContractApplicationGrandson);

    /**
     * 修改合同价格申请商品明细
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 结果
     */
    public int updatePriceContractApplicationGrandson(PriceContractApplicationGrandson priceContractApplicationGrandson);

    /**
     * 批量删除合同价格申请商品明细
     * 
     * @param ids 需要删除的合同价格申请商品明细主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationGrandsonByIds(Long[] ids);

    /**
     * 删除合同价格申请商品明细信息
     * 
     * @param id 合同价格申请商品明细主键
     * @return 结果
     */
    public int deletePriceContractApplicationGrandsonById(Long id);

    /**
     * 根据sonId删除商品明细
     * @param sonId 机制子表ID
     * @return 删除条数
     */
    int deletePriceContractApplicationGrandsonBySonId(Long sonId);

    /**
     * 根据parentId删除赠品数据
     * @param parentId 父商品ID
     * @return 删除条数
     */
    int deletePriceContractApplicationGrandsonByParentId(Long parentId);

    List<PriceContractApplicationGrandson> selectdetailList(PriceContractApplicationGrandson priceContractApplicationGrandson);


    List<PriceContractApplicationGrandson> selectBySonIdsAndNature(List<Long> sonIds,  String productNature);

    List<Long> selectSonIdList(PriceContractApplicationGrandson queryParam);

    /**
     * 根据sonId批量查询
     * @param sonIds 查询结果
     * @return 批量查询结果
     */
    List<PriceContractApplicationGrandson> selectBySonIdBatch(@Param("sonIds") List<PriceContractApplicationGrandson> sonIds);
}
