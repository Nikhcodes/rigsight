package com.rigsight.service;

import com.rigsight.domain.dto.AlertResponse;
import com.rigsight.domain.entity.Alert;
import com.rigsight.domain.enums.AlertSeverity;
import com.rigsight.domain.enums.AlertType;
import com.rigsight.exception.BadRequestException;
import com.rigsight.exception.ResourceNotFoundException;
import com.rigsight.repository.AlertRepository;
import com.rigsight.repository.EquipmentRepository;
import com.rigsight.service.mapper.AlertMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertService – query and resolution")
class AlertServiceTest {

    @Mock AlertRepository     alertRepository;
    @Mock EquipmentRepository equipmentRepository;
    @Mock AlertMapper         alertMapper;

    @InjectMocks AlertService alertService;

    private Alert unresolvedAlert;

    @BeforeEach
    void setUp() {
        unresolvedAlert = Alert.builder()
                .id(10L)
                .equipmentId(1L)
                .type(AlertType.TEMPERATURE)
                .severity(AlertSeverity.HIGH)
                .message("Temperature exceeded")
                .resolved(false)
                .build();
    }

    @Test
    @DisplayName("findAllUnresolved() returns mapped list")
    void findAllUnresolvedReturnsList() {
        when(alertRepository.findByResolvedFalseOrderByTimestampDesc(any(Pageable.class)))
                .thenReturn(List.of(unresolvedAlert));

        AlertResponse mockResponse = new AlertResponse(
                10L, 1L, AlertType.TEMPERATURE, AlertSeverity.HIGH,
                "Temperature exceeded", null, false, null, null);
        when(alertMapper.toResponse(unresolvedAlert)).thenReturn(mockResponse);

        List<AlertResponse> result = alertService.findAllUnresolved(50);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().type()).isEqualTo(AlertType.TEMPERATURE);
    }

    @Test
    @DisplayName("findByEquipment() throws when equipment does not exist")
    void findByEquipmentThrowsForUnknownEquipment() {
        when(equipmentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> alertService.findByEquipment(99L, 50))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("resolve() sets resolved=true and captures username")
    void resolveSetsResolvedFields() {
        when(alertRepository.findById(10L)).thenReturn(Optional.of(unresolvedAlert));
        when(alertRepository.save(any())).thenReturn(unresolvedAlert);
        when(alertMapper.toResponse(any())).thenReturn(mock(AlertResponse.class));

        alertService.resolve(10L, "engineer.jane");

        assertThat(unresolvedAlert.isResolved()).isTrue();
        assertThat(unresolvedAlert.getResolvedBy()).isEqualTo("engineer.jane");
        assertThat(unresolvedAlert.getResolvedAt()).isNotNull();
    }

    @Test
    @DisplayName("resolve() throws BadRequestException when alert already resolved")
    void resolveThrowsWhenAlreadyResolved() {
        unresolvedAlert.setResolved(true);
        when(alertRepository.findById(10L)).thenReturn(Optional.of(unresolvedAlert));

        assertThatThrownBy(() -> alertService.resolve(10L, "engineer.jane"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already resolved");
    }

    @Test
    @DisplayName("resolve() throws ResourceNotFoundException for unknown alert id")
    void resolveThrowsForUnknownId() {
        when(alertRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertService.resolve(999L, "engineer.jane"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
