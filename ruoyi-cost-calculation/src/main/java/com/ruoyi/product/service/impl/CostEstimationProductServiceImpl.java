package com.ruoyi.product.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.domain.CostEstimationProductFile;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import com.ruoyi.product.service.ICostEstimationProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 产品基本信息Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
 */
@Service
@Slf4j
public class CostEstimationProductServiceImpl implements ICostEstimationProductService 
{
    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationApprovalMainMapper costEstimationApprovalMainMapper;

    /**
     * 查询产品基本信息
     * 
     * @param id 产品基本信息主键
     * @return 产品基本信息
     */
    @Override
    public CostEstimationProduct selectCostEstimationProductById(Long id)
    {
        return costEstimationProductMapper.selectCostEstimationProductById(id);
    }

    /**
     * 查询产品基本信息列表
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 产品基本信息
     */
    @Override
    public List<CostEstimationProduct> selectCostEstimationProductList(CostEstimationProduct costEstimationProduct)
    {
        return costEstimationProductMapper.selectCostEstimationProductList(costEstimationProduct);
    }

    @Override
    public List<Map<String,Object>> getMaterialList(Map<String,Object> map){

        return costEstimationProductMapper.getMaterialList(map);

    }


    @Override
    public void checkUserDataScope(Long id) {

        if (!SysUser.isAdmin(SecurityUtils.getUserId())) {
            CostEstimationProduct costEstimationProduct = new CostEstimationProduct();
            costEstimationProduct.setCreateBy(SecurityUtils.getUsername());
            costEstimationProduct.setId(id);
            List<CostEstimationProduct> costEstimationProducts = SpringUtils.getAopProxy(this).selectCostEstimationProductList(costEstimationProduct);
            if (StringUtils.isEmpty(costEstimationProducts)) {
                throw new ServiceException("没有权限访问该数据！");
            }
        }
    }


    /**
     * 新增产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    //@Transactional
    @Override
    public int insertCostEstimationProduct(CostEstimationProduct costEstimationProduct) {
        if (Objects.isNull(costEstimationProduct.getDef1()) ||
                "0".equals(costEstimationProduct.getDef1()) ||
                "".equals(costEstimationProduct.getDef1())) {
            //新增产品
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            //自动生成id
            costEstimationProduct.setId(IdUtil.getSnowflakeNextId());
            //设置创建人
            costEstimationProduct.setCreateBy(loginUserName);
            //设置创建时间
            costEstimationProduct.setCreateTime(nowDate);
            //设置更新人
            costEstimationProduct.setUpdateBy(loginUserName);
            //设置更新时间
            costEstimationProduct.setUpdateTime(nowDate);
            costEstimationProduct.setApproveStatus(0L);
            //根据产品名称加产品规格带出该品的预估阶段的测算链接
            if (StringUtils.isEmpty(costEstimationProduct.getParentId())) {
                CostEstimationProduct product = new CostEstimationProduct();
                product.setProductName(costEstimationProduct.getProductName());
                product.setSpecs(costEstimationProduct.getSpecs());
                List<CostEstimationProduct> products = costEstimationProductMapper.selectCostEstimationProductList(product);
                if (CollectionUtil.isNotEmpty(products)) {
                    costEstimationProduct.setParentId(products.get(0).getId().toString());
                }
            }
            if (!"2".equals(costEstimationProduct.getScene())){
                costEstimationProduct.setDef2(null);
            }
            //主表数据插入
            int rows = costEstimationProductMapper.insertCostEstimationProduct(costEstimationProduct);
            insertCostEstimationProductFile(costEstimationProduct);
            //异步批量更新ancestors字段
            updateAncestorsForProductAndChildren(costEstimationProduct.getId());
            return rows;
        } else {

            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            //自动生成id
            costEstimationProduct.setId(IdUtil.getSnowflakeNextId());
            //设置创建人
            costEstimationProduct.setCreateBy(loginUserName);
            //设置创建时间
            costEstimationProduct.setCreateTime(nowDate);
            //设置更新人
            costEstimationProduct.setUpdateBy(loginUserName);
            //设置更新时间
            costEstimationProduct.setUpdateTime(nowDate);
            costEstimationProduct.setApproveStatus(0L);
            costEstimationProduct.setMaterialCostUp(null);
            costEstimationProduct.setLaborCostUp(null);
            costEstimationProduct.setPackagingCostUp(null);
            costEstimationProduct.setDef2(null);
            costEstimationProduct.setDef3(null);
            costEstimationProduct.setDef4(null);
            costEstimationProduct.setDef5(null);

            //主表数据插入
            int rows = costEstimationProductMapper.insertCostEstimationProduct(costEstimationProduct);
            insertCostEstimationProductFile(costEstimationProduct);
            CostEstimationApprovalDetails costEstimationApprovalDetails = new CostEstimationApprovalDetails();
            long detailId = IdGenerator.generateTimestampWithRandom(4);
            costEstimationApprovalDetails.setId(detailId);
            costEstimationApprovalDetails.setApprovalId(Long.valueOf(costEstimationProduct.getDef1()));
            costEstimationApprovalDetails.setProductId(costEstimationProduct.getId());
            costEstimationApprovalDetails.setProductCode(costEstimationProduct.getProductCode());
            costEstimationApprovalDetails.setCreateBy(SecurityUtils.getUsername());
            costEstimationApprovalDetails.setCreateTime(nowDate);
            costEstimationApprovalDetails.setUpdateBy(SecurityUtils.getUsername());
            costEstimationApprovalDetails.setUpdateTime(nowDate);
            int detailsRows = costEstimationApprovalDetailsMapper.insertCostEstimationApprovalDetails(costEstimationApprovalDetails);
            //异步批量更新ancestors字段
            updateAncestorsForProductAndChildren(costEstimationProduct.getId());
            return detailsRows;
        }


    }

    /**
     * 修改产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    //@Transactional
    @Override
    public int updateCostEstimationProduct(CostEstimationProduct costEstimationProduct)
    {
        costEstimationProduct.setCreateBy(null);
        costEstimationProduct.setCreateTime(null);
        costEstimationProduct.setUpdateBy(SecurityUtils.getUsername());
        costEstimationProduct.setUpdateTime(DateUtils.getNowDate());
        costEstimationProductMapper.deleteCostEstimationProductFileByProductId(costEstimationProduct.getId());
        insertCostEstimationProductFile(costEstimationProduct);

        if (StringUtils.isEmpty(costEstimationProduct.getParentId())){
            costEstimationProduct.setParentId("0");
        }
        int i = costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);

        //异步批量更新ancestors字段
        updateAncestorsForProductAndChildren(costEstimationProduct.getId());

        return i;
    }

    /**
     * 根据指定ID更新ancestors字段
     * @param productId 记录ID
     * @return 构建的ancestors路径
     * @throws SQLException
     */
    private void updateAncestorsForProductAndChildren(Long productId) {
        // 异步更新当前产品
        buildAncestorsPath(productId);
        CostEstimationProduct updateProduct = new CostEstimationProduct();
        updateProduct.setAncestors(productId.toString());
        // 批量查询子产品并异步更新
        List<CostEstimationProduct> costEstimationProducts = costEstimationProductMapper.selectCostEstimationProductList(updateProduct);
        List<Long> childProductIds = costEstimationProducts.stream().map(CostEstimationProduct::getId).collect(Collectors.toList());

        if (childProductIds != null && !childProductIds.isEmpty()) {
            // 使用线程池批量处理，避免单个处理的性能问题
            childProductIds.parallelStream().forEach(this::buildAncestorsPath);
        }
    }


    /**
     * 优化版构建ancestors路径方法 - 减少数据库查询次数
     * @param id 记录ID
     */
    @Async
    private void buildAncestorsPath(Long id) {
        if (id == null) {
            return;
        }
        try {
            // 使用递归查询或一次性查询所有父节点路径
            String ancestors = buildAncestorsPathOptimized(id);
            // 批量更新ancestors字段
            CostEstimationProduct updateProduct = new CostEstimationProduct();
            updateProduct.setId(id);
            updateProduct.setAncestors(ancestors);
            costEstimationProductMapper.updateCostEstimationProduct(updateProduct);
        } catch (Exception e) {
            // 记录错误日志，不影响主流程
            log.error("更新ancestors字段失败，产品ID: {}", id, e);
        }
    }

    /**
     * 使用递归查询或一次性获取完整路径
     * @param id 当前节点ID
     * @return 构建的ancestors路径
     */
    private String buildAncestorsPathOptimized(Long id) {
        if (id == null) {
            return "";
        }

        // 一次性查询从当前节点到根节点的完整路径，避免循环查询
        List<String> path = new ArrayList<>();
        Set<Long> visited = new HashSet<>(); // 防止循环引用

        Long currentId = id;
        while (currentId != null) {
            // 检查是否已访问，防止循环引用
            if (visited.contains(currentId)) {
                break;
            }
            visited.add(currentId);
            path.add(currentId.toString());

            // 通过自关联查询获取父节点信息，减少单次查询
            CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(currentId);
            if (product == null || product.getParentId() == null) {
                break;
            }
            try {
                String parentIdStr = product.getParentId();
                if ("0".equals(parentIdStr.trim())) {
                    break; // 到达根节点
                }
                currentId = Long.valueOf(parentIdStr);
            } catch (NumberFormatException e) {
                break; // 父节点ID格式错误
            }
        }

        // 反转路径并构建ancestors字符串
        Collections.reverse(path);
        return String.join(",", path);
    }

    /**
     * 批量删除产品基本信息
     * 
     * @param ids 需要删除的产品基本信息主键
     * @return 结果
     */
    //@Transactional
    @Override
    public int deleteCostEstimationProductByIds(Long[] ids)
    {
        //根据ids获取产品信息列表，如果产品status为1，则不允许删除//根据ids获取产品信息列表，如果产品status为1，则不允许删除
        List<CostEstimationProduct> products = costEstimationProductMapper.selectCostEstimationProductByIds(ids);
        for (CostEstimationProduct product : products) {
            if (Objects.equals(product.getApproveStatus(), 1L)) {
                throw new ServiceException("存在状态为已提交的产品，无法删除！");
            }
        }
        // 批量删除产品基本信息附件
        costEstimationProductMapper.deleteCostEstimationProductFileByProductIds(ids);
        // 批量删除产品基本信息
        return costEstimationProductMapper.deleteCostEstimationProductByIds(ids);
    }

    /**
     * 删除产品基本信息信息
     * 
     * @param id 产品基本信息主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationProductById(Long id)
    {
        //根据id获取产品信息，如果产品status为1，则不允许删除
        CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(id);
        if (Objects.equals(product.getApproveStatus(), 1L)) {
            throw new ServiceException("存在状态为已提交的产品，无法删除！");
        }
        costEstimationProductMapper.deleteCostEstimationProductFileByProductId(id);
        return costEstimationProductMapper.deleteCostEstimationProductById(id);
    }

    @Override
    public List<String> getLGFList(String flag) {
        if ("packagingRatio".equals(flag)){
            //包材分摊比例
            List<String> bc = costEstimationProductMapper.getbc(flag);
            bc = bc.stream().filter(Objects::nonNull).collect(Collectors.toList());
            return bc;
        }else if ("laborRatio".equals(flag)){
            //工时分摊比例
            List<String> gs = costEstimationProductMapper.getgs(flag);
            gs = gs.stream().filter(Objects::nonNull).collect(Collectors.toList());
            return gs;
        }else if ("expenseRatio".equals(flag)){
            //获取费用分摊比例列表
            List<String> fy = costEstimationProductMapper.getFy(flag);
            fy = fy.stream().filter(Objects::nonNull).collect(Collectors.toList());
            return fy;
        }else {
            return null;
        }
    }

    @Override
    public int updateProductStatus(CostEstimationApprovalMain costEstimationApprovalMain) {
        List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = costEstimationApprovalMain.getCostEstimationApprovalDetailsList();
        if(CollectionUtils.isEmpty(costEstimationApprovalDetailsList)){
            throw new RuntimeException("审批明细为空");
        }
        for (int i = 0; i < costEstimationApprovalDetailsList.size(); i++) {
            CostEstimationApprovalDetails details = costEstimationApprovalDetailsList.get(i);
            Long productId = costEstimationApprovalDetailsList.get(i).getProductId();
            String estimatedCostDev = costEstimationApprovalDetailsList.get(i).getEstimatedCostDev();
            String estimatedCostDevRemark = costEstimationApprovalDetailsList.get(i).getEstimatedCostDevRemark();
            if (details != null && productId != null) {
                CostEstimationProduct costEstimationProduct = costEstimationProductMapper.selectCostEstimationProductById(productId);
                costEstimationProduct.setEstimatedCostDev(estimatedCostDev);
                costEstimationProduct.setEstimatedCostDevRemark(estimatedCostDevRemark != null ? estimatedCostDevRemark : "");
                costEstimationProduct.setApproveStatus(0L);
                log.info("参数:{}",costEstimationApprovalMain);
                int result = costEstimationApprovalDetailsMapper.updateDevAndRemark(details);
                int j = costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);
            }else {
                throw new RuntimeException("审批明细数据为空或产品id为空，请联系财务信息部李旗！");
            }

        }
        int i = costEstimationApprovalMainMapper.updateStatusByInstanceCode(costEstimationApprovalMain);
        if (i > 0){
            return i;
        }else {
            throw new RuntimeException("更新失败！");
        }
    }


    /**
     * 新增产品基本信息附件信息
     * 
     * @param costEstimationProduct 产品基本信息对象
     */
    public void insertCostEstimationProductFile(CostEstimationProduct costEstimationProduct)
    {
        List<CostEstimationProductFile> costEstimationProductFileList = costEstimationProduct.getCostEstimationProductFileList();
        Long id = costEstimationProduct.getId();
        if (StringUtils.isNotNull(costEstimationProductFileList))
        {
            List<CostEstimationProductFile> list = new ArrayList<CostEstimationProductFile>();
            Date nowDate = DateUtils.getNowDate();
            String username = SecurityUtils.getLoginUser().getUsername();

            for (CostEstimationProductFile costEstimationProductFile : costEstimationProductFileList)
            {
                costEstimationProductFile.setId(IdUtil.getSnowflakeNextId());
                costEstimationProductFile.setProductId(id);
                costEstimationProductFile.setCreateBy(username);
                costEstimationProductFile.setCreateTime(nowDate);
                costEstimationProductFile.setDelFlag(0L);
                costEstimationProductFile.setUpdateBy(username);
                costEstimationProductFile.setUpdateTime(nowDate);
                list.add(costEstimationProductFile);

            }
            if (list.size() > 0)
            {
                costEstimationProductMapper.batchCostEstimationProductFile(list);
            }
        }
    }
}
