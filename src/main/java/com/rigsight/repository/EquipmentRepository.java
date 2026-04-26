package com.rigsight.repository;

import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.enums.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByStatus(EquipmentStatus status);

    List<Equipment> findByStatusNot(EquipmentStatus status);
}
