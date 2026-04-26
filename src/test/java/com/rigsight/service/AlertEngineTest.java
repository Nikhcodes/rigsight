package com.rigsight.service;

import com.rigsight.domain.entity.Alert;
import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.entity.SensorReading;
import com.rigsight.domain.entity.ThresholdConfig;
import com.rigsight.domain.enums.*;
import com.rigsight.repository.AlertRepository;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.repository.ThresholdConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertEngine – threshold evaluation")
class AlertEngineTest {

    @Mock ThresholdConfigRepository thresholdConfigRepository;
    @Mock AlertRepository           alertRepository;
    @Mock EquipmentRepository       equipmentRepository;

    @InjectMocks AlertEngine alertEngine;

    private Equipment pump;
    private ThresholdConfig config;

    @BeforeEach
    void setUp() {
        pump = Equipment.builder()
                .id(1L)
                .name("Pump Alpha-7")
                .type(EquipmentType.PUMP)
                .location("Block 12A")
                .status(EquipmentStatus.ACTIVE)
                .build();

        config = ThresholdConfig.builder()
                .equipmentType(EquipmentType.PUMP)
                .maxTemperature(120.0)
                .maxPressure(80.0)
                .maxFlowRate(45.0)
                .build();

        when(thresholdConfigRepository.findByEquipmentType(EquipmentType.PUMP))
                .thenReturn(Optional.of(config));

        when(equipmentRepository.findById(1L))
                .thenReturn(Optional.of(pump));
    }

    // ── No breach ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Reading within all thresholds – no alert created")
    void noAlertWhenWithinThresholds() {
        SensorReading reading = readingWith(100.0, 60.0, 30.0);
        when(alertRepository.countUnresolvedByEquipment(1L)).thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        verify(alertRepository, never()).save(any());
    }

    // ── Temperature breach ────────────────────────────────────────────

    @Test
    @DisplayName("Temperature breach → LOW severity alert when just above threshold")
    void temperatureLowSeverity() {
        SensorReading reading = readingWith(125.0, 60.0, 30.0); // 125 / 120 = 1.04 → LOW
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.TEMPERATURE))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        Alert saved = captureAlert();
        assertThat(saved.getType()).isEqualTo(AlertType.TEMPERATURE);
        assertThat(saved.getSeverity()).isEqualTo(AlertSeverity.LOW);
        assertThat(saved.isResolved()).isFalse();
    }

    @Test
    @DisplayName("Temperature breach → MEDIUM severity at 1.10× threshold")
    void temperatureMediumSeverity() {
        SensorReading reading = readingWith(133.0, 60.0, 30.0); // 133 / 120 = 1.108 → MEDIUM
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.TEMPERATURE))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        Alert saved = captureAlert();
        assertThat(saved.getSeverity()).isEqualTo(AlertSeverity.MEDIUM);
    }

    @Test
    @DisplayName("Temperature breach → HIGH severity at 1.25× threshold")
    void temperatureHighSeverity() {
        SensorReading reading = readingWith(155.0, 60.0, 30.0); // 155 / 120 = 1.29 → HIGH
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.TEMPERATURE))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        Alert saved = captureAlert();
        assertThat(saved.getSeverity()).isEqualTo(AlertSeverity.HIGH);
    }

    @Test
    @DisplayName("Equipment status set to CRITICAL on temperature breach")
    void equipmentStatusCriticalOnTemperatureBreach() {
        SensorReading reading = readingWith(155.0, 60.0, 30.0);
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.TEMPERATURE))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        verify(equipmentRepository).save(argThat(eq ->
                eq.getStatus() == EquipmentStatus.CRITICAL));
    }

    // ── Pressure breach ───────────────────────────────────────────────

    @Test
    @DisplayName("Pressure breach → WARNING status on equipment")
    void pressureBreachSetsWarningStatus() {
        SensorReading reading = readingWith(100.0, 90.0, 30.0);
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.PRESSURE))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        Alert saved = captureAlert();
        assertThat(saved.getType()).isEqualTo(AlertType.PRESSURE);
        verify(equipmentRepository).save(argThat(eq ->
                eq.getStatus() == EquipmentStatus.WARNING));
    }

    // ── Deduplication ─────────────────────────────────────────────────

    @Test
    @DisplayName("Duplicate alert suppressed when unresolved alert already exists")
    void duplicateAlertSuppressed() {
        SensorReading reading = readingWith(155.0, 60.0, 30.0);
        when(alertRepository.countUnresolvedByEquipmentAndType(1L, AlertType.TEMPERATURE))
                .thenReturn(1L);  // already one open alert

        alertEngine.evaluate(pump, reading);

        verify(alertRepository, never()).save(any());
    }

    // ── Multi-metric breach ───────────────────────────────────────────

    @Test
    @DisplayName("Temperature + pressure breach → two separate alerts")
    void multipleBreachesCreateSeparateAlerts() {
        SensorReading reading = readingWith(155.0, 90.0, 30.0);
        when(alertRepository.countUnresolvedByEquipmentAndType(eq(1L), any()))
                .thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        verify(alertRepository, times(2)).save(any(Alert.class));
    }

    // ── Status reset ──────────────────────────────────────────────────

    @Test
    @DisplayName("Status resets to ACTIVE when no breach and no unresolved alerts")
    void statusResetsToActiveWhenClean() {
        pump.setStatus(EquipmentStatus.WARNING);
        SensorReading reading = readingWith(100.0, 60.0, 30.0);
        when(alertRepository.countUnresolvedByEquipment(1L)).thenReturn(0L);

        alertEngine.evaluate(pump, reading);

        verify(equipmentRepository).save(argThat(eq ->
                eq.getStatus() == EquipmentStatus.ACTIVE));
    }

    @Test
    @DisplayName("Status NOT reset when unresolved alerts remain after clean reading")
    void statusNotResetWhenAlertsRemain() {
        pump.setStatus(EquipmentStatus.WARNING);
        SensorReading reading = readingWith(100.0, 60.0, 30.0);
        when(alertRepository.countUnresolvedByEquipment(1L)).thenReturn(2L);

        alertEngine.evaluate(pump, reading);

        verify(equipmentRepository, never()).save(any());
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private SensorReading readingWith(double temp, double pressure, double flow) {
        return SensorReading.builder()
                .id(99L)
                .equipmentId(1L)
                .temperature(temp)
                .pressure(pressure)
                .flowRate(flow)
                .build();
    }

    private Alert captureAlert() {
        ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(captor.capture());
        return captor.getValue();
    }
}
