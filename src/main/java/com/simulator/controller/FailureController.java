package com.simulator.controller;

import com.simulator.model.SimulatedSystem;
import com.simulator.service.FailureSimulationEngine;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/simulate")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FailureController {

    private final FailureSimulationEngine failureEngine;

    @PostMapping("/failure")
    public ResponseEntity<SimulatedSystem> injectFailure(@RequestBody FailureInjectionRequest request) {
        if (request.getSystemId() == null || request.getFailureType() == null) {
            return ResponseEntity.badRequest().build();
        }
        int duration = request.getDurationSeconds() != null ? request.getDurationSeconds() : 60;
        SimulatedSystem system = failureEngine.injectFailure(request.getSystemId(), request.getFailureType(), duration);
        return ResponseEntity.ok(system);
    }

    @PostMapping("/resolve/{systemId}")
    public ResponseEntity<SimulatedSystem> resolveFailure(@PathVariable UUID systemId) {
        SimulatedSystem system = failureEngine.resolveFailure(systemId);
        return ResponseEntity.ok(system);
    }

    @Data
    public static class FailureInjectionRequest {
        private UUID systemId;
        private String failureType;
        private Integer durationSeconds;
    }
}
