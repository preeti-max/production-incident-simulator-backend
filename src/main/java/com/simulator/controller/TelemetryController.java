package com.simulator.controller;

import com.simulator.model.LogEntry;
import com.simulator.model.MetricsSnapshot;
import com.simulator.repository.LogEntryRepository;
import com.simulator.repository.MetricsSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TelemetryController {

    private final LogEntryRepository logRepository;
    private final MetricsSnapshotRepository metricsRepository;

    @GetMapping("/logs/{systemId}")
    public ResponseEntity<List<LogEntry>> getRecentLogs(
            @PathVariable UUID systemId,
            @RequestParam(defaultValue = "100") int limit) {
        
        List<LogEntry> logs = logRepository.findBySystemIdOrderByTimestampDesc(systemId, PageRequest.of(0, limit));
        // Reverse so that they are in ascending order (older first, newer last) for clean rendering
        Collections.reverse(logs);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/metrics/{systemId}")
    public ResponseEntity<List<MetricsSnapshot>> getRecentMetrics(
            @PathVariable UUID systemId,
            @RequestParam(defaultValue = "60") int limit) {
        
        List<MetricsSnapshot> metrics = metricsRepository.findBySystemIdOrderByTimestampDesc(systemId, PageRequest.of(0, limit));
        // Reverse so they render in ascending time order on charts
        Collections.reverse(metrics);
        return ResponseEntity.ok(metrics);
    }
}
