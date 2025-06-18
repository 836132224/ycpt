package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.SysRoleRule;
import com.ruoyi.system.domain.SysRuleDetail;

import java.util.List;

/**
 * 规则详情Mapper接口
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
public interface SysRuleDetailMapper 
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
     * 删除规则详情
     * 
     * @param id 规则详情主键
     * @return 结果
     */
    public int deleteSysRuleDetailById(Long id);

    /**
     * 批量删除规则详情
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysRuleDetailByIds(Long[] ids);

    List<SysRuleDetail> selectByRuleMainId(String ruleId);
}
