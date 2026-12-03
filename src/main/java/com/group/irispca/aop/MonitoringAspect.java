package com.group.irispca.aop;

import com.group.irispca.annotation.Monitored;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Aspect
@Component
public class MonitoringAspect {

    private final Map<String, Metric> metrics = new LinkedHashMap<>();
    private final Path logFile = Path.of("logs", "application.log");

    @Around("@annotation(monitored)")
    public Object monitorMethod(ProceedingJoinPoint joinPoint, Monitored monitored) throws Throwable {
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        long startTime = System.nanoTime();
        boolean failed = false;
        writeLog("INFO", methodName + " başladı.");

        try {
            Object result = joinPoint.proceed();
            writeLog("INFO", methodName + " başarıyla tamamlandı.");
            return result;
        } catch (Throwable error) {
            failed = true;
            writeLog("ERROR", methodName + " hata verdi: " + error.getMessage());
            throw error;
        } finally {
            long duration = System.nanoTime() - startTime;
            addMetric(methodName, duration, failed);
            writeLog("INFO", methodName + " çalışma süresi: " + (duration / 1_000_000.0) + " ms");
        }
    }

    private synchronized void addMetric(String methodName, long duration, boolean failed) {
        Metric metric = metrics.get(methodName);
        if (metric == null) {
            metric = new Metric();
            metrics.put(methodName, metric);
        }
        metric.invocationCount++;
        metric.totalNanos += duration;
        if (duration > metric.maxNanos) metric.maxNanos = duration;
        if (failed) metric.failureCount++;
    }

    private synchronized void writeLog(String level, String message) {
        String line = LocalDateTime.now() + " [" + level + "] " + message + System.lineSeparator();
        System.out.print(line);
        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(logFile, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Log dosyası yazılamadı: " + e.getMessage());
        }
    }

    public synchronized void saveMetrics(Path outputFile) {
        StringBuilder csv = new StringBuilder();
        csv.append("method,invocations,failures,total_ms,average_ms,max_ms\n");
        for (Map.Entry<String, Metric> entry : metrics.entrySet()) {
            Metric metric = entry.getValue();
            double totalMs = metric.totalNanos / 1_000_000.0;
            double averageMs = totalMs / metric.invocationCount;
            double maxMs = metric.maxNanos / 1_000_000.0;
            csv.append(entry.getKey()).append(',')
                    .append(metric.invocationCount).append(',')
                    .append(metric.failureCount).append(',')
                    .append(totalMs).append(',')
                    .append(averageMs).append(',')
                    .append(maxMs).append('\n');
        }
        try {
            Files.createDirectories(outputFile.getParent());
            Files.writeString(outputFile, csv.toString(), StandardCharsets.UTF_8);
            writeLog("INFO", "Performans metrikleri kaydedildi: " + outputFile);
        } catch (IOException e) {
            throw new IllegalStateException("Performans raporu kaydedilemedi.", e);
        }
    }

    private static class Metric {
        private int invocationCount;
        private int failureCount;
        private long totalNanos;
        private long maxNanos;
    }
}
