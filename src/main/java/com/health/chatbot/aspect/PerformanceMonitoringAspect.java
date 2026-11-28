package com.health.chatbot.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Aspect
@Component
public class PerformanceMonitoringAspect {
    
    private final ConcurrentHashMap<String, AtomicLong> callCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> totalTimes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> maxTimes = new ConcurrentHashMap<>();
    
    @Around("execution(* com.health.chatbot.service.*.generateEmbedding(..))")
    public Object monitorEmbeddingGeneration(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethod(joinPoint, "EmbeddingGeneration");
    }
    
    @Around("execution(* com.health.chatbot.service.*.searchSimilar(..))")
    public Object monitorVectorSearch(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethod(joinPoint, "VectorSearch");
    }
    
    @Around("execution(* com.health.chatbot.service.*.generateResponse(..))")
    public Object monitorResponseGeneration(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethod(joinPoint, "ResponseGeneration");
    }
    
    @Around("execution(* com.health.chatbot.service.UnifiedChatService.processQuery(..))")
    public Object monitorQueryProcessing(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethod(joinPoint, "QueryProcessing");
    }
    
    private Object monitorMethod(ProceedingJoinPoint joinPoint, String operationType) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String fullName = className + "." + methodName;
        
        try {
            Object result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;
            recordMetrics(operationType, fullName, executionTime);
            
            // Log slow operations (> 500ms for embeddings, > 1000ms for others)
            long threshold = operationType.equals("EmbeddingGeneration") ? 500 : 1000;
            if (executionTime > threshold) {
                log.warn("SLOW {}: {} took {}ms", operationType, fullName, executionTime);
            } else {
                log.debug("{}: {} completed in {}ms", operationType, fullName, executionTime);
            }
            
            // Log performance summary every 100 calls
            AtomicLong count = callCounts.get(operationType);
            if (count != null && count.get() % 100 == 0) {
                logPerformanceSummary(operationType);
            }
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("ERROR in {}: {} failed after {}ms with error: {}", 
                operationType, fullName, executionTime, e.getMessage());
            throw e;
        }
    }
    
    private void recordMetrics(String operationType, String methodName, long executionTime) {
        callCounts.computeIfAbsent(operationType, k -> new AtomicLong(0)).incrementAndGet();
        totalTimes.computeIfAbsent(operationType, k -> new AtomicLong(0)).addAndGet(executionTime);
        maxTimes.compute(operationType, (k, v) -> v == null ? executionTime : Math.max(v, executionTime));
        
        // Also record per-method metrics
        String methodKey = operationType + "." + methodName;
        callCounts.computeIfAbsent(methodKey, k -> new AtomicLong(0)).incrementAndGet();
        totalTimes.computeIfAbsent(methodKey, k -> new AtomicLong(0)).addAndGet(executionTime);
        maxTimes.compute(methodKey, (k, v) -> v == null ? executionTime : Math.max(v, executionTime));
    }
    
    private void logPerformanceSummary(String operationType) {
        AtomicLong count = callCounts.get(operationType);
        AtomicLong total = totalTimes.get(operationType);
        Long max = maxTimes.get(operationType);
        
        if (count != null && total != null && max != null) {
            long avgTime = total.get() / count.get();
            log.info("PERFORMANCE SUMMARY [{}]: {} calls, avg: {}ms, max: {}ms, total: {}ms", 
                operationType, count.get(), avgTime, max, total.get());
        }
    }
    
    public void logFullPerformanceSummary() {
        log.info("=== FULL PERFORMANCE SUMMARY ===");
        
        for (String operationType : callCounts.keySet()) {
            AtomicLong count = callCounts.get(operationType);
            AtomicLong total = totalTimes.get(operationType);
            Long max = maxTimes.get(operationType);
            
            if (count != null && total != null && max != null && count.get() > 0) {
                long avgTime = total.get() / count.get();
                log.info("[{}]: {} calls, avg: {}ms, max: {}ms, total: {}s", 
                    operationType, count.get(), avgTime, max, total.get() / 1000);
            }
        }
        
        log.info("=== END PERFORMANCE SUMMARY ===");
    }
    
    public void resetMetrics() {
        callCounts.clear();
        totalTimes.clear();
        maxTimes.clear();
        log.info("Performance metrics reset");
    }
}