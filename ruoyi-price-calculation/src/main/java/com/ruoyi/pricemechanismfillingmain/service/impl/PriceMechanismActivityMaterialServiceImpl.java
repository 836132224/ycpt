package com.ruoyi.pricemechanismfillingmain.service.impl;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PriceMechanismActivityMaterialServiceImpl implements IPriceMechanismActivityMaterialService {

    @Autowired
    private PriceMechanismActivityMaterialMapper priceMechanismActivityMaterialMapper;

    @Override
    public int add(PriceMechanismActivityMaterial priceMechanismActivityMaterial) {
        return priceMechanismActivityMaterialMapper.insertPriceMechanismActivityMaterial(priceMechanismActivityMaterial);
    }
}
