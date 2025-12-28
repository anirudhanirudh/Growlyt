package com.growlyt.module.cro.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.cro.dto.*;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for CRO (Conversion Rate Optimization) module.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/cro")
@RequiredArgsConstructor
@Tag(name = "CRO", description = "Conversion Rate Optimization APIs")
public class CroController {

    private final CroDashboardService dashboardService;
    private final ExperimentService experimentService;
    private final ExperimentEventService eventService;
    private final HeatmapService heatmapService;
    private final SessionRecordingService sessionService;
    private final PersonalizationService personalizationService;
    private final FormAnalyticsService formAnalyticsService;
    private final CroRecommendationService recommendationService;

    // ============================================
    // Dashboard
    // ============================================

    @GetMapping("/websites/{websiteId}/dashboard")
    @Operation(summary = "Get CRO dashboard", description = "Get comprehensive CRO dashboard data")
    public ResponseEntity<ApiResponse<CroDashboardResponse>> getDashboard(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {
        CroDashboardResponse dashboard = dashboardService.getDashboard(orgId, websiteId);
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    // ============================================
    // Experiments
    // ============================================

    @GetMapping("/experiments")
    @Operation(summary = "List experiments", description = "Get all experiments for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<ExperimentResponse>>> listExperiments(
            @PathVariable UUID orgId,
            @RequestParam(required = false) ExperimentStatus status,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<ExperimentResponse> experiments = experimentService.getExperiments(orgId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(experiments)));
    }

    @GetMapping("/experiments/{experimentId}")
    @Operation(summary = "Get experiment", description = "Get experiment details")
    public ResponseEntity<ApiResponse<ExperimentResponse>> getExperiment(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.getExperiment(orgId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(experiment));
    }

    @PostMapping("/experiments")
    @Operation(summary = "Create experiment", description = "Create a new A/B test experiment")
    public ResponseEntity<ApiResponse<ExperimentResponse>> createExperiment(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateExperimentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.createExperiment(orgId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(experiment, "Experiment created successfully"));
    }

    @PutMapping("/experiments/{experimentId}")
    @Operation(summary = "Update experiment", description = "Update experiment details")
    public ResponseEntity<ApiResponse<ExperimentResponse>> updateExperiment(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @Valid @RequestBody UpdateExperimentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.updateExperiment(orgId, experimentId, request);
        return ResponseEntity.ok(ApiResponse.success(experiment, "Experiment updated successfully"));
    }

    @PostMapping("/experiments/{experimentId}/start")
    @Operation(summary = "Start experiment", description = "Start running the experiment")
    public ResponseEntity<ApiResponse<ExperimentResponse>> startExperiment(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.startExperiment(orgId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(experiment, "Experiment started"));
    }

    @PostMapping("/experiments/{experimentId}/stop")
    @Operation(summary = "Stop experiment", description = "Pause the experiment")
    public ResponseEntity<ApiResponse<ExperimentResponse>> stopExperiment(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.stopExperiment(orgId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(experiment, "Experiment paused"));
    }

    @PostMapping("/experiments/{experimentId}/winner/{variantId}")
    @Operation(summary = "Declare winner", description = "Declare a variant as the winner")
    public ResponseEntity<ApiResponse<ExperimentResponse>> declareWinner(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @PathVariable UUID variantId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.declareWinner(orgId, experimentId, variantId);
        return ResponseEntity.ok(ApiResponse.success(experiment, "Winner declared"));
    }

    @DeleteMapping("/experiments/{experimentId}")
    @Operation(summary = "Delete experiment", description = "Delete an experiment")
    public ResponseEntity<ApiResponse<Void>> deleteExperiment(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        experimentService.deleteExperiment(orgId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(null, "Experiment deleted"));
    }

    @GetMapping("/experiments/{experimentId}/results")
    @Operation(summary = "Get experiment results", description = "Get statistical results for an experiment")
    public ResponseEntity<ApiResponse<List<ExperimentResultResponse>>> getExperimentResults(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ExperimentResultResponse> results = experimentService.getExperimentResults(orgId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PostMapping("/experiments/{experimentId}/variants")
    @Operation(summary = "Add variant", description = "Add a variant to an experiment")
    public ResponseEntity<ApiResponse<ExperimentResponse>> addVariant(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @Valid @RequestBody CreateVariantRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.addVariant(orgId, experimentId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(experiment, "Variant added"));
    }

    @PutMapping("/experiments/{experimentId}/variants/{variantId}")
    @Operation(summary = "Update variant", description = "Update a variant")
    public ResponseEntity<ApiResponse<ExperimentResponse>> updateVariant(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @PathVariable UUID variantId,
            @Valid @RequestBody CreateVariantRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExperimentResponse experiment = experimentService.updateVariant(orgId, experimentId, variantId, request);
        return ResponseEntity.ok(ApiResponse.success(experiment, "Variant updated"));
    }

    @DeleteMapping("/experiments/{experimentId}/variants/{variantId}")
    @Operation(summary = "Delete variant", description = "Delete a variant")
    public ResponseEntity<ApiResponse<Void>> deleteVariant(
            @PathVariable UUID orgId,
            @PathVariable UUID experimentId,
            @PathVariable UUID variantId,
            @AuthenticationPrincipal UserPrincipal principal) {
        experimentService.deleteVariant(orgId, experimentId, variantId);
        return ResponseEntity.ok(ApiResponse.success(null, "Variant deleted"));
    }

    // ============================================
    // Experiment Events (Tracking)
    // ============================================

    @PostMapping("/track/event")
    @Operation(summary = "Track event", description = "Track an experiment event")
    public ResponseEntity<ApiResponse<Void>> trackEvent(
            @PathVariable UUID orgId,
            @Valid @RequestBody TrackEventRequest request) {
        eventService.trackEvent(orgId, request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/track/events")
    @Operation(summary = "Batch track events", description = "Track multiple experiment events")
    public ResponseEntity<ApiResponse<Void>> batchTrackEvents(
            @PathVariable UUID orgId,
            @Valid @RequestBody List<TrackEventRequest> requests) {
        eventService.batchTrackEvents(orgId, requests);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/websites/{websiteId}/assignment")
    @Operation(summary = "Get variant assignment", description = "Get variant assignments for a visitor")
    public ResponseEntity<ApiResponse<List<VariantAssignmentResponse>>> getAssignments(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam String visitorId) {
        List<VariantAssignmentResponse> assignments = eventService.getActiveExperiments(websiteId, visitorId);
        return ResponseEntity.ok(ApiResponse.success(assignments));
    }

    // ============================================
    // Heatmaps
    // ============================================

    @GetMapping("/websites/{websiteId}/heatmaps")
    @Operation(summary = "Get heatmap", description = "Get heatmap data for a page")
    public ResponseEntity<ApiResponse<HeatmapResponse>> getHeatmap(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam String pageUrl,
            @RequestParam(defaultValue = "CLICK") HeatmapType type,
            @RequestParam(defaultValue = "DESKTOP") DeviceType device,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        HeatmapResponse heatmap = heatmapService.getHeatmap(websiteId, pageUrl, type, device, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(heatmap));
    }

    @GetMapping("/websites/{websiteId}/heatmaps/pages")
    @Operation(summary = "Get available pages", description = "Get pages with heatmap data")
    public ResponseEntity<ApiResponse<List<String>>> getHeatmapPages(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        List<String> pages = heatmapService.getAvailablePages(websiteId);
        return ResponseEntity.ok(ApiResponse.success(pages));
    }

    @PostMapping("/track/heatmap")
    @Operation(summary = "Track heatmap event", description = "Track a heatmap interaction event")
    public ResponseEntity<ApiResponse<Void>> trackHeatmapEvent(
            @PathVariable UUID orgId,
            @Valid @RequestBody TrackHeatmapEventRequest request) {
        heatmapService.trackEvent(orgId, request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/track/heatmaps")
    @Operation(summary = "Batch track heatmap events", description = "Track multiple heatmap events")
    public ResponseEntity<ApiResponse<Void>> batchTrackHeatmapEvents(
            @PathVariable UUID orgId,
            @Valid @RequestBody List<TrackHeatmapEventRequest> requests) {
        heatmapService.batchTrackEvents(orgId, requests);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Session Recordings
    // ============================================

    @GetMapping("/websites/{websiteId}/sessions")
    @Operation(summary = "List sessions", description = "Get session recordings")
    public ResponseEntity<ApiResponse<PagedResponse<SessionRecordingResponse>>> listSessions(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) Boolean converted,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer minFrustration,
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(required = false) Instant startDate,
            @RequestParam(required = false) Instant endDate,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<SessionRecordingResponse> sessions = sessionService.getRecordings(
                orgId, websiteId, converted, minDuration, minFrustration, deviceType, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(sessions)));
    }

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get session", description = "Get session recording details")
    public ResponseEntity<ApiResponse<SessionRecordingResponse>> getSession(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        SessionRecordingResponse session = sessionService.getRecording(orgId, sessionId);
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @GetMapping("/sessions/{sessionId}/events")
    @Operation(summary = "Get session events", description = "Get events for session playback")
    public ResponseEntity<ApiResponse<List<SessionEventResponse>>> getSessionEvents(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SessionEventResponse> events = sessionService.getRecordingEvents(orgId, sessionId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @PostMapping("/sessions/{sessionId}/star")
    @Operation(summary = "Toggle star", description = "Star or unstar a session")
    public ResponseEntity<ApiResponse<SessionRecordingResponse>> toggleSessionStar(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        SessionRecordingResponse session = sessionService.toggleStar(orgId, sessionId);
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @PostMapping("/sessions/{sessionId}/tags")
    @Operation(summary = "Add tag", description = "Add a tag to a session")
    public ResponseEntity<ApiResponse<SessionRecordingResponse>> addSessionTag(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @RequestParam String tag,
            @AuthenticationPrincipal UserPrincipal principal) {
        SessionRecordingResponse session = sessionService.addTag(orgId, sessionId, tag);
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @DeleteMapping("/sessions/{sessionId}/tags")
    @Operation(summary = "Remove tag", description = "Remove a tag from a session")
    public ResponseEntity<ApiResponse<SessionRecordingResponse>> removeSessionTag(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @RequestParam String tag,
            @AuthenticationPrincipal UserPrincipal principal) {
        SessionRecordingResponse session = sessionService.removeTag(orgId, sessionId, tag);
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Delete session", description = "Delete a session recording")
    public ResponseEntity<ApiResponse<Void>> deleteSession(
            @PathVariable UUID orgId,
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        sessionService.deleteRecording(orgId, sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Session deleted"));
    }

    // ============================================
    // Personalization
    // ============================================

    @GetMapping("/personalization/rules")
    @Operation(summary = "List rules", description = "Get personalization rules")
    public ResponseEntity<ApiResponse<PagedResponse<PersonalizationRuleResponse>>> listRules(
            @PathVariable UUID orgId,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<PersonalizationRuleResponse> rules = personalizationService.getRules(orgId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(rules)));
    }

    @GetMapping("/personalization/rules/{ruleId}")
    @Operation(summary = "Get rule", description = "Get personalization rule details")
    public ResponseEntity<ApiResponse<PersonalizationRuleResponse>> getRule(
            @PathVariable UUID orgId,
            @PathVariable UUID ruleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        PersonalizationRuleResponse rule = personalizationService.getRule(orgId, ruleId);
        return ResponseEntity.ok(ApiResponse.success(rule));
    }

    @PostMapping("/personalization/rules")
    @Operation(summary = "Create rule", description = "Create a personalization rule")
    public ResponseEntity<ApiResponse<PersonalizationRuleResponse>> createRule(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreatePersonalizationRuleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        PersonalizationRuleResponse rule = personalizationService.createRule(orgId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(rule, "Rule created successfully"));
    }

    @PutMapping("/personalization/rules/{ruleId}")
    @Operation(summary = "Update rule", description = "Update a personalization rule")
    public ResponseEntity<ApiResponse<PersonalizationRuleResponse>> updateRule(
            @PathVariable UUID orgId,
            @PathVariable UUID ruleId,
            @Valid @RequestBody CreatePersonalizationRuleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        PersonalizationRuleResponse rule = personalizationService.updateRule(orgId, ruleId, request);
        return ResponseEntity.ok(ApiResponse.success(rule, "Rule updated successfully"));
    }

    @PostMapping("/personalization/rules/{ruleId}/toggle")
    @Operation(summary = "Toggle rule", description = "Enable or disable a rule")
    public ResponseEntity<ApiResponse<PersonalizationRuleResponse>> toggleRule(
            @PathVariable UUID orgId,
            @PathVariable UUID ruleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        PersonalizationRuleResponse rule = personalizationService.toggleRule(orgId, ruleId);
        return ResponseEntity.ok(ApiResponse.success(rule));
    }

    @DeleteMapping("/personalization/rules/{ruleId}")
    @Operation(summary = "Delete rule", description = "Delete a personalization rule")
    public ResponseEntity<ApiResponse<Void>> deleteRule(
            @PathVariable UUID orgId,
            @PathVariable UUID ruleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        personalizationService.deleteRule(orgId, ruleId);
        return ResponseEntity.ok(ApiResponse.success(null, "Rule deleted"));
    }

    @PostMapping("/personalization/rules/reorder")
    @Operation(summary = "Reorder rules", description = "Reorder rules by priority")
    public ResponseEntity<ApiResponse<List<PersonalizationRuleResponse>>> reorderRules(
            @PathVariable UUID orgId,
            @RequestBody List<UUID> ruleIds,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<PersonalizationRuleResponse> rules = personalizationService.reorderRules(orgId, ruleIds);
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    @PostMapping("/websites/{websiteId}/personalization/evaluate")
    @Operation(summary = "Evaluate rules", description = "Evaluate rules for a visitor")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> evaluateRules(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam String pageUrl,
            @RequestBody Map<String, Object> visitorContext) {
        List<Map<String, Object>> changes = personalizationService.evaluateRules(websiteId, pageUrl, visitorContext);
        return ResponseEntity.ok(ApiResponse.success(changes));
    }

    // ============================================
    // Form Analytics
    // ============================================

    @GetMapping("/websites/{websiteId}/forms")
    @Operation(summary = "Get form analytics", description = "Get form analytics data")
    public ResponseEntity<ApiResponse<List<FormAnalyticsResponse>>> getFormAnalytics(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<FormAnalyticsResponse> analytics = formAnalyticsService.getFormAnalytics(websiteId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(analytics));
    }

    @GetMapping("/websites/{websiteId}/forms/{formId}")
    @Operation(summary = "Get form analytics", description = "Get analytics for a specific form")
    public ResponseEntity<ApiResponse<FormAnalyticsResponse>> getFormAnalytics(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @PathVariable String formId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        FormAnalyticsResponse analytics = formAnalyticsService.getFormAnalytics(websiteId, formId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(analytics));
    }

    @GetMapping("/websites/{websiteId}/forms/list")
    @Operation(summary = "Get available forms", description = "Get forms with analytics data")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableForms(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        List<String> forms = formAnalyticsService.getAvailableForms(websiteId);
        return ResponseEntity.ok(ApiResponse.success(forms));
    }

    @PostMapping("/track/form")
    @Operation(summary = "Track form event", description = "Track a form interaction event")
    public ResponseEntity<ApiResponse<Void>> trackFormEvent(
            @PathVariable UUID orgId,
            @Valid @RequestBody TrackFormEventRequest request) {
        formAnalyticsService.trackEvent(orgId, request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/track/forms")
    @Operation(summary = "Batch track form events", description = "Track multiple form events")
    public ResponseEntity<ApiResponse<Void>> batchTrackFormEvents(
            @PathVariable UUID orgId,
            @Valid @RequestBody List<TrackFormEventRequest> requests) {
        formAnalyticsService.batchTrackEvents(orgId, requests);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Recommendations
    // ============================================

    @GetMapping("/websites/{websiteId}/recommendations")
    @Operation(summary = "List recommendations", description = "Get CRO recommendations")
    public ResponseEntity<ApiResponse<PagedResponse<CroRecommendationResponse>>> listRecommendations(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) RecommendationStatus status,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<CroRecommendationResponse> recommendations = recommendationService.getRecommendations(
                orgId, websiteId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(recommendations)));
    }

    @GetMapping("/recommendations/{recommendationId}")
    @Operation(summary = "Get recommendation", description = "Get recommendation details")
    public ResponseEntity<ApiResponse<CroRecommendationResponse>> getRecommendation(
            @PathVariable UUID orgId,
            @PathVariable UUID recommendationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        CroRecommendationResponse recommendation = recommendationService.getRecommendation(orgId, recommendationId);
        return ResponseEntity.ok(ApiResponse.success(recommendation));
    }

    @PostMapping("/recommendations/{recommendationId}/test")
    @Operation(summary = "Start testing", description = "Start testing a recommendation")
    public ResponseEntity<ApiResponse<CroRecommendationResponse>> startTesting(
            @PathVariable UUID orgId,
            @PathVariable UUID recommendationId,
            @RequestParam UUID experimentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        CroRecommendationResponse recommendation = recommendationService.startTesting(orgId, recommendationId, experimentId);
        return ResponseEntity.ok(ApiResponse.success(recommendation));
    }

    @PostMapping("/recommendations/{recommendationId}/implement")
    @Operation(summary = "Mark implemented", description = "Mark recommendation as implemented")
    public ResponseEntity<ApiResponse<CroRecommendationResponse>> markImplemented(
            @PathVariable UUID orgId,
            @PathVariable UUID recommendationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        CroRecommendationResponse recommendation = recommendationService.markImplemented(
                orgId, recommendationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(recommendation));
    }

    @PostMapping("/recommendations/{recommendationId}/dismiss")
    @Operation(summary = "Dismiss recommendation", description = "Dismiss a recommendation")
    public ResponseEntity<ApiResponse<CroRecommendationResponse>> dismissRecommendation(
            @PathVariable UUID orgId,
            @PathVariable UUID recommendationId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal principal) {
        CroRecommendationResponse recommendation = recommendationService.dismissRecommendation(
                orgId, recommendationId, principal.getUserId(), reason);
        return ResponseEntity.ok(ApiResponse.success(recommendation));
    }

    @PostMapping("/websites/{websiteId}/recommendations/generate")
    @Operation(summary = "Generate recommendations", description = "Generate recommendations for a website")
    public ResponseEntity<ApiResponse<List<CroRecommendationResponse>>> generateRecommendations(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CroRecommendationResponse> recommendations = recommendationService.generateRecommendationsForWebsite(
                orgId, websiteId);
        return ResponseEntity.ok(ApiResponse.success(recommendations, "Recommendations generated"));
    }

    @GetMapping("/websites/{websiteId}/recommendations/stats")
    @Operation(summary = "Get recommendation stats", description = "Get recommendation statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRecommendationStats(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> stats = recommendationService.getRecommendationStats(websiteId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
