package com.rigsight.service.mapper;

import com.rigsight.domain.dto.EquipmentDto;
import com.rigsight.domain.entity.Equipment;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

    public EquipmentDto.Response toResponse(Equipment e) {
        return new EquipmentDto.Response(
                e.getId(),
                e.getName(),
                e.getType(),
                e.getLocation(),
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
