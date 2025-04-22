package com.ruoyi.framework.aspectj;

import com.ruoyi.common.annotation.FieldPermission;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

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
     * 定义切点：拦截所有带有 @FieldPermission 注解的方法
     */
    @Pointcut("@annotation(com.ruoyi.common.annotation.FieldPermission)"
            + "|| @within(com.ruoyi.common.annotation.FieldPermission)")
    public void fieldPermissionPointCut()
    {

    }

    /**
     * 处理请求前执行
     */
    @Around("fieldPermissionPointCut()")
    public Object doBefore(JoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        FieldPermission fieldPermission = signature.getMethod().getAnnotation(FieldPermission.class);
        if (fieldPermission != null) {
            // 获取方法名
            String methodName = signature.getName();
            // 获取字段名
            String fieldName = getFieldName(methodName);
            // 获取字段上的注解
            FieldPermission fieldPerm = getFieldPermission(joinPoint.getTarget().getClass(), fieldName);
            if (fieldPerm != null) {
                // 进行权限检查
                boolean hasPermission = checkPermission(fieldPerm.value());
                if (!hasPermission) {
                    log.warn("Permission denied for field: {}", fieldName);
                    throw new RuntimeException("Permission denied");
                }
            }
        }
        // 继续执行目标方法
        return null;
    }

    /**
     * 获取字段名
     */
    private String getFieldName(String methodName) {
        if (methodName.startsWith("get")) {
            return methodName.substring(3, 4).toLowerCase() + methodName.substring(4);
        } else if (methodName.startsWith("set")) {
            return methodName.substring(3, 4).toLowerCase() + methodName.substring(4);
        }
        return null;
    }

    /**
     * 获取字段上的 @FieldPermission 注解
     */
    private FieldPermission getFieldPermission(Class<?> clazz, String fieldName) {
        try {
            return clazz.getDeclaredField(fieldName).getAnnotation(FieldPermission.class);
        } catch (NoSuchFieldException e) {
            log.error("Field not found: {}", fieldName, e);
        }
        return null;
    }

    /**
     * 检查权限
     */
    private boolean checkPermission(String[] permissions) {
        // 这里需要实现具体的权限检查逻辑
        // 例如，从当前用户的权限列表中检查是否包含这些权限
        // 这里仅作示例，返回 true 表示有权限
        return true;
    }
}
