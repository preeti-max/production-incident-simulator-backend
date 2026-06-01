package com.simulator.repository;

import com.simulator.model.SimulatedSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SimulatedSystemRepository extends JpaRepository<SimulatedSystem, UUID> {
    boolean existsByName(String name);
}
