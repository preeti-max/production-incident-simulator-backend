package com.simulator.controller;

import com.simulator.model.Incident;
import com.simulator.repository.IncidentRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IncidentController {

    private final IncidentRepository incidentRepository;

    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(incidentRepository.findByStatus(status));
        }
        return ResponseEntity.ok(incidentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getIncidentById(@PathVariable UUID id) {
        return incidentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/rca")
    public ResponseEntity<RcaResponse> getIncidentRca(@PathVariable UUID id) {
        return incidentRepository.findById(id)
                .map(incident -> ResponseEntity.ok(new RcaResponse(incident.getProbableCause())))
                .orElse(ResponseEntity.notFound().build());
    }

    @Data
    @RequiredArgsConstructor
    public static class RcaResponse {
        private final String probableCause;
    }
}
