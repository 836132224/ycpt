package com.ruoyi.untils.service.impl;

import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.system.mapper.SysDictDataMapper;
import com.ruoyi.untils.mapper.CalculationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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



    /**
     * 毛利率计算
     * @param
     *        code 货品编码
     *        price 货品价格
     * @return
     */
    public String grossMargin(String code, Double price, Integer num)
    {
        //根据物料置换税率及其他信息
        Map<String, Object> stringObjectMap = calculationMapper.selectMaterialByCode(code);
        //获取税率
        BigDecimal taxRateDecimal = convertToBigDecimal(stringObjectMap.get("tax_rate"));
        //物料成本获取
        BigDecimal inventoryCostDecimal = convertToBigDecimal(stringObjectMap.get("inventory_cost"));




        //获取传入价格
        BigDecimal priceDecimal = BigDecimal.valueOf(price);
        //获取传入的数量
        BigDecimal numDecimal = BigDecimal.valueOf(num);

        //税金及附加系数
        BigDecimal value1 = null;
        //运输成本系数
        BigDecimal value2 = null;
        //运输成本最高系数
        BigDecimal value3 = null;
        //运输成本最低
        BigDecimal value4 = null;

        SysDictData sysDictData = new SysDictData();
        sysDictData.setDictType("grossprofit_rules");
        List<SysDictData> sysDictDataList = dictDataMapper.selectDictDataList(sysDictData);
        for (SysDictData sysDictData1 : sysDictDataList) {
            if (sysDictData1.getDictCode().equals("158")) {
                //税金及附加系数
                value1 = convertToBigDecimal(sysDictData1.getDictValue());
            } else if (sysDictData1.getDictCode().equals("159")){
                //运输成本系数
                value2 = convertToBigDecimal(sysDictData1.getDictValue());
            } else if (sysDictData1.getDictCode().equals("160")) {
                //运输成本最高系数
                value3 = convertToBigDecimal(sysDictData1.getDictValue());
            } else if (sysDictData1.getDictCode().equals("161")) {
                //运输成本最低
                value4 = convertToBigDecimal(sysDictData1.getDictValue());
            }
        }

        // 计算单品税后收入
        BigDecimal temp1 =   priceDecimal.divide(new BigDecimal(1).add(taxRateDecimal));
        // 计算税金及附加
        BigDecimal temp2 =   temp1.multiply(value1);

        // 计算运输成本
        BigDecimal temp3 =   temp1.multiply(value2);

        if (temp3.compareTo(value3) > 0) {
            temp3 = value3;
        } else if (temp3.compareTo(value4) < 0) {
            temp3 = value4;
        }
        //计算产品成本
        BigDecimal temp4 = inventoryCostDecimal.multiply(numDecimal);

        //计算毛利
        BigDecimal temp5 = temp1.subtract(temp2).subtract(temp3).subtract(temp4);

        //计算毛利率
        BigDecimal temp6 =   temp5.divide(temp1, 2, BigDecimal.ROUND_HALF_UP);

        System.out.println(temp6);


        return "通过";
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
