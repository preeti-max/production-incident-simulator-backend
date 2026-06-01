package com.simulator.service;

import com.simulator.model.SimulatedSystem;
import com.simulator.model.SimulatedSystem.SystemStatus;
import com.simulator.repository.SimulatedSystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SystemService {

    private final SimulatedSystemRepository systemRepository;

    public List<SimulatedSystem> getAllSystems() {
        return systemRepository.findAll();
    }

    public SimulatedSystem getSystemById(UUID id) {
        return systemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("System not found with ID: " + id));
    }

    @Transactional
    public SimulatedSystem createSystem(String name) {
        if (systemRepository.existsByName(name)) {
            throw new IllegalArgumentException("System with name '" + name + "' already exists.");
        }
        SimulatedSystem system = SimulatedSystem.builder()
                .name(name)
                .status(SystemStatus.HEALTHY)
                .createdAt(Instant.now())
                .activeFailureType("NONE")
                .build();
        return systemRepository.save(system);
    }

    @Transactional
    public void deleteSystem(UUID id) {
        if (!systemRepository.existsById(id)) {
            throw new IllegalArgumentException("System not found with ID: " + id);
        }
        systemRepository.deleteById(id);
    }

    @Transactional
    public void updateSystemStatus(UUID id, SystemStatus status) {
        SimulatedSystem system = getSystemById(id);
        system.setStatus(status);
        systemRepository.save(system);
    }
}
