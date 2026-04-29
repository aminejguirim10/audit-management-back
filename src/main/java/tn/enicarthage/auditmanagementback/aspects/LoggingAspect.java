package tn.enicarthage.auditmanagementback.aspects;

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

@Aspect
@Component
public class LoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* tn.enicarthage.auditmanagementback.controller..*(..)) || execution(* tn.enicarthage.auditmanagementback.service..*(..))")
    public void controllerOrServiceMethods() {
    }

    @Before("controllerOrServiceMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        logger.info("Enter: {} (args={})", joinPoint.getSignature().toShortString(), joinPoint.getArgs().length);
    }

    @AfterReturning(pointcut = "controllerOrServiceMethods()", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String resultType = result == null ? "null" : result.getClass().getSimpleName();
        logger.info("Exit: {} -> {}", joinPoint.getSignature().toShortString(), resultType);
    }

    @AfterThrowing(pointcut = "controllerOrServiceMethods()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        logger.error("Exception in {}: {}", joinPoint.getSignature().toShortString(), ex.getMessage(), ex);
    }

    @After("controllerOrServiceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        logger.debug("Completed: {}", joinPoint.getSignature().toShortString());
    }
}
