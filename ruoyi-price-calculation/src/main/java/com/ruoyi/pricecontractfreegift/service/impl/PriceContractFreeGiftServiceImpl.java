package com.ruoyi.pricecontractfreegift.service.impl;

import java.util.List;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import com.ruoyi.pricecontractfreegift.mapper.PriceContractFreeGiftMapper;
import com.ruoyi.pricecontractfreegift.service.IPriceContractFreeGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 赠品价值清单Service业务层处理
 *
 * @author ruoyi
 * @date 2025-10-16
 */
@Service
public class PriceContractFreeGiftServiceImpl implements IPriceContractFreeGiftService {
    @Autowired
    private PriceContractFreeGiftMapper priceContractFreeGiftMapper;

    /**
     * 查询赠品价值清单
     *
     * @param id 赠品价值清单主键
     * @return 赠品价值清单
     */
    @Override
    public PriceContractFreeGift selectPriceContractFreeGiftById(Long id) {
        return priceContractFreeGiftMapper.selectPriceContractFreeGiftById(id);
    }

    /**
     * 查询赠品价值清单列表
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 赠品价值清单
     */
    @Override
    public List<PriceContractFreeGift> selectPriceContractFreeGiftList(PriceContractFreeGift priceContractFreeGift) {
        return priceContractFreeGiftMapper.selectPriceContractFreeGiftList(priceContractFreeGift);
    }

    /**
     * 新增赠品价值清单
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 结果
     */
    @Override
    public int insertPriceContractFreeGift(PriceContractFreeGift priceContractFreeGift) {
        priceContractFreeGift.setCreateTime(DateUtils.getNowDate());
        priceContractFreeGift.setCreateBy(SecurityUtils.getUsername());
        return priceContractFreeGiftMapper.insertPriceContractFreeGift(priceContractFreeGift);
    }

    /**
     * 修改赠品价值清单
     *
     * @param priceContractFreeGift 赠品价值清单
     * @return 结果
     */
    @Override
    public int updatePriceContractFreeGift(PriceContractFreeGift priceContractFreeGift) {
        priceContractFreeGift.setUpdateTime(DateUtils.getNowDate());
        return priceContractFreeGiftMapper.updatePriceContractFreeGift(priceContractFreeGift);
    }

    /**
     * 批量删除赠品价值清单
     *
     * @param ids 需要删除的赠品价值清单主键
     * @return 结果
     */
    @Override
    public int deletePriceContractFreeGiftByIds(Long[] ids) {
        return priceContractFreeGiftMapper.deletePriceContractFreeGiftByIds(ids);
    }

    /**
     * 删除赠品价值清单信息
     *
     * @param id 赠品价值清单主键
     * @return 结果
     */
    @Override
    public int deletePriceContractFreeGiftById(Long id) {
        return priceContractFreeGiftMapper.deletePriceContractFreeGiftById(id);
    }

    /**
     * 导入赠品价值清单数据
     *
     * @param giftList 赠品价值清单列表
     * @param updateSupport 是否更新支持
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importPriceContractFreeGift(List<PriceContractFreeGift> giftList, boolean updateSupport, String operName) {
        if (giftList == null || giftList.size() == 0) {
            throw new RuntimeException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (PriceContractFreeGift gift : giftList) {
            try {
                // 验证必要字段
                if (gift.getCustomerCode() == null || "".equals(gift.getCustomerCode())) {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、客户编码不能为空");
                    continue;
                }else if (gift.getProductBarcode() == null || "".equals(gift.getProductBarcode())) {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、产品编码不能为空");
                    continue;
                }

                // 根据客户编码和产品编码查询是否存在记录
                PriceContractFreeGift existingGift = priceContractFreeGiftMapper.selectPriceContractFreeGiftByCustomerCodeAndProductBarcode(
                        gift.getCustomerCode(), gift.getProductBarcode());

                int result = 0;
                if (existingGift != null) {
                    // 如果存在且支持更新，则更新记录
                    if (updateSupport) {
                        gift.setId(existingGift.getId());
                        gift.setUpdateTime(DateUtils.getNowDate());
                        result = priceContractFreeGiftMapper.updatePriceContractFreeGift(gift);
                        if (result > 0) {
                            successNum++;
                            successMsg.append("<br/>" + successNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 更新成功");
                        } else {
                            failureNum++;
                            failureMsg.append("<br/>" + failureNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 更新失败");
                        }
                    } else {
                        // 如果存在但不支持更新，则跳过
                        successNum++;
                        successMsg.append("<br/>" + successNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 已存在，未更新");
                    }
                } else {
                    // 如果不存在，则新增记录
                    result = this.insertPriceContractFreeGift(gift);
                    if (result > 0) {
                        successNum++;
                        successMsg.append("<br/>" + successNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 导入成功");
                    } else {
                        failureNum++;
                        failureMsg.append("<br/>" + failureNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 导入失败");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、客户 " + gift.getCustomerCode() + " 产品 " + gift.getProductBarcode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new RuntimeException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
            return successMsg.toString();
        }
    }


}
