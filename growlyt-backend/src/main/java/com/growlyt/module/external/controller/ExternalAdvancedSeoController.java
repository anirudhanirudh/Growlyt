package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.ExternalAdvancedSeoDto;
import com.growlyt.module.external.service.ExternalAdvancedSeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * REST Controller for External Site Advanced SEO (BE-349).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites/{siteId}/seo")
@RequiredArgsConstructor
@Tag(name = "External Advanced SEO", description = "Advanced SEO features for external sites")
public class ExternalAdvancedSeoController {

    private final ExternalAdvancedSeoService advancedSeoService;

    // ==================== Health History ====================

    @GetMapping("/health-history")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get SEO health history",
            description = "Get historical SEO health scores for an external site")
    public ResponseEntity<ExternalAdvancedSeoDto.HealthHistoryResponse> getHealthHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        return ResponseEntity.ok(advancedSeoService.getHealthHistory(organizationId, siteId, start, end));
    }

    // ==================== GSC Integration ====================

    @GetMapping("/gsc/properties")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get GSC properties",
            description = "Get available Google Search Console properties and OAuth URL")
    public ResponseEntity<ExternalAdvancedSeoDto.GscPropertiesResponse> getGscProperties(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(advancedSeoService.initiateGscConnection(organizationId, siteId));
    }

    @PostMapping("/gsc/connect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Connect GSC",
            description = "Complete Google Search Console OAuth connection")
    public ResponseEntity<ExternalAdvancedSeoDto.GscConnectionResponse> connectGsc(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalAdvancedSeoDto.GscConnectRequest request) {

        return ResponseEntity.ok(advancedSeoService.connectGsc(organizationId, siteId, request));
    }

    @GetMapping("/gsc/connection")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get GSC connection",
            description = "Get Google Search Console connection status")
    public ResponseEntity<ExternalAdvancedSeoDto.GscConnectionResponse> getGscConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(advancedSeoService.getGscConnection(organizationId, siteId));
    }

    @DeleteMapping("/gsc/disconnect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Disconnect GSC",
            description = "Disconnect Google Search Console from external site")
    public ResponseEntity<Void> disconnectGsc(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        advancedSeoService.disconnectGsc(organizationId, siteId);
        return ResponseEntity.noContent().build();
    }

    // ==================== GA4 Integration ====================

    @PostMapping("/ga4/connect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Connect GA4",
            description = "Connect Google Analytics 4 to external site")
    public ResponseEntity<ExternalAdvancedSeoDto.Ga4ConnectionResponse> connectGa4(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalAdvancedSeoDto.Ga4ConnectRequest request) {

        return ResponseEntity.ok(advancedSeoService.connectGa4(organizationId, siteId, request));
    }

    @GetMapping("/ga4/traffic")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get GA4 traffic",
            description = "Get Google Analytics 4 traffic data for external site")
    public ResponseEntity<ExternalAdvancedSeoDto.Ga4TrafficResponse> getGa4Traffic(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        return ResponseEntity.ok(advancedSeoService.getGa4Traffic(organizationId, siteId, start, end));
    }

    @DeleteMapping("/ga4/disconnect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Disconnect GA4",
            description = "Disconnect Google Analytics 4 from external site")
    public ResponseEntity<Void> disconnectGa4(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        advancedSeoService.disconnectGa4(organizationId, siteId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Index Status ====================

    @GetMapping("/index-status")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get index status",
            description = "Get Google index status for external site pages")
    public ResponseEntity<ExternalAdvancedSeoDto.IndexStatusResponse> getIndexStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(advancedSeoService.getIndexStatus(organizationId, siteId));
    }

    @PostMapping("/request-indexing")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Request indexing",
            description = "Request Google to index URLs for external site")
    public ResponseEntity<ExternalAdvancedSeoDto.RequestIndexingResponse> requestIndexing(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalAdvancedSeoDto.RequestIndexingRequest request) {

        return ResponseEntity.ok(advancedSeoService.requestIndexing(organizationId, siteId, request));
    }

    // ==================== Core Web Vitals ====================

    @GetMapping("/core-web-vitals")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get Core Web Vitals",
            description = "Get Core Web Vitals metrics for external site")
    public ResponseEntity<ExternalAdvancedSeoDto.CoreWebVitalsResponse> getCoreWebVitals(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) String url) {

        return ResponseEntity.ok(advancedSeoService.getCoreWebVitals(organizationId, siteId, url));
    }
}
