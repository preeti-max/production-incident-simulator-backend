package com.simulator.service;

import com.simulator.model.SimulatedSystem;
import com.simulator.model.SimulatedSystem.SystemStatus;
import com.simulator.repository.SimulatedSystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FailureSimulationEngine {

    private final SimulatedSystemRepository systemRepository;

    @Transactional
    public SimulatedSystem injectFailure(UUID systemId, String failureType, int durationSeconds) {
        SimulatedSystem system = systemRepository.findById(systemId)
                .orElseThrow(() -> new IllegalArgumentException("System not found: " + systemId));

        log.info("Injecting failure {} into system {} for {} seconds", failureType, system.getName(), durationSeconds);
        
        system.setActiveFailureType(failureType);
        system.setFailureDurationSeconds(durationSeconds);
        system.setFailureStartTime(Instant.now());

        if ("SERVICE_CRASH".equals(failureType)) {
            system.setStatus(SystemStatus.UNAVAILABLE);
        } else {
            system.setStatus(SystemStatus.DEGRADED);
        }

        return systemRepository.save(system);
    }

    @Transactional
    public SimulatedSystem resolveFailure(UUID systemId) {
        SimulatedSystem system = systemRepository.findById(systemId)
                .orElseThrow(() -> new IllegalArgumentException("System not found: " + systemId));

        log.info("Resolving all failures for system {}", system.getName());
        
        system.setActiveFailureType("NONE");
        system.setFailureDurationSeconds(null);
        system.setFailureStartTime(null);
        system.setStatus(SystemStatus.HEALTHY);

        return systemRepository.save(system);
    }
}
