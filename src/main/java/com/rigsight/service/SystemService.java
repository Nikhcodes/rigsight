package com.rigsight.service;

import com.rigsight.domain.dto.SystemSummaryResponse;
import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.repository.AlertRepository;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.repository.SensorReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemService {

    private final EquipmentRepository    equipmentRepository;
    private final AlertRepository        alertRepository;
    private final SensorReadingRepository readingRepository;

    @Transactional(readOnly = true)
    public SystemSummaryResponse getSummary() {
        List<Equipment> all = equipmentRepository.findAll();

        long active   = countByStatus(all, EquipmentStatus.ACTIVE);
        long warning  = countByStatus(all, EquipmentStatus.WARNING);
        long critical = countByStatus(all, EquipmentStatus.CRITICAL);
        long offline  = countByStatus(all, EquipmentStatus.OFFLINE);

        long unresolvedAlerts = alertRepository.countByResolvedFalse();
        long readingsLast24h  = readingRepository.countSince(
                Instant.now().minus(24, ChronoUnit.HOURS));

        List<SystemSummaryResponse.EquipmentStatusSummary> summaries = all.stream()
                .map(eq -> new SystemSummaryResponse.EquipmentStatusSummary(
                        eq.getId(),
                        eq.getName(),
                        eq.getType(),
                        eq.getStatus(),
                        alertRepository.countUnresolvedByEquipment(eq.getId())
                ))
                .toList();

        return new SystemSummaryResponse(
                all.size(),
                active,
                warning,
                critical,
                offline,
                unresolvedAlerts,
                readingsLast24h,
                summaries
        );
    }

    private long countByStatus(List<Equipment> all, EquipmentStatus status) {
        return all.stream().filter(e -> e.getStatus() == status).count();
    }
}
