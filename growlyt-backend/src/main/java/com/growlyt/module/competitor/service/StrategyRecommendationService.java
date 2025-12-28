package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.BadRequestException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for strategy recommendations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StrategyRecommendationService {

    private final StrategyRecommendationRepository recommendationRepository;
    private final CompetitorRepository competitorRepository;
    private final ContentGapRepository contentGapRepository;
    private final CompetitorKeywordRepository keywordRepository;
    private final CompetitorBacklinkRepository backlinkRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get recommendations with filtering and pagination.
     */
    @Transactional(readOnly = true)
    public Page<StrategyRecommendationResponse> getRecommendations(
            UUID organizationId,
            RecommendationType type,
            RecommendationStatus status,
            ImpactLevel impact,
            Pageable pageable) {

        Page<StrategyRecommendation> page = recommendationRepository.findByOrganizationId(organizationId, pageable);

        // Apply filters in memory (for complex filtering, could add a custom query)
        List<StrategyRecommendation> filtered = page.getContent().stream()
                .filter(r -> type == null || r.getRecommendationType() == type)
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> impact == null || r.getExpectedImpact() == impact)
                .collect(Collectors.toList());

        return new PageImpl<>(
                filtered.stream().map(StrategyRecommendationResponse::fromEntity).collect(Collectors.toList()),
                pageable,
                filtered.size()
        );
    }

    /**
     * Get all pending recommendations.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getPendingRecommendations(UUID organizationId) {
        List<StrategyRecommendation> recommendations = recommendationRepository.findPendingRecommendations(
                organizationId, Instant.now());
        return recommendations.stream()
                .map(StrategyRecommendationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get recommendations by type.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getRecommendationsByType(
            UUID organizationId, RecommendationType type) {
        List<StrategyRecommendation> recommendations = recommendationRepository.findByOrganizationIdAndRecommendationType(
                organizationId, type);
        return recommendations.stream()
                .map(StrategyRecommendationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get quick win recommendations.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getQuickWins(UUID organizationId) {
        List<StrategyRecommendation> recommendations = recommendationRepository.findQuickWins(
                organizationId, Instant.now());
        return recommendations.stream()
                .map(StrategyRecommendationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get high impact recommendations.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getHighImpactRecommendations(UUID organizationId) {
        List<StrategyRecommendation> recommendations = recommendationRepository.findHighImpactRecommendations(
                organizationId, Instant.now());
        return recommendations.stream()
                .map(StrategyRecommendationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get high impact recommendations with limit.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getHighImpactRecommendations(UUID organizationId, int limit) {
        List<StrategyRecommendation> recommendations = recommendationRepository.findHighImpactRecommendations(
                organizationId, Instant.now());
        return recommendations.stream()
                .limit(limit)
                .map(StrategyRecommendationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update recommendation action.
     */
    @Transactional
    public StrategyRecommendationResponse updateRecommendationAction(
            UUID organizationId, UUID recommendationId, RecommendationActionRequest request, User user) {
        return performAction(organizationId, recommendationId, request, user);
    }

    /**
     * Get recommendation by ID.
     */
    @Transactional(readOnly = true)
    public StrategyRecommendationResponse getRecommendation(UUID organizationId, UUID recommendationId) {
        StrategyRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(
                        recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("StrategyRecommendation", recommendationId));
        return StrategyRecommendationResponse.fromEntity(recommendation);
    }

    /**
     * Perform action on a recommendation.
     */
    @Transactional
    public StrategyRecommendationResponse performAction(
            UUID organizationId, UUID recommendationId, RecommendationActionRequest request, User user) {

        StrategyRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(
                        recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("StrategyRecommendation", recommendationId));

        switch (request.getAction().toLowerCase()) {
            case "accept":
                recommendation.accept(user);
                break;
            case "dismiss":
                if (request.getDismissReason() == null || request.getDismissReason().isBlank()) {
                    throw new BadRequestException("Dismiss reason is required");
                }
                recommendation.dismiss(user, request.getDismissReason());
                break;
            case "start":
                recommendation.markInProgress();
                break;
            case "complete":
                recommendation.complete();
                break;
            default:
                throw new BadRequestException("Invalid action: " + request.getAction());
        }

        recommendation = recommendationRepository.save(recommendation);
        log.info("Recommendation {} action: {}", recommendationId, request.getAction());

        return StrategyRecommendationResponse.fromEntity(recommendation);
    }

    /**
     * Get recommendation statistics.
     */
    @Transactional(readOnly = true)
    public RecommendationStats getStats(UUID organizationId) {
        long pending = recommendationRepository.countPendingRecommendations(organizationId, Instant.now());
        long accepted = recommendationRepository.countByOrganizationIdAndStatus(organizationId, RecommendationStatus.ACCEPTED);
        long inProgress = recommendationRepository.countByOrganizationIdAndStatus(organizationId, RecommendationStatus.IN_PROGRESS);
        long completed = recommendationRepository.countByOrganizationIdAndStatus(organizationId, RecommendationStatus.COMPLETED);
        Long totalTrafficGain = recommendationRepository.getTotalEstimatedTrafficGain(organizationId);

        return RecommendationStats.builder()
                .pendingCount((int) pending)
                .acceptedCount((int) accepted)
                .inProgressCount((int) inProgress)
                .completedCount((int) completed)
                .totalEstimatedTrafficGain(totalTrafficGain != null ? totalTrafficGain.intValue() : 0)
                .build();
    }

    /**
     * Generate recommendations based on competitive analysis.
     */
    @Transactional
    public void generateRecommendations(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);

        // Generate content recommendations from high-opportunity gaps
        generateContentRecommendations(org, competitors);

        // Generate SEO recommendations from keyword analysis
        generateSeoRecommendations(org, competitors);

        // Generate backlink recommendations from link opportunities
        generateBacklinkRecommendations(org, competitors);

        log.info("Recommendations generated for organization: {}", organizationId);
    }

    private void generateContentRecommendations(Organization org, List<Competitor> competitors) {
        // Find high opportunity content gaps
        List<ContentGap> gaps = contentGapRepository.findHighOpportunityGaps(
                org.getId(), 60, PageRequest.of(0, 10));

        for (ContentGap gap : gaps) {
            // Check for duplicate recommendations
            List<StrategyRecommendation> similar = recommendationRepository.findSimilarRecommendations(
                    org.getId(), RecommendationType.CONTENT.name(),
                    gap.getTopCompetitor() != null ? gap.getTopCompetitor().getId() : null,
                    Instant.now().minusSeconds(7 * 24 * 3600)); // 7 days

            if (similar.isEmpty()) {
                StrategyRecommendation recommendation = StrategyRecommendation.builder()
                        .organization(org)
                        .competitor(gap.getTopCompetitor())
                        .recommendationType(RecommendationType.CONTENT)
                        .title("Create content for \"" + gap.getKeyword() + "\"")
                        .description("Multiple competitors rank for this keyword with " + gap.getSearchVolume() +
                                " monthly searches. Creating optimized content could capture this traffic.")
                        .reasoning(gap.getOpportunityReason())
                        .expectedImpact(gap.getOpportunityScore() >= 80 ? ImpactLevel.HIGH : ImpactLevel.MEDIUM)
                        .effortLevel(ImpactLevel.MEDIUM)
                        .estimatedTrafficGain(gap.getEstimatedTrafficPotential())
                        .estimatedTimeWeeks(4)
                        .actionItems(Arrays.asList(
                                "Research keyword intent and top-ranking content",
                                "Create content brief",
                                "Write comprehensive article",
                                "Optimize for target keyword",
                                "Build internal links"))
                        .relatedKeywords(List.of(gap.getKeyword()))
                        .relatedContentGapIds(List.of(gap.getId()))
                        .expiresAt(Instant.now().plusSeconds(30 * 24 * 3600)) // 30 days
                        .build();

                recommendation.calculatePriority();
                recommendationRepository.save(recommendation);
            }
        }
    }

    private void generateSeoRecommendations(Organization org, List<Competitor> competitors) {
        for (Competitor competitor : competitors) {
            // Find keywords where they rank better
            List<CompetitorKeyword> betterKeywords = keywordRepository.findKeywordsWhereTheyRankBetter(
                    competitor.getId());

            if (betterKeywords.size() >= 5) {
                // Check for duplicate
                List<StrategyRecommendation> similar = recommendationRepository.findSimilarRecommendations(
                        org.getId(), RecommendationType.SEO.name(), competitor.getId(),
                        Instant.now().minusSeconds(14 * 24 * 3600)); // 14 days

                if (similar.isEmpty()) {
                    List<String> keywords = betterKeywords.stream()
                            .limit(10)
                            .map(CompetitorKeyword::getKeyword)
                            .collect(Collectors.toList());

                    int totalVolume = betterKeywords.stream()
                            .mapToInt(k -> k.getSearchVolume() != null ? k.getSearchVolume() : 0)
                            .sum();

                    StrategyRecommendation recommendation = StrategyRecommendation.builder()
                            .organization(org)
                            .competitor(competitor)
                            .recommendationType(RecommendationType.SEO)
                            .title("Improve rankings vs " + competitor.getName())
                            .description(competitor.getName() + " outranks you for " + betterKeywords.size() +
                                    " keywords with combined " + totalVolume + " monthly searches.")
                            .reasoning("Closing the ranking gap on these keywords could significantly increase traffic.")
                            .expectedImpact(totalVolume > 5000 ? ImpactLevel.HIGH : ImpactLevel.MEDIUM)
                            .effortLevel(ImpactLevel.MEDIUM)
                            .estimatedTrafficGain((int) (totalVolume * 0.05)) // 5% CTR estimate
                            .estimatedTimeWeeks(8)
                            .actionItems(Arrays.asList(
                                    "Audit underperforming content",
                                    "Update and expand thin content",
                                    "Improve on-page SEO",
                                    "Build internal links to key pages",
                                    "Acquire backlinks to priority pages"))
                            .relatedKeywords(keywords)
                            .expiresAt(Instant.now().plusSeconds(30 * 24 * 3600))
                            .build();

                    recommendation.calculatePriority();
                    recommendationRepository.save(recommendation);
                }
            }
        }
    }

    private void generateBacklinkRecommendations(Organization org, List<Competitor> competitors) {
        for (Competitor competitor : competitors) {
            // Find link opportunities
            List<CompetitorBacklink> opportunities = backlinkRepository.findLinkOpportunities(
                    competitor.getId(), 40, PageRequest.of(0, 20));

            if (opportunities.size() >= 5) {
                List<StrategyRecommendation> similar = recommendationRepository.findSimilarRecommendations(
                        org.getId(), RecommendationType.BACKLINK.name(), competitor.getId(),
                        Instant.now().minusSeconds(14 * 24 * 3600));

                if (similar.isEmpty()) {
                    double avgDr = opportunities.stream()
                            .mapToInt(b -> b.getDomainRating() != null ? b.getDomainRating() : 0)
                            .average()
                            .orElse(0);

                    StrategyRecommendation recommendation = StrategyRecommendation.builder()
                            .organization(org)
                            .competitor(competitor)
                            .recommendationType(RecommendationType.BACKLINK)
                            .title("Acquire backlinks from " + competitor.getName() + "'s sources")
                            .description("Found " + opportunities.size() + " link opportunities from sites linking to " +
                                    competitor.getName() + " with average DR " + (int) avgDr + ".")
                            .reasoning("These sites already link to competitors, making them more likely to link to you.")
                            .expectedImpact(avgDr >= 50 ? ImpactLevel.HIGH : ImpactLevel.MEDIUM)
                            .effortLevel(ImpactLevel.HIGH)
                            .estimatedTimeWeeks(12)
                            .actionItems(Arrays.asList(
                                    "Research each linking domain",
                                    "Identify linkable content opportunities",
                                    "Create outreach templates",
                                    "Execute link building campaign",
                                    "Track and follow up on outreach"))
                            .expiresAt(Instant.now().plusSeconds(60 * 24 * 3600))
                            .build();

                    recommendation.calculatePriority();
                    recommendationRepository.save(recommendation);
                }
            }
        }
    }

    /**
     * DTO for recommendation statistics.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class RecommendationStats {
        private int pendingCount;
        private int acceptedCount;
        private int inProgressCount;
        private int completedCount;
        private int totalEstimatedTrafficGain;
    }
}
