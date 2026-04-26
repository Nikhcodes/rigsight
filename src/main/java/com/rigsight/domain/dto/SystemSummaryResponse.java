package com.rigsight.domain.dto;

import com.rigsight.domain.enums.EquipmentStatus;
import com.rigsight.domain.enums.EquipmentType;

import java.util.List;

public record SystemSummaryResponse(
        int totalEquipment,
        long activeCount,
        long warningCount,
        long criticalCount,
        long offlineCount,
        long unresolvedAlerts,
        long totalReadingsLast24h,
        List<EquipmentStatusSummary> equipmentSummaries
) {
    public record EquipmentStatusSummary(
            Long id,
            String name,
            EquipmentType type,
            EquipmentStatus status,
            long unresolvedAlerts
    ) {}
}
