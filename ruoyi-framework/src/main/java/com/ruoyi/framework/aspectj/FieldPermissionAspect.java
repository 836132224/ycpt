package com.ruoyi.framework.aspectj;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 字段权限切面类 - 用于在数据返回前对敏感字段进行权限过滤
 * 实现字段级别的权限控制，当用户没有特定字段权限时，将该字段设置为null
 *
 * @author 殷瑜泰
 */
@Aspect
@Component
public class FieldPermissionAspect {

    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(FieldPermissionAspect.class);
    // 权限标识前缀常量
    private static final String PERMISSION_PREFIX = "disable:";
    // 权限标识分隔符常量
    private static final String PERMISSION_SEPARATOR = ":";
    // 支持深度处理的包名前缀
    private static final String SUPPORTED_PACKAGE_PREFIX = "com.ruoyi.";
    // 支持深度处理的类名
    private static final String SUPPORTED_LIST_CLASS = "java.util.ArrayList";
    private static final String SUPPORTED_PAGE_CLASS = "com.github.pagehelper.Page";

    /**
     *
     * 定义切点：拦截所有带有查询方法的服务层方法及控制器层方法
     * 匹配规则：
     * - com.ruoyi包下所有service类中的select*方法
     * - com.ruoyi包下所有service类中的find*方法
     * - com.ruoyi包下所有service类中的query*方法
     * - com.ruoyi包下所有controller类中的所有方法
     *
     */
    @Pointcut("execution(* com.ruoyi..service.*.select*(..)) " +
            "|| execution(* com.ruoyi..service.*.find*(..)) " +
            "|| execution(* com.ruoyi..service.*.query*(..)) " +
            "|| execution(* com.ruoyi..controller.*.*(..))")
    public void returnsEntity() {
        // 切点方法，仅用于定义切点表达式，无需实现任何逻辑
    }

    /**
     * 环绕通知：对匹配切点的方法进行字段权限过滤处理
     * 在目标方法执行后，对返回结果进行权限检查和字段过滤
     *
     * @param joinPoint 连接点对象
     * @return 处理后的结果数据
     * @throws Throwable 异常
     *
     */
    @Around("returnsEntity()")
    public Object processFieldMask(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录方法执行开始
        log.debug("开始执行字段权限过滤，方法名：{}", joinPoint.getSignature().toShortString());
        // 执行原方法获取结果
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            log.error("执行原方法时发生异常，方法：{}", joinPoint.getSignature().toShortString(), e);
            throw e;
        }

        // 对结果数据进行权限过滤处理
        Object processedResult = processResultData(result);

        // 记录方法执行结束
        log.debug("字段权限过滤完成，方法名：{}", joinPoint.getSignature().toShortString());
        return processedResult;
    }

    /**
     *
     * 处理返回结果数据，根据用户权限过滤敏感字段
     * @param data 原始返回数据
     * @return 处理后的数据
     *
     */
    private Object processResultData(Object data) {
        // 如果数据为空，直接返回
        if (data == null) {
            log.debug("返回数据为空，跳过字段权限过滤");
            return null;
        }

        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser == null) {
            log.debug("当前用户未登录，跳过字段权限过滤");
            return data;
        }

        // 获取当前用户的权限集合
        Set<String> userPermissions = loginUser.getPermissions();
        if (userPermissions == null || userPermissions.isEmpty()) {
            log.debug("当前用户无权限信息，跳过字段权限过滤");
            return data;
        }

        try {
            // 处理AjaxResult类型的返回值（统一响应格式）
            if (data instanceof AjaxResult) {
                return processAjaxResult((AjaxResult) data, userPermissions);
            } else if (data instanceof TableDataInfo) {
                return processTableDataInfo((TableDataInfo) data, userPermissions);
            } else {
                // 其它情况（Page、List、单实体）直接处理
                processResultData1(data, userPermissions);
                return data;
            }
        } catch (Exception e) {
            log.error("字段权限处理异常，返回原始数据。异常信息：{}", e.getMessage(), e);
            return data;
        }
    }

    /**
     *
     * 获取当前登录用户信息
     *
     * @return 当前登录用户对象，如果获取失败则返回null
     */
    private LoginUser getCurrentLoginUser() {
        try {
            return SecurityUtils.getLoginUser();
        } catch (Exception e) {
            log.warn("获取当前登录用户信息失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 处理AjaxResult类型的返回值
     *
     * @param ajaxResult AjaxResult对象
     * @param userPermissions 用户权限集合
     * @return 处理后的AjaxResult对象
     */
    private Object processAjaxResult(AjaxResult ajaxResult, Set<String> userPermissions) {
        // 获取响应数据中的data字段
        Object inner = ajaxResult.get("data");
        if (inner != null) {
            // 对data字段中的数据进行权限过滤处理
            processResultData1(inner, userPermissions);
            ajaxResult.put("data", inner);
        }
        return ajaxResult;
    }

    /**
     *
     * 处理TableDataInfo类型的返回值
     *
     * @param tableDataInfo TableDataInfo对象
     * @param userPermissions 用户权限集合
     * @return 处理后的TableDataInfo对象
     */
    private Object processTableDataInfo(TableDataInfo tableDataInfo, Set<String> userPermissions) {
        Object rows = tableDataInfo.getRows();
        if (rows != null) {
            processResultData1(rows, userPermissions);
            // rows 通常是 List，已在方法内被修改，但为保险起见再设置一次
            tableDataInfo.setRows((List<?>) rows);
        }
        return tableDataInfo;
    }

    /**
     *
     * 递归处理数据对象，支持分页对象、列表对象和单个对象
     *
     * @param obj 要处理的对象
     * @param userPermissions 用户权限集合
     */
    private void processResultData1(Object obj, Set<String> userPermissions) {
        if (obj == null || userPermissions == null || userPermissions.isEmpty()) {
            return;
        }
        // 如果是PageHelper分页对象，遍历其中的元素进行权限检查
        if (isPageHelperPage(obj)) {
            processPageHelperPage((com.github.pagehelper.Page<?>) obj, userPermissions);
        } else if (isArrayList(obj)) {
            // 如果是ArrayList列表对象，遍历其中的元素进行权限检查
            processArrayList((java.util.ArrayList<?>) obj, userPermissions);
        } else {
            // 处理单个对象的字段权限
            checkFields(obj, userPermissions);
        }
    }

    /**
     * 判断对象是否为PageHelper分页对象
     *
     * @param obj 待判断的对象
     * @return 如果是PageHelper分页对象则返回true，否则返回false
     */
    private boolean isPageHelperPage(Object obj) {
        return obj instanceof com.github.pagehelper.Page;
    }

    /**
     * 判断对象是否为ArrayList对象
     *
     * @param obj 待判断的对象
     * @return 如果是ArrayList对象则返回true，否则返回false
     */
    private boolean isArrayList(Object obj) {
        return obj instanceof java.util.ArrayList;
    }

    /**
     * 处理PageHelper分页对象
     *
     * @param page PageHelper分页对象
     * @param userPermissions 用户权限集合
     */
    private void processPageHelperPage(com.github.pagehelper.Page<?> page, Set<String> userPermissions) {
        // 遍历 Page 对象中的每个元素，并对每个元素进行字段权限检查
        for (Object element : page) {
            processResultData1(element, userPermissions);
        }
    }

    /**
     *
     * 处理ArrayList对象
     *
     * @param list ArrayList对象
     * @param userPermissions 用户权限集合
     */
    private void processArrayList(java.util.ArrayList<?> list, Set<String> userPermissions) {
        // 遍历 ArrayList 对象中的每个元素，并对每个元素进行字段权限检查
        for (Object element : list) {
            processResultData1(element, userPermissions);
        }
    }

    /**
     *
     * 遍历集合中的每个元素，对每个元素进行字段权限检查
     *
     * @param elements 元素集合
     * @param userPermissions 用户权限集合
     */
    private void processElements(Iterable<?> elements, Set<String> userPermissions) {
        for (Object obj : elements) {
            processResultData1(obj, userPermissions);
        }
    }

    /**
     *
     * 检查对象的所有字段，根据用户权限过滤敏感字段
     *
     * @param obj 要检查的对象
     * @param userPermissions 用户权限集合
     */
    private void checkFields(Object obj, Set<String> userPermissions) {
        if (obj == null || userPermissions == null || userPermissions.isEmpty()) {
            return;
        }

        // 获取对象的类
        Class<?> objClass = obj.getClass();
        String className = objClass.getSimpleName();

        // 构建权限标识前缀：disable:类名:
        String permissionPrefix = PERMISSION_PREFIX + className + PERMISSION_SEPARATOR;

        // 获取对象的所有字段
        Field[] fields = objClass.getDeclaredFields();
        for (Field field : fields) {
            // 设置字段可访问（包括私有字段）
            field.setAccessible(true);

            // 构建完整的权限标识：disable:类名:字段名
            String fieldPermission = permissionPrefix + field.getName();

            // 检查用户权限是否包含该字段的禁用权限
            if (hasFieldPermission(userPermissions, fieldPermission)) {
                // 如果匹配到权限，将字段值设置为null
                setFieldToNull(obj, field);
            }

            // 递归处理复合对象
            processCompositeField(obj, field, userPermissions);
        }
    }

    /**
     *
     * 检查用户是否具有特定字段的权限
     *
     * @param userPermissions 用户权限集合
     * @param fieldPermission 字段权限标识
     * @return 如果用户具有该字段权限则返回true，否则返回false
     */
    private boolean hasFieldPermission(Set<String> userPermissions, String fieldPermission) {
        for (String permission : userPermissions) {
            if (permission.equalsIgnoreCase(fieldPermission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将字段值设置为null
     *
     * @param obj 对象
     * @param field 字段
     */
    private void setFieldToNull(Object obj, Field field) {
        try {
            field.set(obj, null);
            log.debug("成功将字段 {} 设置为null", field.getName());
        } catch (IllegalAccessException e) {
            log.error("无法将对象 {} 的字段 {} 设为 null。原因：{}", obj, field.getName(), e.getMessage(), e);
        }
    }

    /**
     * 处理复合字段（对象类型的字段）
     *
     * @param obj 对象
     * @param field 字段
     * @param userPermissions 用户权限集合
     */
    private void processCompositeField(Object obj, Field field, Set<String> userPermissions) {
        try {
            Object fieldValue = field.get(obj);
            if (fieldValue != null && !isPrimitiveOrWrapper(field.getType()) && isDeepClass(fieldValue.getClass())) {
                processResultData1(fieldValue, userPermissions);
            }
        } catch (IllegalAccessException e) {
            log.error("处理对象 {} 的字段 {} 时失败。原因：{}", obj, field.getName(), e.getMessage(), e);
        }
    }

    /**
     * 判断类型是否为基本类型或包装类型
     *
     * @param clazz 要判断的类型
     * @return 如果是基本类型或包装类型则返回true，否则返回false
     */
    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
                Boolean.class.equals(clazz) ||
                Character.class.equals(clazz) ||
                Byte.class.equals(clazz) ||
                Short.class.equals(clazz) ||
                Integer.class.equals(clazz) ||
                Long.class.equals(clazz) ||
                Float.class.equals(clazz) ||
                Double.class.equals(clazz) ||
                Void.class.equals(clazz) ||
                String.class.equals(clazz) ||
                BigInteger.class.equals(clazz);
    }

    /**
     * 判断类是否需要进行深度处理
     *
     * @param clazz 要判断的类
     * @return 如果需要深度处理则返回true，否则返回false
     */
    private boolean isDeepClass(Class<?> clazz) {
        String className = clazz.getName();
        String typeName = clazz.getTypeName();
        return className.startsWith(SUPPORTED_PACKAGE_PREFIX) ||
                SUPPORTED_LIST_CLASS.equalsIgnoreCase(typeName) ||
                SUPPORTED_PAGE_CLASS.equalsIgnoreCase(typeName) ||
                Collection.class.isAssignableFrom(clazz);
    }
}



