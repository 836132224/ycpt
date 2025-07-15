package com.ruoyi.untils;

import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class SequenceInitializer {

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @PostConstruct
    public void initSequence() {
        Integer maxSeqFromDB = priceMechanismActivityMapper.selectMaxIdToday();

        // 设置初始值，如果为空则默认为 0
        int initialValue = (maxSeqFromDB != null) ? maxSeqFromDB : 0;

        // 设置 sequence 初始值
        SequenceGenerator.getSequence().set(initialValue);

        // 设置 lastDate 为今天
        SequenceGenerator.setLastDate(new SimpleDateFormat("yyyyMMdd").format(new Date()));

    }
}
