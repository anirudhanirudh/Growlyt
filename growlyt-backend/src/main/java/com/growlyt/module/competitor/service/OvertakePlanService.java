package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.BadRequestException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Service for competitor overtake plans.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OvertakePlanService {

    private final OvertakePlanRepository planRepository;
    private final CompetitorRepository competitorRepository;
    private final CompetitorMetricsRepository metricsRepository;
    private final CompetitorComparisonSnapshotRepository comparisonRepository;

    /**
     * Generate an overtake plan for a competitor.
     */
    @Transactional
    public OvertakePlanResponse generateOvertakePlan(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        // Get latest comparison snapshot
        CompetitorComparisonSnapshot comparison = comparisonRepository
                .findFirstByOrganizationIdAndCompetitorIdOrderBySnapshotDateDesc(organizationId, competitorId)
                .orElse(null);

        // Get competitor metrics
        CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitorId)
                .orElse(null);

        // Build current comparison data
        Map<String, Object> currentComparison = buildCurrentComparison(comparison, metrics);

        // Calculate targets and timeline
        Map<String, Object> targetMetrics = calculateTargetMetrics(currentComparison);
        int estimatedWeeks = calculateEstimatedTimeline(currentComparison);

        // Generate milestones
        List<Map<String, Object>> milestones = generateMilestones(currentComparison, targetMetrics, estimatedWeeks);

        // Generate action plan
        List<Map<String, Object>> actionPlan = generateActionPlan(currentComparison, estimatedWeeks);

        // Create the plan
        OvertakePlan plan = OvertakePlan.builder()
                .organization(competitor.getOrganization())
                .competitor(competitor)
                .title("Overtake " + competitor.getName())
                .description("Strategic plan to surpass " + competitor.getName() + " in organic search visibility")
                .currentComparison(currentComparison)
                .targetMetrics(targetMetrics)
                .estimatedTimelineWeeks(estimatedWeeks)
                .milestones(milestones)
                .actionPlan(actionPlan)
                .status(OvertakePlanStatus.DRAFT)
                .build();

        plan = planRepository.save(plan);
        log.info("Generated overtake plan for competitor: {}", competitorId);

        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Get overtake plan for a competitor.
     */
    @Transactional(readOnly = true)
    public OvertakePlanResponse getOvertakePlan(UUID organizationId, UUID competitorId) {
        OvertakePlan plan = planRepository.findFirstByCompetitorIdOrderByGeneratedAtDesc(competitorId)
                .orElse(null);

        if (plan == null || !plan.getOrganization().getId().equals(organizationId)) {
            return null;
        }

        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Get overtake plan by ID.
     */
    @Transactional(readOnly = true)
    public OvertakePlanResponse getOvertakePlanById(UUID organizationId, UUID planId) {
        OvertakePlan plan = planRepository.findByIdAndOrganizationId(planId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("OvertakePlan", planId));
        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Activate an overtake plan.
     */
    @Transactional
    public OvertakePlanResponse activatePlan(UUID organizationId, UUID planId, User user) {
        OvertakePlan plan = planRepository.findByIdAndOrganizationId(planId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("OvertakePlan", planId));

        if (plan.getStatus() != OvertakePlanStatus.DRAFT && plan.getStatus() != OvertakePlanStatus.PAUSED) {
            throw new BadRequestException("Plan cannot be activated in current status: " + plan.getStatus());
        }

        // Check if another active plan exists for this competitor
        Optional<OvertakePlan> activePlan = planRepository.findByCompetitorIdAndStatus(
                plan.getCompetitor().getId(), OvertakePlanStatus.ACTIVE);

        if (activePlan.isPresent() && !activePlan.get().getId().equals(planId)) {
            throw new BadRequestException("Another active plan already exists for this competitor");
        }

        plan.activate(user);
        plan = planRepository.save(plan);
        log.info("Activated overtake plan: {}", planId);

        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Pause an overtake plan.
     */
    @Transactional
    public OvertakePlanResponse pausePlan(UUID organizationId, UUID planId) {
        OvertakePlan plan = planRepository.findByIdAndOrganizationId(planId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("OvertakePlan", planId));

        if (plan.getStatus() != OvertakePlanStatus.ACTIVE) {
            throw new BadRequestException("Only active plans can be paused");
        }

        plan.pause();
        plan = planRepository.save(plan);
        log.info("Paused overtake plan: {}", planId);

        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Update plan progress.
     */
    @Transactional
    public OvertakePlanResponse updateProgress(UUID organizationId, UUID planId, OvertakePlanProgressRequest request) {
        OvertakePlan plan = planRepository.findByIdAndOrganizationId(planId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("OvertakePlan", planId));

        if (plan.getStatus() != OvertakePlanStatus.ACTIVE) {
            throw new BadRequestException("Can only update progress on active plans");
        }

        if (Boolean.TRUE.equals(request.getCompleteMilestone())) {
            plan.completeMilestone();
        } else if (request.getProgressPercentage() != null) {
            plan.updateProgress(request.getProgressPercentage());
        }

        plan = planRepository.save(plan);
        log.info("Updated progress for overtake plan: {} to {}%", planId, plan.getProgressPercentage());

        return OvertakePlanResponse.fromEntity(plan);
    }

    /**
     * Get all active plans for organization.
     */
    @Transactional(readOnly = true)
    public List<OvertakePlanResponse> getActivePlans(UUID organizationId) {
        List<OvertakePlan> plans = planRepository.findByOrganizationIdAndStatus(
                organizationId, OvertakePlanStatus.ACTIVE);
        return plans.stream()
                .map(OvertakePlanResponse::fromEntity)
                .toList();
    }

    // Helper methods

    private Map<String, Object> buildCurrentComparison(CompetitorComparisonSnapshot comparison, CompetitorMetrics metrics) {
        Map<String, Object> result = new HashMap<>();

        if (comparison != null) {
            result.put("ourTraffic", comparison.getOurTraffic());
            result.put("theirTraffic", comparison.getTheirTraffic());
            result.put("trafficDiff", comparison.getTrafficDiff());
            result.put("ourKeywords", comparison.getOurKeywords());
            result.put("theirKeywords", comparison.getTheirKeywords());
            result.put("keywordsDiff", comparison.getKeywordsDiff());
            result.put("ourAuthority", comparison.getOurDomainAuthority());
            result.put("theirAuthority", comparison.getTheirDomainAuthority());
            result.put("authorityDiff", comparison.getAuthorityDiff());
            result.put("ourContentCount", comparison.getOurContentCount());
            result.put("theirContentCount", comparison.getTheirContentCount());
            result.put("contentDiff", comparison.getContentDiff());
            result.put("ourBacklinks", comparison.getOurBacklinks());
            result.put("theirBacklinks", comparison.getTheirBacklinks());
            result.put("backlinksDiff", comparison.getBacklinksDiff());
            result.put("overallPosition", comparison.getOverallPosition());
        } else if (metrics != null) {
            // Fallback to just competitor metrics
            result.put("theirTraffic", metrics.getEstimatedMonthlyTraffic());
            result.put("theirKeywords", metrics.getTotalKeywords());
            result.put("theirAuthority", metrics.getDomainAuthority());
            result.put("theirContentCount", metrics.getContentCount());
            result.put("theirBacklinks", metrics.getTotalBacklinks());
        }

        return result;
    }

    private Map<String, Object> calculateTargetMetrics(Map<String, Object> current) {
        Map<String, Object> targets = new HashMap<>();

        Long theirTraffic = (Long) current.getOrDefault("theirTraffic", 0L);
        Integer theirKeywords = (Integer) current.getOrDefault("theirKeywords", 0);
        Integer theirAuthority = (Integer) current.getOrDefault("theirAuthority", 0);
        Integer theirContent = (Integer) current.getOrDefault("theirContentCount", 0);

        // Target: exceed their metrics by 20%
        targets.put("targetTraffic", (long) (theirTraffic * 1.2));
        targets.put("targetKeywords", (int) (theirKeywords * 1.2));
        targets.put("targetAuthority", theirAuthority + 5); // DA is harder to increase
        targets.put("targetContentCount", (int) (theirContent * 1.2));

        return targets;
    }

    private int calculateEstimatedTimeline(Map<String, Object> comparison) {
        Long trafficDiff = (Long) comparison.getOrDefault("trafficDiff", 0L);
        Integer keywordsDiff = (Integer) comparison.getOrDefault("keywordsDiff", 0);
        Integer authorityDiff = (Integer) comparison.getOrDefault("authorityDiff", 0);

        // Base timeline
        int weeks = 12;

        // Adjust based on gap size
        if (trafficDiff != null && trafficDiff < -50000) weeks += 8;
        if (keywordsDiff != null && keywordsDiff < -500) weeks += 4;
        if (authorityDiff != null && authorityDiff < -20) weeks += 8;

        return Math.min(weeks, 52); // Cap at 1 year
    }

    private List<Map<String, Object>> generateMilestones(
            Map<String, Object> current, Map<String, Object> targets, int totalWeeks) {

        List<Map<String, Object>> milestones = new ArrayList<>();

        // Phase 1: Close 25% of the gap
        Map<String, Object> milestone1 = new HashMap<>();
        milestone1.put("week", totalWeeks / 4);
        milestone1.put("goal", "Close 25% of the competitive gap");
        milestone1.put("metrics", Map.of("progressTarget", 25));
        milestone1.put("completed", false);
        milestones.add(milestone1);

        // Phase 2: Close 50% of the gap
        Map<String, Object> milestone2 = new HashMap<>();
        milestone2.put("week", totalWeeks / 2);
        milestone2.put("goal", "Close 50% of the competitive gap");
        milestone2.put("metrics", Map.of("progressTarget", 50));
        milestone2.put("completed", false);
        milestones.add(milestone2);

        // Phase 3: Close 75% of the gap
        Map<String, Object> milestone3 = new HashMap<>();
        milestone3.put("week", (totalWeeks * 3) / 4);
        milestone3.put("goal", "Close 75% of the competitive gap");
        milestone3.put("metrics", Map.of("progressTarget", 75));
        milestone3.put("completed", false);
        milestones.add(milestone3);

        // Phase 4: Overtake competitor
        Map<String, Object> milestone4 = new HashMap<>();
        milestone4.put("week", totalWeeks);
        milestone4.put("goal", "Surpass competitor in key metrics");
        milestone4.put("metrics", targets);
        milestone4.put("completed", false);
        milestones.add(milestone4);

        return milestones;
    }

    private List<Map<String, Object>> generateActionPlan(Map<String, Object> comparison, int totalWeeks) {
        List<Map<String, Object>> phases = new ArrayList<>();

        // Phase 1: Foundation
        phases.add(Map.of(
                "phase", 1,
                "title", "Foundation & Quick Wins",
                "duration", "Weeks 1-" + (totalWeeks / 4),
                "actions", Arrays.asList(
                        "Audit current content and SEO",
                        "Fix technical SEO issues",
                        "Optimize existing high-potential pages",
                        "Identify quick-win keyword opportunities",
                        "Set up tracking and monitoring"
                )
        ));

        // Phase 2: Content Sprint
        phases.add(Map.of(
                "phase", 2,
                "title", "Content Sprint",
                "duration", "Weeks " + (totalWeeks / 4 + 1) + "-" + (totalWeeks / 2),
                "actions", Arrays.asList(
                        "Create content for top gap keywords",
                        "Update and expand thin content",
                        "Build topic clusters",
                        "Implement internal linking strategy",
                        "Start link building outreach"
                )
        ));

        // Phase 3: Authority Building
        phases.add(Map.of(
                "phase", 3,
                "title", "Authority Building",
                "duration", "Weeks " + (totalWeeks / 2 + 1) + "-" + ((totalWeeks * 3) / 4),
                "actions", Arrays.asList(
                        "Execute link building campaigns",
                        "Pursue digital PR opportunities",
                        "Build relationships with industry sites",
                        "Guest posting on relevant publications",
                        "Leverage competitor's link sources"
                )
        ));

        // Phase 4: Overtake
        phases.add(Map.of(
                "phase", 4,
                "title", "Overtake & Maintain",
                "duration", "Weeks " + ((totalWeeks * 3) / 4 + 1) + "-" + totalWeeks,
                "actions", Arrays.asList(
                        "Continue content production",
                        "Maintain link building momentum",
                        "Monitor and respond to competitor moves",
                        "Optimize for featured snippets",
                        "Expand into adjacent keywords"
                )
        ));

        return phases;
    }
}
