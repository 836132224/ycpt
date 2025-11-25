package com.ruoyi.product.service.impl;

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
    public int insertCostEstimationProduct(CostEstimationProduct costEstimationProduct)
    {
        if (Objects.isNull(costEstimationProduct.getDef1()) ||
                "0".equals(costEstimationProduct.getDef1()) ||
                "".equals(costEstimationProduct.getDef1())){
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

            //主表数据插入
            int rows = costEstimationProductMapper.insertCostEstimationProduct(costEstimationProduct);
            insertCostEstimationProductFile(costEstimationProduct);
            return rows;
        }else {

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

        int i = costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);

        //更新ancestors字段
        buildAncestorsPath(costEstimationProduct.getId());

        return i;
    }

    /**
     * 根据指定ID更新ancestors字段
     * @param id 记录ID
     * @return 构建的ancestors路径
     * @throws SQLException
     */
    @Async
    private void buildAncestorsPath(Long id) {
        if (id == null) {
            return;
        }
        List<String> path = new ArrayList<>();
        Long currentId = id;

        // 从当前节点开始向上遍历到根节点
        while (currentId != null) {
            CostEstimationProduct product = costEstimationProductMapper.selectCostEstimationProductById(currentId);
            if (product == null) {
                break; // 节点不存在，跳出循环
            }
            path.add(currentId.toString());

            // 检查父节点ID
            String parentId = product.getParentId();

            if (parentId == null || "0".equals(parentId) || "0".equals(parentId.trim())) {
                break; // 到达根节点
            }

            try {
                currentId = Long.valueOf(parentId);
                // 防止循环引用导致无限循环
                if (path.contains(parentId)) {
                    break;
                }
            } catch (NumberFormatException e) {
                // 父节点ID格式不正确，跳出循环
                break;
            }
        }

        // 反转路径并构建ancestors字符串
        Collections.reverse(path);
        String ancestors = String.join(",", path);
        // 更新当前节点的ancestors字段
        CostEstimationProduct updateProduct = new CostEstimationProduct();
        updateProduct.setId(id);
        updateProduct.setAncestors(ancestors);
        costEstimationProductMapper.updateCostEstimationProduct(updateProduct);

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
