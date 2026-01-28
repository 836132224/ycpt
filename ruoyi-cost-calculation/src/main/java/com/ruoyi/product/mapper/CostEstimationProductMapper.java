package com.ruoyi.product.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.domain.CostEstimationProductFile;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 产品基本信息Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationProductMapper 
{
    /**
     * 查询产品基本信息
     * 
     * @param id 产品基本信息主键
     * @return 产品基本信息
     */
    @DataScope(deptAlias = "d", userAlias = "u")
    public CostEstimationProduct selectCostEstimationProductById(Long id);



    public List<Map<String,Object>> getMaterialList(Map<String,Object> map);

    /**
     * 根据产品ID查询出附件列表
     * @param id
     * @return
     */
    public List<Map<String,Object>> selectCostEstimationProductFileById(Long id);


    public List<CostEstimationProductFile> selectCostEstimationProductFilesById(Long id);

    /**
     * 批量查询产品文件信息
     * @param productIds 产品ID列表
     * @return 产品文件列表
     */
    List<CostEstimationProductFile> selectCostEstimationProductFilesByIds(@Param("productIds") List<Long> productIds);







    public List<CostEstimationProduct> selectCostEstimationProductByIds(Long[] ids);

    /**
     * 查询产品基本信息列表
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 产品基本信息集合
     */

    @DataScope(deptAlias = "d", userAlias = "u")
    public List<CostEstimationProduct> selectCostEstimationProductList(CostEstimationProduct costEstimationProduct);



    /**
     * 新增产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    public int insertCostEstimationProduct(CostEstimationProduct costEstimationProduct);

    /**
     * 修改产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    public int updateCostEstimationProduct(CostEstimationProduct costEstimationProduct);

    /**
     * 批量修改产品基本信息
     *
     * @param list 产品基本信息
     * @return 结果
     */
    public int updateBatch(List<CostEstimationProduct> list);

    /**
     * 批量更新产品基本信息（通用字段）
     *
     * @param list 产品基本信息列表
     * @return 结果
     */
    public int batchUpdateProductFields(List<CostEstimationProduct> list);

    /**
     * 删除产品基本信息
     *
     * @param id 产品基本信息主键
     * @return 结果
     */
    public int deleteCostEstimationProductById(Long id);

    /**
     * 批量删除产品基本信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationProductByIds(Long[] ids);

    /**
     * 批量删除产品基本信息附件
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationProductFileByProductIds(Long[] ids);

    /**
     * 批量新增产品基本信息附件
     *
     * @param costEstimationProductFileList 产品基本信息附件列表
     * @return 结果
//     */
    public int batchCostEstimationProductFile(List<CostEstimationProductFile> costEstimationProductFileList);


    /**
     * 通过产品基本信息主键删除产品基本信息附件信息
     * 
     * @param id 产品基本信息ID
     * @return 结果
     */
    public int deleteCostEstimationProductFileByProductId(Long id);

    /**
     * 获取包材分摊比例列表
     * @param flag
     * @return
     */
    List<String> getbc(String flag);

    /**
     * 获取工数分摊比例列表
     * @param flag
     * @return
     */
    List<String> getgs(String flag);

    /**
     * 获取费用分摊列表
     * @param flag
     * @return
     */
    List<String> getFy(String flag);



    List<CostEstimationProduct> selectCostEstimationProductsByIds(@Param("productIds") List<Long> productIds);

}
