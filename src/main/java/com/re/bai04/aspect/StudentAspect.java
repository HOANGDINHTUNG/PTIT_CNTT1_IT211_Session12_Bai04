package com.re.bai04.aspect;

import com.re.bai04.exception.StudentNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class StudentAspect {

    @Pointcut("execution(* com.re.bai04.controller.StudentController.*(..))")
    public void controllerMethods() {}

    @Pointcut("execution(* com.re.bai04.service.StudentService.*(..))")
    public void serviceMethods() {}

    @Before("controllerMethods()")
    public void logBeforeControllerMethod(JoinPoint joinPoint) {
        log.info("Entering controller method: {} with arguments: {}", joinPoint.getSignature().getName(), Arrays.toString(joinPoint.getArgs()));
    }

    @Around("controllerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;
        log.info("Method {} executed in {} ms", joinPoint.getSignature().getName(), executionTime);
        return result;
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        if (ex instanceof StudentNotFoundException) {
            log.warn("StudentNotFoundException thrown from {}: {}", joinPoint.getSignature().getName(), ex.getMessage());
        } else {
            log.error("Exception thrown from {}: {}", joinPoint.getSignature().getName(), ex.getMessage());
        }
    }
}
