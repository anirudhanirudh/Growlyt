package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.DistributionDashboardDto;
import com.growlyt.module.distribution.service.DistributionDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Distribution Dashboard.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution")
@RequiredArgsConstructor
@Tag(name = "Distribution Dashboard", description = "Unified distribution dashboard and metrics")
public class DistributionDashboardController {

    private final DistributionDashboardService dashboardService;

    @GetMapping("/dashboard")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get distribution dashboard", description = "Get unified dashboard with all distribution metrics")
    public ResponseEntity<DistributionDashboardDto.DashboardResponse> getDashboard(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(dashboardService.getDashboard(organizationId));
    }
}
