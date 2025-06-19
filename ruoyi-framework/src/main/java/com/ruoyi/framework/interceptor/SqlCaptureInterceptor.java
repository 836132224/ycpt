package com.ruoyi.framework.interceptor;

import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysRoleRule;
import com.ruoyi.common.core.domain.entity.SysRuleDetail;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Intercepts({@Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})})
public class SqlCaptureInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(SqlCaptureInterceptor.class);

    private final String priceCalculationDataSourceName;

    public SqlCaptureInterceptor(String priceCalculationDataSourceName) {
        this.priceCalculationDataSourceName = priceCalculationDataSourceName;
    }


    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 获取 StatementHandler 和 BoundSql
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = statementHandler.getBoundSql();
        // 获取即将执行的 SQL
        String sql = boundSql.getSql();

        LoginUser loginUser = null;

        // 获取当前的用户
        try {
            loginUser = SecurityUtils.getLoginUser();
        } catch (Exception e) {
            log.error("获取当前用户失败", e);
        }
        String appendSql = "";
        String modifiedSql = "";

        if (loginUser != null) {
            if (true) {
                appendSql = appendSql(loginUser, sql);
                System.out.println(appendSql);
            }

             modifiedSql = sql.replace("jzswdev2025", appendSql);

            log.info("原始SQL: {}", sql);
            log.info("修改后SQL: {}", modifiedSql);
            // 使用反射修改 BoundSql 的 sql 字段
            MetaObject metaObject = SystemMetaObject.forObject(boundSql);
            metaObject.setValue("sql", modifiedSql);
        }
        // 继续执行原始逻辑
        return invocation.proceed();
    }

    private String appendSql(LoginUser loginUser,String sql) {
        List<SysRole> roles = loginUser.getUser().getRoles();
        String appendSql = "";

        for (SysRole role : roles) {
            List<SysRoleRule> roleRuleList = role.getRoleRuleList();
            //设置的权限规则列表
            for (SysRoleRule roleRule : roleRuleList) {
                //实体表名类型
                int type = roleRule.getType();

                //资源(实体)名称
                String resourceName = roleRule.getResourceName();

                if (resourceName == null || "".equals(resourceName)) {
                    continue;
                }
                //校验sql中是否有资源名称
                Pattern pattern = Pattern.compile(resourceName);
                Matcher matcher = pattern.matcher(sql);
                if (!matcher.find()) {
                    continue;
                }
                List<SysRuleDetail> ruleDetailList = roleRule.getRuleDetailList();
                //ruleDetailList排序,将logic为and的排在前面
                ruleDetailList.sort((o1, o2) -> {
                    if ("and".equals(o1.getLogic()) && "or".equals(o2.getLogic())) {
                        return -1;
                    } else if ("or".equals(o1.getLogic()) && "and".equals(o2.getLogic())) {
                        return 1;
                    } else {
                        return 0;
                    }
                });

                if (1 == type) {
                    //Doris 实体表
                    for (SysRuleDetail ruleDetail : ruleDetailList) {
                        //表字段名
                        String field = ruleDetail.getField();
                        // 操作符
                        String operator = ruleDetail.getOperator();
                        String fieldValue = ruleDetail.getFieldValue();

                        // 逻辑关系符 and or
                        String logic = ruleDetail.getLogic();

                        switch (operator) {
                            case "in":
                                appendSql += " " + logic + " " + field + " " + operator + "(" + fieldValue + ")";
                                break;
                            case "like":
                                appendSql += " " + logic + " " + field + " " + operator + "%" + fieldValue +"%";
                                break;
                            case "like_start":
                                appendSql += " " + logic + " " + field + " " + operator + fieldValue +"%";
                                break;
                            case "like_end":
                                appendSql += " " + logic + " " + field + " " + operator + "%" + fieldValue;
                                break;
                            default:
                                appendSql += " " + logic + " " + field + " " + operator + fieldValue;
                        }
                    }

                } else if (0 == type) {
                    //mysql 实体表
                    for (SysRuleDetail ruleDetail : ruleDetailList) {
                        //表字段名
                        String field = ruleDetail.getField();
                        // 操作符
                        String operator = ruleDetail.getOperator();
                        String fieldValue = ruleDetail.getFieldValue();
                        // 逻辑关系符 and or
                        String logic = ruleDetail.getLogic();

                        String replaceOperator = operator.replace("&lt;", "<").toLowerCase().replace("&gt;", ">");

                        // 获取对应表别名
                        String tableAlias = getTableAliasByDictType(sql, resourceName,priceCalculationDataSourceName);

                        switch (replaceOperator) {
                            case "in":
                                appendSql += " " + logic+ " " + priceCalculationDataSourceName +tableAlias+".dict_value " +replaceOperator + "('" + fieldValue + "')";
                                break;
                            case "like":
                                appendSql += " " + logic+ " " + priceCalculationDataSourceName +tableAlias+".dict_value " + replaceOperator + "'%" + fieldValue + "%'";
                                break;
                            case "like_start":
                                appendSql += " " + logic+ " " + priceCalculationDataSourceName +tableAlias+".dict_value " + "like '" + fieldValue + "%'";
                                break;
                            case "like_end":
                                appendSql += " " + logic+ " " + priceCalculationDataSourceName +tableAlias+".dict_value " + "like '%"+fieldValue + "'";
                                break;
                            default:
                                appendSql += " " + logic+ " " + priceCalculationDataSourceName +tableAlias+".dict_value " + replaceOperator + "'" + fieldValue + "'";
                        }
                    }
                }
            }
        }

        // 替换 appendSql 中第一个and或者第一个or 为空格
        if(StringUtils.isBlank(appendSql)) {
            return "";
        }
        return " and ("+ appendSql.replaceFirst("(?i)(?:and|or)", " ") +")";
    }



    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可选：设置插件属性
    }



    /**
     * 根据 SQL 文本提取所有 sys_dict_data 的别名和对应的 dict_type 值
     *
     * @param sql SQL 文本
     * @return Map<dict_type, table_alias>
     */
    public static Map<String, String> extractDictTableAliases(String sql,String priceCalculationDataSourceName) {


         priceCalculationDataSourceName = priceCalculationDataSourceName.replace(".", "\\.") + "(?:\\s*)sys_dict_data";



        Map<String, String> aliasMap = new HashMap<>();
        // 新增更灵活的正则表达式，匹配不同格式的JOIN条件
        String regex = "(?i)(?:LEFT\\s+JOIN|JOIN|RIGHT\\s+JOIN|INNER\\s+JOIN)" +
                "\\s+" + priceCalculationDataSourceName + "\\s+" +
                "(\\w+)\\s+on\\s+" + // 别名捕获组1
                "\\w+\\.dict_value\\s*=\\s*\\w+\\.([a-zA-Z0-9_]+_key)" + // 匹配 dict_value = xxx_key
                "\\s+and\\s+" +
                "\\w+\\.dict_type\\s*=\\s*['\"]([^'\"]+)['\"]"; // dict_type 捕获组3

        // 使用正则表达式匹配
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(sql);

        while (matcher.find()) {
            String alias = matcher.group(1);       // 表别名，例如 sys_dict_data2
            String keyField = matcher.group(2);   // 键字段名，例如 promotion_level_key
            String dictType = matcher.group(3);    // dict_type 值，例如 'promotion_level'
            aliasMap.put(dictType, alias);
        }
        return aliasMap;
    }

    /**
     * 获取指定 dict_type 对应的表别名
     *
     * @param sql SQL 文本
     * @param dictType 指定的字典类型，如 "platform_options"
     * @return 表别名，如 sys_dict_data1；若未找到返回 null
     */
    public static String getTableAliasByDictType(String sql, String dictType,String priceCalculationDataSourceName) {
        Map<String, String> aliasMap = extractDictTableAliases(sql,priceCalculationDataSourceName);
        return aliasMap.get(dictType);

    }



}
