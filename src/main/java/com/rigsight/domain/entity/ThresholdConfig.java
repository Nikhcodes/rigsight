package com.rigsight.domain.entity;

import com.rigsight.domain.enums.EquipmentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "threshold_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThresholdConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "equipment_type", nullable = false, unique = true)
    private EquipmentType equipmentType;

    @Column(name = "max_temperature", nullable = false)
    private Double maxTemperature;

    @Column(name = "max_pressure", nullable = false)
    private Double maxPressure;

    @Column(name = "max_flow_rate", nullable = false)
    private Double maxFlowRate;
}
