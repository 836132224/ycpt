package com.ruoyi.pricecontractfreegift.service.impl;

import java.util.List;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import com.ruoyi.pricecontractfreegift.mapper.PriceContractFreeGiftMapper;
import com.ruoyi.pricecontractfreegift.service.IPriceContractFreeGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 赠品价值清单Service业务层处理
 *
 * @author ruoyi
 * @date 2025-10-15
 */
@Service
public class PriceContractFreeGiftServiceImpl implements IPriceContractFreeGiftService {
    @Autowired
    private PriceContractFreeGiftMapper priceContractFreeGiftMapper;

    /**
     * 查询赠品价值清单
     *
     * @param customerCode 赠品价值清单主键
     * @return 赠品价值清单
     */
    @Override
    public PriceContractFreeGift selectPriceContractFreeGiftByCustomerCode(String customerCode) {
        return priceContractFreeGiftMapper.selectPriceContractFreeGiftByCustomerCode(customerCode);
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
     * @param customerCodes 需要删除的赠品价值清单主键
     * @return 结果
     */
    @Override
    public int deletePriceContractFreeGiftByCustomerCodes(String[] customerCodes) {
        return priceContractFreeGiftMapper.deletePriceContractFreeGiftByCustomerCodes(customerCodes);
    }

    /**
     * 删除赠品价值清单信息
     *
     * @param customerCode 赠品价值清单主键
     * @return 结果
     */
    @Override
    public int deletePriceContractFreeGiftByCustomerCode(String customerCode) {
        return priceContractFreeGiftMapper.deletePriceContractFreeGiftByCustomerCode(customerCode);
    }

    /**
     * 导入赠品价值清单数据
     *
     * @param giftList      赠品价值清单列表
     * @param updateSupport 是否更新支持
     * @param operName      操作用户
     * @return 结果
     */
    @Override
    public String importGift(List<PriceContractFreeGift> giftList, boolean updateSupport, String operName) {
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
                if (gift.getCustomerCode() == null || "".equals(gift.getCustomerCode().trim())) {
                    failureNum++;
                    failureMsg.append("<br/>第" + (successNum + failureNum) + "行客户编码不能为空");
                    continue;
                }

                // 判断是否存在
                PriceContractFreeGift existingGift = priceContractFreeGiftMapper.selectPriceContractFreeGiftByCustomerCode(gift.getProductBarcode());

                if (existingGift == null) {
                    // 新增
                    gift.setCreateBy(operName);
                    this.insertPriceContractFreeGift(gift);
                    successNum++;
                } else {
                    // 更新
                    gift.setUpdateBy(operName);
                    this.updatePriceContractFreeGift(gift);
                    successNum++;
                }
//                } else {
//                    failureNum++;
//                    failureMsg.append("<br/>第" + (successNum + failureNum) + "行客户编码[" + gift.getCustomerCode() + "]已存在");
//                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>第" + (successNum + failureNum) + "行导入失败：";
                failureMsg.append(msg + e.getMessage());
            }
        }

        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new RuntimeException(failureMsg.toString());
        } else {
            successMsg.append("恭喜您，数据已全部导入成功！共 " + successNum + " 条");
            return successMsg.toString();
        }
    }
}
