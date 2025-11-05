package com.ruoyi.approvallog.service.impl;

import java.math.BigDecimal;
import java.security.cert.TrustAnchor;
import java.text.SimpleDateFormat;
import java.util.*;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.approvallog.mapper.PriceApprovalLogMapper;
import com.ruoyi.approvallog.service.IPriceApprovalLogService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import netscape.javascript.JSObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 流程审批日志Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@Service
@Slf4j
public class PriceApprovalLogServiceImpl implements IPriceApprovalLogService
{
    @Autowired
    private PriceApprovalLogMapper priceApprovalLogMapper;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    /**
     * 查询流程审批日志
     * 
     * @param id 流程审批日志主键
     * @return 流程审批日志
     */
    @Override
    public PriceApprovalLog selectPriceApprovalLogById(Long id)
    {
        return priceApprovalLogMapper.selectPriceApprovalLogById(id);
    }

    /**
     * 查询流程审批日志列表
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 流程审批日志
     */
    @Override
    public List<PriceApprovalLog> selectPriceApprovalLogList(PriceApprovalLog priceApprovalLog)
    {
        return priceApprovalLogMapper.selectPriceApprovalLogList(priceApprovalLog);
    }

    /**
     * 新增流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    @Override
    public int insertPriceApprovalLog(PriceApprovalLog priceApprovalLog)
    {
        priceApprovalLog.setUserId(SecurityUtils.getUserId());
        priceApprovalLog.setCreateBy(SecurityUtils.getUsername());
        priceApprovalLog.setUpdateTime(DateUtils.getNowDate());
        priceApprovalLog.setCreateTime(DateUtils.getNowDate());
        return priceApprovalLogMapper.insertPriceApprovalLog(priceApprovalLog);
    }

    /**
     * 修改流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    @Override
    public int updatePriceApprovalLog(PriceApprovalLog priceApprovalLog)
    {
        priceApprovalLog.setUpdateTime(DateUtils.getNowDate());
        return priceApprovalLogMapper.updatePriceApprovalLog(priceApprovalLog);
    }

    /**
     * 批量删除流程审批日志
     * 
     * @param ids 需要删除的流程审批日志主键
     * @return 结果
     */
    @Override
    public int deletePriceApprovalLogByIds(Long[] ids)
    {
        return priceApprovalLogMapper.deletePriceApprovalLogByIds(ids);
    }

    /**
     * 删除流程审批日志信息
     * 
     * @param id 流程审批日志主键
     * @return 结果
     */
    @Override
    public int deletePriceApprovalLogById(Long id)
    {
        return priceApprovalLogMapper.deletePriceApprovalLogById(id);
    }

    @Override
    public AjaxResult detailApprovalTask(PriceApprovalLog priceApprovalLog) {
        // 1、处理飞书审批任务
        String approvalId = priceApprovalLog.getApprovalId();
        //用户id
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        //用户的openId
        String feishuUserId = sysUser.getFeishuUserId();
        //taskId
        String taskId = priceApprovalLog.getTaskId();
        if (Objects.isNull(taskId)){
            throw new  RuntimeException("审批任务正在生成中，请稍等片刻后重新点击审批按钮。");
        }

        String approvalCode = feishuConfig.getApprovalCodeXX();
        // 2、通过飞书审批任务
        approveTask(taskId, feishuUserId, approvalCode,approvalId);
        PriceApprovalLog approvalLog = new PriceApprovalLog();
        List<JSONObject> detailIdList = priceApprovalLog.getDetailIdList();
        for (int i = 0; i < detailIdList.size(); i++) {
            JSONObject jsonObject = detailIdList.get(i);
            String detailId = jsonObject.getString("detailId");
            BigDecimal grossMargin = jsonObject.getBigDecimal("grossMargin");
            if (grossMargin == null) {
                grossMargin = BigDecimal.ZERO;
            }
            //毛利率评估结果
            String grossMarginEvaluation = jsonObject.getString("grossMarginEvaluation");
            if (grossMarginEvaluation == null) {
                grossMarginEvaluation = "";
            }
            //审批意见
            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
            priceContractApplicationSon.setId(Long.valueOf(detailId));
            priceContractApplicationSon.setGrossMargin(grossMargin);
            priceContractApplicationSon.setGrossMarginEvaluation(grossMarginEvaluation);
            //毛利率审批意见
            priceContractApplicationSon.setDef1(jsonObject.getString("def1"));
            priceContractApplicationSonService.updatePriceContractApplicationSon(priceContractApplicationSon);

            String approvalComments = jsonObject.getString("approvalComments");
            String judgmentResult = jsonObject.getString("judgmentResult");
            BeanUtils.copyProperties(priceApprovalLog,approvalLog);
            approvalLog.setApprovalComments(approvalComments);
            approvalLog.setJudgmentResult(judgmentResult);
            approvalLog.setDetailId(Long.valueOf(detailId));
            approvalLog.setUserId(userId);
            approvalLog.setCreateBy(sysUser.getUserName());
            approvalLog.setCreateTime(DateUtils.getNowDate());
            priceApprovalLogMapper.insertPriceApprovalLog(approvalLog);
        }
        return AjaxResult.success("审批已通过");
    }

    @Override
    public AjaxResult rejectApprovalTask(PriceApprovalLog priceApprovalLog) {
        // 1、处理飞书审批任务
        String approvalId = priceApprovalLog.getApprovalId();
        //用户id
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        //用户的openId
        String feishuUserId = sysUser.getFeishuUserId();
        //taskId
        String taskId = priceApprovalLog.getTaskId();
        if (Objects.isNull(taskId)){
            throw new  RuntimeException("审批任务正在生成中，请稍等片刻后重新点击审批按钮。");
        }

        String approvalCode = feishuConfig.getApprovalCodeXX();
        // 2、通过飞书审批任务
        rejectTask(taskId, feishuUserId, approvalCode,approvalId);
        PriceApprovalLog approvalLog = new PriceApprovalLog();
        List<JSONObject> detailIdList = priceApprovalLog.getDetailIdList();
        for (int i = 0; i < detailIdList.size(); i++) {
            JSONObject jsonObject = detailIdList.get(i);
            String detailId = jsonObject.getString("detailId");
            BigDecimal grossMargin = jsonObject.getBigDecimal("grossMargin");
            if (grossMargin == null) {
                grossMargin = BigDecimal.ZERO;
            }
            //毛利率评估结果
            String grossMarginEvaluation = jsonObject.getString("grossMarginEvaluation");
            if (grossMarginEvaluation == null) {
                grossMarginEvaluation = "";
            }

            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
            priceContractApplicationSon.setId(Long.valueOf(detailId));
            priceContractApplicationSon.setGrossMargin(grossMargin);
            priceContractApplicationSon.setGrossMarginEvaluation(grossMarginEvaluation);
            //毛利率审批意见
            priceContractApplicationSon.setDef1(jsonObject.getString("def1"));
            priceContractApplicationSonService.updatePriceContractApplicationSon(priceContractApplicationSon);
            String approvalComments = jsonObject.getString("approvalComments");
            String judgmentResult = jsonObject.getString("judgmentResult");
            BeanUtils.copyProperties(priceApprovalLog,approvalLog);
            approvalLog.setApprovalComments(approvalComments);
            approvalLog.setJudgmentResult(judgmentResult);
            approvalLog.setDetailId(Long.valueOf(detailId));
            approvalLog.setUserId(userId);
            approvalLog.setCreateBy(sysUser.getUserName());
            approvalLog.setCreateTime(DateUtils.getNowDate());
            priceApprovalLogMapper.insertPriceApprovalLog(approvalLog);
        }
        return AjaxResult.success("审批已拒绝");
    }

    @Override
    public void approveTask(String taskId, String operatorOpenId,
                            String approvalCode, String instanceCode) {
        // 1. 获取审批任务详情
        // JSONObject taskDetail = getTaskDetail(taskId);

        // 2. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("approval_code", approvalCode);
        body.put("instance_code", instanceCode);
        body.put("user_id", operatorOpenId);
        body.put("task_id", taskId);
        body.put("comment", "");

        // 3. 调用飞书同意审批接口
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + feishuApprovalService.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = "https://open.feishu.cn/open-apis/approval/v4/tasks/approve";
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );
            // 4. 处理响应
            String responseBody = response.getBody();
            JSONObject jsonObject = JSONObject.parseObject(responseBody);
            String code = jsonObject.getString("code");
            if ("1390010".equals(code)){
                throw new RuntimeException("飞书审批任务未形成，请稍候审批");
            }
        } catch (Exception e) {
            throw new RuntimeException("飞书审批任务已完成或者未找到飞书审批任务，如已完成，则不可重复审批，如未审批，请稍等");
        }
    }

    public void rejectTask(String taskId, String operatorOpenId,
                           String approvalCode, String instanceCode) {
        // 1. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("approval_code", approvalCode);
        body.put("instance_code", instanceCode);
        body.put("user_id", operatorOpenId);
        body.put("task_id", taskId);
        body.put("comment", "");

        try {
            // 2. 调用飞书拒绝审批接口
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + feishuApprovalService.getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = "https://open.feishu.cn/open-apis/approval/v4/tasks/reject";
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );
            // 3. 处理响应
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("拒绝审批操作失败: " + response.getBody());
            }
        } catch (Exception e){
            throw new RuntimeException("飞书审批任务已完成或者未找到飞书审批任务，如已完成，则不可重复审批，如未审批，请稍等");
        }

    }

    /**
     * 根据机制id获取审批意见汇总结果
     * @param detailId
     * @return
     */
    @Override
    public PriceContractApplicationSon getApprovalComment(String detailId) {
        //1、根据明细id查询所有审批日志id集合
        List<PriceApprovalLog> priceApprovalLogList = priceApprovalLogMapper.selectByLogId(detailId);
        PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
        priceContractApplicationSon.setId(Long.valueOf(detailId));
        List<String> resultList = new ArrayList<>();
        priceContractApplicationSon.setPriceApprovalLogs(priceApprovalLogList);
        String flag = "";
        for (int i = 0; i < priceApprovalLogList.size(); i++) {
            PriceApprovalLog priceApprovalLog = priceApprovalLogList.get(i);
            //2、根据审批日志查询审批结果和审批意见
            String userId = priceApprovalLog.getUserId();
            SysUser sysUser = sysUserMapper.selectUserById(userId);
            String nickName = sysUser.getNickName();
            String judgmentResult = priceApprovalLog.getJudgmentResult();

            if ("1".equals(judgmentResult)){
                judgmentResult = "通过";
                flag = "1";
            }else {
                judgmentResult = "拒绝";
                flag = "0";
            }

            String approvalComments = priceApprovalLog.getApprovalComments();
            Date createTime = priceApprovalLog.getCreateTime();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = sdf.format(createTime);
            String combinedResult = "【" + judgmentResult +"】" + approvalComments + " " + nickName + " " + time;
            resultList.add(combinedResult);
        }
        priceContractApplicationSon.setFlag(flag);
        priceContractApplicationSon.setCommentList(resultList);
        return priceContractApplicationSon;
    }

    @Override
    public List<PriceApprovalLog> selectByUserIdAndInstanceId(String userId, String instanceId) {
        return priceApprovalLogMapper.selectByUserIdAndInstanceId(userId, instanceId);
    }
}
