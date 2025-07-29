package com.ruoyi.api.control;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/price")
public class PriceController {

    @Autowired
    private CalculationServiceUtils calculationServiceUtils;


    /**
     * 毛利率测算接口
     * @param jsonString
     * @return
     */

    @PreAuthorize("@ss.hasPermi('api:grossprofit:check')")
    @PostMapping("/grossProfitCalculation")
    @Log(title = "毛利率测算接口", businessType = BusinessType.OTHER)
    public AjaxResult grossProfitCalculation(@RequestBody String jsonString) {
        HashMap<Object, Object> resultMap = new HashMap<>();
        Map<String, Object> stringObjectMap = calculationServiceUtils.grossMargin(jsonString);
        String status = stringObjectMap.get("status").toString();

        if (status.equals("error")){
            resultMap.put("status", "error");
            resultMap.put("message", stringObjectMap.get("message").toString());
            return AjaxResult.error(stringObjectMap.get("message").toString(),resultMap);
        } else {
            resultMap.put("status", "success");
            resultMap.put("message", stringObjectMap.get("status").toString());
            return AjaxResult.success(stringObjectMap.get("status").toString(),resultMap);
        }

    }


    /**
     * 计算机制
     * 待参照标准的毛利测算接口
     * @param jsonString
     * @return
     */
    @PreAuthorize("@ss.hasPermi('api:grossprofit:check')")
    @PostMapping("/grossProfitCalculationCheck")
    @Log(title = "毛利率测算比较", businessType = BusinessType.OTHER)
    public AjaxResult grossProfitCalculationCheck(@RequestBody String jsonString) {
        checkJsonString(jsonString);

        JSONObject jsonObject = JSONObject.parseObject(jsonString);

        if (!jsonObject.containsKey("reference") || !jsonObject.containsKey("calculating")) {
            HashMap<Object, Object> resultMap = new HashMap<>();
            resultMap.put("status", "error");
            resultMap.put("message", "缺少必要参数：reference 或 calculating");
            return AjaxResult.error("缺少必要参数：reference 或 calculating", resultMap);
        }
        String reference = jsonObject.getString("reference");
        String calculating = jsonObject.getString("calculating");
        HashMap<Object, Object> resultMap = new HashMap<>();
        Map<String, Object> referenceMap = calculationServiceUtils.grossMargin(reference);
        Map<String, Object> calculatingMap = calculationServiceUtils.grossMargin(calculating);
        String referenceStatus = referenceMap.get("status").toString();
        String calculatingStatus = calculatingMap.get("status").toString();
        if (referenceStatus.equals("error")){
            resultMap.put("status", "error");
            resultMap.put("message", "标准机制异常："+ referenceMap.get("message").toString());
            return AjaxResult.error("标准机制异常："+ referenceMap.get("message").toString(),resultMap);
        } else if (calculatingStatus.equals("error")){
            resultMap.put("status", "error");
            resultMap.put("message", "测算机制异常："+ calculatingMap.get("message").toString());
            return AjaxResult.error("测算机制异常："+ calculatingMap.get("message").toString(),resultMap);
        } else {
            resultMap.put("status", "success");
            Object refValueObj = referenceMap.get("value");
            Object calcValueObj = calculatingMap.get("value");

            if (!(refValueObj instanceof BigDecimal) || !(calcValueObj instanceof BigDecimal)) {
                String msg = "毛利率数据异常";
                resultMap.put("status", "error");
                resultMap.put("message", msg);
                return AjaxResult.error(msg, resultMap);
            }

            BigDecimal referenceValue = (BigDecimal) refValueObj;
            BigDecimal calculatingValue = (BigDecimal) calcValueObj;

            int compareResult = referenceValue.compareTo(calculatingValue);
            if (compareResult > 0) {
                resultMap.put("message", "参照的标准机制的毛利率高于需要测算的机制");
            } else if (compareResult < 0) {
                resultMap.put("message", "参照的标准机制的毛利率低于需要测算的机制");
            } else {
                resultMap.put("message", "参照的标准机制的毛利率等于需要测算的机制");
            }
            return AjaxResult.success(resultMap);
        }
    }

    private void checkJsonString(String jsonString) {
        // 解析 JSON 字符串
        JSONObject jsonObject = JSONObject.parseObject(jsonString);

        // 验证输入参数
        if (jsonObject == null) {
            throw new IllegalArgumentException("输入 JSON 字符串为空");
        }

        // 获取参照的标准机制
        String reference = jsonObject.getString("reference");
        if (reference == null) {
            throw new IllegalArgumentException("参照机制不能为空");
        }
        // 获取需要测算的机制
        String calculating = jsonObject.getString("calculating");
        if (calculating == null) {
            throw new IllegalArgumentException("测算机制不能为空");
        }

    }


    /**
     *
     * 二手价测算接口
     * @return
     *
     */
    @PostMapping("/secondHandPriceCalculation")
    public AjaxResult secondHandPriceCalculation(@RequestBody String jsonString) {
        Map<String, Object> stringObjectMap = calculationServiceUtils.secondHandPriceControl(jsonString);
        return AjaxResult.success(stringObjectMap);
    }


}
