package com.rigsight.repository;

import com.rigsight.domain.entity.ThresholdConfig;
import com.rigsight.domain.enums.EquipmentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThresholdConfigRepository extends JpaRepository<ThresholdConfig, Long> {

    Optional<ThresholdConfig> findByEquipmentType(EquipmentType equipmentType);
}
