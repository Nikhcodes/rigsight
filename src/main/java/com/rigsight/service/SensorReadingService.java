package com.rigsight.service;

import com.rigsight.domain.dto.SensorReadingResponse;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.repository.SensorReadingRepository;
import com.rigsight.service.mapper.SensorReadingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SensorReadingService {

    private static final int MAX_PAGE_SIZE = 500;

    private final SensorReadingRepository readingRepository;
    private final EquipmentRepository     equipmentRepository;
    private final SensorReadingMapper     readingMapper;

    @Transactional(readOnly = true)
    public List<SensorReadingResponse> findByEquipment(Long equipmentId, int limit) {
        if (!equipmentRepository.existsById(equipmentId)) {
            throw ResourceNotFoundException.equipment(equipmentId);
        }
        Pageable pageable = PageRequest.of(0, Math.min(limit, MAX_PAGE_SIZE));
        return readingRepository
                .findByEquipmentIdOrderByTimestampDesc(equipmentId, pageable)
                .stream()
                .map(readingMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SensorReadingResponse findLatest(Long equipmentId) {
        if (!equipmentRepository.existsById(equipmentId)) {
            throw ResourceNotFoundException.equipment(equipmentId);
        }
        return readingRepository
                .findTopByEquipmentIdOrderByTimestampDesc(equipmentId)
                .map(readingMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No readings found for equipment id: " + equipmentId));
    }
}
