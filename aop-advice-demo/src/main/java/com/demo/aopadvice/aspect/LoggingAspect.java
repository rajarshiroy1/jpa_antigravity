package com.demo.aopadvice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect demonstrating standard advices: Before, AfterReturning, AfterThrowing, and After.
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut that matches all methods inside the UserService class.
     */
    @Pointcut("execution(* com.demo.aopadvice.service.UserService.*(..))")
    public void userServiceMethods() {}

    /**
     * Advice executed before any method in UserService runs.
     */
    @Before("userServiceMethods()")
    public void logBeforeMethod(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        log.info("[AOP Logging] Before method: {} | Args: {}", methodName, Arrays.toString(args));
    }

    /**
     * Advice executed after a method in UserService completes successfully.
     */
    @AfterReturning(pointcut = "userServiceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        log.info("[AOP Logging] After returning from: {} | Returned: {}", methodName, result);
    }

    /**
     * Advice executed if a method in UserService throws an exception.
     */
    @AfterThrowing(pointcut = "userServiceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().getName();
        log.error("[AOP Logging] After throwing in: {} | Exception: {} - {}", 
                methodName, exception.getClass().getSimpleName(), exception.getMessage());
    }

    /**
     * Advice executed after a method in UserService exits (whether successfully or throwing an exception).
     * Similar to a finally block.
     */
    @After("userServiceMethods()")
    public void logAfterFinally(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        log.info("[AOP Logging] After (finally) method: {}", methodName);
    }
}
