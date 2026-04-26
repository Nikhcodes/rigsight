package com.rigsight.controller;

import com.rigsight.domain.dto.SystemSummaryResponse;
import com.rigsight.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
@Tag(name = "System", description = "Operational health overview – ADMIN only")
public class SystemController {

    private final SystemService systemService;

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "System summary",
        description = "Aggregated health snapshot: equipment status counts, unresolved alert count, readings volume, and per-asset breakdown."
    )
    @ApiResponse(responseCode = "200", description = "Summary returned")
    public ResponseEntity<SystemSummaryResponse> getSummary() {
        return ResponseEntity.ok(systemService.getSummary());
    }
}
