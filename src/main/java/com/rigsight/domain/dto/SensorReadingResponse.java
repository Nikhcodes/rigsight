package com.rigsight.domain.dto;

import com.rigsight.domain.enums.*;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

// ────────────────────────────────────────────────────────────────
// Sensor Reading
// ────────────────────────────────────────────────────────────────
public record SensorReadingResponse(
        Long id,
        Long equipmentId,
        Instant timestamp,
        Double temperature,
        Double pressure,
        Double flowRate
) {}
