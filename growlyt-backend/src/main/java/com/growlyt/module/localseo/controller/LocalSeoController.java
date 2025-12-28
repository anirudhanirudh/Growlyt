package com.growlyt.module.localseo.controller;

import com.growlyt.module.localseo.dto.LocalSeoDashboardResponse;
import com.growlyt.module.localseo.service.LocalSeoDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for Local SEO dashboard and overview.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/local-seo")
@RequiredArgsConstructor
@Tag(name = "Local SEO", description = "Local SEO management APIs")
public class LocalSeoController {

    private final LocalSeoDashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get Local SEO dashboard", description = "Returns an overview of all local SEO metrics")
    public ResponseEntity<LocalSeoDashboardResponse> getDashboard(
            @PathVariable("orgId") UUID organizationId) {
        LocalSeoDashboardResponse response = dashboardService.getDashboard(organizationId);
        return ResponseEntity.ok(response);
    }
}
