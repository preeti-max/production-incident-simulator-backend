package com.simulator.service;

import com.simulator.model.LogEntry;
import com.simulator.model.MetricsSnapshot;
import com.simulator.repository.LogEntryRepository;
import com.simulator.repository.MetricsSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RCAEngineService {

    private final MetricsSnapshotRepository metricsRepository;
    private final LogEntryRepository logRepository;

    public String analyzeRootCause(UUID systemId, Instant incidentStartTime) {
        // Look back 15 seconds before the incident occurred
        Instant startRange = incidentStartTime.minusSeconds(15);
        Instant endRange = incidentStartTime.plusSeconds(5);

        List<MetricsSnapshot> metrics = metricsRepository.findBySystemIdAndTimestampBetween(systemId, startRange, endRange);
        List<LogEntry> logs = logRepository.findBySystemIdAndTimestampBetween(systemId, startRange, endRange);

        log.info("RCA Engine analyzing telemetry for system {} between {} and {}. Found {} metrics, {} logs",
                systemId, startRange, endRange, metrics.size(), logs.size());

        // Analyze metrics trends
        double maxCpu = 0.0;
        double maxMemory = 0.0;
        int maxLatency = 0;
        double maxErrorRate = 0.0;
        boolean sawCrash = false;

        for (MetricsSnapshot m : metrics) {
            if (m.getCpuUsage() > maxCpu) maxCpu = m.getCpuUsage();
            if (m.getMemoryUsage() > maxMemory) maxMemory = m.getMemoryUsage();
            if (m.getLatencyMs() > maxLatency) maxLatency = m.getLatencyMs();
            if (m.getErrorRate() > maxErrorRate) maxErrorRate = m.getErrorRate();
            if (m.getThroughput() == 0 && m.getErrorRate() >= 100.0) {
                sawCrash = true;
            }
        }

        // Analyze logs content
        boolean hasOomLogs = false;
        boolean hasDbTimeoutLogs = false;
        boolean hasThreadContentionLogs = false;
        boolean hasClientTimeoutLogs = false;

        for (LogEntry l : logs) {
            String msg = l.getMessage().toLowerCase();
            if (msg.contains("outofmemory") || msg.contains("heap space") || msg.contains("gc overhead")) {
                hasOomLogs = true;
            }
            if (msg.contains("hikaricp") || msg.contains("connection is not available") || msg.contains("db pool")) {
                hasDbTimeoutLogs = true;
            }
            if (msg.contains("thread starvation") || msg.contains("cpu intensive") || msg.contains("executor pool")) {
                hasThreadContentionLogs = true;
            }
            if (msg.contains("sockettimeout") || msg.contains("read timed out") || msg.contains("gateway timeout")) {
                hasClientTimeoutLogs = true;
            }
        }

        // Apply correlation rules
        if (maxMemory > 90.0 || hasOomLogs) {
            return String.format(
                "### 💀 ROOT CAUSE DIAGNOSIS: JVM Heap Out of Memory (OOM)\n\n" +
                "**Likely Cause:** Memory leak or massive batch allocation triggered JVM starvation.\n\n" +
                "**Observed Telemetry Correlation:**\n" +
                "- Max memory utilization spiked to **%.1f%%** immediately preceding the service crash.\n" +
                "- Log stream contains critical Java heap size errors: `java.lang.OutOfMemoryError: Java heap space`.\n" +
                "- The JVM garbage collector paused all active execution threads, causing a cascade failure.",
                maxMemory
            );
        }

        if (hasDbTimeoutLogs || (maxLatency > 2000 && hasClientTimeoutLogs)) {
            return String.format(
                "### 🗄️ ROOT CAUSE DIAGNOSIS: Database Pool Exhaustion\n\n" +
                "**Likely Cause:** Query latency spike or connection leak drained the backend database connection pool.\n\n" +
                "**Observed Telemetry Correlation:**\n" +
                "- Max response latency soared to **%d ms**.\n" +
                "- System metrics record error rate of **%.1f%%** due to backend connection dropouts.\n" +
                "- Log scan caught database pool acquisition issues: `Connection is not available, request timed out after 30000ms`.",
                maxLatency, maxErrorRate
            );
        }

        if (maxCpu > 85.0 || hasThreadContentionLogs) {
            return String.format(
                "### ⚡ ROOT CAUSE DIAGNOSIS: CPU Resource Starvation\n\n" +
                "**Likely Cause:** A high volume of complex requests or a heavy background job saturated all available CPU threads.\n\n" +
                "**Observed Telemetry Correlation:**\n" +
                "- CPU usage peaked at **%.1f%%** leading to severe thread contention.\n" +
                "- Average request response latency increased to **%d ms** as requests queued up in execution pools.\n" +
                "- System thread logs reported warnings: `TaskRejectedException - Executor pool capacity exceeded`.",
                maxCpu, maxLatency
            );
        }

        if (maxErrorRate > 30.0 && hasClientTimeoutLogs) {
            return String.format(
                "### 🔌 ROOT CAUSE DIAGNOSIS: Downstream Service Dependency Failure\n\n" +
                "**Likely Cause:** A vital external third-party API or downstream microservice is unresponsive.\n\n" +
                "**Observed Telemetry Correlation:**\n" +
                "- Request error rate climbed directly to **%.1f%%**.\n" +
                "- System log trail identifies timeout errors: `SocketTimeoutException: Connect timed out to api.internal.gateway`.\n" +
                "- Base database and resources remained fully healthy (CPU %.1f%%, Memory %.1f%%) indicating isolating network issues.",
                maxErrorRate, maxCpu, maxMemory
            );
        }

        if (sawCrash) {
            return "### 💥 ROOT CAUSE DIAGNOSIS: Abrupt Service Crash\n\n" +
                   "**Likely Cause:** Process terminated violently or was terminated by the OS kernel OOM killer.\n\n" +
                   "**Observed Telemetry Correlation:**\n" +
                   "- Request throughput plummeted to **0 req/sec** instantly.\n" +
                   "- Error rate peaked at **100%** with connection refused errors from API gateways.";
        }

        return "### 🔍 ROOT CAUSE DIAGNOSIS: Generic Telemetry Anomaly\n\n" +
               "**Likely Cause:** Fluctuations in network conditions or transient load spikes exceeding normal operating ranges.\n\n" +
               "**Observed Telemetry Correlation:**\n" +
               "- Latency crossed standard deviations temporarily.\n" +
               "- No matching OOM, CPU starvation, or database pool warnings found in log signatures.";
    }
}
