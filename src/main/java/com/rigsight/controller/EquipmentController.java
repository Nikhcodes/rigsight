package com.rigsight.controller;

import com.rigsight.domain.dto.EquipmentDto;
import com.rigsight.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment", description = "Manage industrial assets (PUMP, PIPELINE, TANK)")
public class EquipmentController {

    private final EquipmentService equipmentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create equipment", description = "Register a new industrial asset. ADMIN only.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Equipment created"),
        @ApiResponse(responseCode = "400", description = "Validation failed"),
        @ApiResponse(responseCode = "403", description = "Insufficient role")
    })
    public ResponseEntity<EquipmentDto.Response> create(
            @Valid @RequestBody EquipmentDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR', 'ENGINEER', 'ADMIN')")
    @Operation(summary = "List all equipment", description = "Returns all registered assets with current status.")
    public ResponseEntity<List<EquipmentDto.Response>> findAll() {
        return ResponseEntity.ok(equipmentService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ENGINEER', 'ADMIN')")
    @Operation(summary = "Get equipment by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Found"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<EquipmentDto.Response> findById(
            @Parameter(description = "Equipment ID") @PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.findById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update equipment", description = "Partial update – only provided fields are changed. ADMIN only.")
    public ResponseEntity<EquipmentDto.Response> update(
            @Parameter(description = "Equipment ID") @PathVariable Long id,
            @Valid @RequestBody EquipmentDto.UpdateRequest request) {
        return ResponseEntity.ok(equipmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete equipment", description = "Removes asset and all associated readings and alerts. ADMIN only.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Deleted"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Equipment ID") @PathVariable Long id) {
        equipmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
