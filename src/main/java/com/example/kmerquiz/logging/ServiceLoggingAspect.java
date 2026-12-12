package com.example.kmerquiz.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Around("execution(* com.example.kmerquiz.services.Implementation..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        log.debug("Début exécution : {}", methodName);

        try {
            Object result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;

            log.info("Exécution réussie : méthode={}, durée={} ms",
                    methodName, duration);

            return result;

        } catch (Throwable exception) {
            long duration = System.currentTimeMillis() - startTime;

            log.error("Échec exécution : méthode={}, durée={} ms, erreur={}",
                    methodName, duration, exception.getMessage());

            throw exception;
        }
    }
}