package com.simulator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "systems")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulatedSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SystemStatus status = SystemStatus.HEALTHY;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column
    private String activeFailureType = "NONE";

    @Column
    private Integer failureDurationSeconds;

    @Column
    private Instant failureStartTime;

    public enum SystemStatus {
        HEALTHY,
        DEGRADED,
        UNAVAILABLE
    }
}
