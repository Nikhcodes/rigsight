package com.rigsight.repository;

import com.rigsight.domain.entity.SensorReading;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    List<SensorReading> findByEquipmentIdOrderByTimestampDesc(Long equipmentId, Pageable pageable);

    Optional<SensorReading> findTopByEquipmentIdOrderByTimestampDesc(Long equipmentId);

    @Query("SELECT COUNT(r) FROM SensorReading r WHERE r.timestamp >= :since")
    long countSince(@Param("since") Instant since);
}
