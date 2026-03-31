package com.dodayum.aspect;

import com.alibaba.fastjson2.JSON;
import com.dodayum.entity.ToolMessageLog;
import com.dodayum.service.ToolMessageLogService;
import com.google.common.base.Throwables;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.concurrent.CompletableFuture;

/**
 * aspect 切入点，记录工具方法的执行日志
 */
@Slf4j
@Aspect
@Component
public class AgentToolAspect {

    /**
     * 定义切入店，包名以及方法
     */
    @Pointcut("within(com.dodayum.tools.*) && execution(public * *(..))")
    public void toolsPackagePointcut() {
    }


    @Resource
    private ToolMessageLogService toolMessageLogService;

    /**
     * 记录工具方法的执行日志
     *
     * @param joinPoint 连接点
     * @return 执行结果
     * @throws Throwable 执行异常
     */
    @Around("toolsPackagePointcut()")
    public Object logMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = null;
        Throwable throwable = null;

        long startTime = System.currentTimeMillis();// 开始时间
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            throwable = e;
            log.error("执行工具方法失败", e);
            throw e;
        } finally {
            long endTime = System.currentTimeMillis(); // 结束时间
            long useTime = endTime - startTime;
            this.asyncLog(joinPoint, result, throwable, useTime);
        }

    }

    /**
     * 异步记录工具方法的执行日志
     *
     * @param joinPoint 连接点
     * @param result    执行结果
     * @param error     异常信息
     * @param useTime   执行耗时
     */
    private void asyncLog(ProceedingJoinPoint joinPoint, Object result, Throwable error, Long useTime) {
        CompletableFuture.runAsync(() -> {
            ToolMessageLog toolMessageLog = new ToolMessageLog();
            toolMessageLog
                    .setMethodName(joinPoint.getSignature().toLongString())
                    .setInput(JSON.toJSONString(joinPoint.getArgs()))
                    .setOutput(JSON.toJSONString(result))
                    .setUseTime(useTime);
            if (ObjectUtils.isEmpty(error)) {
                toolMessageLog.setIsError(Boolean.FALSE);
            } else {
                toolMessageLog.setIsError(Boolean.FALSE);
                toolMessageLog.setErrorMessage(Throwables.getStackTraceAsString(error));
            }
            toolMessageLogService.add(toolMessageLog);
        });

    }

}
