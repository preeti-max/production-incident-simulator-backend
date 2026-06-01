package com.simulator.service;

import com.simulator.event.IncidentStateEvent;
import com.simulator.event.MetricsGeneratedEvent;
import com.simulator.model.Incident;
import com.simulator.model.MetricsSnapshot;
import com.simulator.model.SimulatedSystem;
import com.simulator.model.SimulatedSystem.SystemStatus;
import com.simulator.repository.IncidentRepository;
import com.simulator.repository.SimulatedSystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentDetectionService {

    private final IncidentRepository incidentRepository;
    private final SimulatedSystemRepository systemRepository;
    private final RCAEngineService rcaEngineService;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    @Transactional
    public void onMetricsGenerated(MetricsGeneratedEvent event) {
        MetricsSnapshot metrics = event.getMetricsSnapshot();
        SimulatedSystem system = systemRepository.findById(metrics.getSystemId())
                .orElse(null);

        if (system == null) {
            return;
        }

        boolean isFailing = !"NONE".equals(system.getActiveFailureType()) 
                || system.getStatus() != SystemStatus.HEALTHY
                || metrics.getErrorRate() > 15.0 
                || metrics.getLatencyMs() > 1500;

        Optional<Incident> openIncidentOpt = incidentRepository.findFirstBySystemIdAndStatus(system.getId(), "OPEN");

        if (isFailing) {
            if (openIncidentOpt.isEmpty()) {
                // Open a new incident!
                String severity = determineSeverity(system.getActiveFailureType());
                Instant startTime = Instant.now();

                log.info("Incident detected on system {}. Triggering automated root cause analysis...", system.getName());
                
                // Let the telemetry write before analysis by waiting slightly or running analysis
                String probableCause = rcaEngineService.analyzeRootCause(system.getId(), startTime);

                Incident incident = Incident.builder()
                        .systemId(system.getId())
                        .severity(severity)
                        .status("OPEN")
                        .probableCause(probableCause)
                        .startTime(startTime)
                        .build();

                incidentRepository.save(incident);
                eventPublisher.publishEvent(new IncidentStateEvent(this, incident, "CREATED"));
            } else {
                // Periodically update the RCA details with more accumulated logs
                Incident incident = openIncidentOpt.get();
                if (incident.getProbableCause() == null || incident.getProbableCause().contains("Generic Telemetry Anomaly")) {
                    String updatedCause = rcaEngineService.analyzeRootCause(system.getId(), incident.getStartTime());
                    incident.setProbableCause(updatedCause);
                    incidentRepository.save(incident);
                }
            }
        } else {
            // Metrics are healthy. Check if we need to resolve an open incident
            if (openIncidentOpt.isPresent()) {
                Incident incident = openIncidentOpt.get();
                log.info("System {} returned to healthy parameters. Resolving active incident.", system.getName());
                
                incident.setStatus("RESOLVED");
                incident.setEndTime(Instant.now());
                incidentRepository.save(incident);

                // Reset system status to healthy
                system.setStatus(SystemStatus.HEALTHY);
                systemRepository.save(system);

                eventPublisher.publishEvent(new IncidentStateEvent(this, incident, "RESOLVED"));
            }
        }
    }

    private String determineSeverity(String failureType) {
        if ("SERVICE_CRASH".equals(failureType)) {
            return "CRITICAL";
        }
        if ("MEMORY_SPIKE".equals(failureType) || "DB_LATENCY".equals(failureType)) {
            return "HIGH";
        }
        if ("API_TIMEOUT".equals(failureType)) {
            return "MEDIUM";
        }
        return "LOW";
    }
}
