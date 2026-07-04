package com.demo.aopadvice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Aspect demonstrating @Around advice to measure performance.
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    /**
     * Around advice that targets any method annotated with @LogExecutionTime.
     */
    @Around("@annotation(com.demo.aopadvice.annotation.LogExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        log.info("[AOP Performance] Around: Entering method {}", methodName);
        
        Object proceed;
        try {
            // Proceed with the actual method execution
            proceed = joinPoint.proceed();
        } catch (Throwable throwable) {
            log.error("[AOP Performance] Around: Exception thrown in method {} after {} ms", 
                    methodName, (System.currentTimeMillis() - start));
            throw throwable;
        }

        long executionTime = System.currentTimeMillis() - start;
        log.info("[AOP Performance] Around: Exiting method {} | Total execution time: {} ms", 
                methodName, executionTime);

        return proceed;
    }
}
