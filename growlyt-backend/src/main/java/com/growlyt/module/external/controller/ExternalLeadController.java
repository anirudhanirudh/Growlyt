package com.growlyt.module.external.controller;

import com.growlyt.module.external.entity.ExternalLead;
import com.growlyt.module.external.service.ExternalLeadIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for External Site Lead Management Integration (BE-350).
 * Enables full lead management capabilities for external sites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites/{siteId}/leads")
@RequiredArgsConstructor
@Tag(name = "External Lead Management", description = "Lead management for external sites")
public class ExternalLeadController {

    private final ExternalLeadIntegrationService leadIntegrationService;

    // ==================== Form Submission ====================

    @PostMapping("/submit")
    @Operation(summary = "Submit form",
            description = "Process external form submission with full lead management")
    public ResponseEntity<ExternalLeadResponse> submitForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody FormSubmissionRequest request) {

        ExternalLead lead = leadIntegrationService.processFormSubmission(
                organizationId,
                request.getFormId(),
                request.getFormData(),
                request.getSourceUrl(),
                request.getUtmParams()
        );

        return ResponseEntity.ok(mapToResponse(lead));
    }

    // ==================== Lead Management ====================

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get leads",
            description = "Get external leads for a site with optional filtering")
    public ResponseEntity<Page<ExternalLeadResponse>> getLeads(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) String status,
            Pageable pageable) {

        Page<ExternalLead> leads = leadIntegrationService.getExternalLeads(
                organizationId, siteId, status, pageable);

        return ResponseEntity.ok(leads.map(this::mapToResponse));
    }

    @GetMapping("/{leadId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get lead",
            description = "Get a specific external lead by ID")
    public ResponseEntity<ExternalLeadResponse> getLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID leadId) {

        ExternalLead lead = leadIntegrationService.getExternalLead(organizationId, leadId);
        return ResponseEntity.ok(mapToResponse(lead));
    }

    @PatchMapping("/{leadId}/status")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Update lead status",
            description = "Update the status of an external lead")
    public ResponseEntity<ExternalLeadResponse> updateLeadStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID leadId,
            @Valid @RequestBody UpdateLeadStatusRequest request) {

        ExternalLead lead = leadIntegrationService.updateLeadStatus(
                organizationId, leadId, request.getStatus());
        return ResponseEntity.ok(mapToResponse(lead));
    }

    // ==================== Lead Sync ====================

    @PostMapping("/{leadId}/sync")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Sync to main leads",
            description = "Sync an external lead to the main leads database")
    public ResponseEntity<ExternalLeadResponse> syncToMainLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID leadId) {

        ExternalLead lead = leadIntegrationService.syncToMainLead(organizationId, leadId);
        return ResponseEntity.ok(mapToResponse(lead));
    }

    // ==================== Statistics ====================

    @GetMapping("/stats")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get lead statistics",
            description = "Get lead statistics for an external site")
    public ResponseEntity<ExternalLeadIntegrationService.LeadStats> getLeadStats(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(leadIntegrationService.getLeadStats(organizationId, siteId));
    }

    // ==================== DTOs ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FormSubmissionRequest {
        @NotNull
        private UUID formId;
        @NotNull
        private Map<String, Object> formData;
        private String sourceUrl;
        private Map<String, String> utmParams;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateLeadStatusRequest {
        @NotBlank
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExternalLeadResponse {
        private UUID id;
        private UUID organizationId;
        private UUID externalSiteId;
        private UUID embedFormId;
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private String company;
        private String sourceUrl;
        private String sourcePage;
        private String utmSource;
        private String utmMedium;
        private String utmCampaign;
        private Map<String, Object> formData;
        private String status;
        private Integer score;
        private Boolean syncedToMainLeads;
        private UUID mainLeadId;
    }

    // ==================== Helper Methods ====================

    private ExternalLeadResponse mapToResponse(ExternalLead lead) {
        return ExternalLeadResponse.builder()
                .id(lead.getId())
                .organizationId(lead.getOrganizationId())
                .externalSiteId(lead.getExternalSiteId())
                .embedFormId(lead.getEmbedFormId())
                .email(lead.getEmail())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .phone(lead.getPhone())
                .company(lead.getCompany())
                .sourceUrl(lead.getSourceUrl())
                .sourcePage(lead.getSourcePage())
                .utmSource(lead.getUtmSource())
                .utmMedium(lead.getUtmMedium())
                .utmCampaign(lead.getUtmCampaign())
                .formData(lead.getFormData())
                .status(lead.getStatus())
                .score(lead.getScore())
                .syncedToMainLeads(lead.getSyncedToMainLeads())
                .mainLeadId(lead.getMainLeadId())
                .build();
    }
}
