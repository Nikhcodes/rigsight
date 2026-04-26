package com.rigsight.service.mapper;

import com.rigsight.domain.dto.SensorReadingResponse;
import com.rigsight.domain.entity.SensorReading;
import org.springframework.stereotype.Component;

@Component
public class SensorReadingMapper {

    public SensorReadingResponse toResponse(SensorReading r) {
        return new SensorReadingResponse(
                r.getId(),
                r.getEquipmentId(),
                r.getTimestamp(),
                r.getTemperature(),
                r.getPressure(),
                r.getFlowRate()
        );
    }
}
