package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.system.domain.SysRoleRule;
import com.ruoyi.system.domain.vo.ColumnVo;
import com.ruoyi.system.domain.vo.TableVo;
import org.apache.ibatis.annotations.Param;

/**
 * 规则明细Mapper接口
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
public interface SysRoleRuleMapper 
{
    /**
     * 查询规则明细
     * 
     * @param sysRoleRule 规则明细主键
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
     * 删除规则明细
     * 
     * @param roleId 规则明细主键
     * @return 结果
     */
    public int deleteSysRoleRuleByRoleId(Long roleId);

    /**
     * 批量删除规则明细
     * 
     * @param roleIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysRoleRuleByRoleIds(Long[] roleIds);

    @DataSource(DataSourceType.SLAVE)
    List<TableVo> getTableNameList();

    @DataSource(DataSourceType.MASTER)
    List<TableVo> getDictTypeList();

    @DataSource(DataSourceType.SLAVE)
    List<ColumnVo> getColumnList(@Param("tableName") String tableName,@Param("dataBaseName") String dataBaseName);

    @DataSource(DataSourceType.MASTER)
    List<ColumnVo> getDictColumnList(String tableName);

    @DataSource(DataSourceType.MASTER)
    List<SysRoleRule> findByRoleId(Long roleId);
}
