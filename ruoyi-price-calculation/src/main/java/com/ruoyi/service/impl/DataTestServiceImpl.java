package com.ruoyi.service.impl;

import com.ruoyi.domain.DataTest;
import com.ruoyi.mapper.DataTestMapper;
import com.ruoyi.service.DataTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataTestServiceImpl implements DataTestService {
    @Autowired
    private DataTestMapper dataTestMapper;


    @Override
    public int addDataTest(DataTest dataTest) {
        return dataTestMapper.addDataTest(dataTest);
    }
}
