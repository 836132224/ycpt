package com.ruoyi.approval.instances.mapper;


import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.ApprovalNode;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalInstanceDetailMapper {

    ApprovalNode getWorkhorseByLeader(String leader);

    int insertInstance(CostEstimationApprovalInstanceDetail instance);
    int insertTask(CostEstimationApprovalTask task);
    int insertTimeline(CostEstimationApprovalTimeline timeline);

    List<String> findExistInstanceCodes(@Param("list") List<String> instanceCodes);
    int saveAllInstances(@Param("list") List<CostEstimationApprovalInstanceDetail> instances);
    int saveAllTasks(@Param("list") List<CostEstimationApprovalTask> tasks);
    int saveAllTimelines(@Param("list") List<CostEstimationApprovalTimeline> timelines);

    List<CostEstimationApprovalInstanceDetail> findByInstanceId(String instanceId);

    List<CostEstimationApprovalTask> findTaskByInstanceId(String instanceId);

    List<CostEstimationApprovalTimeline> findTimelinesByInstanceId(String instanceId);

    CostEstimationApprovalTask selectTaskByInstanceIdAndNodeId(@Param("instanceCode") String instanceCode,
                                                               @Param("nodeId") String nodeId);

    CostEstimationApprovalInstanceDetail findByInstance(String instanceId);

    CostEstimationApprovalTimeline selectTimeLineDetail(@Param("instanceCode") String instanceCode,
                                                        @Param("taskId") Long taskId);

    List<CostEstimationApprovalTask> selectTaskList(String instanceCode);

    /**
     * 查询待审批任务
     * @param openId
     * @return
     */
    List<CostEstimationApprovalTask> selectApprovalTask(@Param("openId") String openId,
                                                        @Param("instanceCode") String instanceCode);

}
