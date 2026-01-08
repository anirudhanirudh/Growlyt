package com.growlyt.module.external.controller;

import com.growlyt.module.external.service.ExternalFeatureParityService;
import com.growlyt.module.external.service.ExternalFeatureParityService.*;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for External Site Feature Parity Integration (BE-351 to BE-355).
 * Provides competitor analysis, CRO, local SEO, reporting, and social distribution
 * features for external sites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites/{siteId}")
@RequiredArgsConstructor
@Tag(name = "External Feature Parity", description = "Feature parity integration for external sites")
public class ExternalFeatureParityController {

    private final ExternalFeatureParityService featureParityService;

    // ==================== BE-351: Competitor Analysis ====================

    @GetMapping("/competitors/analysis")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get competitor analysis",
            description = "Get competitor analysis for external site")
    public ResponseEntity<CompetitorAnalysisResponse> getCompetitorAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getCompetitorAnalysis(organizationId, siteId));
    }

    @PostMapping("/competitors")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Add competitor",
            description = "Add a competitor to track for external site")
    public ResponseEntity<CompetitorResponse> addCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody AddCompetitorRequest request) {

        return ResponseEntity.ok(featureParityService.addCompetitor(
                organizationId, siteId, request.getDomain()));
    }

    @GetMapping("/competitors/content-gaps")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get content gaps",
            description = "Get content gaps vs competitors for external site")
    public ResponseEntity<ContentGapsResponse> getContentGaps(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getContentGaps(organizationId, siteId));
    }

    // ==================== BE-352: CRO Integration ====================

    @GetMapping("/cro/recommendations")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get CRO recommendations",
            description = "Get conversion rate optimization recommendations for external site")
    public ResponseEntity<CroRecommendationsResponse> getCroRecommendations(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getCroRecommendations(organizationId, siteId));
    }

    @GetMapping("/cro/form-analytics")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get form analytics",
            description = "Get form analytics for external site")
    public ResponseEntity<FormAnalyticsResponse> getFormAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getFormAnalytics(organizationId, siteId));
    }

    @GetMapping("/cro/tracking-script")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get tracking script",
            description = "Generate tracking script for external site")
    public ResponseEntity<TrackingScriptResponse> getTrackingScript(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        String script = featureParityService.generateTrackingScript(siteId);
        return ResponseEntity.ok(new TrackingScriptResponse(siteId, script));
    }

    // ==================== BE-353: Local SEO ====================

    @PostMapping("/local-seo/gbp")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Link GBP profile",
            description = "Link Google Business Profile to external site")
    public ResponseEntity<GbpLinkResponse> linkGbpProfile(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody LinkGbpRequest request) {

        return ResponseEntity.ok(featureParityService.linkGbpProfile(
                organizationId, siteId, request.getGbpProfileId()));
    }

    @GetMapping("/local-seo/status")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get local SEO status",
            description = "Get local SEO status for external site")
    public ResponseEntity<LocalSeoStatusResponse> getLocalSeoStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getLocalSeoStatus(organizationId, siteId));
    }

    @GetMapping("/local-seo/citations")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get citations",
            description = "Get local citations for external site")
    public ResponseEntity<CitationsResponse> getCitations(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getCitations(organizationId, siteId));
    }

    // ==================== BE-354: Reporting Integration ====================

    @GetMapping("/dashboard")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get dashboard",
            description = "Get dashboard data for external site")
    public ResponseEntity<DashboardResponse> getDashboard(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        return ResponseEntity.ok(featureParityService.getExternalSiteDashboard(
                organizationId, siteId, start, end));
    }

    @PostMapping("/goals")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Create goal",
            description = "Create a goal for external site")
    public ResponseEntity<GoalResponse> createGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CreateGoalRequestDto request) {

        CreateGoalRequest goalRequest = new CreateGoalRequest(
                request.getName(),
                request.getType(),
                request.getTargetValue()
        );
        return ResponseEntity.ok(featureParityService.createGoal(organizationId, siteId, goalRequest));
    }

    @GetMapping("/insights")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get AI insights",
            description = "Get AI-generated insights for external site")
    public ResponseEntity<InsightsResponse> getInsights(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(featureParityService.getInsights(organizationId, siteId));
    }

    // ==================== BE-355: Social Distribution ====================

    @GetMapping("/social/analytics")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get social analytics",
            description = "Get social media analytics for external site content")
    public ResponseEntity<SocialAnalyticsResponse> getSocialAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        return ResponseEntity.ok(featureParityService.getSocialAnalytics(
                organizationId, siteId, start, end));
    }

    @PostMapping("/social/posts")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Create social post",
            description = "Create a social media post from external site content")
    public ResponseEntity<SocialPostResponse> createSocialPost(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CreateSocialPostRequestDto request) {

        CreateSocialPostRequest postRequest = new CreateSocialPostRequest(
                request.getExternalPageId(),
                request.getPlatform(),
                request.getContent(),
                request.getScheduledAt()
        );
        return ResponseEntity.ok(featureParityService.createSocialPost(
                organizationId, siteId, postRequest));
    }

    @PostMapping("/social/repurpose")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Repurpose content",
            description = "Repurpose external site content for social media")
    public ResponseEntity<RepurposeResponse> repurposeContent(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody RepurposeContentRequest request) {

        return ResponseEntity.ok(featureParityService.repurposeContent(
                organizationId, siteId, request.getExternalPageId(), request.getTargetPlatforms()));
    }

    // ==================== Request DTOs ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddCompetitorRequest {
        @NotBlank
        private String domain;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LinkGbpRequest {
        @NotNull
        private UUID gbpProfileId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateGoalRequestDto {
        @NotBlank
        private String name;
        @NotBlank
        private String type;
        @NotNull
        private BigDecimal targetValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSocialPostRequestDto {
        private UUID externalPageId;
        @NotBlank
        private String platform;
        @NotBlank
        private String content;
        private Instant scheduledAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepurposeContentRequest {
        @NotNull
        private UUID externalPageId;
        @NotNull
        private List<String> targetPlatforms;
    }

    // ==================== Response DTOs ====================

    public record TrackingScriptResponse(UUID siteId, String script) {}
}
