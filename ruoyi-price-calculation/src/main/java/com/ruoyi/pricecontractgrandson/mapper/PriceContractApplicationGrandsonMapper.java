package com.ruoyi.pricecontractgrandson.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.method.P;

import java.util.List;

/**
 * 合同价格申请商品明细Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-10-20
 */
@DataSource(DataSourceType.SLAVE)
public interface PriceContractApplicationGrandsonMapper 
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
     * 删除合同价格申请商品明细
     * 
     * @param id 合同价格申请商品明细主键
     * @return 结果
     */
    public int deletePriceContractApplicationGrandsonById(Long id);

    /**
     * 批量删除合同价格申请商品明细
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceContractApplicationGrandsonByIds(Long[] ids);

    int deletePriceContractApplicationGrandsonBySonId(@Param("sonId") Long sonId);
    int deletePriceContractApplicationGrandsonByParentId(@Param("parentId") Long parentId);

    @DataScope(deptAlias = "d", userAlias = "u")
    List<PriceContractApplicationGrandson> selectdetailList(PriceContractApplicationGrandson priceContractApplicationGrandson);

    List<PriceContractApplicationGrandson> selectBySonIdsAndNature(@Param("sonIds") List<Long> sonIds,
                                                                   @Param("productNature") String productNature);

    /**
     * 批量删除（逻辑删除）
     * @param mainIds
     * @return
     */
    int updateBatchByMainIds(@Param("mainIds") List<String> mainIds);

    /**
     * 根据主表ID查询子表ID
     * @param queryParam
     * @return
     */
    List<Long> selectSonIdList(PriceContractApplicationGrandson queryParam);

    /**
     * 根据机制id查询当前机制的详细数据
     * @param queryResult
     * @return
     */
    List<PriceContractApplicationGrandson> selectBySonIdBatch(List<PriceContractApplicationGrandson> queryResult);
}
