package com.assetrepair.system.history.aspect;

import com.assetrepair.system.history.annotation.LogChange;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * AOP 切面拦截 {@link LogChange} 注解。
 *
 * 当前为简化实现，暂不启用自动参数解析。
 * Service 层通过 {@link com.assetrepair.system.history.service.HistoryService#saveHistory}
 * 手动记录变更。后续可扩展为此切面自动抽取 assetId/operatorId 并调用 HistoryService。
 */
@Aspect
@Component
public class HistoryAspect {

    @Pointcut("@annotation(com.assetrepair.system.history.annotation.LogChange)")
    public void logChangePointcut() {
    }

    @AfterReturning(pointcut = "logChangePointcut() && @annotation(logChange)", argNames = "joinPoint,logChange")
    public void afterReturning(JoinPoint joinPoint, LogChange logChange) {
        // TODO: 后续完善 - 从方法参数自动提取 assetId/operatorId，调用 HistoryService
        // 当前简化方案：Service 直接调用 HistoryService#saveHistory 手动记录
    }
}
