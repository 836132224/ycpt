package com.ruoyi.approval.main.mapper;

import com.ruoyi.approval.main.domain.NodeMapping;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface NodeMappingMapper {
    /**
     * 插入映射记录
     */
    @Insert("INSERT INTO cost_estimation_approval_node_mapping(feishu_node_id, feishu_node_name, business_node_id, business_node_phone) " +
            "VALUES(#{feishuNodeId}, #{feishuNodeName}, #{businessNodeId}, #{businessNodePhone})")
    int insert(NodeMapping nodeMapping);

    /**
     * 根据飞书节点ID查询
     */
    @Select("SELECT feishu_node_id as feishuNodeId, feishu_node_name as feishuNodeName," +
            "business_node_id as businessNodeId, business_node_phone as businessNodePhone " +
            "FROM cost_estimation_approval_node_mapping WHERE feishu_node_id = #{feishuNodeId}")
    NodeMapping selectByFeishuNodeId(String feishuNodeId);

    /**
     * 查询所有映射
     */
    @Select("SELECT feishu_node_id as feishuNodeId, feishu_node_name as feishuNodeName," +
            "business_node_id as businessNodeId, business_node_phone as businessNodePhone " +
            "FROM cost_estimation_approval_node_mapping")
    List<NodeMapping> selectAll();

    /**
     * 更新映射关系
     */
    @Update("UPDATE cost_estimation_approval_node_mapping SET " +
            "feishu_node_name = #{feishuNodeName}, " +
            "business_node_id = #{businessNodeId} " +
            "WHERE feishu_node_id = #{feishuNodeId}")
    int update(NodeMapping nodeMapping);

    /**
     * 根据飞书节点ID删除
     */
    @Delete("DELETE FROM cost_estimation_approval_node_mapping WHERE feishu_node_id = #{feishuNodeId}")
    int deleteByFeishuNodeId(String feishuNodeId);

    @Select("SELECT feishu_node_id as feishuNodeId, feishu_node_name as feishuNodeName, business_node_id as businessNodeId, " +
            "business_node_phone as businessNodePhone FROM cost_estimation_approval_node_mapping " +
            "WHERE business_node_id = #{businessNodeId} and business_node_phone = #{businessNodePhone} and subject = #{subject}")
    NodeMapping selectByBusinessNodeIdAndPhone(@Param("businessNodeId") long businessNodeId,
                                               @Param("businessNodePhone") String businessNodePhone,
                                               @Param("subject") String subject);
}