package com.rigsight.service;

import com.rigsight.domain.dto.EquipmentDto;
import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.service.mapper.EquipmentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper     equipmentMapper;

    @Transactional
    public EquipmentDto.Response create(EquipmentDto.CreateRequest request) {
        Equipment equipment = Equipment.builder()
                .name(request.name().strip())
                .type(request.type())
                .location(request.location().strip())
                .status(EquipmentStatus.ACTIVE)
                .build();

        Equipment saved = equipmentRepository.save(equipment);
        log.info("Equipment created: id={} name='{}' type={}", saved.getId(), saved.getName(), saved.getType());
        return equipmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipmentDto.Response> findAll() {
        return equipmentRepository.findAll()
                .stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentDto.Response findById(Long id) {
        return equipmentRepository.findById(id)
                .map(equipmentMapper::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.equipment(id));
    }

    @Transactional
    public EquipmentDto.Response update(Long id, EquipmentDto.UpdateRequest request) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.equipment(id));

        if (StringUtils.hasText(request.name())) {
            equipment.setName(request.name().strip());
        }
        if (StringUtils.hasText(request.location())) {
            equipment.setLocation(request.location().strip());
        }
        if (request.status() != null) {
            equipment.setStatus(request.status());
        }

        Equipment saved = equipmentRepository.save(equipment);
        log.info("Equipment updated: id={} status={}", saved.getId(), saved.getStatus());
        return equipmentMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!equipmentRepository.existsById(id)) {
            throw ResourceNotFoundException.equipment(id);
        }
        equipmentRepository.deleteById(id);
        log.info("Equipment deleted: id={}", id);
    }

    // ── Internal use by AlertEngine ───────────────────────────────────

    @Transactional
    public void updateStatus(Long equipmentId, EquipmentStatus newStatus) {
        equipmentRepository.findById(equipmentId).ifPresent(eq -> {
            // Only escalate severity, never auto-downgrade during active monitoring
            if (shouldEscalate(eq.getStatus(), newStatus)) {
                eq.setStatus(newStatus);
                equipmentRepository.save(eq);
                log.info("Equipment status escalated: id={} {} → {}", eq.getId(), eq.getStatus(), newStatus);
            }
        });
    }

    private boolean shouldEscalate(EquipmentStatus current, EquipmentStatus next) {
        int currentOrdinal = statusWeight(current);
        int nextOrdinal    = statusWeight(next);
        return nextOrdinal > currentOrdinal;
    }

    private int statusWeight(EquipmentStatus status) {
        return switch (status) {
            case ACTIVE   -> 0;
            case WARNING  -> 1;
            case CRITICAL -> 2;
            case OFFLINE  -> -1;  // OFFLINE is manual, not an escalation target
        };
    }
}
