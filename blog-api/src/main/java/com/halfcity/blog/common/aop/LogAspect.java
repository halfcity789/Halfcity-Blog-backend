package com.halfcity.blog.common.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Aspect
@Component
@Slf4j
public class LogAspect {
    private long startTime;

    @Before("execution(public * com.halfcity.blog.handler.Interceptor.AccessInterceptor.*(..))")
    public void beforeAccessInterceptorHandler(JoinPoint joinPoint) {
        if (Objects.equals(joinPoint.getSignature().getName(), "preHandle")) {
            String uuid = UUID.randomUUID().toString();
            startTime = System.currentTimeMillis();
            MDC.put("requestId", uuid);
        }
    }

    @Around("execution(public * com.halfcity.blog.handler.Interceptor.AccessInterceptor.*(..))")
    public Object aroundAccessInterceptorController(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        if (Objects.equals(joinPoint.getSignature().getName(), "afterCompletion")) {
            MDC.remove("requestId");
        }
        return result;
    }

    @Around("execution(public * com.halfcity.blog.controller.*.*(..))")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        log.info("request method: {}",className + "." + methodName + "()");
        Object result = joinPoint.proceed();
        log.info("controller execute time: {} ms", System.currentTimeMillis() - startTime);
        return result;
    }
}
