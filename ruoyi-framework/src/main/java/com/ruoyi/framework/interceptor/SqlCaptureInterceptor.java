package com.ruoyi.framework.interceptor;

import com.ruoyi.common.constant.DataScopeConstants;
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
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Intercepts({@Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})})
public class SqlCaptureInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(SqlCaptureInterceptor.class);

    private static final int MYSQL_TYPE = 0;
    private static final int DORIS_TYPE = 1;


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

        if (loginUser != null) {
            if (true) {
                appendSql = appendSql(loginUser, sql);
            }
            String modifiedSql = sql.replace(DataScopeConstants.DATA_RELACE_ALIAS_VALUE, appendSql);
            log.info("原始SQL: {}", sql);
            log.info("修改后SQL: {}", modifiedSql);

            // 使用反射修改 BoundSql 的 sql 字段
            MetaObject metaObject = SystemMetaObject.forObject(boundSql);
            metaObject.setValue("sql", modifiedSql);
        }
        // 继续执行原始逻辑
        return invocation.proceed();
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

        // 修复后的正则表达式，去除了错误的悬空元字符
        String regex = "(?i)(?:LEFT\\s+JOIN|JOIN|RIGHT\\s+JOIN|INNER\\s+JOIN)" +
                "\\s+" + priceCalculationDataSourceName +
                "\\s+(\\w+)" +  // 捕获表别名
                "(?:\\s+ON|\\s+on)" +  // ON关键字
                "\\s*(?:[^']*dict_value\\s*=\\s*[^\\s]+\\s+and\\s+)?[^']*dict_type\\s*=\\s*['\"]([^'\"]+)['\"]";  // 匹配dict_value和dict_type

        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(sql);

        while (matcher.find()) {
            String alias = matcher.group(1);       // 表别名，例如 sys_dict_data1
            String dictType = matcher.group(2);    // dict_type 值，例如 'price_contract_channel'

            // 确保别名和类型都不为空
            if (alias != null && !alias.trim().isEmpty() && dictType != null && !dictType.trim().isEmpty()) {
                aliasMap.put(dictType, alias);
            }
        }

        // 如果上面的正则没有匹配到，尝试使用更简单的正则表达式来捕获基本模式
        if (aliasMap.isEmpty()) {
            String simpleRegex = "(?i)(?:LEFT\\s+JOIN|JOIN|RIGHT\\s+JOIN|INNER\\s+JOIN)" +
                    "\\s+" + priceCalculationDataSourceName +
                    "\\s+(\\w+)" +  // 捕获表别名
                    "(?:\\s+ON|\\s+on)" +  // ON关键字
                    "[^']*dict_type\\s*=\\s*['\"]([^'\"]+)['\"]";  // dict_type 值

            Pattern simplePattern = Pattern.compile(simpleRegex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher simpleMatcher = simplePattern.matcher(sql);

            while (simpleMatcher.find()) {
                String alias = simpleMatcher.group(1);
                String dictType = simpleMatcher.group(2);

                if (alias != null && !alias.trim().isEmpty() && dictType != null && !dictType.trim().isEmpty()) {
                    aliasMap.put(dictType, alias);
                }
            }
        }

        return aliasMap;
    }


    public static String getTableAliasFromSql(String sql, String tableName) {
        if (sql == null || tableName == null || sql.isEmpty() || tableName.isEmpty()) {
            return null;
        }
        String cleanedSql = sql.replaceAll("--.*|/\\*.*?\\*/", "");
        String regex = "(?i)(?:FROM|JOIN)\\s+(?:[\\w\\.]*\\.)?(?:`|\\[)?\\b" +
                Pattern.quote(tableName) +
                "\\b(?:`|\\])?(?:\\s+AS)?\\s+\\b(\\w+)";

        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(cleanedSql);
        if (matcher.find()) {
            String group = matcher.group(1);
            if (group == null || group.isEmpty() ||
                    "left".equalsIgnoreCase(group) ||
                    "right".equalsIgnoreCase(group) ||
                    "inner".equalsIgnoreCase(group) ||
                    "full".equalsIgnoreCase(group) ||
                    "outer".equalsIgnoreCase(group) ||
                    "cross".equalsIgnoreCase(group) ||
                    "natural".equalsIgnoreCase(group) ||
                    "join".equalsIgnoreCase(group)) {
                return tableName;
            }
            return group;
        }
        return tableName;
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


    private String appendSql(LoginUser loginUser, String sql) {
        List<SysRole> roles = loginUser.getUser().getRoles();
        if (roles == null) {
            return "";
        }

        StringBuilder appendSqlBuilder = new StringBuilder();

        for (SysRole role : roles) {
            List<SysRoleRule> roleRuleList = role.getRoleRuleList();
            if (roleRuleList == null) {
                continue;
            }

            for (SysRoleRule roleRule : roleRuleList) {
                int type = roleRule.getType();
                String resourceName = roleRule.getResourceName();
                if (StringUtils.isBlank(resourceName)) {
                    continue;
                }

                if (!sql.contains(resourceName)) {
                    continue;
                }

                List<SysRuleDetail> ruleDetailList = roleRule.getRuleDetailList();
                if (ruleDetailList == null || ruleDetailList.isEmpty()) {
                    continue;
                }

                ruleDetailList.sort(Comparator.comparingInt(o -> "and".equalsIgnoreCase(o.getLogic()) ? 0 : 1));
                if (type == DORIS_TYPE) {
                    buildDorisSql(appendSqlBuilder, sql, resourceName, ruleDetailList);
                } else if (type == MYSQL_TYPE) {
                    buildMysqlSql(appendSqlBuilder, sql, resourceName, ruleDetailList);
                }
            }
        }

        String appendSql = appendSqlBuilder.toString();
        if (StringUtils.isBlank(appendSql)) {
            return "";
        }
        return " AND (" + appendSql.replaceFirst("(?i)(?:and|or)", " ") + ")";
    }

    private void buildDorisSql(StringBuilder builder, String sql, String resourceName, List<SysRuleDetail> ruleDetails) {
        for (SysRuleDetail ruleDetail : ruleDetails) {
            String field = ruleDetail.getField();
            String operator = ruleDetail.getOperator().toLowerCase();
            String fieldValue = escapeSql(ruleDetail.getFieldValue());
            String logic = ruleDetail.getLogic();
            String replaceOperator = operator.replace("&lt;", "<").replace("&gt;", ">");
            String tableAlias = getTableAliasFromSql(sql, resourceName);

            builder.append(" ").append(logic).append(" ").append(tableAlias).append(".").append(field).append(" ");

            switch (replaceOperator) {
                case "in":
                    String[] values = fieldValue.split(",");
                    builder.append(replaceOperator).append(" (");
                    for (int i = 0; i < values.length; i++) {
                        if (i > 0) {
                            builder.append(",");
                        }
                        builder.append("'").append(values[i].trim()).append("'");
                    }
                    builder.append(")");
                    break;
                case "like":
                    builder.append("like '%").append(fieldValue).append("%'");
                    break;
                case "like_start":
                    builder.append("like '").append(fieldValue).append("%'");
                    break;
                case "like_end":
                    builder.append("like '%").append(fieldValue).append("'");
                    break;
                default:
                    builder.append(replaceOperator).append(" '").append(fieldValue).append("'");
            }
        }
    }

    private void buildMysqlSql(StringBuilder builder, String sql, String resourceName, List<SysRuleDetail> ruleDetails) {
        for (SysRuleDetail ruleDetail : ruleDetails) {
            String operator = ruleDetail.getOperator().toLowerCase();
            String fieldValue = escapeSql(ruleDetail.getFieldValue());
            String logic = ruleDetail.getLogic();
            String replaceOperator = operator.replace("&lt;", "<").replace("&gt;", ">");
            String tableAlias = getTableAliasByDictType(sql, resourceName, priceCalculationDataSourceName);
            builder.append(" ").append(logic).append(" ").append(priceCalculationDataSourceName).append(tableAlias).append(".dict_value ");
            switch (replaceOperator) {
                case "in":
                    // builder.append(replaceOperator).append("('").append(fieldValue).append("')");
                    String[] values = fieldValue.split(",");
                    builder.append(replaceOperator).append(" (");
                    for (int i = 0; i < values.length; i++) {
                        if (i > 0) {
                            builder.append(",");
                        }
                        builder.append("'").append(values[i].trim()).append("'");
                    }
                    builder.append(")");
                    break;
                case "like":
                    builder.append("like '%").append(fieldValue).append("%'");
                    break;
                case "like_start":
                    builder.append("like '").append(fieldValue).append("%'");
                    break;
                case "like_end":
                    builder.append("like '%").append(fieldValue).append("'");
                    break;
                default:
                    builder.append(replaceOperator).append(" '").append(fieldValue).append("'");
            }
        }
    }

    private String escapeSql(String input) {
        return input.replace("'", "''");
    }






}
