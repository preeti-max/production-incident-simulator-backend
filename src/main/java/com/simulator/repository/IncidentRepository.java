package com.simulator.repository;

import com.simulator.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    List<Incident> findByStatus(String status);
    List<Incident> findBySystemIdOrderByStartTimeDesc(UUID systemId);
    Optional<Incident> findFirstBySystemIdAndStatus(UUID systemId, String status);
}
