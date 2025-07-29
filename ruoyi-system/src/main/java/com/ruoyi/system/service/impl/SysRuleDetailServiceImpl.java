package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.SysRuleDetailMapper;
import com.ruoyi.common.core.domain.entity.SysRuleDetail;
import com.ruoyi.system.service.ISysRuleDetailService;

/**
 * 规则详情Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-06-18
 */
@Service
public class SysRuleDetailServiceImpl implements ISysRuleDetailService 
{
    @Autowired
    private SysRuleDetailMapper sysRuleDetailMapper;

    /**
     * 查询规则详情
     * 
     * @param id 规则详情主键
     * @return 规则详情
     */
    @Override
    public SysRuleDetail selectSysRuleDetailById(Long id)
    {
        return sysRuleDetailMapper.selectSysRuleDetailById(id);
    }

    /**
     * 查询规则详情列表
     * 
     * @param sysRuleDetail 规则详情
     * @return 规则详情
     */
    @Override
    public List<SysRuleDetail> selectSysRuleDetailList(SysRuleDetail sysRuleDetail)
    {
        return sysRuleDetailMapper.selectSysRuleDetailList(sysRuleDetail);
    }

    /**
     * 新增规则详情
     * 
     * @param sysRuleDetail 规则详情
     * @return 结果
     */
    @Override
    public int insertSysRuleDetail(SysRuleDetail sysRuleDetail)
    {
        sysRuleDetail.setCreateTime(DateUtils.getNowDate());
        return sysRuleDetailMapper.insertSysRuleDetail(sysRuleDetail);
    }

    /**
     * 修改规则详情
     * 
     * @param sysRuleDetail 规则详情
     * @return 结果
     */
    @Override
    public int updateSysRuleDetail(SysRuleDetail sysRuleDetail)
    {
        sysRuleDetail.setUpdateTime(DateUtils.getNowDate());
        return sysRuleDetailMapper.updateSysRuleDetail(sysRuleDetail);
    }

    /**
     * 批量删除规则详情
     * 
     * @param ids 需要删除的规则详情主键
     * @return 结果
     */
    @Override
    public int deleteSysRuleDetailByIds(Long[] ids)
    {
        return sysRuleDetailMapper.deleteSysRuleDetailByIds(ids);
    }

    /**
     * 删除规则详情信息
     * 
     * @param id 规则详情主键
     * @return 结果
     */
    @Override
    public int deleteSysRuleDetailById(Long id)
    {
        return sysRuleDetailMapper.deleteSysRuleDetailById(id);
    }

    @Override
    public int deleteSysRuleDetailByRuleId(String ruleMainId) {
        return sysRuleDetailMapper.deleteSysRuleDetailByRuleId(ruleMainId);
    }

    @Override
    public int insertSysRuleDetailBatch(List<SysRuleDetail> ruleDetailList) {
        return sysRuleDetailMapper.insertSysRuleDetailBatch(ruleDetailList);
    }
}
