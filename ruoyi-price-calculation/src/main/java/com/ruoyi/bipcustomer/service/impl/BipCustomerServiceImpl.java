package com.ruoyi.bipcustomer.service.impl;

import com.ruoyi.bipcustomer.mapper.BipCustomerMapper;
import com.ruoyi.bipcustomer.service.BipCustomerService;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class BipCustomerServiceImpl implements BipCustomerService {

    @Autowired
    private BipCustomerMapper bipCustomerMapper;

    @Autowired
    private RedisCache redisCache;

    private static final String CUSTOMER_CACHE_KEY = "bip:customer:list";

    private static final String MATERIAL_CACHE_KEY = "bip:material:list";

    @Autowired
    private MaterialArchiveMapper materialArchiveMapper;


    /**
     * 根据客户名称获取BIP客户信息（支持模糊匹配）
     * @param customerName 客户名称，如果为null或空则查询所有客户
     * @return
     */
    @Override
    public List<Map<String, Object>> selectByCustomerCode(String customerName) {
        // 构建缓存键（全量数据的缓存键）
        String allDataCacheKey = CUSTOMER_CACHE_KEY;

        // 先尝试从Redis中获取全量数据
        List<Map<String, Object>> allCustomerList = redisCache.getCacheObject(allDataCacheKey);
        if (allCustomerList == null) {
            // Redis中没有全量数据，则从数据库查询
            allCustomerList = bipCustomerMapper.selectByCustomerCode(null);

            // 将全量数据存储到Redis中，缓存24小时
            if (allCustomerList != null) {
                redisCache.setCacheObject(allDataCacheKey, allCustomerList, 24, TimeUnit.HOURS);
            }
        }

        // 如果没有提供客户名称，则返回所有数据
        if (customerName == null || customerName.trim().isEmpty()) {
            return allCustomerList;
        }

        // 如果提供了客户名称，则从全量数据中筛选匹配的数据
        return allCustomerList.stream()
                .filter(customer -> {
                    Object nameObj = customer.get("NAME");
                    if (nameObj instanceof String) {
                        return ((String) nameObj).toLowerCase().contains(customerName.toLowerCase());
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> selectMaterList(String materialCode) {
        // 构建缓存键（全量数据的缓存键）
        String allDataCacheKey = MATERIAL_CACHE_KEY;

        // 先尝试从Redis中获取全量数据
        List<Map<String, Object>> allMaterList = redisCache.getCacheObject(allDataCacheKey);
        if (allMaterList == null) {
            // Redis中没有全量数据，则从数据库查询
            allMaterList = bipCustomerMapper.selectMaterList(null);

            // 将全量数据存储到Redis中，缓存24小时
            if (allMaterList != null) {
                redisCache.setCacheObject(allDataCacheKey, allMaterList, 24, TimeUnit.HOURS);
            }
        }

        // 如果没有提供客户名称，则返回所有数据
        if (materialCode == null || materialCode.trim().isEmpty()) {
            return allMaterList;
        }

        // 如果提供了客户名称，则从全量数据中筛选匹配的数据
        return allMaterList.stream()
                .filter(customer -> {
                    Object nameObj = customer.get("CODE");
                    if (nameObj instanceof String) {
                        return ((String) nameObj).toLowerCase().contains(materialCode.toLowerCase());
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

}
