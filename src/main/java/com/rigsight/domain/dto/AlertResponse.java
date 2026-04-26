package com.rigsight.domain.dto;

import com.rigsight.domain.enums.AlertSeverity;
import com.rigsight.domain.enums.AlertType;

import java.time.Instant;

public record AlertResponse(
        Long id,
        Long equipmentId,
        AlertType type,
        AlertSeverity severity,
        String message,
        Instant timestamp,
        boolean resolved,
        Instant resolvedAt,
        String resolvedBy
) {}
