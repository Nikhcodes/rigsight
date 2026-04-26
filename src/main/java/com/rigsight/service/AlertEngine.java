package com.rigsight.service;

import com.rigsight.domain.entity.Alert;
import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.entity.SensorReading;
import com.rigsight.domain.entity.ThresholdConfig;
import com.rigsight.domain.enums.AlertSeverity;
import com.rigsight.domain.enums.AlertType;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.AlertRepository;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.repository.ThresholdConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Evaluates every incoming SensorReading against configured thresholds.
 *
 * Severity bands (applied to each metric independently):
 *   LOW    : threshold < value < threshold × 1.10
 *   MEDIUM : threshold × 1.10 ≤ value < threshold × 1.25
 *   HIGH   : value ≥ threshold × 1.25
 *
 * Deduplication: if an unresolved alert of the same type already exists
 * for this equipment, no new alert is created (avoids flooding).
 *
 * Status escalation (via EquipmentService):
 *   TEMPERATURE breach → CRITICAL
 *   PRESSURE breach    → WARNING (unless already CRITICAL)
 *   FLOW breach        → WARNING (unless already CRITICAL)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertEngine {

    private static final double MEDIUM_MULTIPLIER = 1.10;
    private static final double HIGH_MULTIPLIER   = 1.25;

    private final ThresholdConfigRepository thresholdConfigRepository;
    private final AlertRepository           alertRepository;
    private final EquipmentRepository       equipmentRepository;

    @Transactional
    public void evaluate(Equipment equipment, SensorReading reading) {
        ThresholdConfig config = thresholdConfigRepository
                .findByEquipmentType(equipment.getType())
                .orElseThrow(() -> ResourceNotFoundException
                        .thresholdConfig(equipment.getType().name()));

        boolean anyBreach = false;

        if (reading.getTemperature() > config.getMaxTemperature()) {
            anyBreach = true;
            createAlertIfNotDuplicate(
                    equipment.getId(),
                    AlertType.TEMPERATURE,
                    calculateSeverity(reading.getTemperature(), config.getMaxTemperature()),
                    String.format(
                        "Temperature %.1f°C exceeds threshold of %.1f°C on '%s'",
                        reading.getTemperature(), config.getMaxTemperature(), equipment.getName())
            );
            escalateStatus(equipment.getId(), EquipmentStatus.CRITICAL);
        }

        if (reading.getPressure() > config.getMaxPressure()) {
            anyBreach = true;
            createAlertIfNotDuplicate(
                    equipment.getId(),
                    AlertType.PRESSURE,
                    calculateSeverity(reading.getPressure(), config.getMaxPressure()),
                    String.format(
                        "Pressure %.1f bar exceeds threshold of %.1f bar on '%s'",
                        reading.getPressure(), config.getMaxPressure(), equipment.getName())
            );
            escalateStatus(equipment.getId(), EquipmentStatus.WARNING);
        }

        if (reading.getFlowRate() > config.getMaxFlowRate()) {
            anyBreach = true;
            createAlertIfNotDuplicate(
                    equipment.getId(),
                    AlertType.FLOW,
                    calculateSeverity(reading.getFlowRate(), config.getMaxFlowRate()),
                    String.format(
                        "Flow rate %.1f m³/h exceeds threshold of %.1f m³/h on '%s'",
                        reading.getFlowRate(), config.getMaxFlowRate(), equipment.getName())
            );
            escalateStatus(equipment.getId(), EquipmentStatus.WARNING);
        }

        if (!anyBreach) {
            // All values within limits – reset to ACTIVE only if no unresolved alerts remain
            long unresolvedCount = alertRepository.countUnresolvedByEquipment(equipment.getId());
            if (unresolvedCount == 0) {
                resetToActive(equipment.getId());
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    private AlertSeverity calculateSeverity(double value, double threshold) {
        if (value >= threshold * HIGH_MULTIPLIER)   return AlertSeverity.HIGH;
        if (value >= threshold * MEDIUM_MULTIPLIER) return AlertSeverity.MEDIUM;
        return AlertSeverity.LOW;
    }

    private void createAlertIfNotDuplicate(Long equipmentId,
                                           AlertType type,
                                           AlertSeverity severity,
                                           String message) {
        long existing = alertRepository.countUnresolvedByEquipmentAndType(equipmentId, type);
        if (existing > 0) {
            log.debug("Duplicate alert suppressed: equipmentId={} type={}", equipmentId, type);
            return;
        }

        Alert alert = Alert.builder()
                .equipmentId(equipmentId)
                .type(type)
                .severity(severity)
                .message(message)
                .resolved(false)
                .build();

        alertRepository.save(alert);
        log.warn("ALERT [{}][{}] – {}", severity, type, message);
    }

    private void escalateStatus(Long equipmentId, EquipmentStatus targetStatus) {
        equipmentRepository.findById(equipmentId).ifPresent(eq -> {
            if (statusWeight(targetStatus) > statusWeight(eq.getStatus())) {
                eq.setStatus(targetStatus);
                equipmentRepository.save(eq);
                log.info("Equipment {} status → {}", equipmentId, targetStatus);
            }
        });
    }

    private void resetToActive(Long equipmentId) {
        equipmentRepository.findById(equipmentId).ifPresent(eq -> {
            if (eq.getStatus() == EquipmentStatus.WARNING
                    || eq.getStatus() == EquipmentStatus.CRITICAL) {
                eq.setStatus(EquipmentStatus.ACTIVE);
                equipmentRepository.save(eq);
                log.info("Equipment {} all alerts resolved – status reset to ACTIVE", equipmentId);
            }
        });
    }

    private int statusWeight(EquipmentStatus s) {
        return switch (s) {
            case OFFLINE  -> -1;
            case ACTIVE   ->  0;
            case WARNING  ->  1;
            case CRITICAL ->  2;
        };
    }
}
