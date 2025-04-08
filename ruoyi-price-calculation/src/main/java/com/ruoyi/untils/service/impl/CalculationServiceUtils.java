package com.ruoyi.untils.service.impl;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.system.mapper.SysDictDataMapper;
import com.ruoyi.untils.mapper.CalculationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 计算工具类
 * 
 * @author 殷瑜泰
 */
@Service("calculationServiceUtils")
public class CalculationServiceUtils
{

    @Autowired
    private CalculationMapper calculationMapper;

    @Autowired
    private SysDictDataMapper dictDataMapper;

    private static final Log log = LogFactory.get();
    private static final BigDecimal ONE = new BigDecimal("1");
    private static final BigDecimal ONE_PERCENT = new BigDecimal("0.01");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    /**
     *
     * 毛利率计算
     *  @param jsonString 输入的 JSON 字符串，
     *                    包含：
     *                    promotionLevel: 大促等级
     *                    mechanismType: 0 达播， 1:自播
     *                    price: 售卖价格
     *                    materials :物品列表
     *                      materialCode: 物料编码
     *                      materialNum :  物料数量
     *                      materialPropertiesKey : 物料类别 0 主品 1 赠品 2 秒杀品
     *  @return 返回结果的 Map，包含 status
     *
     */
    public Map<String, Object> grossMargin(String jsonString) {
        try {
            //String jsonString
             //String jsonString = "{\"promotionLevel\":1,\"mechanismType\":0,\"price\":80,\"materials\":[{\"materialCode\":6944296203674,\"materialNum\":2,\"materialPropertiesKey\":0},{\"materialCode\":6936860101943,\"materialNum\":2,\"materialPropertiesKey\":0}]}";

            // 解析 JSON 字符串
            JSONObject jsonObject = JSONObject.parseObject(jsonString);

            // 验证输入参数
            if (jsonObject == null) {
                throw new IllegalArgumentException("输入 JSON 字符串为空");
            }

            // 获取促销活动等级
            String promotionLevel = jsonObject.getString("promotionLevel");
            if (promotionLevel == null) {
                throw new IllegalArgumentException("促销活动等级为空");
            }

            // 获取营销机制
            String mechanismType = jsonObject.getString("mechanismType");
            if (mechanismType == null) {
                throw new IllegalArgumentException("营销机制为空");
            }

            // 获取直播价格
            Double price = jsonObject.getDouble("price");
            if (price == null) {
                throw new IllegalArgumentException("直播价格为空");
            }

            // 获取材料列表
            JSONArray materials = jsonObject.getJSONArray("materials");
            if (materials == null || materials.isEmpty()) {
                throw new IllegalArgumentException("物料列表为空，请检查!");
            }

            // 获取系统配置系数
            Map<Long, BigDecimal> configCoefficients = new HashMap<>();
            SysDictData sysDictData = new SysDictData();
            sysDictData.setDictType("grossprofit_rules");
            List<SysDictData> sysDictDataList = dictDataMapper.selectDictDataList(sysDictData);
            for (SysDictData sysDictData1 : sysDictDataList) {
                configCoefficients.put(sysDictData1.getDictCode(), convertToBigDecimal(sysDictData1.getDictValue()));
            }

            // 获取系统配置系数
            BigDecimal taxRateCoefficient = configCoefficients.get(158L);
            BigDecimal transportCostCoefficient = configCoefficients.get(159L);
            BigDecimal maxTransportCost = configCoefficients.get(160L);
            BigDecimal minTransportCost = configCoefficients.get(161L);
            BigDecimal toleranceOffset = configCoefficients.get(162L);

            // 验证系统配置系数
            if (taxRateCoefficient == null || transportCostCoefficient == null || maxTransportCost == null || minTransportCost == null || toleranceOffset == null) {
                throw new IllegalArgumentException("系统配置系数缺失");
            }

            // 主品物料编码归集
            StringBuilder mainMaterialCodes = new StringBuilder();
            // 全量物料编码归集
            StringBuilder giftMaterialCodes = new StringBuilder();

            for (int i = 0; i < materials.size(); i++) {
                JSONObject material = materials.getJSONObject(i);
                String code = material.getString("materialCode");
                String materialPropertiesKey = material.getString("materialPropertiesKey");

                // 全量物料编码归集
                giftMaterialCodes.append(code).append(",");

                if ("0".equals(materialPropertiesKey) || "1".equals(materialPropertiesKey)) {
                    // 主品物料编码归集
                    mainMaterialCodes.append(code).append(",");
                }
            }

            // 根据物料置换税率及其他信息
            List<Map<String, Object>> materialInfoList = calculationMapper.selectMaterialByCode(mechanismType, giftMaterialCodes.toString(), promotionLevel);

            // 主品数量求和
            BigDecimal sumNum = BigDecimal.ZERO;
            // 主品毛利率+商品数量 求和
            BigDecimal sumMultiply = BigDecimal.ZERO;

            // 总税后收入
            BigDecimal totalAfterTaxIncome = BigDecimal.ZERO;
            // 产品成本求和
            BigDecimal totalCost = BigDecimal.ZERO;

            for (Map<String, Object> materialInfo : materialInfoList) {
                for (int j = 0; j < materials.size(); j++) {
                    JSONObject material = materials.getJSONObject(j);
                    String materialCode = material.getString("materialCode");

                    if (materialCode.equals(materialInfo.get("material_code"))) {
                        // 获取物料税率
                        BigDecimal taxRateDecimal = convertToBigDecimal(materialInfo.get("tax_rate"));
                        // 价格零售价占比
                        BigDecimal pricePercentage = convertToBigDecimal(materialInfo.get("price_percentage"));
                        // 获取物料成本
                        BigDecimal inventoryCostDecimal = convertToBigDecimal(materialInfo.get("inventory_cost"));
                        // 获取配置底线毛利率
                        BigDecimal grossProfitMarginBottomLine = convertToBigDecimal(materialInfo.get("gross_profit_margin_bottom_line"));
                        // 物品数量
                        BigDecimal materialNum = material.getBigDecimal("materialNum");

                        // 主品数量求和
                        if ("0".equals(material.getString("materialPropertiesKey")) || "1".equals(material.getString("materialPropertiesKey"))) {
                            sumNum = sumNum.add(materialNum);
                            sumMultiply = sumMultiply.add(materialNum.multiply(grossProfitMarginBottomLine));
                        }

                        // 获取传入价格
                        BigDecimal priceDecimal = BigDecimal.valueOf(price);
                        // 1+税率计算
                        BigDecimal denominator = ONE.add(taxRateDecimal);

                        // 检查 denominator 是否为零
                        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
                            throw new ArithmeticException("税率异常,请联系系统运维人员维护!");
                        }

                        // 单品税后收入计算
                        BigDecimal singleIncome = priceDecimal.multiply(pricePercentage).divide(denominator, 3, BigDecimal.ROUND_HALF_UP);
                        // 总税后收入计算
                        totalAfterTaxIncome = totalAfterTaxIncome.add(singleIncome);

                        // 产品成本计算
                        BigDecimal singleProductCost = inventoryCostDecimal.multiply(materialNum);
                        // 产品成本求和
                        totalCost = totalCost.add(singleProductCost);
                    }
                }
            }

            // 2. 税金及附加(税金及附加=总税后收入*value1)
            BigDecimal taxAdditional = totalAfterTaxIncome.multiply(taxRateCoefficient);
            // 3. 运输成本(运输成本=总税后收入*0.27（元）（判断：最低1.9元，最高10元）)
            BigDecimal transportCost = totalAfterTaxIncome.multiply(transportCostCoefficient);
            if (transportCost.compareTo(maxTransportCost) > 0) {
                transportCost = maxTransportCost;
            } else if (transportCost.compareTo(minTransportCost) < 0) {
                transportCost = minTransportCost;
            }
            // 5. 毛利
            BigDecimal grossProfit = totalAfterTaxIncome.subtract(taxAdditional).subtract(transportCost).subtract(totalCost);
            // 6. 计算毛利率
            BigDecimal grossMargin = grossProfit.divide(taxAdditional, 3, BigDecimal.ROUND_HALF_UP).multiply(ONE_PERCENT);

            // 主品加权底线毛利率
            BigDecimal weightedGrossMarginMain = sumMultiply.divide(sumNum, 3, BigDecimal.ROUND_HALF_UP);
            // 主品加权底线毛利率-1%
            BigDecimal weightedGrossMarginMainDown = weightedGrossMarginMain.subtract(ONE_PERCENT);

            log.info("计算毛利率: {}", grossMargin);
            log.info("主品加权底线毛利率: {}", weightedGrossMarginMain);
            log.info("主品加权底线毛利率-1%: {}", weightedGrossMarginMainDown);

            // 判断毛利率结果
            String status;
            if (grossMargin.compareTo(weightedGrossMarginMain) > 0) {
                status = "通过";
            } else if (grossMargin.compareTo(weightedGrossMarginMainDown) > 0 && grossMargin.compareTo(weightedGrossMarginMain) <= 0) {
                status = "调整";
            } else {
                status = "不通过";
            }

            // 构建返回结果 Map
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("status", status);
            log.info("测算状态: {}", status);

            return resultMap;

        } catch (Exception e) {
            log.error("毛利率计算异常: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("status", "error");
            errorResult.put("message", e.getMessage());
            return errorResult;
        }
    }


    /**
     * 将 Object 转换为 BigDecimal
     *
     * @param obj 输入对象
     * @return 转换后的 BigDecimal 值
     * @throws IllegalArgumentException 如果无法转换
     */
    private BigDecimal convertToBigDecimal(Object obj) {
        if (obj instanceof BigDecimal) {
            return (BigDecimal) obj;
        } else if (obj instanceof Number) {
            return BigDecimal.valueOf(((Number) obj).doubleValue());
        } else if (obj instanceof String) {
            try {
                return new BigDecimal((String) obj);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无法将字符串转换为 BigDecimal: " + obj, e);
            }
        } else {
            throw new IllegalArgumentException("不支持的类型: " + obj.getClass().getName());
        }
    }

}
