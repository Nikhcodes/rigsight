package com.rigsight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rigsight.domain.dto.EquipmentDto;
import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.domain.enums.EquipmentType;
import com.rigsight.service.EquipmentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipmentController.class)
@DisplayName("EquipmentController – security and HTTP contract")
class EquipmentControllerTest {

    @Autowired MockMvc     mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean EquipmentService equipmentService;

    private static final EquipmentDto.Response SAMPLE_RESPONSE = new EquipmentDto.Response(
            1L, "Pump Alpha-7", EquipmentType.PUMP,
            "Block 12A", EquipmentStatus.ACTIVE, null, null);

    // ── GET /api/equipment ────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "OPERATOR")
    @DisplayName("GET /api/equipment – OPERATOR receives 200 with list")
    void operatorCanListEquipment() throws Exception {
        when(equipmentService.findAll()).thenReturn(List.of(SAMPLE_RESPONSE));

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Pump Alpha-7"))
                .andExpect(jsonPath("$[0].type").value("PUMP"));
    }

    @Test
    @DisplayName("GET /api/equipment – unauthenticated receives 401")
    void unauthenticatedCannotListEquipment() throws Exception {
        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isUnauthorized());
    }

    // ── POST /api/equipment ───────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/equipment – ADMIN creates equipment, receives 201")
    void adminCanCreateEquipment() throws Exception {
        EquipmentDto.CreateRequest request = new EquipmentDto.CreateRequest(
                "Pump Alpha-7", EquipmentType.PUMP, "Block 12A");

        when(equipmentService.create(any())).thenReturn(SAMPLE_RESPONSE);

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    @DisplayName("POST /api/equipment – OPERATOR receives 403")
    void operatorCannotCreateEquipment() throws Exception {
        EquipmentDto.CreateRequest request = new EquipmentDto.CreateRequest(
                "Pump Alpha-7", EquipmentType.PUMP, "Block 12A");

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENGINEER")
    @DisplayName("POST /api/equipment – ENGINEER receives 403")
    void engineerCannotCreateEquipment() throws Exception {
        EquipmentDto.CreateRequest request = new EquipmentDto.CreateRequest(
                "Pump Alpha-7", EquipmentType.PUMP, "Block 12A");

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ── Validation ────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/equipment – blank name returns 400 with error detail")
    void blankNameReturns400() throws Exception {
        String body = """
            { "name": "", "type": "PUMP", "location": "Block 12A" }
            """;

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/equipment – missing type returns 400")
    void missingTypeReturns400() throws Exception {
        String body = """
            { "name": "Pump X", "location": "Block 12A" }
            """;

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // ── DELETE ────────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /api/equipment/{id} – ADMIN receives 204")
    void adminCanDeleteEquipment() throws Exception {
        mockMvc.perform(delete("/api/equipment/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    @DisplayName("DELETE /api/equipment/{id} – OPERATOR receives 403")
    void operatorCannotDeleteEquipment() throws Exception {
        mockMvc.perform(delete("/api/equipment/1").with(csrf()))
                .andExpect(status().isForbidden());
    }
}
