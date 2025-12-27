package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.service.LeadScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for lead scoring rules.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/scoring-rules")
@RequiredArgsConstructor
@Tag(name = "Scoring Rules", description = "Lead scoring rule management APIs")
public class ScoringRuleController {

    private final LeadScoringService scoringService;

    /**
     * List all scoring rules (including defaults).
     */
    @GetMapping
    @Operation(summary = "List scoring rules", description = "Get all scoring rules including defaults")
    public ResponseEntity<ApiResponse<List<LeadScoringRuleResponse>>> listRules(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<LeadScoringRuleResponse> rules = scoringService.getScoringRules(organizationId);
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * List organization-specific rules only.
     */
    @GetMapping("/custom")
    @Operation(summary = "List custom rules", description = "Get organization-specific scoring rules only")
    public ResponseEntity<ApiResponse<List<LeadScoringRuleResponse>>> listCustomRules(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<LeadScoringRuleResponse> rules = scoringService.getOrganizationRules(organizationId);
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Create a new scoring rule.
     */
    @PostMapping
    @Operation(summary = "Create rule", description = "Create a new scoring rule")
    public ResponseEntity<ApiResponse<LeadScoringRuleResponse>> createRule(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateScoringRuleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadScoringRuleResponse rule = scoringService.createRule(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(rule, "Scoring rule created successfully"));
    }

    /**
     * Update scoring rule.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update rule", description = "Update a scoring rule")
    public ResponseEntity<ApiResponse<LeadScoringRuleResponse>> updateRule(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateScoringRuleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadScoringRuleResponse rule = scoringService.updateRule(id, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(rule, "Scoring rule updated successfully"));
    }

    /**
     * Delete scoring rule.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete rule", description = "Delete a scoring rule")
    public ResponseEntity<ApiResponse<Void>> deleteRule(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        scoringService.deleteRule(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Scoring rule deleted successfully"));
    }

    /**
     * Toggle scoring rule active status.
     */
    @PostMapping("/{id}/toggle")
    @Operation(summary = "Toggle rule status", description = "Toggle scoring rule active/inactive status")
    public ResponseEntity<ApiResponse<LeadScoringRuleResponse>> toggleRule(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadScoringRuleResponse rule = scoringService.toggleRule(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(rule, "Rule status toggled"));
    }

    /**
     * Recalculate all lead scores.
     */
    @PostMapping("/recalculate")
    @Operation(summary = "Recalculate scores", description = "Recalculate scores for all leads using current rules")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> recalculateAllScores(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        int leadsUpdated = scoringService.recalculateAllScores(organizationId);
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Map.of("message", "Scores recalculated", "leadsUpdated", leadsUpdated),
                "Recalculated scores for " + leadsUpdated + " leads"
        ));
    }

    private void verifyOrganizationAccess(UserPrincipal principal, UUID organizationId) {
        if (!principal.getOrganizationId().equals(organizationId)) {
            throw new com.growlyt.common.exception.ForbiddenException("Access denied to this organization");
        }
    }
}
