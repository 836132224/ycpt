package com.ruoyi.org.feishudept.mapper;

import com.ruoyi.org.feishudept.domain.FeishuDept;

import java.util.List;

/**
 * 部门信息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-05-16
 */
public interface FeishuDeptMapper 
{
    /**
     * 查询部门信息
     * 
     * @param id 部门信息主键
     * @return 部门信息
     */
    public FeishuDept selectFeishuDeptById(String id);

    /**
     * 查询部门信息列表
     * 
     * @param feishuDept 部门信息
     * @return 部门信息集合
     */
    public List<FeishuDept> selectFeishuDeptList(FeishuDept feishuDept);

    /**
     * 新增部门信息
     * 
     * @param feishuDept 部门信息
     * @return 结果
     */
    public int insertFeishuDept(FeishuDept feishuDept);

    /**
     * 修改部门信息
     * 
     * @param feishuDept 部门信息
     * @return 结果
     */
    public int updateFeishuDept(FeishuDept feishuDept);

    /**
     * 删除部门信息
     * 
     * @param id 部门信息主键
     * @return 结果
     */
    public int deleteFeishuDeptById(String id);

    /**
     * 批量删除部门信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFeishuDeptByIds(String[] ids);
}
