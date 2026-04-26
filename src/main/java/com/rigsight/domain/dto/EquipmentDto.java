package com.rigsight.domain.dto;

import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.domain.enums.EquipmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class EquipmentDto {

    // ── Request ──────────────────────────────────────────────────────────
    public record CreateRequest(
            @NotBlank(message = "Equipment name is required")
            @Size(max = 200, message = "Name must be 200 characters or fewer")
            String name,

            @NotNull(message = "Equipment type is required")
            EquipmentType type,

            @NotBlank(message = "Location is required")
            @Size(max = 300, message = "Location must be 300 characters or fewer")
            String location
    ) {}

    public record UpdateRequest(
            @Size(max = 200)
            String name,

            @Size(max = 300)
            String location,

            EquipmentStatus status
    ) {}

    // ── Response ─────────────────────────────────────────────────────────
    public record Response(
            Long id,
            String name,
            EquipmentType type,
            String location,
            EquipmentStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
