package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for content gap analysis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentGapService {

    private final ContentGapRepository contentGapRepository;
    private final CompetitorRepository competitorRepository;
    private final CompetitorKeywordRepository keywordRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get content gaps with filtering.
     */
    @Transactional(readOnly = true)
    public Page<ContentGapResponse> getContentGaps(
            UUID organizationId,
            Integer minVolume,
            Integer maxDifficulty,
            List<ContentGapStatus> statuses,
            Pageable pageable) {

        if (statuses == null || statuses.isEmpty()) {
            statuses = Arrays.asList(ContentGapStatus.IDENTIFIED, ContentGapStatus.PLANNED);
        }

        // Convert enum list to string list for native query
        List<String> statusStrings = statuses.stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        Page<ContentGap> gaps = contentGapRepository.findFilteredGaps(
                organizationId,
                minVolume != null ? minVolume : 0,
                maxDifficulty,
                statusStrings,
                pageable);

        return gaps.map(ContentGapResponse::fromEntity);
    }

    /**
     * Get content gaps with status and opportunity score filtering.
     */
    @Transactional(readOnly = true)
    public Page<ContentGapResponse> getContentGaps(
            UUID organizationId,
            ContentGapStatus status,
            Integer minOpportunityScore,
            Pageable pageable) {

        List<ContentGapStatus> statuses = status != null ?
                List.of(status) :
                Arrays.asList(ContentGapStatus.IDENTIFIED, ContentGapStatus.PLANNED);

        // Convert enum list to string list for native query
        List<String> statusStrings = statuses.stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        int minScore = minOpportunityScore != null ? minOpportunityScore : 0;

        Page<ContentGap> gaps = contentGapRepository.findFilteredGaps(
                organizationId,
                0,
                null,
                statusStrings,
                pageable);

        // Filter by opportunity score in memory if needed
        if (minScore > 0) {
            return gaps.map(gap -> {
                if (gap.getOpportunityScore() >= minScore) {
                    return ContentGapResponse.fromEntity(gap);
                }
                return null;
            });
        }

        return gaps.map(ContentGapResponse::fromEntity);
    }

    /**
     * Get top opportunities.
     */
    @Transactional(readOnly = true)
    public List<ContentGapResponse> getTopOpportunities(UUID organizationId, int limit) {
        List<ContentGap> gaps = contentGapRepository.findTopOpportunities(organizationId, limit);
        return gaps.stream()
                .map(ContentGapResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update gap action (target, dismiss, complete).
     */
    @Transactional
    public ContentGapResponse updateGapAction(UUID organizationId, UUID gapId, ContentGapActionRequest request) {
        return performAction(organizationId, gapId, request);
    }

    /**
     * Get high opportunity content gaps.
     */
    @Transactional(readOnly = true)
    public List<ContentGapResponse> getHighOpportunityGaps(UUID organizationId, int minScore, Pageable pageable) {
        List<ContentGap> gaps = contentGapRepository.findHighOpportunityGaps(organizationId, minScore, pageable);
        return gaps.stream()
                .map(ContentGapResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get content gap by ID.
     */
    @Transactional(readOnly = true)
    public ContentGapResponse getContentGap(UUID organizationId, UUID gapId) {
        ContentGap gap = contentGapRepository.findByIdAndOrganizationId(gapId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentGap", gapId));
        return ContentGapResponse.fromEntity(gap);
    }

    /**
     * Perform action on a content gap.
     */
    @Transactional
    public ContentGapResponse performAction(UUID organizationId, UUID gapId, ContentGapActionRequest request) {
        ContentGap gap = contentGapRepository.findByIdAndOrganizationId(gapId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentGap", gapId));

        gap.updateStatus(request.getAction());

        // If planning and should generate brief, we would create a content brief here
        // For now, just update the status
        if (request.getAction() == ContentGapStatus.PLANNED && Boolean.TRUE.equals(request.getGenerateBrief())) {
            // TODO: Integrate with content module to create brief
            log.info("Would create content brief for gap: {}", gapId);
        }

        gap = contentGapRepository.save(gap);
        log.info("Content gap {} updated to status: {}", gapId, request.getAction());

        return ContentGapResponse.fromEntity(gap);
    }

    /**
     * Dismiss a content gap.
     */
    @Transactional
    public void dismissGap(UUID organizationId, UUID gapId) {
        ContentGap gap = contentGapRepository.findByIdAndOrganizationId(gapId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentGap", gapId));

        gap.updateStatus(ContentGapStatus.DISMISSED);
        contentGapRepository.save(gap);
        log.info("Content gap dismissed: {}", gapId);
    }

    /**
     * Get gap statistics.
     */
    @Transactional(readOnly = true)
    public ContentGapStats getGapStats(UUID organizationId) {
        long total = contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.IDENTIFIED)
                + contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.PLANNED);
        long highOpportunity = contentGapRepository.countHighOpportunityGaps(organizationId, 70);
        long planned = contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.PLANNED);
        long inProgress = contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.IN_PROGRESS);
        Long totalTrafficPotential = contentGapRepository.getTotalTrafficPotential(organizationId);

        return ContentGapStats.builder()
                .totalGaps((int) total)
                .highOpportunityGaps((int) highOpportunity)
                .plannedGaps((int) planned)
                .inProgressGaps((int) inProgress)
                .totalTrafficPotential(totalTrafficPotential != null ? totalTrafficPotential.intValue() : 0)
                .build();
    }

    /**
     * Analyze and identify content gaps (called by analysis engine).
     */
    @Transactional
    public void analyzeContentGaps(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);

        // For each competitor, find keywords we don't rank for
        for (Competitor competitor : competitors) {
            List<CompetitorKeyword> uniqueKeywords = keywordRepository.findUniqueKeywordsWithMinVolume(
                    competitor.getId(), 100, Pageable.ofSize(100));

            for (CompetitorKeyword keyword : uniqueKeywords) {
                // Check if gap already exists
                ContentGap existing = contentGapRepository.findByOrganizationIdAndKeyword(
                        organizationId, keyword.getKeyword()).orElse(null);

                if (existing == null) {
                    // Create new gap
                    ContentGap gap = ContentGap.builder()
                            .organization(org)
                            .keyword(keyword.getKeyword())
                            .searchVolume(keyword.getSearchVolume())
                            .keywordDifficulty(keyword.getKeywordDifficulty())
                            .topCompetitor(competitor)
                            .topCompetitorPosition(keyword.getCurrentPosition())
                            .competitorCount(1)
                            .build();

                    gap.addCompetitorRanking(competitor.getId(), competitor.getName(), keyword.getCurrentPosition());
                    gap.calculateOpportunityScore();

                    contentGapRepository.save(gap);
                } else if (existing.getStatus() == ContentGapStatus.IDENTIFIED) {
                    // Update existing gap with additional competitor data
                    existing.addCompetitorRanking(competitor.getId(), competitor.getName(), keyword.getCurrentPosition());
                    existing.calculateOpportunityScore();
                    contentGapRepository.save(existing);
                }
            }
        }

        log.info("Content gap analysis completed for organization: {}", organizationId);
    }

    /**
     * DTO for content gap statistics.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ContentGapStats {
        private int totalGaps;
        private int highOpportunityGaps;
        private int plannedGaps;
        private int inProgressGaps;
        private int totalTrafficPotential;
    }
}
