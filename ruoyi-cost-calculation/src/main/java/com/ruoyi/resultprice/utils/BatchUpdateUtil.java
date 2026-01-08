package com.ruoyi.resultprice.utils;

import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 批量更新工具类
 */
@Component
public class BatchUpdateUtil {

    /**
     * 默认批次大小
     */
    private static final int DEFAULT_BATCH_SIZE = 100;

    /**
     * 最大批次大小（防止SQL过长）
     */
    private static final int MAX_BATCH_SIZE = 500;

    /**
     * 将大列表分割成小批次
     * 
     * @param list 原始列表
     * @param batchSize 批次大小
     * @return 分批后的列表
     */
    public static List<List<CostEstimationCalculationResult>> splitList(List<CostEstimationCalculationResult> list, int batchSize) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 确保批次大小在合理范围内
        batchSize = Math.max(1, Math.min(batchSize, MAX_BATCH_SIZE));
        
        List<List<CostEstimationCalculationResult>> result = new ArrayList<>();
        int size = list.size();
        
        for (int i = 0; i < size; i += batchSize) {
            int end = Math.min(i + batchSize, size);
            result.add(new ArrayList<>(list.subList(i, end)));
        }
        
        return result;
    }

    /**
     * 使用默认批次大小分割列表
     * 
     * @param list 原始列表
     * @return 分批后的列表
     */
    public static List<List<CostEstimationCalculationResult>> splitList(List<CostEstimationCalculationResult> list) {
        return splitList(list, DEFAULT_BATCH_SIZE);
    }

    /**
     * 创建分批次更新的参数Map
     * 
     * @param chunkList 当前批次的数据
     * @return 参数Map
     */
    public static Map<String, Object> createChunkParams(List<CostEstimationCalculationResult> chunkList) {
        Map<String, Object> params = new HashMap<>();
        params.put("chunkList", chunkList);
        return params;
    }

    /**
     * 根据数据量推荐最优的批量更新策略
     * 
     * @param dataSize 数据量大小
     * @return 推荐策略
     */
    public static BatchUpdateStrategy recommendStrategy(int dataSize) {
        if (dataSize <= 50) {
            return BatchUpdateStrategy.SINGLE_BATCH;
        } else if (dataSize <= 200) {
            return BatchUpdateStrategy.OPTIMIZED_BATCH;
        } else {
            return BatchUpdateStrategy.CHUNK_BATCH;
        }
    }

    /**
     * 批量更新策略枚举
     */
    public enum BatchUpdateStrategy {
        /**
         * 单次批量更新（适用于小数据量）
         */
        SINGLE_BATCH,
        
        /**
         * 优化批量更新（临时表方式，适用于中等数据量）
         */
        OPTIMIZED_BATCH,
        
        /**
         * 分批次批量更新（适用于大数据量）
         */
        CHUNK_BATCH
    }

    /**
     * 计算建议的批次大小
     * 
     * @param totalSize 总数据量
     * @return 建议的批次大小
     */
    public static int calculateBatchSize(int totalSize) {
        if (totalSize <= 50) {
            return totalSize;
        } else if (totalSize <= 200) {
            return 50;
        } else if (totalSize <= 1000) {
            return 100;
        } else {
            return 200;
        }
    }

    /**
     * 检查是否所有对象的更新字段都相同
     * 如果相同，可以使用更高效的更新策略
     * 
     * @param list 数据列表
     * @return 是否所有对象的更新字段都相同
     */
    public static boolean hasSameUpdateFields(List<CostEstimationCalculationResult> list) {
        if (list == null || list.size() <= 1) {
            return true;
        }
        
        CostEstimationCalculationResult first = list.get(0);
        
        for (int i = 1; i < list.size(); i++) {
            CostEstimationCalculationResult current = list.get(i);
            
            // 检查关键字段是否相同
            if (!isFieldEqual(first.getMsrp(), current.getMsrp()) ||
                !isFieldEqual(first.getRawMaterialCost(), current.getRawMaterialCost()) ||
                !isFieldEqual(first.getPackMaterialCost(), current.getPackMaterialCost()) ||
                !isFieldEqual(first.getTotalCost(), current.getTotalCost()) ||
                !isFieldEqual(first.getUpdateBy(), current.getUpdateBy()) ||
                !isFieldEqual(first.getUpdateTime(), current.getUpdateTime())) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 比较两个字段是否相等（处理null值）
     */
    private static boolean isFieldEqual(Object field1, Object field2) {
        if (field1 == null && field2 == null) {
            return true;
        }
        if (field1 == null || field2 == null) {
            return false;
        }
        return field1.equals(field2);
    }
}