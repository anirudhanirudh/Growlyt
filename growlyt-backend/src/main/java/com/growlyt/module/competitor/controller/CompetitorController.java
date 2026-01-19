package com.growlyt.module.competitor.controller;

import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.service.*;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for competitor intelligence operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/competitors")
@RequiredArgsConstructor
@Tag(name = "Competitor Intelligence", description = "APIs for competitor tracking and analysis")
public class CompetitorController {

    private final CompetitorService competitorService;
    private final CompetitorAnalysisService analysisService;
    private final ContentGapService contentGapService;
    private final StrategyRecommendationService recommendationService;
    private final OvertakePlanService overtakePlanService;
    private final CompetitorAlertService alertService;
    private final MarketPositionService marketPositionService;
    private final UserService userService;

    // ==================== Competitor CRUD ====================

    @PostMapping
    @Operation(summary = "Add a new competitor", description = "Add a competitor to track for the organization")
    public ResponseEntity<CompetitorResponse> createCompetitor(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CompetitorRequest request) {

        CompetitorResponse competitor = competitorService.createCompetitor(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(competitor);
    }

    @GetMapping
    @Operation(summary = "List all competitors", description = "Get all competitors for the organization with optional filtering")
    public ResponseEntity<Page<CompetitorResponse>> listCompetitors(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) CompetitorStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<CompetitorResponse> competitors = competitorService.listCompetitors(
                organizationId, status, search, pageable);
        return ResponseEntity.ok(competitors);
    }

    @GetMapping("/{competitorId}")
    @Operation(summary = "Get competitor details", description = "Get detailed information about a specific competitor")
    public ResponseEntity<CompetitorResponse> getCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        CompetitorResponse competitor = competitorService.getCompetitor(organizationId, competitorId);
        return ResponseEntity.ok(competitor);
    }

    @PutMapping("/{competitorId}")
    @Operation(summary = "Update competitor", description = "Update competitor information")
    public ResponseEntity<CompetitorResponse> updateCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @Valid @RequestBody CompetitorRequest request) {

        CompetitorResponse competitor = competitorService.updateCompetitor(organizationId, competitorId, request);
        return ResponseEntity.ok(competitor);
    }

    @DeleteMapping("/{competitorId}")
    @Operation(summary = "Archive competitor", description = "Archive a competitor (soft delete)")
    public ResponseEntity<Void> archiveCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        competitorService.archiveCompetitor(organizationId, competitorId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{competitorId}/restore")
    @Operation(summary = "Restore competitor", description = "Restore an archived competitor")
    public ResponseEntity<CompetitorResponse> restoreCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        CompetitorResponse competitor = competitorService.restoreCompetitor(organizationId, competitorId);
        return ResponseEntity.ok(competitor);
    }

    @GetMapping("/limits")
    @Operation(summary = "Get competitor limits", description = "Get the organization's competitor tracking limits")
    public ResponseEntity<Map<String, Object>> getCompetitorLimits(
            @PathVariable UUID organizationId) {

        Map<String, Object> limits = competitorService.getCompetitorLimits(organizationId);
        return ResponseEntity.ok(limits);
    }

    // ==================== Competitor Analysis ====================

    @PostMapping("/{competitorId}/analyze")
    @Operation(summary = "Trigger competitor analysis", description = "Manually trigger analysis for a competitor")
    public ResponseEntity<Void> analyzeCompetitor(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        analysisService.analyzeCompetitor(organizationId, competitorId);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/analyze-all")
    @Operation(summary = "Analyze all competitors", description = "Trigger analysis for all active competitors")
    public ResponseEntity<Void> analyzeAllCompetitors(
            @PathVariable UUID organizationId) {

        analysisService.analyzeAllCompetitors(organizationId);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{competitorId}/metrics")
    @Operation(summary = "Get competitor metrics", description = "Get metrics history for a competitor")
    public ResponseEntity<Page<CompetitorMetricsResponse>> getCompetitorMetrics(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 30) Pageable pageable) {

        Page<CompetitorMetricsResponse> metrics = competitorService.getCompetitorMetrics(
                organizationId, competitorId, startDate, endDate, pageable);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/{competitorId}/content")
    @Operation(summary = "Get competitor content", description = "Get discovered content from a competitor")
    public ResponseEntity<Page<CompetitorContentResponse>> getCompetitorContent(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam(required = false) CompetitorContentType contentType,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<CompetitorContentResponse> content = competitorService.getCompetitorContent(
                organizationId, competitorId, contentType, pageable);
        return ResponseEntity.ok(content);
    }

    @GetMapping("/{competitorId}/keywords")
    @Operation(summary = "Get competitor keywords", description = "Get keyword rankings for a competitor")
    public ResponseEntity<Page<CompetitorKeywordResponse>> getCompetitorKeywords(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 50) Pageable pageable) {

        Page<CompetitorKeywordResponse> keywords = competitorService.getCompetitorKeywords(
                organizationId, competitorId, search, pageable);
        return ResponseEntity.ok(keywords);
    }

    @GetMapping("/{competitorId}/backlinks")
    @Operation(summary = "Get competitor backlinks", description = "Get backlinks for a competitor")
    public ResponseEntity<Page<CompetitorBacklinkResponse>> getCompetitorBacklinks(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam(required = false) Boolean dofollow,
            @PageableDefault(size = 50) Pageable pageable) {

        Page<CompetitorBacklinkResponse> backlinks = competitorService.getCompetitorBacklinks(
                organizationId, competitorId, dofollow, pageable);
        return ResponseEntity.ok(backlinks);
    }

    // ==================== Content Gaps ====================

    @GetMapping("/content-gaps")
    @Operation(summary = "Get content gaps", description = "Get content gaps across all competitors")
    public ResponseEntity<Page<ContentGapResponse>> getContentGaps(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) ContentGapStatus status,
            @RequestParam(required = false) Integer minOpportunityScore,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ContentGapResponse> gaps = contentGapService.getContentGaps(
                organizationId, status, minOpportunityScore, pageable);
        return ResponseEntity.ok(gaps);
    }

    @GetMapping("/content-gaps/top-opportunities")
    @Operation(summary = "Get top content opportunities", description = "Get the highest opportunity content gaps")
    public ResponseEntity<List<ContentGapResponse>> getTopContentOpportunities(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {

        List<ContentGapResponse> opportunities = contentGapService.getTopOpportunities(organizationId, limit);
        return ResponseEntity.ok(opportunities);
    }

    @PostMapping("/content-gaps/{gapId}/action")
    @Operation(summary = "Take action on content gap", description = "Mark a content gap as targeted, dismissed, or completed")
    public ResponseEntity<ContentGapResponse> updateContentGapAction(
            @PathVariable UUID organizationId,
            @PathVariable UUID gapId,
            @Valid @RequestBody ContentGapActionRequest request) {

        ContentGapResponse gap = contentGapService.updateGapAction(organizationId, gapId, request);
        return ResponseEntity.ok(gap);
    }

    @PostMapping("/content-gaps/refresh")
    @Operation(summary = "Refresh content gap analysis", description = "Re-analyze content gaps")
    public ResponseEntity<Void> refreshContentGaps(
            @PathVariable UUID organizationId) {

        contentGapService.analyzeContentGaps(organizationId);
        return ResponseEntity.accepted().build();
    }

    // ==================== Strategy Recommendations ====================

    @GetMapping("/recommendations")
    @Operation(summary = "Get strategy recommendations", description = "Get AI-generated strategy recommendations")
    public ResponseEntity<Page<StrategyRecommendationResponse>> getRecommendations(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) RecommendationType type,
            @RequestParam(required = false) RecommendationStatus status,
            @RequestParam(required = false) ImpactLevel impact,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<StrategyRecommendationResponse> recommendations = recommendationService.getRecommendations(
                organizationId, type, status, impact, pageable);
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/recommendations/high-impact")
    @Operation(summary = "Get high-impact recommendations", description = "Get top recommendations by impact")
    public ResponseEntity<List<StrategyRecommendationResponse>> getHighImpactRecommendations(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "5") int limit) {

        List<StrategyRecommendationResponse> recommendations =
                recommendationService.getHighImpactRecommendations(organizationId, limit);
        return ResponseEntity.ok(recommendations);
    }

    @PostMapping("/recommendations/{recommendationId}/action")
    @Operation(summary = "Take action on recommendation", description = "Update the status of a recommendation")
    public ResponseEntity<StrategyRecommendationResponse> updateRecommendationAction(
            @PathVariable UUID organizationId,
            @PathVariable UUID recommendationId,
            @Valid @RequestBody RecommendationActionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        StrategyRecommendationResponse recommendation = recommendationService.updateRecommendationAction(
                organizationId, recommendationId, request, user);
        return ResponseEntity.ok(recommendation);
    }

    @PostMapping("/recommendations/refresh")
    @Operation(summary = "Refresh recommendations", description = "Re-generate strategy recommendations")
    public ResponseEntity<Void> refreshRecommendations(
            @PathVariable UUID organizationId) {

        recommendationService.generateRecommendations(organizationId);
        return ResponseEntity.accepted().build();
    }

    // ==================== Overtake Plans ====================

    @PostMapping("/{competitorId}/overtake-plan")
    @Operation(summary = "Generate overtake plan", description = "Generate a strategic plan to overtake a competitor")
    public ResponseEntity<OvertakePlanResponse> generateOvertakePlan(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        OvertakePlanResponse plan = overtakePlanService.generateOvertakePlan(organizationId, competitorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }

    @GetMapping("/{competitorId}/overtake-plan")
    @Operation(summary = "Get overtake plan", description = "Get the current overtake plan for a competitor")
    public ResponseEntity<OvertakePlanResponse> getOvertakePlan(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        OvertakePlanResponse plan = overtakePlanService.getOvertakePlan(organizationId, competitorId);
        if (plan == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/overtake-plans/{planId}")
    @Operation(summary = "Get overtake plan by ID", description = "Get a specific overtake plan")
    public ResponseEntity<OvertakePlanResponse> getOvertakePlanById(
            @PathVariable UUID organizationId,
            @PathVariable UUID planId) {

        OvertakePlanResponse plan = overtakePlanService.getOvertakePlanById(organizationId, planId);
        return ResponseEntity.ok(plan);
    }

    @PostMapping("/overtake-plans/{planId}/activate")
    @Operation(summary = "Activate overtake plan", description = "Activate a draft overtake plan")
    public ResponseEntity<OvertakePlanResponse> activateOvertakePlan(
            @PathVariable UUID organizationId,
            @PathVariable UUID planId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        OvertakePlanResponse plan = overtakePlanService.activatePlan(organizationId, planId, user);
        return ResponseEntity.ok(plan);
    }

    @PostMapping("/overtake-plans/{planId}/pause")
    @Operation(summary = "Pause overtake plan", description = "Pause an active overtake plan")
    public ResponseEntity<OvertakePlanResponse> pauseOvertakePlan(
            @PathVariable UUID organizationId,
            @PathVariable UUID planId) {

        OvertakePlanResponse plan = overtakePlanService.pausePlan(organizationId, planId);
        return ResponseEntity.ok(plan);
    }

    @PostMapping("/overtake-plans/{planId}/progress")
    @Operation(summary = "Update plan progress", description = "Update the progress of an overtake plan")
    public ResponseEntity<OvertakePlanResponse> updateOvertakePlanProgress(
            @PathVariable UUID organizationId,
            @PathVariable UUID planId,
            @Valid @RequestBody OvertakePlanProgressRequest request) {

        OvertakePlanResponse plan = overtakePlanService.updateProgress(organizationId, planId, request);
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/overtake-plans/active")
    @Operation(summary = "Get active overtake plans", description = "Get all active overtake plans")
    public ResponseEntity<List<OvertakePlanResponse>> getActiveOvertakePlans(
            @PathVariable UUID organizationId) {

        List<OvertakePlanResponse> plans = overtakePlanService.getActivePlans(organizationId);
        return ResponseEntity.ok(plans);
    }

    // ==================== Alerts ====================

    @GetMapping("/alerts/config")
    @Operation(summary = "Get alert configurations", description = "Get alert configurations for the organization")
    public ResponseEntity<List<CompetitorAlertResponse>> getAlertConfigs(
            @PathVariable UUID organizationId) {

        List<CompetitorAlertResponse> alerts = alertService.getOrCreateDefaultAlerts(organizationId);
        return ResponseEntity.ok(alerts);
    }

    @PostMapping("/alerts/config")
    @Operation(summary = "Create alert configuration", description = "Create a new alert configuration")
    public ResponseEntity<CompetitorAlertResponse> createAlertConfig(
            @PathVariable UUID organizationId,
            @Valid @RequestBody AlertConfigRequest request) {

        CompetitorAlertResponse alert = alertService.createAlertConfig(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(alert);
    }

    @PutMapping("/alerts/config/{alertId}")
    @Operation(summary = "Update alert configuration", description = "Update an existing alert configuration")
    public ResponseEntity<CompetitorAlertResponse> updateAlertConfig(
            @PathVariable UUID organizationId,
            @PathVariable UUID alertId,
            @Valid @RequestBody AlertConfigRequest request) {

        CompetitorAlertResponse alert = alertService.updateAlertConfig(organizationId, alertId, request);
        return ResponseEntity.ok(alert);
    }

    @DeleteMapping("/alerts/config/{alertId}")
    @Operation(summary = "Delete alert configuration", description = "Delete an alert configuration")
    public ResponseEntity<Void> deleteAlertConfig(
            @PathVariable UUID organizationId,
            @PathVariable UUID alertId) {

        alertService.deleteAlertConfig(organizationId, alertId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/alerts/history")
    @Operation(summary = "Get alert history", description = "Get the alert history for the organization")
    public ResponseEntity<Page<AlertHistoryResponse>> getAlertHistory(
            @PathVariable UUID organizationId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<AlertHistoryResponse> history = alertService.getAlertHistory(organizationId, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/alerts/recent")
    @Operation(summary = "Get recent alerts", description = "Get recent alerts (last 7 days)")
    public ResponseEntity<List<AlertHistoryResponse>> getRecentAlerts(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {

        List<AlertHistoryResponse> alerts = alertService.getRecentAlerts(organizationId, limit);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/alerts/unread")
    @Operation(summary = "Get unread alerts", description = "Get unread alerts for the organization")
    public ResponseEntity<List<AlertHistoryResponse>> getUnreadAlerts(
            @PathVariable UUID organizationId) {

        List<AlertHistoryResponse> alerts = alertService.getUnreadAlerts(organizationId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/alerts/unread/count")
    @Operation(summary = "Count unread alerts", description = "Get the count of unread alerts")
    public ResponseEntity<Map<String, Long>> countUnreadAlerts(
            @PathVariable UUID organizationId) {

        long count = alertService.countUnreadAlerts(organizationId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/alerts/history/{alertHistoryId}/read")
    @Operation(summary = "Mark alert as read", description = "Mark a specific alert as read")
    public ResponseEntity<Void> markAlertAsRead(
            @PathVariable UUID organizationId,
            @PathVariable UUID alertHistoryId) {

        alertService.markAlertAsRead(organizationId, alertHistoryId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/alerts/history/read-all")
    @Operation(summary = "Mark all alerts as read", description = "Mark all alerts as read")
    public ResponseEntity<Void> markAllAlertsAsRead(
            @PathVariable UUID organizationId) {

        alertService.markAllAlertsAsRead(organizationId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Market Position ====================

    @GetMapping("/market-position")
    @Operation(summary = "Get market position", description = "Get current market position summary")
    public ResponseEntity<MarketPositionResponse> getCurrentMarketPosition(
            @PathVariable UUID organizationId) {

        MarketPositionResponse position = marketPositionService.getCurrentMarketPosition(organizationId);
        if (position == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(position);
    }

    @GetMapping("/market-position/history")
    @Operation(summary = "Get market position history", description = "Get historical market position data")
    public ResponseEntity<List<MarketPositionResponse>> getMarketPositionHistory(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<MarketPositionResponse> history = marketPositionService.getMarketPositionHistory(
                organizationId, startDate, endDate);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/compare/{competitorId}")
    @Operation(summary = "Compare with competitor", description = "Get comparison data for a specific competitor")
    public ResponseEntity<CompetitorComparisonResponse> getCompetitorComparison(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        CompetitorComparisonResponse comparison = marketPositionService.getCompetitorComparison(
                organizationId, competitorId);

        // If no comparison exists, create one on-the-fly
        if (comparison == null) {
            try {
                var snapshot = marketPositionService.calculateSingleCompetitorComparison(competitorId);
                comparison = marketPositionService.getCompetitorComparison(organizationId, competitorId);
            } catch (Exception e) {
                // Log but don't fail - return empty comparison data
                log.warn("Failed to create comparison for competitor {}: {}", competitorId, e.getMessage());
            }
        }

        if (comparison == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(comparison);
    }

    @GetMapping("/compare/{competitorId}/history")
    @Operation(summary = "Get comparison history", description = "Get historical comparison data for a competitor")
    public ResponseEntity<List<CompetitorComparisonResponse>> getComparisonHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<CompetitorComparisonResponse> history = marketPositionService.getComparisonHistory(
                organizationId, competitorId, startDate, endDate);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/compare")
    @Operation(summary = "Compare multiple competitors", description = "Get comparison data for multiple competitors")
    public ResponseEntity<List<CompetitorComparisonResponse>> compareMultipleCompetitors(
            @PathVariable UUID organizationId,
            @RequestBody List<UUID> competitorIds) {

        List<CompetitorComparisonResponse> comparisons = marketPositionService.compareCompetitors(
                organizationId, competitorIds);
        return ResponseEntity.ok(comparisons);
    }

    @PostMapping("/market-position/refresh")
    @Operation(summary = "Refresh market position", description = "Recalculate market position")
    public ResponseEntity<Void> refreshMarketPosition(
            @PathVariable UUID organizationId) {

        marketPositionService.calculateMarketPosition(organizationId);
        marketPositionService.calculateCompetitorComparisons(organizationId);
        return ResponseEntity.accepted().build();
    }

    // ==================== Dashboard Summary ====================

    @GetMapping("/dashboard")
    @Operation(summary = "Get competitor dashboard data", description = "Get summary data for the competitor dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData(
            @PathVariable UUID organizationId) {

        Map<String, Object> dashboard = competitorService.getDashboardData(organizationId);
        return ResponseEntity.ok(dashboard);
    }
}
