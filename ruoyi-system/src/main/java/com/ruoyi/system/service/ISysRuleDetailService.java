package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysRuleDetail;

/**
 * 规则详情Service接口
 * 
 * @author ruoyi
 * @date 2025-06-18
 */
public interface ISysRuleDetailService 
{
    /**
     * 查询规则详情
     * 
     * @param id 规则详情主键
     * @return 规则详情
     */
    public SysRuleDetail selectSysRuleDetailById(Long id);

    /**
     * 查询规则详情列表
     * 
     * @param sysRuleDetail 规则详情
     * @return 规则详情集合
     */
    public List<SysRuleDetail> selectSysRuleDetailList(SysRuleDetail sysRuleDetail);

    /**
     * 新增规则详情
     * 
     * @param sysRuleDetail 规则详情
     * @return 结果
     */
    public int insertSysRuleDetail(SysRuleDetail sysRuleDetail);

    /**
     * 修改规则详情
     * 
     * @param sysRuleDetail 规则详情
     * @return 结果
     */
    public int updateSysRuleDetail(SysRuleDetail sysRuleDetail);

    /**
     * 批量删除规则详情
     * 
     * @param ids 需要删除的规则详情主键集合
     * @return 结果
     */
    public int deleteSysRuleDetailByIds(Long[] ids);

    /**
     * 删除规则详情信息
     * 
     * @param id 规则详情主键
     * @return 结果
     */
    public int deleteSysRuleDetailById(Long id);

    /**
     * 根据规则主表id删除规则详情数据
     * @param ruleMainId
     * @return
     */
    int deleteSysRuleDetailByRuleId(String ruleMainId);

    int insertSysRuleDetailBatch(List<SysRuleDetail> ruleDetailList);
}
