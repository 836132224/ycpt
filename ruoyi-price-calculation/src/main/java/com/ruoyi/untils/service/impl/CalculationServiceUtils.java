package com.ruoyi.untils.service.impl;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.system.mapper.SysDictDataMapper;
import com.ruoyi.untils.mapper.CalculationMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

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

    private static final Map<Object, Object> tempMap = Collections.unmodifiableMap(new HashMap<Object, Object>(4) {{
        put("aPriceStatus", "");
        put("secondHandStatus", "");
        put("singlePriceStatus", "");
    }});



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
            if (price == null || price <= 0) {
                throw new IllegalArgumentException("机制价格为空,或者机制价格小于等0");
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
            // 税金及附加
            BigDecimal taxRateCoefficient = configCoefficients.get(158L);
            // 运输成本系数
            // 运输成本系数
            BigDecimal transportCostCoefficient = configCoefficients.get(159L);
            // 运输成本系数最低
            BigDecimal minTransportCost  = configCoefficients.get(160L);
            // 运输成本系数最高
            BigDecimal maxTransportCost = configCoefficients.get(161L);
            //  毛利率调整区间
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

                if ("0".equals(materialPropertiesKey) || "2".equals(materialPropertiesKey)) {
                    // 主品物料编码归集
                    mainMaterialCodes.append(code).append(",");
                }
            }

            // 根据物料置换税率及其他信息
            List<Map<String, Object>> materialInfoList = calculationMapper.selectMaterialByCode(mechanismType, giftMaterialCodes.toString(), promotionLevel);
            if(materialInfoList.size() == 0){
                throw new IllegalArgumentException("所有商品不在物料档案库中，请联系陈敏茹维护");
            }
            //所有主品物料编码
            String code = giftMaterialCodes.toString();
            String[] split = code.split(",");
            for (Map<String, Object> materialInfo : materialInfoList) {
                //获取数据库中查询到的物料编码
                String inventoryCode = materialInfo.get("inventory_code").toString();
                //如果不存在该物料编码，则抛出异常
                if (!Arrays.asList(split).contains(inventoryCode)) {
                    throw new IllegalArgumentException("商品:" + inventoryCode + "不在物料档案库中，请联系陈敏茹维护");
                }
            }

            // 主品数量求和
            BigDecimal sumNum = BigDecimal.ZERO;
            // 主品毛利率+商品数量 求和
            BigDecimal sumMultiply = BigDecimal.ZERO;

            // 总税后收入
            BigDecimal totalAfterTaxIncome = BigDecimal.ZERO;
            // 产品成本求和
            BigDecimal totalCost = BigDecimal.ZERO;

            // 获取所有物料加数量的价格求和
            BigDecimal sumMaterialPrice = BigDecimal.ZERO;


//            if(materialInfoList.size() != materials.size()){
//                throw new IllegalArgumentException("测算物料信息缺失,请维护完整后重新测算!");
//            }

            for (int j = 0; j < materials.size(); j++) {
                for (Map<String, Object> materialInfo : materialInfoList) {
                    JSONObject material = materials.getJSONObject(j);
                    String materialCode = material.getString("materialCode");

                    if (materialCode.equals(materialInfo.get("material_code"))) {
                        // 获取物料税率
                        BigDecimal taxRateDecimal = convertToBigDecimal(materialInfo.get("tax_rate"));

                        // 价格零售价占比
                        // BigDecimal pricePercentage = convertToBigDecimal(materialInfo.get("price_percentage"));

                        // 获取物料零售价
                        BigDecimal unitPrice = convertToBigDecimal(materialInfo.get("unit_price"));

                        // 获取物料成本
                       Object inventoryCost = materialInfo.get("inventory_cost");
                       BigDecimal inventoryCostDecimal;
                       if (inventoryCost != null && !StringUtils.isBlank(inventoryCost.toString())) {
                           inventoryCostDecimal = convertToBigDecimal(inventoryCost);
                       } else {
                           throw new IllegalArgumentException("商品:" + materialInfo.get("material_code") + "未检索到物料成本,请联系赵永霞进行维护");
                       }


                        // 获取配置底线毛利率
                        if(!materialInfo.containsKey("gross_profit_margin_bottom_line") || materialInfo.get("gross_profit_margin_bottom_line") == null || StringUtils.isBlank(materialInfo.get("gross_profit_margin_bottom_line").toString())){
//                            throw new ArithmeticException("商品:"+materialInfo.get("material_code")+"未检索到底线毛利率,请联系赵永霞进行维护");
                            throw new ArithmeticException("商品:"+materialInfo.get("material_code")+"未检索到测算规则,请联系赵永霞进行维护");
                        }

                        BigDecimal grossProfitMarginBottomLine = convertToBigDecimal(materialInfo.get("gross_profit_margin_bottom_line"));
                        // 物品数量
                        BigDecimal materialNum = material.getBigDecimal("materialNum");

                        // 主品数量求和
                        if ("0".equals(material.getString("materialPropertiesKey")) || "2".equals(material.getString("materialPropertiesKey"))) {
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
                        //BigDecimal singleIncome = priceDecimal.multiply(pricePercentage).divide(denominator, 3, BigDecimal.ROUND_HALF_UP);
                        // 总税后收入计算
                        //totalAfterTaxIncome = totalAfterTaxIncome.add(singleIncome);
                        //单个物品价格
                        BigDecimal singleMaterialPrice = unitPrice.multiply(materialNum);
                        //所有物品零售价格求和
                        sumMaterialPrice = sumMaterialPrice.add(singleMaterialPrice);
                        // 产品成本计算
                        BigDecimal singleProductCost = inventoryCostDecimal.multiply(materialNum);
                        // 产品成本求和
                        totalCost = totalCost.add(singleProductCost);
                    }
                }
            }




            for (int j = 0; j < materials.size(); j++) {
                for (Map<String, Object> materialInfo : materialInfoList) {
                    JSONObject material = materials.getJSONObject(j);
                    String materialCode = material.getString("materialCode");
                    if (materialCode.equals(materialInfo.get("material_code"))) {
                        // 获取物料税率
                        BigDecimal taxRateDecimal = convertToBigDecimal(materialInfo.get("tax_rate"));
                        // 获取物料零售价
                        BigDecimal unitPrice = convertToBigDecimal(materialInfo.get("unit_price"));
                        // 物品数量
                        BigDecimal materialNum = material.getBigDecimal("materialNum");
                        // 获取传入价格
                        BigDecimal priceDecimal = BigDecimal.valueOf(price);
                        // 1+税率计算
                        BigDecimal denominator = ONE.add(taxRateDecimal);

                        //单个零售价
                        BigDecimal singleMaterialPrice = unitPrice.multiply(materialNum);

                        if (sumMaterialPrice.compareTo(BigDecimal.ZERO) == 0) {
                            throw new ArithmeticException("物品零售价格获取异常");
                        }
                        //单品占比
                        BigDecimal priceRate = singleMaterialPrice.divide(sumMaterialPrice, 3, BigDecimal.ROUND_HALF_UP);

                        // 检查 denominator 是否为零
                        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
                            throw new ArithmeticException("税率异常,请联系系统运维人员维护!");
                        }

                        // 单品税后收入计算
                        BigDecimal singleIncome = priceDecimal.multiply(priceRate).divide(denominator, 3, BigDecimal.ROUND_HALF_UP);
                        // 总税后收入计算
                        totalAfterTaxIncome = totalAfterTaxIncome.add(singleIncome);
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
//            // 6. 计算毛利率
//             //BigDecimal grossMargin = grossProfit.divide(totalAfterTaxIncome, 3, BigDecimal.ROUND_HALF_UP).multiply(ONE_PERCENT);
//            BigDecimal grossMargin = grossProfit.divide(totalAfterTaxIncome, 3, BigDecimal.ROUND_HALF_UP);
//            //BigDecimal grossMargin = grossProfit.divide(taxAdditional, 3, BigDecimal.ROUND_HALF_UP);
//
//            // 主品加权底线毛利率
//            BigDecimal weightedGrossMarginMain = sumMultiply.divide(sumNum, 3, BigDecimal.ROUND_HALF_UP);

            // 毛利率计算
            if (totalAfterTaxIncome.compareTo(BigDecimal.ZERO) == 0) {
//                throw new ArithmeticException("总税后收入为零，无法计算毛利率");
                throw new ArithmeticException("总税后收入为零，无法计算测算规则");
            }
            //计算毛利率
            BigDecimal grossMargin = grossProfit.divide(totalAfterTaxIncome, 3, BigDecimal.ROUND_HALF_UP);

            // 主品加权底线毛利率计算
            if (sumNum.compareTo(BigDecimal.ZERO) == 0) {
//                throw new ArithmeticException("主品数量总和为零，无法计算主品加权底线毛利率");
                throw new ArithmeticException("主品数量总和为零，计算异常");
            }
            //所有主品底线加权平均毛利率
            BigDecimal weightedGrossMarginMain = sumMultiply.divide(sumNum, 3, BigDecimal.ROUND_HALF_UP);


            // 主品加权底线毛利率-偏移量%
            BigDecimal weightedGrossMarginMainDown = weightedGrossMarginMain.subtract(toleranceOffset);
            // 主品加权底线毛利率+偏移量%
            BigDecimal weightedGrossMarginMainUp = weightedGrossMarginMain.add(toleranceOffset);



            log.info("计算毛利率: {}", grossMargin);
            log.info("主品加权底线毛利率: {}", weightedGrossMarginMain);
            log.info("主品加权底线毛利率+ 偏移量%: {}", weightedGrossMarginMainDown);
            log.info("主品加权底线毛利率- 偏移量%: {}", weightedGrossMarginMainUp);

            // 判断毛利率结果
            /**
             *
             * 通过: 计算毛利率-所有主品底线加权平均毛利率＞偏移量
             * 调整：所有主品底线加权平均毛利率+偏移量% > 计算毛利率 ≥所有主品底线加权平均毛利率-偏移量%
             * 不通过: 计算毛利率-所有主品底线加权平均毛利率≤-偏移量
             *
             */
            String status = validateGrossMargin(grossMargin, weightedGrossMarginMain, toleranceOffset);

            // 构建返回结果 Map
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("status", status);
            resultMap.put("value", grossMargin);
            log.info("测算状态: {}", status);

            return resultMap;

        } catch (Exception e) {
            e.printStackTrace();
            log.error("测算规则计算异常: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("status", "error");
            errorResult.put("value", "0");
            errorResult.put("message", e.getMessage());
            return errorResult;
        }
    }






    /**
     * 二手控价
     * @param jsonString
     * @return
     */
    public Map<String, Object> secondHandPriceControl(String jsonString) {
        // 构建返回结果 Map
        Map<String, Object> resultMap = new HashMap<>();
        try {
            //String jsonString
            //String jsonString = "{\"promotionLevel\":1,\"isSuperHead\":1,\"price\":80,\"materials\":[{\"materialCode\":6944296203674,\"materialNum\":2,\"materialPropertiesKey\":0},{\"materialCode\":6936860101943,\"materialNum\":2,\"materialPropertiesKey\":0}]}";

            // 校验输入参数
            if (jsonString == null || jsonString.trim().isEmpty()) {
                throw new IllegalArgumentException("输入 JSON 字符串为空或无效");
            }

            //解析 JSON 字符串
            JSONObject jsonObject = JSONObject.parseObject(jsonString);
            if (jsonObject == null) {
                throw new IllegalArgumentException("JSON 解析失败，请检查输入格式");
            }

            // 提取并校验必要字段
            String isSuperHead = validateAndGet(jsonObject, "isSuperHead", "标记是否超头为空");
            String promotionLevel = validateAndGet(jsonObject, "promotionLevel", "大促等级为空");
            BigDecimal price = validateAndGet(jsonObject, "price", "直播价格为空", BigDecimal.class);
            JSONArray materials = validateAndGet(jsonObject, "materials", "物料列表为空，请检查!", JSONArray.class);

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
                if ("0".equals(materialPropertiesKey) || "2".equals(materialPropertiesKey)) {
                    // 主品物料编码归集
                    mainMaterialCodes.append(code).append(",");
                }
            }

            // 查询二手控价配置信息
            List<Map<String, Object>> materialInfoList = calculationMapper.selectSecondHandMaterialConfig(giftMaterialCodes.toString(), promotionLevel);

            if (materialInfoList == null || materialInfoList.isEmpty()) {
                log.info("未匹配到对应的二手控价配置信息");
               // throw new RuntimeException("未配置二手控价,请联系李姝璇配置");
                resultMap.put("status", "error");
                resultMap.put("message", "未配置二手控价,请联系李姝璇配置");
                resultMap.put("result", tempMap);
                return resultMap;
            }

            // 处理物料信息
            resultMap = processMaterials(materials, materialInfoList, price, isSuperHead);

        } catch (Exception e) {
            log.error("二手控价: {}", e.getMessage(), e);
            resultMap.put("status", "error");
            resultMap.put("message", e.getMessage());
            resultMap.put("result", tempMap);
            return resultMap;
            // throw new RuntimeException("未配置二手控价,请联系李姝璇配置");
        }
        return resultMap;
    }



    private <T> T validateAndGet(JSONObject jsonObject, String key, String errorMessage, Class<T> clazz) {
    T value = jsonObject.getObject(key, clazz);
    if (value == null) {
        throw new IllegalArgumentException(errorMessage);
    }
    return value;
}

    private <T> T validateAndGet(JSONObject jsonObject, String key, String errorMessage) {
        return (T) validateAndGet(jsonObject, key, errorMessage, String.class);
    }

    /**
     * 创建物料 Map
     * @return
     */

    private Map<String, Object> processMaterials(JSONArray materials, List<Map<String, Object>> materialInfoList, BigDecimal price, String isSuperHead) {
        Map<String, Object> resultMap = new HashMap<>();

        // 全量物料列表
        ArrayList<Object> allMaterialList = new ArrayList<>();
        // 赠品物料列表
        ArrayList<Object> slaveMaterialList = new ArrayList<>();
        // 主品物料列表
        ArrayList<Object> mainMaterialList = new ArrayList<>();

//        if(materialInfoList.size() != materials.size()){
//            log.info("未匹配到对应的二手控价配置信息");
//            resultMap.put("status", "error");
//            resultMap.put("message", "未配置二手控价,请联系李姝璇配置");
//            resultMap.put("result", tempMap);
//            return resultMap;
//        }

        for (Map<String, Object> materialInfo : materialInfoList) {
            for (int j = 0; j < materials.size(); j++) {
                JSONObject material = materials.getJSONObject(j);
                if (material.getString("materialCode").equals(materialInfo.get("material_code"))) {
                    //组装物料信息对象
                    Map<String, Object> materialMap = createMaterialMap(material, materialInfo);
                    //存放入集合 全量物料
                    allMaterialList.add(materialMap);
                    String materialPropertiesKey = material.getString("materialPropertiesKey");

                    if ("0".equals(materialPropertiesKey) || "2".equals(materialPropertiesKey)) {
                        //存放入集合 主品物料
                        mainMaterialList.add(materialMap);
                    } else if ("1".equals(materialPropertiesKey)) {
                        //存放入集合 赠品物料
                        slaveMaterialList.add(materialMap);
                    }
                }
            }
        }

        resultMap.putAll(calculatePrices(price, mainMaterialList, slaveMaterialList, isSuperHead));

        //resultMap.put("mergedMaterials", mergeMaterials(allMaterialList));
        return resultMap;
    }

    private Map<String, Object> createMaterialMap(JSONObject material, Map<String, Object> materialInfo) {
        Map<String, Object> materialMap = new HashMap<>();
        materialMap.put("singleControlPriceMaintenance", convertToBigDecimal(StringUtils.isBlank(materialInfo.get("def1").toString()) ? BigDecimal.ZERO : new BigDecimal(materialInfo.get("def1").toString())));
        materialMap.put("materialCode", materialInfo.get("material_code"));
        materialMap.put("materialNameTy", materialInfo.get("material_name_ty") == null ? "" : materialInfo.get("material_name_ty").toString());
        materialMap.put("minSpecs", convertToBigDecimal(materialInfo.get("min_specs") == null ? BigDecimal.ZERO : new BigDecimal(materialInfo.get("min_specs").toString())));
        materialMap.put("minNumber", convertToBigDecimal(materialInfo.get("min_number") == null ? BigDecimal.ZERO : new BigDecimal(materialInfo.get("min_number").toString())));
        materialMap.put("secondHandPrice", convertToBigDecimal(materialInfo.get("promotion_price_control")));
        materialMap.put("aPriceControl", convertToBigDecimal(materialInfo.get("a_price_control")));
        materialMap.put("materialNum", material.getBigDecimal("materialNum"));
        materialMap.put("supeHeadPriceControl", convertToBigDecimal(materialInfo.get("supe_head_price_control")));
        materialMap.put("notSupeHeadPriceControl", convertToBigDecimal(materialInfo.get("not_supe_head_price_control")));
        materialMap.put("materialPropertiesKey", material.getString("materialPropertiesKey"));
        BigDecimal sumAMaterialPrice = ((BigDecimal) materialMap.get("aPriceControl")).multiply((BigDecimal) materialMap.get("materialNum"));
        BigDecimal sumSecondHandPriceMaterialPrice = ((BigDecimal) materialMap.get("secondHandPrice")).multiply((BigDecimal) materialMap.get("materialNum"));
        materialMap.put("sumAMaterialPrice", sumAMaterialPrice);
        materialMap.put("sumSecondHandPriceMaterialPrice", sumSecondHandPriceMaterialPrice);
        return materialMap;
    }

    /**
     *
     * @param price   机制价格
     * @param mainMaterialList  主品物料列表
     * @param slaveMaterialList 赠品物料列表
     * @param isSuperHead 是否超头 0 是 1 不是
     * @return
     */
    private Map<String, Object> calculatePrices(BigDecimal price, List<Object> mainMaterialList, List<Object> slaveMaterialList, String isSuperHead) {
        Map<String, Object> resultMap = new HashMap<>();

        Map<String, Object> resultInMap = new HashMap<>();
        // 计算赠品物料二手价求和
        BigDecimal sumSlaveMaterialPrice = slaveMaterialList.stream()
                .map(o -> ((Map<String, BigDecimal>) o).get("sumSecondHandPriceMaterialPrice"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 机制价格 减去 赠品物料二手价求和 （主品残值）
        BigDecimal calculateSecondHandPrice = price.subtract(sumSlaveMaterialPrice);

        // 获取主品物料二手价求和
        BigDecimal sumMainMaterialPrice = mainMaterialList.stream()
                .map(o -> ((Map<String, BigDecimal>) o).get("sumSecondHandPriceMaterialPrice"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //计算主物料A价总和
        BigDecimal sumMainMaterialPriceA = mainMaterialList.stream()
                .map(o -> ((Map<String, BigDecimal>) o).get("sumAMaterialPrice"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 判断二手价判定是否通过（主品残值和主品二手价求和）
        resultInMap.put("secondHandStatus", calculateSecondHandPrice.compareTo(sumMainMaterialPrice) > 0 ? "通过" : "不通过");

        // 判断A价控制是否通过
        resultInMap.put("aPriceStatus", calculateSecondHandPrice.compareTo(sumMainMaterialPriceA) > 0 ? "通过" : "不通过");

        // 单支控价状态 判断
        resultInMap.putAll(calculateSinglePrice(mainMaterialList, slaveMaterialList,price, isSuperHead));






        resultMap.put("status", "success");
        resultMap.put("message", "测算成功");
        resultMap.put("result", resultInMap);
        return resultMap;
    }

    /**
     * 单支核算
     * @param mainMaterialList
     * @param price
     * @param isSuperHead/
     * @return
     */
    private Map<String, Object> calculateSinglePrice(List<Object> mainMaterialList, List<Object> slaveMaterialList,BigDecimal price, String isSuperHead) {
        Map<String, Object> resultMap = new HashMap<>();
        // 主品物料列表中找到单价最高的物料信息
        Optional<Object> maxMaterial = mainMaterialList.stream()
                .max(Comparator.comparing(o -> ((BigDecimal) ((Map<String, Object>) o).get("sumSecondHandPriceMaterialPrice"))));

        if (maxMaterial.isPresent()) {
            Map<String, Object> maxMaterialMap = (Map<String, Object>) maxMaterial.get();

            // 主物料中非当前类型物料的二手价总和
            BigDecimal nonCoreResidualValue = mainMaterialList.stream()
                    .filter(o -> !((Map<String, Object>) o).get("materialNameTy").equals(maxMaterialMap.get("materialNameTy")))
                    .map(o -> ((Map<String, BigDecimal>) o).get("sumSecondHandPriceMaterialPrice"))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 赠品物料中非当前类型物料的二手价总和
            BigDecimal  nonCoreResidualValue1 =  slaveMaterialList.stream()
                    .filter(o -> !((Map<String, Object>) o).get("materialNameTy").equals(maxMaterialMap.get("materialNameTy")))
                    .map(o -> ((Map<String, BigDecimal>) o).get("sumSecondHandPriceMaterialPrice"))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 合并主赠品非核心物料残值
            BigDecimal nonCoreResidualValue2 = nonCoreResidualValue.add(nonCoreResidualValue1);

            // 主物料中当前类型物料的(最小生产单位×数量)总和
            BigDecimal numberValue = mainMaterialList.stream()
                    .filter(o -> ((Map<String, Object>) o).get("materialNameTy").equals(maxMaterialMap.get("materialNameTy")))
                    .map(o -> ((Map<String, BigDecimal>) o).get("minNumber").multiply(((Map<String, BigDecimal>) o).get("materialNum")))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            //赠品物料中当前类型物料的(最小生产单位×数量)总和
            BigDecimal  numberValue1 =  slaveMaterialList.stream()
                    .filter(o -> ((Map<String, Object>) o).get("materialNameTy").equals(maxMaterialMap.get("materialNameTy")))
                    .map(o -> ((Map<String, BigDecimal>) o).get("minNumber").multiply(((Map<String, BigDecimal>) o).get("materialNum")))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);


            // 合并主赠品核心物料数量
            BigDecimal numberValue2 = numberValue1.add(numberValue);

           // BigDecimal minNumber = (BigDecimal) maxMaterialMap.get("minNumber");
            if (numberValue2.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("物料:" +maxMaterialMap.get("materialCode")+ "单支控价计算异常,未获取到最小生产单位");
            }
            // 计算二手核算单支价格：(机制价格 - 非核心物料残值) / 核心物料数量
            BigDecimal calculateThePricePerUnit = price.subtract(nonCoreResidualValue2).divide(numberValue2, 2, BigDecimal.ROUND_HALF_UP);
            BigDecimal supeHeadPriceControl = (BigDecimal) maxMaterialMap.get("supeHeadPriceControl");
            BigDecimal notSupeHeadPriceControl = (BigDecimal) maxMaterialMap.get("notSupeHeadPriceControl");

            // 维护的单支控价
            BigDecimal singleControlPriceMaintenance = (BigDecimal) maxMaterialMap.get("singleControlPriceMaintenance");

            // 计算单支价格 =  机制价格/核心物料数量
            BigDecimal singlePrice = price.divide(numberValue2, 2, BigDecimal.ROUND_HALF_UP);

            // 单支价格
            resultMap.put("singlePrice", singlePrice);
            // 二手核算单支价格
            resultMap.put("secondHandAccountingSinglePrice", calculateThePricePerUnit);

            // 二手单支价格状态判定
            if ("0".equals(isSuperHead)) {
                resultMap.put("singlePriceStatus", calculateThePricePerUnit.compareTo(supeHeadPriceControl) > 0 ? "通过" : "不通过");
            } else {
                resultMap.put("singlePriceStatus", calculateThePricePerUnit.compareTo(notSupeHeadPriceControl) > 0 ? "通过" : "不通过");
            }

            // 单支价格状态判定
            resultMap.put("single1PriceStatus", singlePrice.compareTo(singleControlPriceMaintenance) > 0 ? "通过" : "不通过");







        } else {
            log.error("未找到单价最高数据");
        }
        return resultMap;
    }

    private List<Map<String, Object>> mergeMaterials(List<Object> allMaterialList) {
        Map<String, Map<String, Object>> mergedMaterials = new HashMap<>();
        for (Object obj : allMaterialList) {
            Map<String, Object> materialMap = (Map<String, Object>) obj;
            String materialNameTy = (String) materialMap.get("materialNameTy");

            if (!mergedMaterials.containsKey(materialNameTy)) {
                mergedMaterials.put(materialNameTy, new HashMap<>(materialMap));
            } else {
                Map<String, Object> existingMaterialMap = mergedMaterials.get(materialNameTy);
                existingMaterialMap.put("minNumber", addBigDecimals(existingMaterialMap, materialMap, "minNumber"));
                existingMaterialMap.put("sumAMaterialPrice", addBigDecimals(existingMaterialMap, materialMap, "sumAMaterialPrice"));
                existingMaterialMap.put("sumSecondHandPriceMaterialPrice", addBigDecimals(existingMaterialMap, materialMap, "sumSecondHandPriceMaterialPrice"));
            }
        }

        return new ArrayList<>(mergedMaterials.values());
    }

    private BigDecimal addBigDecimals(Map<String, Object> map1, Map<String, Object> map2, String key) {
        return ((BigDecimal) map1.get(key)).add((BigDecimal) map2.get(key));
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

    /**
     * 毛利率验证
     * @param calculatedMargin 计算毛利率
     * @param weightedAverageMargin 所有主品底线加权平均毛利率
     * @param offset 偏移量
     * @return 验证结果："通过"、"调整"或"不通过"
     */
    public String validateGrossMargin(BigDecimal calculatedMargin, BigDecimal weightedAverageMargin, BigDecimal offset) {
        if (calculatedMargin == null || weightedAverageMargin == null || offset == null) {
            throw new IllegalArgumentException("确实必要测算参数");
        }
        //计算毛利率 - 所有主品底线加权平均毛利率 = 差值
        BigDecimal difference = calculatedMargin.subtract(weightedAverageMargin);

        if (difference.compareTo(offset) > 0) {
            return "通过";
        } else if (difference.compareTo(offset.negate()) >= 0) {
            return "调整";
        } else {
            return "不通过";
        }
    }

}
