package com.rigsight.repository;

import com.rigsight.domain.entity.Alert;
import com.rigsight.domain.enums.AlertType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByResolvedFalseOrderByTimestampDesc(Pageable pageable);

    List<Alert> findByEquipmentIdOrderByTimestampDesc(Long equipmentId, Pageable pageable);

    List<Alert> findByEquipmentIdAndResolvedFalseOrderByTimestampDesc(Long equipmentId);

    long countByResolvedFalse();

    @Query("""
        SELECT COUNT(a) FROM Alert a
        WHERE a.equipmentId = :equipmentId
          AND a.type = :type
          AND a.resolved = false
        """)
    long countUnresolvedByEquipmentAndType(
            @Param("equipmentId") Long equipmentId,
            @Param("type") AlertType type);

    @Query("""
        SELECT COUNT(a) FROM Alert a
        WHERE a.equipmentId = :equipmentId
          AND a.resolved = false
        """)
    long countUnresolvedByEquipment(@Param("equipmentId") Long equipmentId);
}
