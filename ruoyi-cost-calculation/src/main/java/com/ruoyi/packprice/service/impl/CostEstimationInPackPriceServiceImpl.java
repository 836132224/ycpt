package com.ruoyi.packprice.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.mapper.CostEstimationInPackPriceMapper;
import com.ruoyi.packprice.service.ICostEstimationInPackPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 内包材报价Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@Service
public class CostEstimationInPackPriceServiceImpl implements ICostEstimationInPackPriceService 
{
    @Autowired
    private CostEstimationInPackPriceMapper costEstimationInPackPriceMapper;

    /**
     * 查询内包材报价
     * 
     * @param id 内包材报价主键
     * @return 内包材报价
     */
    @Override
    public CostEstimationInPackPrice selectCostEstimationInPackPriceById(Long id)
    {
        return costEstimationInPackPriceMapper.selectCostEstimationInPackPriceById(id);
    }

    /**
     * 查询内包材报价列表
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 内包材报价
     */
    @Override
    public List<CostEstimationInPackPrice> selectCostEstimationInPackPriceList(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        return costEstimationInPackPriceMapper.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
    }

    @Override
    public void checkUserDataScope(Long id) {
        if (!SysUser.isAdmin(SecurityUtils.getUserId())) {
            CostEstimationInPackPrice costEstimationInPackPrice = new CostEstimationInPackPrice();
            costEstimationInPackPrice.setCreateBy(SecurityUtils.getUsername());
            costEstimationInPackPrice.setId(id);


            List<CostEstimationInPackPrice> list = SpringUtils.getAopProxy(this).selectCostEstimationInPackPriceList(costEstimationInPackPrice);
            if (StringUtils.isEmpty(list)) {
                throw new ServiceException("没有权限访问该数据！");
            }
        }
    }

    /**
     * 新增内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    @Override
    public int insertCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice)
    {

        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        //自动生成id
        costEstimationInPackPrice.setId(IdUtil.getSnowflakeNextId());
        //设置创建人
        costEstimationInPackPrice.setCreateBy(loginUserName);
        //设置创建时间
        costEstimationInPackPrice.setCreateTime(nowDate);
        //设置更新人
        costEstimationInPackPrice.setUpdateBy(loginUserName);
        //设置更新时间
        costEstimationInPackPrice.setUpdateTime(nowDate);
        return costEstimationInPackPriceMapper.insertCostEstimationInPackPrice(costEstimationInPackPrice);
    }



    @Override
    public int batchInsertCostEstimationInPackPrice(List<CostEstimationInPackPrice> costEstimationInPackPriceList) {
        if (costEstimationInPackPriceList == null || costEstimationInPackPriceList.isEmpty()) {
            return 0;
        }
        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        costEstimationInPackPriceList.forEach(item -> {
            item.setId(IdUtil.getSnowflakeNextId());
            item.setCreateBy(loginUserName);
            item.setCreateTime(nowDate);
            item.setUpdateBy(loginUserName);
            item.setUpdateTime(nowDate);
        });
        return costEstimationInPackPriceMapper.batchInsertCostEstimationInPackPrice(costEstimationInPackPriceList);
    }



    /**
     * 修改内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    @Override
    public int updateCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        costEstimationInPackPrice.setCreateBy(null);
        costEstimationInPackPrice.setCreateTime(null);
        costEstimationInPackPrice.setUpdateBy(SecurityUtils.getUsername());
        costEstimationInPackPrice.setUpdateTime(DateUtils.getNowDate());

        return costEstimationInPackPriceMapper.updateCostEstimationInPackPrice(costEstimationInPackPrice);
    }

    /**
     * 批量删除内包材报价
     * 
     * @param ids 需要删除的内包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationInPackPriceByIds(Long[] ids)
    {
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackPriceByIds(ids);
    }

    public int selectMaxDef1(String approvalDetailsId){

        return costEstimationInPackPriceMapper.selectMaxDef1(approvalDetailsId);
    }


    /**
     * 删除内包材报价信息
     * 
     * @param id 内包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationInPackPriceById(Long id)
    {
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackPriceById(id);
    }

    /**
     * 批量删除内包材报价信息,删除暂存的数据
     */
    public int deleteCostEstimationInPackOfdef2NotNull(Map<String,Object> map) {
        // 批量删除
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackOfdef2NotNull(map);
    }


}
