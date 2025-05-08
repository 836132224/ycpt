package com.ruoyi.task.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper {


    @DataSource(DataSourceType.MASTER)
    List<Map<String,Object>> getUserHasNotFeishuUserIdList();

    @DataSource(DataSourceType.MASTER)
    String getAccessToken(String appId);

    @DataSource(DataSourceType.MASTER)
     int updateUserFeiShuId(Map<String,Object> map);


    @DataSource(DataSourceType.SLAVE)
    List<PriceControlRule> selectPriceControlRuleTemp1();

    @DataSource(DataSourceType.SLAVE)
    int insertPriceControlRuleBatch(List<PriceControlRule> list);

    @DataSource(DataSourceType.MASTER)
    String selectToken();
    @DataSource(DataSourceType.MASTER)
    List<String> selectUserList();
}

