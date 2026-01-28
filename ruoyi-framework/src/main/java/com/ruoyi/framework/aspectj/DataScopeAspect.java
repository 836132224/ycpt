package com.ruoyi.framework.aspectj;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SpringUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.datasource.DynamicDataSourceContextHolder;
import com.ruoyi.framework.security.context.PermissionContextHolder;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据过滤处理
 *
 * @author ruoyi
 */
@Aspect
@Order(2)
@Component
public class DataScopeAspect
{
    /**
     * 全部数据权限
     */
    public static final String DATA_SCOPE_ALL = "1";

    /**
     * 自定数据权限
     */
    public static final String DATA_SCOPE_CUSTOM = "2";

    /**
     * 部门数据权限
     */
    public static final String DATA_SCOPE_DEPT = "3";

    /**
     * 部门及以下数据权限
     */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

    /**
     * 仅本人数据权限
     */
    public static final String DATA_SCOPE_SELF = "5";

    /**
     * 数据权限过滤关键字
     */
    public static final String DATA_SCOPE = "dataScope";
    public static final String DATA_SCOPE_ROLES = "dataScopeRoles";
    public static final String DATA_SCOPE_USERID = "dataScopeUserId";
    public static final String DATA_SCOPE_SELF_PARAM = "dataScopeSelf";

    private static final Logger log = LoggerFactory.getLogger(DataScopeAspect.class);

    @Autowired
    private static ApplicationContext applicationContext;

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, DataScope controllerDataScope) throws Throwable
    {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    protected void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope)
    {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();

        if (StringUtils.isNotNull(loginUser))
        {
            String pmcaiwuStr = "";
            SysUser currentUser = loginUser.getUser();
            List<SysRole> sysRoleList = loginUser.getUser().getRoles();

            for (SysRole sysRole : sysRoleList) {
                String roleKey = sysRole.getRoleKey();
                pmcaiwuStr += ","+roleKey;
            }
            Object params1 = joinPoint.getArgs()[0];
            if (StringUtils.isNotNull(params1) && params1 instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params1;
                baseEntity.getParams().put(DATA_SCOPE_ROLES, pmcaiwuStr);
                baseEntity.getParams().put(DATA_SCOPE_USERID, loginUser.getUserId());
            }



            // 如果是超级管理员，则不过滤数据
            if (StringUtils.isNotNull(currentUser) && !currentUser.isAdmin())
            {
                String permission = StringUtils.defaultIfEmpty(controllerDataScope.permission(), PermissionContextHolder.getContext());
                dataScopeFilter(joinPoint, currentUser, controllerDataScope.deptAlias(), controllerDataScope.userAlias(), controllerDataScope.dataSourceAlias(),controllerDataScope.conditions(),permission);
            } else {

                // 解析数据源别名
                String dataSourceAlias = resolveDataSourceAlias(controllerDataScope.dataSourceAlias());
                Object params = joinPoint.getArgs()[0];
                if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
                    BaseEntity baseEntity = (BaseEntity) params;
                    if (dataSourceAlias != null) {
                        baseEntity.getParams().put("dataSourceAlias", dataSourceAlias);
                    }
                }
            }




        }
    }

    /**
     * 数据范围过滤
     *
     * @param joinPoint 切点
     * @param user 用户
     * @param deptAlias 部门别名
     * @param userAlias 用户别名
     * @param permission 权限字符
     */
    public static void dataScopeFilter(JoinPoint joinPoint, SysUser user, String deptAlias, String userAlias, String dataSourceAlias, String paramConditions,String permission)
    {
        // 解析数据源别名
        dataSourceAlias = resolveDataSourceAlias(dataSourceAlias);

        // 获取当前数据源类型
        String currentDataSource = DynamicDataSourceContextHolder.getDataSourceType();
        boolean isSlave = DataSourceType.isSlave(currentDataSource);

        StringBuilder sqlString = new StringBuilder();
        List<String> conditions = new ArrayList<>();
        List<String> scopeCustomIds = collectCustomScopeRoleIds(user, permission);
        boolean shouldBreak = false;


        for (SysRole role : user.getRoles())
        {
            if (shouldSkipRole(role, conditions, permission)) {
                continue;
            }
            String dataScope = role.getDataScope();
            switch (dataScope) {
                case DATA_SCOPE_ALL:
                    sqlString = new StringBuilder();
                    // 设置标志位为true，用于跳出for循环
                    shouldBreak = true;
                    break;
                case DATA_SCOPE_CUSTOM:
                    handleCustomScope(deptAlias, dataSourceAlias, isSlave, sqlString, scopeCustomIds, role);
                    break;
                case DATA_SCOPE_DEPT:
                    sqlString.append(StringUtils.format(" OR {}.dept_id = {} ", deptAlias, user.getDeptId()));
                    break;
                case DATA_SCOPE_DEPT_AND_CHILD:
                    handleDeptAndChildScope(deptAlias, dataSourceAlias, isSlave, sqlString, user);
                    break;
                case DATA_SCOPE_SELF:
                    handleSelfScope(deptAlias, userAlias, sqlString, user);
                    break;
                default:
                    break;
            }
            conditions.add(dataScope);
            // 在switch后检查标志位并跳出for循环
            if (shouldBreak) {
                break;
            }


        }
        applyDataScopeCondition(user,userAlias,isSlave,joinPoint, deptAlias,paramConditions, sqlString, conditions, dataSourceAlias);
    }

    private static String resolveDataSourceAlias(String dataSourceAlias) {
        if (dataSourceAlias != null && dataSourceAlias.startsWith("${") && dataSourceAlias.endsWith("}")) {
            try {
                String propertyKey = dataSourceAlias.substring(2, dataSourceAlias.length() - 1);
                dataSourceAlias = SpringUtil.getApplicationContext().getEnvironment().getProperty(propertyKey);
                return dataSourceAlias == null ? "" : dataSourceAlias;
            } catch (Exception e) {
                log.error("解析dataSourceAlias异常", e);
                return "";
            }
        }
        return dataSourceAlias;
    }

    private static List<String> collectCustomScopeRoleIds(SysUser user, String permission) {
        List<String> scopeCustomIds = new ArrayList<>();
        user.getRoles().forEach(role -> {
            if (DATA_SCOPE_CUSTOM.equals(role.getDataScope())
                && StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL)
                && StringUtils.containsAny(role.getPermissions(), Convert.toStrArray(permission))) {
                scopeCustomIds.add(Convert.toStr(role.getRoleId()));
            }
        });
        return scopeCustomIds;
    }


    private static boolean shouldSkipRole(SysRole role, List<String> conditions, String permission) {
        return conditions.contains(role.getDataScope())
            || StringUtils.equals(role.getStatus(), UserConstants.ROLE_DISABLE);
            //|| !StringUtils.containsAny(role.getPermissions(), Convert.toStrArray(permission));
    }

    private static void handleCustomScope(String deptAlias, String dataSourceAlias, boolean isSlave,
                                        StringBuilder sqlString, List<String> scopeCustomIds, SysRole role) {
        if (scopeCustomIds.size() > 1) {
            String tablePrefix = isSlave ? dataSourceAlias : "";
            sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM {}sys_role_dept WHERE role_id in ('{}') ) ",
                deptAlias, tablePrefix, String.join("','", scopeCustomIds)));
        } else {
            String tablePrefix = isSlave ? dataSourceAlias : "";
            sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM {}sys_role_dept WHERE role_id = '{}' ) ",
                deptAlias, tablePrefix, role.getRoleId()));
        }
    }

    private static void handleDeptAndChildScope(String deptAlias, String dataSourceAlias, boolean isSlave,
                                              StringBuilder sqlString, SysUser user) {
        String tablePrefix = isSlave ? dataSourceAlias : "";
        sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM {}sys_dept WHERE dept_id = '{}' or find_in_set( '{}' , ancestors ) )",
            deptAlias, tablePrefix, user.getDeptId(), user.getDeptId()));
    }

    private static void handleSelfScope(String deptAlias, String userAlias, StringBuilder sqlString, SysUser user) {
        if (StringUtils.isNotBlank(userAlias)) {
            sqlString.append(StringUtils.format(" OR {}.user_id = '{}' ", userAlias, user.getUserId()));
        } else {
            sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }
    }

    private static void applyDataScopeCondition(SysUser user,String userAlias, boolean isSlave, JoinPoint joinPoint, String deptAlias, String paramConditions,
                                              StringBuilder sqlString, List<String> conditions, String dataSourceAlias) {

        if (StringUtils.isEmpty(conditions)) {
            sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }

        // 判断当前登录用户是否可以查看下级数据
        if (StringUtils.isNotBlank(sqlString.toString())) {
            String tablePrefix = isSlave ? dataSourceAlias : "";
            if("0".equals(user.getLeaderIdPermission()) && StringUtils.isNotBlank(userAlias)){
                sqlString.append(StringUtils.format(" OR {}.user_id in ( select user_id from {}sys_user where find_in_set( '{}' , ancestors ) )", userAlias,tablePrefix,user.getUserId()));
            }
        }



        if (StringUtils.isNotBlank(sqlString.toString())) {
            Object params = joinPoint.getArgs()[0];
            if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params;
                baseEntity.getParams().put(DATA_SCOPE,  " AND (" + sqlString.substring(4) + ")");
                baseEntity.getParams().put(DATA_SCOPE_SELF_PARAM, paramConditions + "  (" + sqlString.substring(4) + ")");
            }
        }

        if (dataSourceAlias != null) {
            Object params = joinPoint.getArgs()[0];
            if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params;
                baseEntity.getParams().put("dataSourceAlias", dataSourceAlias);
            }
        }
    }


    /**
     * 拼接权限sql前先清空params.dataScope参数防止注入
     */
    private void clearDataScope(final JoinPoint joinPoint)
    {
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity)
        {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }



}
