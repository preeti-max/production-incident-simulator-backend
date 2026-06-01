package com.simulator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "system_id", nullable = false)
    private UUID systemId;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private String level; // INFO, WARN, ERROR

    @Column(nullable = false, length = 1000)
    private String message;
}
