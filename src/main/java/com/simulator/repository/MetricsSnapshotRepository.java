package com.simulator.repository;

import com.simulator.model.MetricsSnapshot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MetricsSnapshotRepository extends JpaRepository<MetricsSnapshot, Long> {
    List<MetricsSnapshot> findBySystemIdOrderByTimestampDesc(UUID systemId, Pageable pageable);

    @Query("SELECT m FROM MetricsSnapshot m WHERE m.systemId = :systemId AND m.timestamp >= :since ORDER BY m.timestamp ASC")
    List<MetricsSnapshot> findBySystemIdAndTimestampAfter(@Param("systemId") UUID systemId, @Param("since") Instant since);

    @Query("SELECT m FROM MetricsSnapshot m WHERE m.systemId = :systemId AND m.timestamp BETWEEN :start AND :end ORDER BY m.timestamp ASC")
    List<MetricsSnapshot> findBySystemIdAndTimestampBetween(@Param("systemId") UUID systemId, @Param("start") Instant start, @Param("end") Instant end);
}
