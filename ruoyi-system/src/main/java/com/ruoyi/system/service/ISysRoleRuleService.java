package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysRoleRule;
import com.ruoyi.system.domain.vo.ColumnVo;
import com.ruoyi.system.domain.vo.RuleVo;
import com.ruoyi.system.domain.vo.TableVo;

/**
 * 规则明细Service接口
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
public interface ISysRoleRuleService 
{
    /**
     * 查询规则明细
     * 
     * @param roleId 规则明细主键
     * @return 规则明细
     */
    public SysRoleRule selectSysRoleRuleByRoleId(SysRoleRule sysRoleRule);

    /**
     * 查询规则明细列表
     * 
     * @param sysRoleRule 规则明细
     * @return 规则明细集合
     */
    public List<SysRoleRule> selectSysRoleRuleList(SysRoleRule sysRoleRule);

    /**
     * 新增规则明细
     * 
     * @param sysRoleRule 规则明细
     * @return 结果
     */
    public int insertSysRoleRule(SysRoleRule sysRoleRule);

    /**
     * 修改规则明细
     * 
     * @param sysRoleRule 规则明细
     * @return 结果
     */
    public int updateSysRoleRule(SysRoleRule sysRoleRule);

    /**
     * 批量删除规则明细
     * 
     * @param roleIds 需要删除的规则明细主键集合
     * @return 结果
     */
    public int deleteSysRoleRuleByRoleIds(Long[] roleIds);

    /**
     * 删除规则明细信息
     * 
     * @param roleId 规则明细主键
     * @return 结果
     */
    public int deleteSysRoleRuleByRoleId(Long roleId);

    /**
     * 获取实体列表
     * @return
     */
    List<TableVo> getTableNameList();

    /**
     * 根据表名获取字段详情列表
     * @return
     */
    List<ColumnVo> getColumnList(String tableName,
                                 String tableComment,
                                 String type);

    List<SysRoleRule> findByRoleId(Long roleId);

    /**
     * 根据角色id和授权规则id查询授权规则列表
     * @param roleId
     * @param ruleMainId
     * @return
     */
    SysRoleRule getAuthRule(Long roleId, String ruleMainId);
}
