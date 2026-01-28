package com.ruoyi.bipcustomer.service;

import com.ruoyi.materialarchive.domain.MaterialArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BipCustomerService {

    /**
     * 根据客户编号查询客户信息
     * @return
     */
    List<Map<String,Object>> selectByCustomerCode(String customerName);

    /**
     * 根据物料编号查询物料信息
     * @return
     */
    List<Map<String,Object>> selectMaterList(String materialCode);



}
