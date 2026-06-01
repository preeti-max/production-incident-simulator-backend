package com.simulator.controller;

import com.simulator.model.SimulatedSystem;
import com.simulator.service.SystemService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/systems")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SystemController {

    private final SystemService systemService;

    @GetMapping
    public ResponseEntity<List<SimulatedSystem>> getAllSystems() {
        return ResponseEntity.ok(systemService.getAllSystems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimulatedSystem> getSystemById(@PathVariable UUID id) {
        return ResponseEntity.ok(systemService.getSystemById(id));
    }

    @PostMapping
    public ResponseEntity<SimulatedSystem> createSystem(@RequestBody CreateSystemRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(systemService.createSystem(request.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSystem(@PathVariable UUID id) {
        systemService.deleteSystem(id);
        return ResponseEntity.noContent().build();
    }

    @Data
    public static class CreateSystemRequest {
        private String name;
    }
}
