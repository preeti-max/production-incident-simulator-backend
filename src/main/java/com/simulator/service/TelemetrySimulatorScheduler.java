package com.simulator.service;

import com.simulator.event.LogGeneratedEvent;
import com.simulator.event.MetricsGeneratedEvent;
import com.simulator.model.LogEntry;
import com.simulator.model.MetricsSnapshot;
import com.simulator.model.SimulatedSystem;
import com.simulator.model.SimulatedSystem.SystemStatus;
import com.simulator.repository.LogEntryRepository;
import com.simulator.repository.MetricsSnapshotRepository;
import com.simulator.repository.SimulatedSystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class TelemetrySimulatorScheduler {

    private final SimulatedSystemRepository systemRepository;
    private final FailureSimulationEngine failureEngine;
    private final MetricsSnapshotRepository metricsRepository;
    private final LogEntryRepository logRepository;
    private final ApplicationEventPublisher eventPublisher;
    
    private final Random random = new Random();

    @Scheduled(fixedRate = 2000)
    public void generateTelemetryTick() {
        List<SimulatedSystem> systems = systemRepository.findAll();
        if (systems.isEmpty()) {
            return;
        }

        log.trace("Executing telemetry generation tick for {} systems", systems.size());

        for (SimulatedSystem system : systems) {
            // 1. Check if failure duration has expired
            if (!"NONE".equals(system.getActiveFailureType()) && system.getFailureStartTime() != null) {
                Instant expiryTime = system.getFailureStartTime().plusSeconds(system.getFailureDurationSeconds());
                if (Instant.now().isAfter(expiryTime)) {
                    system = failureEngine.resolveFailure(system.getId());
                }
            }

            // 2. Generate simulated metrics
            MetricsSnapshot snapshot = generateMockMetrics(system);
            metricsRepository.save(snapshot);
            eventPublisher.publishEvent(new MetricsGeneratedEvent(this, snapshot));

            // 3. Generate simulated logs
            List<LogEntry> logs = generateMockLogs(system);
            for (LogEntry logEntry : logs) {
                logRepository.save(logEntry);
                eventPublisher.publishEvent(new LogGeneratedEvent(this, logEntry));
            }
        }
    }

    private MetricsSnapshot generateMockMetrics(SimulatedSystem system) {
        double cpu = 15.0 + random.nextDouble() * 20.0;
        double mem = 40.0 + random.nextDouble() * 15.0;
        int latency = 30 + random.nextInt(90);
        double errorRate = random.nextDouble() * 1.5;
        int throughput = 80 + random.nextInt(70);

        String failure = system.getActiveFailureType();
        switch (failure) {
            case "DB_LATENCY":
                cpu = 25.0 + random.nextDouble() * 15.0;
                mem = 50.0 + random.nextDouble() * 15.0;
                latency = 1800 + random.nextInt(1500);
                errorRate = 4.0 + random.nextDouble() * 8.0;
                throughput = 35 + random.nextInt(35);
                break;
            case "API_TIMEOUT":
                cpu = 15.0 + random.nextDouble() * 12.0;
                mem = 40.0 + random.nextDouble() * 12.0;
                latency = 120 + random.nextInt(230);
                errorRate = 25.0 + random.nextDouble() * 35.0;
                throughput = 50 + random.nextInt(50);
                break;
            case "MEMORY_SPIKE":
                cpu = 50.0 + random.nextDouble() * 25.0;
                mem = 92.5 + random.nextDouble() * 5.0;
                latency = 350 + random.nextInt(750);
                errorRate = 2.0 + random.nextDouble() * 6.0;
                throughput = 45 + random.nextInt(40);
                break;
            case "CPU_OVERLOAD":
                cpu = 94.0 + random.nextDouble() * 5.0;
                mem = 45.0 + random.nextDouble() * 15.0;
                latency = 750 + random.nextInt(1500);
                errorRate = 7.0 + random.nextDouble() * 12.0;
                throughput = 35 + random.nextInt(40);
                break;
            case "SERVICE_CRASH":
                cpu = 0.0;
                mem = 0.0;
                latency = 0;
                errorRate = 100.0;
                throughput = 0;
                break;
        }

        return MetricsSnapshot.builder()
                .systemId(system.getId())
                .cpuUsage(cpu)
                .memoryUsage(mem)
                .latencyMs(latency)
                .errorRate(errorRate)
                .throughput(throughput)
                .timestamp(Instant.now())
                .build();
    }

    private List<LogEntry> generateMockLogs(SimulatedSystem system) {
        List<LogEntry> logs = new ArrayList<>();
        Instant now = Instant.now();
        String failure = system.getActiveFailureType();

        if ("SERVICE_CRASH".equals(failure)) {
            logs.add(new LogEntry(null, system.getId(), now, "ERROR", "CRITICAL: Service port 8080 refused connection. Service crashed."));
            if (random.nextBoolean()) {
                logs.add(new LogEntry(null, system.getId(), now.plusMillis(100), "ERROR", "Connection closed by peer - service unavailable."));
            }
            return logs;
        }

        // Add standard info logs periodically
        if (random.nextDouble() > 0.4) {
            logs.add(new LogEntry(null, system.getId(), now, "INFO", "API Request processed in " + (30 + random.nextInt(80)) + "ms - HTTP 200 OK"));
        }

        if (random.nextDouble() > 0.7) {
            logs.add(new LogEntry(null, system.getId(), now.plusMillis(200), "INFO", "Cache lookup successful for session token. Hit ratio: 94.5%"));
        }

        // Inject failure specific logs
        switch (failure) {
            case "DB_LATENCY":
                if (random.nextDouble() > 0.3) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(50), "WARN", "HikariPool-1 - Connection acquisition time elevated. Latency detected."));
                }
                if (random.nextDouble() > 0.5) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(150), "ERROR", "Database SQL query timeout limit exceeded on dynamic payload. Transaction aborted."));
                }
                break;
            case "API_TIMEOUT":
                if (random.nextDouble() > 0.3) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(60), "ERROR", "IOException: SocketTimeoutException: Connect timed out to Payment Gateway service."));
                }
                if (random.nextDouble() > 0.6) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(120), "WARN", "Downstream service failure. Retry logic initialized. Attempt 3 of 3."));
                }
                break;
            case "MEMORY_SPIKE":
                if (random.nextDouble() > 0.3) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(70), "WARN", "GC overhead limit exceeded. Old Generation heap usage exceeding 92%."));
                }
                if (random.nextDouble() > 0.6) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(110), "ERROR", "java.lang.OutOfMemoryError: Java heap space. Garbage collection paused JVM execution."));
                }
                break;
            case "CPU_OVERLOAD":
                if (random.nextDouble() > 0.3) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(80), "WARN", "CPU Core capacity saturated. Task execution rejected from thread pool queue."));
                }
                if (random.nextDouble() > 0.6) {
                    logs.add(new LogEntry(null, system.getId(), now.plusMillis(140), "WARN", "Average processor utilization at 98.4%. System undergoing thread contention."));
                }
                break;
        }

        return logs;
    }
}
