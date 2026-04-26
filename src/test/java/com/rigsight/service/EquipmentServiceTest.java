package com.rigsight.service;

import com.rigsight.domain.dto.EquipmentDto;
import com.rigsight.domain.entity.Equipment;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.domain.enums.EquipmentType;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.service.mapper.EquipmentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EquipmentService – CRUD operations")
class EquipmentServiceTest {

    @Mock EquipmentRepository equipmentRepository;
    @Mock EquipmentMapper     equipmentMapper;

    @InjectMocks EquipmentService equipmentService;

    private Equipment sampleEquipment;
    private EquipmentDto.Response sampleResponse;

    @BeforeEach
    void setUp() {
        sampleEquipment = Equipment.builder()
                .id(1L)
                .name("Pump Alpha-7")
                .type(EquipmentType.PUMP)
                .location("Block 12A")
                .status(EquipmentStatus.ACTIVE)
                .build();

        sampleResponse = new EquipmentDto.Response(
                1L, "Pump Alpha-7", EquipmentType.PUMP,
                "Block 12A", EquipmentStatus.ACTIVE, null, null);
    }

    @Test
    @DisplayName("create() persists equipment and returns response DTO")
    void createPersistsAndReturns() {
        EquipmentDto.CreateRequest request = new EquipmentDto.CreateRequest(
                "Pump Alpha-7", EquipmentType.PUMP, "Block 12A");

        when(equipmentRepository.save(any(Equipment.class))).thenReturn(sampleEquipment);
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        EquipmentDto.Response result = equipmentService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Pump Alpha-7");
        assertThat(result.status()).isEqualTo(EquipmentStatus.ACTIVE);
        verify(equipmentRepository).save(any(Equipment.class));
    }

    @Test
    @DisplayName("create() strips whitespace from name and location")
    void createStripsWhitespace() {
        EquipmentDto.CreateRequest request = new EquipmentDto.CreateRequest(
                "  Pump Alpha-7  ", EquipmentType.PUMP, "  Block 12A  ");

        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> {
            Equipment saved = inv.getArgument(0);
            assertThat(saved.getName()).isEqualTo("Pump Alpha-7");
            assertThat(saved.getLocation()).isEqualTo("Block 12A");
            return sampleEquipment;
        });
        when(equipmentMapper.toResponse(any())).thenReturn(sampleResponse);

        equipmentService.create(request);
    }

    @Test
    @DisplayName("findAll() returns mapped list of all equipment")
    void findAllReturnsMappedList() {
        when(equipmentRepository.findAll()).thenReturn(List.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        List<EquipmentDto.Response> result = equipmentService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Pump Alpha-7");
    }

    @Test
    @DisplayName("findById() throws ResourceNotFoundException for unknown id")
    void findByIdThrowsForUnknownId() {
        when(equipmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipmentService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("findById() returns response DTO for known id")
    void findByIdReturnsForKnownId() {
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        EquipmentDto.Response result = equipmentService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("update() only modifies non-null fields")
    void updateOnlyModifiesProvidedFields() {
        EquipmentDto.UpdateRequest request = new EquipmentDto.UpdateRequest(
                null, "New Location", null);

        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentRepository.save(any())).thenReturn(sampleEquipment);
        when(equipmentMapper.toResponse(any())).thenReturn(sampleResponse);

        equipmentService.update(1L, request);

        assertThat(sampleEquipment.getName()).isEqualTo("Pump Alpha-7");     // unchanged
        assertThat(sampleEquipment.getLocation()).isEqualTo("New Location"); // updated
    }

    @Test
    @DisplayName("delete() calls repository deleteById for existing equipment")
    void deleteCallsRepository() {
        when(equipmentRepository.existsById(1L)).thenReturn(true);

        equipmentService.delete(1L);

        verify(equipmentRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete() throws ResourceNotFoundException for unknown id")
    void deleteThrowsForUnknownId() {
        when(equipmentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> equipmentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(equipmentRepository, never()).deleteById(any());
    }
}
