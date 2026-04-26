package com.rigsight.service.mapper;

import com.rigsight.domain.dto.AlertResponse;
import com.rigsight.domain.dto.SensorReadingResponse;
import com.rigsight.domain.entity.Alert;
import com.rigsight.domain.entity.SensorReading;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {

    public AlertResponse toResponse(Alert a) {
        return new AlertResponse(
                a.getId(),
                a.getEquipmentId(),
                a.getType(),
                a.getSeverity(),
                a.getMessage(),
                a.getTimestamp(),
                a.isResolved(),
                a.getResolvedAt(),
                a.getResolvedBy()
        );
    }
}
