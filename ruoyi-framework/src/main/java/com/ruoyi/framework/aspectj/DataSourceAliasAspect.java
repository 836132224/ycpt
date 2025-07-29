package com.ruoyi.framework.aspectj;

import com.ruoyi.common.constant.DataScopeConstants;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.utils.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class DataSourceAliasAspect {

    private static final Logger log = LoggerFactory.getLogger(DataSourceAliasAspect.class);



    @Value("${datasource.aliases.priceCalculation}")
    private String priceCalculationDataSourceName;

    /**
     * 全局切面：在 service 方法执行前自动填充 dataSourceAlias 参数
     */
    @Around("execution(* com.ruoyi..service..*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args == null || args.length == 0) {
            return joinPoint.proceed();
        }

        for (Object arg : args) {
            if (arg == null) continue;

            try {
                if (arg instanceof Map) {
                    injectToMap((Map<String, Object>) arg);
                } else if (arg instanceof BaseEntity) {
                    injectToBaseEntity((BaseEntity) arg);
                } else {
                    injectToObjectWithGetParams(arg);
                }
            } catch (Exception e) {
                log.warn("注入 dataSourceAlias 到参数失败", e);
            }
        }

        return joinPoint.proceed();
    }

    /**
     * 向 Map 类型参数中注入数据源别名
     */
    private void injectToMap(Map<String, Object> map) {
        if (StringUtils.isNotEmpty(priceCalculationDataSourceName)) {
            map.put(DataScopeConstants.DATA_SOURCE_ALIAS_KEY, priceCalculationDataSourceName);
        }
    }

    /**
     * 向 BaseEntity 子类参数中注入数据源别名
     */
    private void injectToBaseEntity(BaseEntity baseEntity) {
        if (StringUtils.isEmpty(priceCalculationDataSourceName)) {
            return;
        }

        if (baseEntity.getParams() == null) {
            baseEntity.setParams(new HashMap<>());
        }

        baseEntity.getParams().put(DataScopeConstants.DATA_SOURCE_ALIAS_KEY, priceCalculationDataSourceName);
        baseEntity.getParams().put(DataScopeConstants.DATA_RELACE_ALIAS_KEY, DataScopeConstants.DATA_RELACE_ALIAS_VALUE);
    }

    /**
     * 反射注入：支持任意对象（只要包含 getParams() 方法且返回 Map）
     */
    private void injectToObjectWithGetParams(Object obj) throws Exception {
        Method method = obj.getClass().getMethod("getParams");
        if (method != null && method.getReturnType().isAssignableFrom(Map.class)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> params = (Map<String, Object>) method.invoke(obj);
            if (params != null && StringUtils.isNotEmpty(priceCalculationDataSourceName)) {
                params.put(DataScopeConstants.DATA_SOURCE_ALIAS_KEY, priceCalculationDataSourceName);
            }
        }
    }
}
