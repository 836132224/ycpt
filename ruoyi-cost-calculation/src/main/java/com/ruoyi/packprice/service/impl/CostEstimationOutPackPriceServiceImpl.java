package com.ruoyi.packprice.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.mapper.CostEstimationOutPackPriceMapper;
import com.ruoyi.packprice.service.ICostEstimationOutPackPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 外包材报价Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@Service
public class CostEstimationOutPackPriceServiceImpl implements ICostEstimationOutPackPriceService 
{
    @Autowired
    private CostEstimationOutPackPriceMapper costEstimationOutPackPriceMapper;

    /**
     * 查询外包材报价
     * 
     * @param id 外包材报价主键
     * @return 外包材报价
     */
    @Override
    public CostEstimationOutPackPrice selectCostEstimationOutPackPriceById(Long id)
    {
        return costEstimationOutPackPriceMapper.selectCostEstimationOutPackPriceById(id);
    }

    /**
     * 查询外包材报价列表
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 外包材报价
     */
    @Override
    public List<CostEstimationOutPackPrice> selectCostEstimationOutPackPriceList(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return costEstimationOutPackPriceMapper.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
    }

    @Override
    public int selectMaxDef1(String approvalDetailsId){

        return costEstimationOutPackPriceMapper.selectMaxDef1(approvalDetailsId);
    }




    @Override
    public void checkUserDataScope(Long id) {
        if (!SysUser.isAdmin(SecurityUtils.getUserId())) {
            CostEstimationOutPackPrice costEstimationOutPackPrice = new CostEstimationOutPackPrice();
            costEstimationOutPackPrice.setCreateBy(SecurityUtils.getUsername());
            costEstimationOutPackPrice.setId(id);
            List<CostEstimationOutPackPrice> list = SpringUtils.getAopProxy(this).selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
            if (StringUtils.isEmpty(list)) {
                throw new ServiceException("没有权限访问该数据！");
            }

        }
    }




    /**
     * 新增外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    @Override
    public int insertCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {

        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        //自动生成id
        costEstimationOutPackPrice.setId(IdUtil.getSnowflakeNextId());
        //设置创建人
        costEstimationOutPackPrice.setCreateBy(loginUserName);
        //设置创建时间
        costEstimationOutPackPrice.setCreateTime(nowDate);
        //设置更新人
        costEstimationOutPackPrice.setUpdateBy(loginUserName);
        //设置更新时间
        costEstimationOutPackPrice.setUpdateTime(nowDate);
        return costEstimationOutPackPriceMapper.insertCostEstimationOutPackPrice(costEstimationOutPackPrice);

    }



    @Override
    public int batchInsertCostEstimationOutPackPrice(List<CostEstimationOutPackPrice> costEstimationOutPackPriceList) {
        if (costEstimationOutPackPriceList == null || costEstimationOutPackPriceList.isEmpty()) {
            return 0;
        }
        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        costEstimationOutPackPriceList.forEach(item -> {
            item.setId(IdUtil.getSnowflakeNextId());
            item.setCreateBy(loginUserName);
            item.setCreateTime(nowDate);
            item.setUpdateBy(loginUserName);
            item.setUpdateTime(nowDate);
        });
        return costEstimationOutPackPriceMapper.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList);

    }

    /**
     * 修改外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    @Override
    public int updateCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        costEstimationOutPackPrice.setCreateBy(null);
        costEstimationOutPackPrice.setCreateTime(null);
        costEstimationOutPackPrice.setUpdateBy(SecurityUtils.getUsername());
        costEstimationOutPackPrice.setUpdateTime(DateUtils.getNowDate());
        return costEstimationOutPackPriceMapper.updateCostEstimationOutPackPrice(costEstimationOutPackPrice);
    }

    /**
     * 批量删除外包材报价
     * 
     * @param ids 需要删除的外包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationOutPackPriceByIds(Long[] ids)
    {
        return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceByIds(ids);
    }

    /**
     * 删除外包材报价信息
     * 
     * @param id 外包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationOutPackPriceById(Long id)
    {
        return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceById(id);
    }


    // 批量删除
    public int deleteCostEstimationOutPackPriceOfdef2NotNull(Map<String,Object> map) {
         return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceOfdef2NotNull(map);
    }

}
