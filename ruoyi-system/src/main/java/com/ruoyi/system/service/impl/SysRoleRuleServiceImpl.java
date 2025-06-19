package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.Objects;

import com.ruoyi.common.core.domain.entity.SysRoleRule;
import com.ruoyi.common.core.domain.entity.SysRuleDetail;
import com.ruoyi.common.utils.DateUtils;

import com.ruoyi.system.domain.vo.ColumnVo;
import com.ruoyi.system.domain.vo.TableVo;
import com.ruoyi.system.mapper.SysRuleDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.SysRoleRuleMapper;
import com.ruoyi.system.service.ISysRoleRuleService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 规则明细Service业务层处理
 *
 * @author ruoyi
 * @date 2025-06-13
 */
@Service
public class SysRoleRuleServiceImpl implements ISysRoleRuleService {
    @Autowired
    private SysRoleRuleMapper sysRoleRuleMapper;

    @Autowired
    private SysRuleDetailMapper sysRuleDetailMapper;

    @Value("${custom.db-config.schema-name}")
    private String schemaName;


    /**
     * 查询规则明细
     *
     * @param rule 规则明细主键
     * @return 规则明细
     */
    @Override
    public SysRoleRule selectSysRoleRuleByRoleId(SysRoleRule rule) {
        SysRoleRule sysRoleRule = sysRoleRuleMapper.selectSysRoleRuleByRoleId(rule);
        if(Objects.nonNull(sysRoleRule.getRuleMainId())){
            List<SysRuleDetail> sysRuleDetailList = sysRuleDetailMapper.selectByRuleMainId(sysRoleRule.getRuleMainId());
            sysRoleRule.setRuleDetailList(sysRuleDetailList);
            return sysRoleRule;
        }else {
            return sysRoleRule;
        }

    }

    /**
     * 查询规则明细列表
     *
     * @param sysRoleRule 规则明细
     * @return 规则明细
     */
    @Override
    public List<SysRoleRule> selectSysRoleRuleList(SysRoleRule sysRoleRule) {
        return sysRoleRuleMapper.selectSysRoleRuleList(sysRoleRule);
    }

    /**
     * 新增规则明细
     *
     * @param sysRoleRule 规则明细
     * @return 结果
     */
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public int insertSysRoleRule(SysRoleRule sysRoleRule) {
//        String id = IdUtils.generateSnowflakeId();
//        sysRoleRule.setRuleMainId(id);
//        sysRoleRule.setCreateTime(DateUtils.getNowDate());
////        sysRoleRule.setCreateBy(SecurityUtils.getUserId());
//        sysRoleRule.setCreateBy("1");
//        List<SysRuleDetail> ruleDetailList = sysRoleRule.getRuleDetailList();
//        if(ruleDetailList.size() > 0){
////            StringBuilder ruleTypeBuilder = new StringBuilder();
//
//            for (int i = 0; i < ruleDetailList.size(); i++) {
//                SysRuleDetail sysRuleDetail = ruleDetailList.get(i);
//                sysRuleDetail.setRuleId(sysRoleRule.getRuleMainId());
//                sysRuleDetail.setCreateTime(DateUtils.getNowDate());
////            sysRuleDetail.setCreateBy(SecurityUtils.getUserId());
//                sysRuleDetail.setCreateBy("1");
//                String fieldName = sysRuleDetail.getFieldName(); // 字段描述
//                String operator = sysRuleDetail.getOperator();   // 操作符
//                String fieldValue = sysRuleDetail.getFieldValue(); // 字段值
//                String logic = sysRuleDetail.getLogic();// 逻辑符
//                sysRuleDetail.setRuleId(id);
//                sysRuleDetailMapper.insertSysRuleDetail(sysRuleDetail);
//                // 拼接 ruleType：字段描述+操作符+字段值+逻辑符（最后一项不加逻辑符）
////                ruleTypeBuilder.append(fieldName).append(operator).append(fieldValue);
////                if (i != ruleDetailList.size() - 1) {
////                    ruleTypeBuilder.append(logic); // 非最后一项才添加逻辑符
////                }
//            }
//            // 设置最终拼接的 ruleType 值到 sysRoleRule 对象中
////            sysRoleRule.setRuleType(ruleTypeBuilder.toString());
//        }
//
//        int result = sysRoleRuleMapper.insertSysRoleRule(sysRoleRule);
//        return result;
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSysRoleRule(SysRoleRule sysRoleRule) {
        int result = sysRoleRuleMapper.insertSysRoleRule(sysRoleRule);
        return result;
    }


    /**
     * 修改规则明细
     *
     * @param sysRoleRule 规则明细
     * @return 结果
     */
    @Override
    public int updateSysRoleRule(SysRoleRule sysRoleRule) {
        sysRoleRule.setUpdateTime(DateUtils.getNowDate());
        return sysRoleRuleMapper.updateSysRoleRule(sysRoleRule);
    }

    /**
     * 批量删除规则明细
     *
     * @param roleIds 需要删除的规则明细主键
     * @return 结果
     */
    @Override
    public int deleteSysRoleRuleByRoleIds(Long[] roleIds) {
        return sysRoleRuleMapper.deleteSysRoleRuleByRoleIds(roleIds);
    }

    /**
     * 删除规则明细信息
     *
     * @param roleId 规则明细主键
     * @return 结果
     */
    @Override
    public int deleteSysRoleRuleByRoleId(Long roleId) {
        return sysRoleRuleMapper.deleteSysRoleRuleByRoleId(roleId);
    }

    /**
     * 获取表名列表
     * @return
     */
    @Override
    public List<TableVo> getTableNameList() {
        List<TableVo> tableNameList = sysRoleRuleMapper.getTableNameList();
        List<TableVo> dictTypeList = sysRoleRuleMapper.getDictTypeList();
        tableNameList.addAll(dictTypeList);
        return tableNameList;
    }

    /**
     * 获取字段列表
     * @param tableName
     * @return
     */
    @Override
    public List<ColumnVo> getColumnList(String tableName,
                                        String tableComment,
                                        String type) {

        if(type.equals("0")){
            List<ColumnVo> dictColumnList = sysRoleRuleMapper.getDictColumnList(tableName);
            for (ColumnVo columnVo : dictColumnList) {
//                columnVo.setColumnComment(tableComment);
                columnVo.setTableName(tableName);
                columnVo.setTableComment(tableComment);
            }
            return dictColumnList;
        }else {
            System.out.println("tableName:"+tableName);
            System.out.println("schemaName:"+schemaName);
            return sysRoleRuleMapper.getColumnList(tableName,schemaName);
        }
    }

    @Override
    public List<SysRoleRule> findByRoleId(Long roleId) {
        List<SysRoleRule> sysRoleRules = sysRoleRuleMapper.findByRoleId(roleId);
        for (SysRoleRule sysRoleRule : sysRoleRules) {
            List<SysRuleDetail> sysRuleDetailList = sysRuleDetailMapper.selectByRuleMainId(sysRoleRule.getRuleMainId());
            sysRoleRule.setRuleDetailList(sysRuleDetailList);
        }
        return sysRoleRules;
    }

    @Override
    public SysRoleRule getAuthRule(Long roleId, String ruleMainId) {
        SysRoleRule sysRoleRule = new SysRoleRule();
        sysRoleRule.setRoleId(roleId);
        sysRoleRule.setRuleMainId(ruleMainId);
        return sysRoleRuleMapper.selectSysRoleRuleByRoleId(sysRoleRule);
    }
}
