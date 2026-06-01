package com.simulator.repository;

import com.simulator.model.LogEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {
    List<LogEntry> findBySystemIdOrderByTimestampDesc(UUID systemId, Pageable pageable);

    @Query("SELECT l FROM LogEntry l WHERE l.systemId = :systemId AND l.timestamp BETWEEN :start AND :end ORDER BY l.timestamp ASC")
    List<LogEntry> findBySystemIdAndTimestampBetween(@Param("systemId") UUID systemId, @Param("start") Instant start, @Param("end") Instant end);
}
