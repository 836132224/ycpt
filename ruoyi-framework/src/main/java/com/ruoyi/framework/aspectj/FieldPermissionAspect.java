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
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权限过滤
 * 
 * @author 殷瑜泰
 */
@Aspect
@Component
public class FieldPermissionAspect
{
    private static final Logger log = LoggerFactory.getLogger(FieldPermissionAspect.class);

    /**
     * 定义切点：拦截所有带有查询方法
     */
    @Pointcut("execution(* com.ruoyi..service.*.select*(..))" +
            "|| execution(* com.ruoyi..service.*.find*(..))" +
            "|| execution(* com.ruoyi..service.*.query*(..))"+
            "|| execution(* com.ruoyi..controller.*.*(..))")

    public void returnsEntity() {
    }

    @Around("returnsEntity()")
    public Object processFieldMask(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        return processResultData(result);
    }

    private Object processResultData(Object data) {
        LoginUser loginUser = null;
        if (data == null) {
            return null;
        }

        try {
            loginUser = SecurityUtils.getLoginUser();
        } catch (Exception e) {
            return data;
        }

        // 获取当前用户权限
        Set<String> userPermissions = loginUser.getPermissions();
        try {
            if (data instanceof AjaxResult) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) data;
                Object inner = map.get("data");
                if (inner != null) {
                    processResultData1(inner, userPermissions);
                    map.put("data", inner);
                }
                return map;
            } else if (data instanceof TableDataInfo) {
                TableDataInfo table = (TableDataInfo) data;
                Object rows = table.getRows();
                if (rows != null) {
                    processResultData1(rows, userPermissions);
                    // rows 通常是 List，已在方法内被修改，无需再次 set（但为保险起见再设置一次）
                    table.setRows((List<?>) rows);
                }
                return table;
            } else {
                // 其它情况（Page、List、单实体）直接处理
                processResultData1(data, userPermissions);
                return data;
            }
        } catch (Exception e) {
            log.error("字段权限处理异常，返回原始数据", e);
            return data;
        }

    }

    private void processResultData1(Object obj, Set<String> userPermissions) {
        if (obj == null) {
            return;
        }

        if (obj instanceof com.github.pagehelper.Page) {
            // 将 data 转换为 Page 对象
            com.github.pagehelper.Page<?> page = (com.github.pagehelper.Page<?>) obj;
            // 遍历 Page 对象中的每个元素，并对每个元素进行字段权限检查
            processElements(page, userPermissions);
        } else if (obj instanceof java.util.ArrayList) {
            // 将 data 转换为 ArrayList 对象
            java.util.ArrayList<?> list = (java.util.ArrayList<?>) obj;
            // 遍历 ArrayList 对象中的每个元素，并对每个元素进行字段权限检查
            processElements(list, userPermissions);
        } else {
            checkFields(obj, userPermissions);
        }
    }

    private void processElements(Iterable<?> elements, Set<String> userPermissions) {
        for (Object obj : elements) {
            processResultData1(obj, userPermissions);
        }
    }
    private void checkFields(Object obj, Set<String> userPermissions) {
        String tmpString = "disable:";
        Field[] fields = obj.getClass().getDeclaredFields();
        String name = obj.getClass().getSimpleName();
        tmpString += name + ":";
        for (Field field : fields) {
            field.setAccessible(true);
            String tmpString1 = tmpString + field.getName();
            //System.out.println("拼接:" + tmpString1);
            for (String permission : userPermissions) {
                if (permission.equalsIgnoreCase(tmpString1)) {
                    // 如果匹配到,将字段值设置为null
                    try {
                        field.set(obj, null);
                    } catch (IllegalAccessException e) {
                        log.error("Failed to set field {} to null for object {}. Cause: {}", field.getName(), obj, e.getMessage(), e);
                    }
                }
            }

            // 递归处理复合对象
            try {
                Object fieldValue = field.get(obj);
                if (fieldValue != null && !isPrimitiveOrWrapper(field.getType()) && isDeepClass(fieldValue.getClass())) {
                    processResultData1(fieldValue, userPermissions);
                }
            } catch (IllegalAccessException e) {
                log.error("Failed to access field {} for object {}. Cause: {}", field.getName(), obj, e.getMessage(), e);
            }
        }
    }

    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz.equals(Boolean.class) ||
                clazz.equals(Character.class) ||
                clazz.equals(Byte.class) ||
                clazz.equals(Short.class) ||
                clazz.equals(Integer.class) ||
                clazz.equals(Long.class) ||
                clazz.equals(Float.class) ||
                clazz.equals(Double.class) ||
                clazz.equals(Void.class) ||
                clazz.equals(String.class) ||
                clazz.equals(BigInteger.class);
    }

    private boolean isDeepClass(Class<?> clazz) {
        return clazz.getName().startsWith("com.ruoyi.")
                || "java.util.ArrayList".equalsIgnoreCase(clazz.getTypeName())
                || "com.github.pagehelper.Page".equalsIgnoreCase(clazz.getTypeName()) ;
    }


}
