package com.enterprise.knowledge.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DatabaseMetricsAspect {

    private final MeterRegistry meterRegistry;

    public DatabaseMetricsAspect(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Around("execution(* com.enterprise.knowledge.repository..*(..))")
    public Object measureDatabaseLatency(ProceedingJoinPoint joinPoint) throws Throwable {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            return joinPoint.proceed();
        } finally {
            sample.stop(Timer.builder("knowledge.database.latency")
                    .description("Database repository operation latency")
                    .tag("repository", joinPoint.getSignature().getDeclaringType().getSimpleName())
                    .tag("operation", joinPoint.getSignature().getName())
                    .register(meterRegistry));
        }
    }
}
