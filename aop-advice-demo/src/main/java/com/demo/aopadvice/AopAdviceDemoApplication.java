package com.demo.aopadvice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring Boot Application Entry Point.
 * 
 * INTERVIEW FOCUS:
 * - @EnableAspectJAutoProxy: Enables support for handling components marked with AspectJ's @Aspect annotation.
 * - exposeProxy = true: Exposes the proxy as a ThreadLocal via AopContext. 
 *   Allows resolving self-invocation issues by retrieving the proxy using AopContext.currentProxy().
 */
@SpringBootApplication
@EnableAspectJAutoProxy(exposeProxy = true)
public class AopAdviceDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopAdviceDemoApplication.class, args);
    }
}
