package com.growlyt.module.competitor.service.gap;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating and managing SEO roadmaps from identified gaps.
 * Prioritizes gaps into quick wins, mid-term, and long-term actions.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SeoRoadmapService {

    private final SeoRoadmapRepository roadmapRepository;
    private final ComparisonGapRepository gapRepository;
    private final OrganizationRepository organizationRepository;
    private final GapDetectionService gapDetectionService;
    private final AiRecommendationGeneratorService recommendationGenerator;

    /**
     * Generate a new SEO roadmap for an organization.
     *
     * @param organizationId The organization ID
     * @return The generated roadmap
     */
    @Transactional
    public SeoRoadmap generateRoadmap(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + organizationId));

        log.info("Generating SEO roadmap for organization: {}", organization.getName());

        // First, detect all gaps (this also scores them)
        List<ComparisonGap> gaps = gapDetectionService.detectAllGaps(organization);

        if (gaps.isEmpty()) {
            log.info("No gaps detected for organization");
            return createEmptyRoadmap(organization);
        }

        // Generate recommendations for high-priority gaps
        for (ComparisonGap gap : gaps) {
            if (gap.getPriorityScore() >= 40) { // Only for significant gaps
                try {
                    StrategyRecommendation recommendation = recommendationGenerator.generateRecommendation(gap);
                    gap.setRecommendation(recommendation);
                    gapRepository.save(gap);
                } catch (Exception e) {
                    log.warn("Failed to generate recommendation for gap {}: {}", gap.getId(), e.getMessage());
                }
            }
        }

        // Create roadmap
        SeoRoadmap roadmap = SeoRoadmap.createFromGaps(organization, gaps);
        roadmap = roadmapRepository.save(roadmap);

        log.info("Generated roadmap {} with {} total items ({} quick wins, {} mid-term, {} long-term)",
                roadmap.getId(), roadmap.getTotalGapsIdentified(),
                roadmap.getQuickWinsCount(), roadmap.getMidTermCount(), roadmap.getLongTermCount());

        return roadmap;
    }

    /**
     * Create an empty roadmap when no gaps are detected.
     */
    private SeoRoadmap createEmptyRoadmap(Organization organization) {
        SeoRoadmap roadmap = SeoRoadmap.builder()
                .organization(organization)
                .title("SEO Roadmap - " + java.time.LocalDate.now())
                .executiveSummary("No significant SEO gaps were detected. Your SEO strategy " +
                        "appears to be competitive with your tracked competitors. " +
                        "Continue monitoring for new opportunities.")
                .build();

        return roadmapRepository.save(roadmap);
    }

    /**
     * Get the current active roadmap for an organization.
     */
    public Optional<SeoRoadmap> getActiveRoadmap(UUID organizationId) {
        return roadmapRepository.findByOrganizationIdAndStatus(organizationId, RoadmapStatus.ACTIVE);
    }

    /**
     * Get the latest roadmap for an organization.
     */
    public Optional<SeoRoadmap> getLatestRoadmap(UUID organizationId) {
        return roadmapRepository.findFirstByOrganizationIdOrderByGeneratedAtDesc(organizationId);
    }

    /**
     * Activate a roadmap.
     */
    @Transactional
    public SeoRoadmap activateRoadmap(UUID roadmapId, User user) {
        SeoRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new IllegalArgumentException("Roadmap not found: " + roadmapId));

        // Archive any existing active roadmap
        roadmapRepository.findByOrganizationIdAndStatus(
                roadmap.getOrganization().getId(), RoadmapStatus.ACTIVE
        ).ifPresent(existing -> {
            existing.archive();
            roadmapRepository.save(existing);
        });

        roadmap.activate(user);
        return roadmapRepository.save(roadmap);
    }

    /**
     * Mark a roadmap item as completed.
     */
    @Transactional
    public SeoRoadmap markItemCompleted(UUID roadmapId, UUID gapId) {
        SeoRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new IllegalArgumentException("Roadmap not found: " + roadmapId));

        // Find and update the gap
        gapRepository.findById(gapId).ifPresent(gap -> {
            gap.updateStatus(GapStatus.COMPLETED);
            gapRepository.save(gap);
        });

        roadmap.markItemCompleted();
        return roadmapRepository.save(roadmap);
    }

    /**
     * Get roadmap with details (includes gap information).
     */
    public RoadmapDetails getRoadmapDetails(UUID roadmapId) {
        SeoRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new IllegalArgumentException("Roadmap not found: " + roadmapId));

        RoadmapDetails details = new RoadmapDetails();
        details.roadmap = roadmap;

        // Get full gap details for each category
        details.quickWinGaps = getGapsFromRoadmapItems(roadmap.getQuickWins());
        details.midTermGaps = getGapsFromRoadmapItems(roadmap.getMidTermItems());
        details.longTermGaps = getGapsFromRoadmapItems(roadmap.getLongTermItems());

        // Statistics by category
        List<ComparisonGap> allGaps = new ArrayList<>();
        allGaps.addAll(details.quickWinGaps);
        allGaps.addAll(details.midTermGaps);
        allGaps.addAll(details.longTermGaps);

        details.gapsByCategory = allGaps.stream()
                .collect(Collectors.groupingBy(ComparisonGap::getCategory, Collectors.counting()));

        return details;
    }

    /**
     * Get gap entities from roadmap items.
     */
    private List<ComparisonGap> getGapsFromRoadmapItems(List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> gapIds = items.stream()
                .map(item -> item.get("gapId"))
                .filter(Objects::nonNull)
                .map(id -> UUID.fromString(id.toString()))
                .toList();

        return gapRepository.findAllById(gapIds);
    }

    /**
     * Refresh a roadmap with latest gap analysis.
     */
    @Transactional
    public SeoRoadmap refreshRoadmap(UUID organizationId) {
        // Archive existing roadmaps
        roadmapRepository.findByOrganizationIdAndStatus(organizationId, RoadmapStatus.ACTIVE)
                .ifPresent(existing -> {
                    existing.archive();
                    roadmapRepository.save(existing);
                });

        // Generate new roadmap
        return generateRoadmap(organizationId);
    }

    /**
     * Get quick win recommendations.
     */
    public List<ComparisonGap> getQuickWins(UUID organizationId) {
        return gapRepository.findQuickWins(organizationId);
    }

    /**
     * Get top priority gaps.
     */
    public List<ComparisonGap> getTopPriorityGaps(UUID organizationId, int limit) {
        return gapRepository.findTopPriorityGaps(organizationId,
                org.springframework.data.domain.PageRequest.of(0, limit));
    }

    /**
     * Get roadmap statistics.
     */
    public RoadmapStats getStats(UUID organizationId) {
        RoadmapStats stats = new RoadmapStats();

        Optional<SeoRoadmap> activeRoadmap = getActiveRoadmap(organizationId);
        if (activeRoadmap.isPresent()) {
            SeoRoadmap roadmap = activeRoadmap.get();
            stats.hasActiveRoadmap = true;
            stats.totalGaps = roadmap.getTotalGapsIdentified();
            stats.completedGaps = roadmap.getCompletedItems();
            stats.completionPercentage = roadmap.getCompletionPercentage().doubleValue();
            stats.quickWinsCount = roadmap.getQuickWinsCount();
            stats.midTermCount = roadmap.getMidTermCount();
            stats.longTermCount = roadmap.getLongTermCount();
            stats.estimatedTrafficGain = roadmap.getTotalEstimatedTrafficGain();
        }

        // Gap stats
        stats.identifiedGapsCount = gapRepository.countByOrganizationIdAndStatus(organizationId, GapStatus.IDENTIFIED);
        stats.inProgressGapsCount = gapRepository.countByOrganizationIdAndStatus(organizationId, GapStatus.IN_PROGRESS);
        stats.totalEstimatedTraffic = gapRepository.getTotalEstimatedTrafficGain(organizationId);

        return stats;
    }

    /**
     * Roadmap with detailed gap information.
     */
    public static class RoadmapDetails {
        public SeoRoadmap roadmap;
        public List<ComparisonGap> quickWinGaps;
        public List<ComparisonGap> midTermGaps;
        public List<ComparisonGap> longTermGaps;
        public Map<GapCategory, Long> gapsByCategory;
    }

    /**
     * Roadmap statistics.
     */
    public static class RoadmapStats {
        public boolean hasActiveRoadmap;
        public int totalGaps;
        public int completedGaps;
        public double completionPercentage;
        public int quickWinsCount;
        public int midTermCount;
        public int longTermCount;
        public int estimatedTrafficGain;
        public long identifiedGapsCount;
        public long inProgressGapsCount;
        public int totalEstimatedTraffic;
    }
}
