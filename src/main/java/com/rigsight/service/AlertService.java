package com.rigsight.service;

import com.rigsight.domain.dto.AlertResponse;
import com.rigsight.domain.entity.Alert;
import com.rigsight.exception.BadRequestException;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.AlertRepository;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.service.mapper.AlertMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertService {

    private static final int DEFAULT_PAGE_SIZE = 100;

    private final AlertRepository     alertRepository;
    private final EquipmentRepository equipmentRepository;
    private final AlertMapper         alertMapper;

    @Transactional(readOnly = true)
    public List<AlertResponse> findAllUnresolved(int limit) {
        Pageable pageable = PageRequest.of(0, Math.min(limit, DEFAULT_PAGE_SIZE));
        return alertRepository
                .findByResolvedFalseOrderByTimestampDesc(pageable)
                .stream()
                .map(alertMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> findByEquipment(Long equipmentId, int limit) {
        // Verify equipment exists before querying alerts
        if (!equipmentRepository.existsById(equipmentId)) {
            throw ResourceNotFoundException.equipment(equipmentId);
        }
        Pageable pageable = PageRequest.of(0, Math.min(limit, DEFAULT_PAGE_SIZE));
        return alertRepository
                .findByEquipmentIdOrderByTimestampDesc(equipmentId, pageable)
                .stream()
                .map(alertMapper::toResponse)
                .toList();
    }

    @Transactional
    public AlertResponse resolve(Long alertId, String resolvedByUsername) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> ResourceNotFoundException.alert(alertId));

        if (alert.isResolved()) {
            throw new BadRequestException("Alert " + alertId + " is already resolved");
        }

        alert.setResolved(true);
        alert.setResolvedAt(Instant.now());
        alert.setResolvedBy(resolvedByUsername);

        Alert saved = alertRepository.save(alert);
        log.info("Alert {} resolved by '{}'", alertId, resolvedByUsername);
        return alertMapper.toResponse(saved);
    }
}
