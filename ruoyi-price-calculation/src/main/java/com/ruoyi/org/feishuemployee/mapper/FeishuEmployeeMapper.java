package com.ruoyi.org.feishuemployee.mapper;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.org.feishuemployee.domain.FeishuEmployee;

import java.util.List;
/**
 * 员工信息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-05-14
 */
public interface FeishuEmployeeMapper 
{
    /**
     * 查询员工信息
     * 
     * @param id 员工信息主键
     * @return 员工信息
     */
    public FeishuEmployee selectFeishuEmployeeById(String id);

    /**
     * 查询员工信息列表
     * 
     * @param feishuEmployee 员工信息
     * @return 员工信息集合
     */
    public List<FeishuEmployee> selectFeishuEmployeeList(FeishuEmployee feishuEmployee);

    /**
     * 新增员工信息
     * 
     * @param feishuEmployee 员工信息
     * @return 结果
     */
    public int insertFeishuEmployee(FeishuEmployee feishuEmployee);

    /**
     * 修改员工信息
     * 
     * @param feishuEmployee 员工信息
     * @return 结果
     */
    public int updateFeishuEmployee(FeishuEmployee feishuEmployee);

    /**
     * 删除员工信息
     * 
     * @param id 员工信息主键
     * @return 结果
     */
    public int deleteFeishuEmployeeById(String id);

    /**
     * 批量删除员工信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFeishuEmployeeByIds(String[] ids);

    List<JSONObject> selectByDeptId(String deptId);
}
