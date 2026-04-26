package com.rigsight.service;

import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.entity.SensorReading;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.repository.SensorReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

/**
 * Generates simulated sensor telemetry for all non-offline equipment.
 *
 * Value ranges (realistic industrial approximations):
 *
 *   PUMP     – temperature: 60–130°C  pressure: 15–90 bar  flow: 10–50 m³/h
 *   PIPELINE – temperature: 30–110°C  pressure: 20–85 bar  flow: 20–70 m³/h
 *   TANK     – temperature: 20–95°C   pressure: 5–55 bar   flow: 5–40 m³/h
 *
 * Gaussian noise (σ=3%) is applied to each value to simulate real sensor variance.
 * An occasional spike (5% probability per metric) pushes values above threshold
 * to exercise the AlertEngine.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryScheduler {

    private final EquipmentRepository    equipmentRepository;
    private final SensorReadingRepository readingRepository;
    private final AlertEngine            alertEngine;

    // ThreadLocalRandom is fine here; we don't need crypto-strength randomness
    private final Random random = new Random();

    @Scheduled(fixedDelayString = "${rigsight.scheduler.interval-ms:7000}")
    public void generateReadings() {
        List<Equipment> activeEquipment =
                equipmentRepository.findByStatusNot(EquipmentStatus.OFFLINE);

        if (activeEquipment.isEmpty()) {
            log.debug("Scheduler: no active equipment found, skipping cycle");
            return;
        }

        log.debug("Scheduler: generating readings for {} equipment", activeEquipment.size());

        for (Equipment equipment : activeEquipment) {
            processEquipment(equipment);
        }
    }

    /**
     * Each equipment gets its own transaction so a failure on one
     * does not roll back the entire batch.
     */
    @Transactional
    public void processEquipment(Equipment equipment) {
        try {
            SensorReading reading = buildReading(equipment);
            SensorReading saved   = readingRepository.save(reading);
            alertEngine.evaluate(equipment, saved);
        } catch (Exception ex) {
            log.error("Telemetry error for equipment id={}: {}", equipment.getId(), ex.getMessage(), ex);
        }
    }

    // ── Value generation ─────────────────────────────────────────────

    private SensorReading buildReading(Equipment equipment) {
        double[] ranges = rangesFor(equipment);
        // ranges: [tempMin, tempMax, pressMin, pressMax, flowMin, flowMax]

        double temp     = simulateValue(ranges[0], ranges[1]);
        double pressure = simulateValue(ranges[2], ranges[3]);
        double flow     = simulateValue(ranges[4], ranges[5]);

        return SensorReading.builder()
                .equipmentId(equipment.getId())
                .temperature(round(temp))
                .pressure(round(pressure))
                .flowRate(round(flow))
                .build();
    }

    private double[] rangesFor(Equipment equipment) {
        return switch (equipment.getType()) {
            case PUMP     -> new double[]{ 60, 130,  15, 90,  10, 50 };
            case PIPELINE -> new double[]{ 30, 110,  20, 85,  20, 70 };
            case TANK     -> new double[]{ 20,  95,   5, 55,   5, 40 };
        };
    }

    /**
     * Generates a value uniformly distributed in [min, max],
     * with Gaussian noise (σ = 3% of range) and a 5% spike chance
     * that pushes the value 20–40% above max to trigger threshold breaches.
     */
    private double simulateValue(double min, double max) {
        double range    = max - min;
        double baseVal  = min + random.nextDouble() * range;
        double noise    = random.nextGaussian() * (range * 0.03);
        double value    = baseVal + noise;

        // Occasional spike to exercise the alert engine
        if (random.nextDouble() < 0.05) {
            value = max * (1.0 + 0.20 + random.nextDouble() * 0.20);
        }

        return Math.max(min * 0.5, value);   // clamp to a sensible floor
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
