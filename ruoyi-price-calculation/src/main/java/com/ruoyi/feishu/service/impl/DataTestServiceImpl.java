package com.ruoyi.feishu.service.impl;

import com.ruoyi.feishu.domain.DataTest;
import com.ruoyi.feishu.domain.messageEntity.BaseFeishuMessage;
import com.ruoyi.feishu.mapper.DataTestMapper;
import com.ruoyi.feishu.service.DataTestService;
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
