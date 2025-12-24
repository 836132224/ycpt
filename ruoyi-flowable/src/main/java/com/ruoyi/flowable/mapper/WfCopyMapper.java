package com.ruoyi.flowable.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.flowable.domain.WfCopy;

import java.util.List;

/**
 * packageName com.ruoyi.flowable.mapper
 *
 * @author 殷瑜泰
 * @version JDK 8
 * @className BaseMapper
 * @date 2025/12/23
 * @description TODO
 */
@DataSource(DataSourceType.MASTER)
public interface WfCopyMapper {

     /**
     * 批量插入抄送信息
     * @param copyList 抄送信息列表
     * @return 插入数量
     */
    int insertBatch(List<WfCopy> copyList);

    /**
     * 查询用户相关的抄送流程列表
     * @param userId 用户ID
     * @return 抄送流程列表
     */
    List<WfCopy> selectCopyProcessListByUserId(String userId);
}