package com.rigsight.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
    name = "sensor_reading",
    indexes = {
        @Index(name = "idx_reading_equipment_ts",
               columnList = "equipment_id, timestamp DESC")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @CreationTimestamp
    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private Double temperature;

    @Column(nullable = false)
    private Double pressure;

    @Column(name = "flow_rate", nullable = false)
    private Double flowRate;
}
