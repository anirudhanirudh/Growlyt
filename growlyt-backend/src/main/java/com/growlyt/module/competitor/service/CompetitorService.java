package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.BadRequestException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.client.ClearbitClient;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.event.CompetitorCreatedEvent;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for competitor CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompetitorService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorMetricsRepository metricsRepository;
    private final CompetitorContentRepository contentRepository;
    private final CompetitorKeywordRepository keywordRepository;
    private final CompetitorBacklinkRepository backlinkRepository;
    private final ContentGapRepository contentGapRepository;
    private final StrategyRecommendationRepository recommendationRepository;
    private final CompetitorAlertHistoryRepository alertHistoryRepository;
    private final CompetitorCrawlJobRepository crawlJobRepository;
    private final OrganizationRepository organizationRepository;
    private final ClearbitClient clearbitClient;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Get competitor limit based on subscription tier.
     */
    public int getCompetitorLimit(SubscriptionTier tier) {
        return switch (tier) {
            case STARTER -> 3;
            case GROWTH -> 10;
            case SCALE -> 25;
            case ENTERPRISE, AGENCY -> Integer.MAX_VALUE; // Unlimited
        };
    }

    /**
     * Check if organization can add more competitors.
     */
    public boolean canAddCompetitor(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        int limit = getCompetitorLimit(org.getSubscriptionTier());
        long currentCount = competitorRepository.countByOrganizationIdExcludingArchived(organizationId);

        return limit == Integer.MAX_VALUE || currentCount < limit;
    }

    /**
     * Get competitor count and limit for organization.
     */
    public CompetitorLimitInfo getCompetitorLimitInfo(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        int limit = getCompetitorLimit(org.getSubscriptionTier());
        long currentCount = competitorRepository.countByOrganizationIdExcludingArchived(organizationId);

        return CompetitorLimitInfo.builder()
                .currentCount((int) currentCount)
                .limit(limit == Integer.MAX_VALUE ? -1 : limit)
                .canAdd(limit == Integer.MAX_VALUE || currentCount < limit)
                .tier(org.getSubscriptionTier())
                .build();
    }

    /**
     * Create a new competitor.
     */
    @Transactional
    public CompetitorResponse createCompetitor(UUID organizationId, CompetitorRequest request) {
        return createCompetitor(organizationId, request, null);
    }

    /**
     * Create a new competitor with user tracking.
     */
    @Transactional
    public CompetitorResponse createCompetitor(UUID organizationId, CompetitorRequest request, User user) {
        // Check limit
        if (!canAddCompetitor(organizationId)) {
            throw new BadRequestException("Competitor limit reached for your subscription tier. Please upgrade to add more competitors.");
        }

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        String normalizedDomain = request.getNormalizedDomain();

        // Check for duplicate
        if (competitorRepository.existsByOrganizationIdAndDomain(organizationId, normalizedDomain)) {
            throw new BadRequestException("Competitor with domain '" + normalizedDomain + "' already exists");
        }

        // Auto-fetch logo if not provided
        String logoUrl = clearbitClient.getLogoUrlDirect(normalizedDomain);

        // Create competitor
        Competitor competitor = Competitor.builder()
                .organization(org)
                .name(request.getName() != null ? request.getName() : extractCompanyName(normalizedDomain))
                .domain(normalizedDomain)
                .logoUrl(logoUrl)
                .description(request.getDescription())
                .industry(request.getIndustry())
                .estimatedSize(request.getEstimatedSize())
                .isPrimary(request.getIsPrimary() != null && request.getIsPrimary())
                .status(CompetitorStatus.ACTIVE)
                .createdBy(user)
                .build();

        // If setting as primary, unset other primaries
        if (Boolean.TRUE.equals(request.getIsPrimary())) {
            unsetPrimaryCompetitor(organizationId);
        }

        competitor = competitorRepository.save(competitor);
        log.info("Created competitor: {} for organization: {}", competitor.getDomain(), organizationId);

        // Publish event to trigger crawl AFTER transaction commits
        eventPublisher.publishEvent(new CompetitorCreatedEvent(
                competitor.getId(),
                organizationId,
                competitor.getDomain()
        ));

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Get a competitor by ID with crawl status.
     */
    @Transactional(readOnly = true)
    public CompetitorResponse getCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        // Fetch latest metrics
        CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitorId)
                .orElse(null);

        // Fetch latest crawl job for status
        CompetitorCrawlJob crawlJob = crawlJobRepository.findFirstByCompetitorIdOrderByCreatedAtDesc(competitorId)
                .orElse(null);

        return CompetitorResponse.fromEntity(competitor, metrics, crawlJob);
    }

    /**
     * Get all competitors for an organization with crawl status.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorResponse> getCompetitors(UUID organizationId, Pageable pageable) {
        Page<Competitor> competitors = competitorRepository.findByOrganizationIdAndStatusNot(
                organizationId, CompetitorStatus.ARCHIVED, pageable);

        return competitors.map(competitor -> {
            CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                    .orElse(null);
            CompetitorCrawlJob crawlJob = crawlJobRepository.findFirstByCompetitorIdOrderByCreatedAtDesc(competitor.getId())
                    .orElse(null);
            return CompetitorResponse.fromEntity(competitor, metrics, crawlJob);
        });
    }

    /**
     * Get active competitors for an organization with crawl status.
     */
    @Transactional(readOnly = true)
    public List<CompetitorResponse> getActiveCompetitors(UUID organizationId) {
        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);

        return competitors.stream()
                .map(competitor -> {
                    CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                            .orElse(null);
                    CompetitorCrawlJob crawlJob = crawlJobRepository.findFirstByCompetitorIdOrderByCreatedAtDesc(competitor.getId())
                            .orElse(null);
                    return CompetitorResponse.fromEntity(competitor, metrics, crawlJob);
                })
                .collect(Collectors.toList());
    }

    /**
     * Search competitors.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorResponse> searchCompetitors(UUID organizationId, String search, Pageable pageable) {
        Page<Competitor> competitors = competitorRepository.searchByOrganizationId(organizationId, search, pageable);
        return competitors.map(CompetitorResponse::fromEntity);
    }

    /**
     * Update a competitor.
     */
    @Transactional
    public CompetitorResponse updateCompetitor(UUID organizationId, UUID competitorId, CompetitorRequest request) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        // Update fields
        if (request.getName() != null) {
            competitor.setName(request.getName());
        }
        if (request.getDescription() != null) {
            competitor.setDescription(request.getDescription());
        }
        if (request.getIndustry() != null) {
            competitor.setIndustry(request.getIndustry());
        }
        if (request.getEstimatedSize() != null) {
            competitor.setEstimatedSize(request.getEstimatedSize());
        }

        // Handle primary status
        if (Boolean.TRUE.equals(request.getIsPrimary()) && !Boolean.TRUE.equals(competitor.getIsPrimary())) {
            unsetPrimaryCompetitor(organizationId);
            competitor.setIsPrimary(true);
        } else if (Boolean.FALSE.equals(request.getIsPrimary())) {
            competitor.setIsPrimary(false);
        }

        // Domain can only be changed if it doesn't conflict
        if (request.getDomain() != null && !request.getNormalizedDomain().equals(competitor.getDomain())) {
            String newDomain = request.getNormalizedDomain();
            if (competitorRepository.existsByOrganizationIdAndDomain(organizationId, newDomain)) {
                throw new BadRequestException("Competitor with domain '" + newDomain + "' already exists");
            }
            competitor.setDomain(newDomain);
            // Update logo for new domain
            competitor.setLogoUrl(clearbitClient.getLogoUrlDirect(newDomain));
        }

        competitor = competitorRepository.save(competitor);
        log.info("Updated competitor: {}", competitorId);

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Archive (soft delete) a competitor.
     */
    @Transactional
    public void archiveCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        competitor.archive();
        competitorRepository.save(competitor);
        log.info("Archived competitor: {}", competitorId);
    }

    /**
     * Pause competitor tracking.
     */
    @Transactional
    public CompetitorResponse pauseCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        competitor.pause();
        competitor = competitorRepository.save(competitor);
        log.info("Paused competitor: {}", competitorId);

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Resume competitor tracking.
     */
    @Transactional
    public CompetitorResponse activateCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        competitor.activate();
        competitor = competitorRepository.save(competitor);
        log.info("Activated competitor: {}", competitorId);

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Get primary competitor.
     */
    @Transactional(readOnly = true)
    public CompetitorResponse getPrimaryCompetitor(UUID organizationId) {
        return competitorRepository.findByOrganizationIdAndIsPrimaryTrue(organizationId)
                .map(competitor -> {
                    CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                            .orElse(null);
                    return CompetitorResponse.fromEntity(competitor, metrics);
                })
                .orElse(null);
    }

    /**
     * Set a competitor as primary.
     */
    @Transactional
    public CompetitorResponse setPrimaryCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        unsetPrimaryCompetitor(organizationId);
        competitor.setIsPrimary(true);
        competitor = competitorRepository.save(competitor);

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Unset primary competitor for organization.
     */
    private void unsetPrimaryCompetitor(UUID organizationId) {
        competitorRepository.findByOrganizationIdAndIsPrimaryTrue(organizationId)
                .ifPresent(primary -> {
                    primary.setIsPrimary(false);
                    competitorRepository.save(primary);
                });
    }

    /**
     * Extract company name from domain.
     */
    private String extractCompanyName(String domain) {
        // Remove TLD and capitalize
        String name = domain.split("\\.")[0];
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    /**
     * List competitors with filtering including crawl status.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorResponse> listCompetitors(
            UUID organizationId, CompetitorStatus status, String search, Pageable pageable) {

        Page<Competitor> competitors;

        if (search != null && !search.isBlank()) {
            competitors = competitorRepository.searchByOrganizationId(organizationId, search, pageable);
        } else if (status != null) {
            competitors = competitorRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            competitors = competitorRepository.findByOrganizationIdAndStatusNot(
                    organizationId, CompetitorStatus.ARCHIVED, pageable);
        }

        return competitors.map(competitor -> {
            CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                    .orElse(null);
            CompetitorCrawlJob crawlJob = crawlJobRepository.findFirstByCompetitorIdOrderByCreatedAtDesc(competitor.getId())
                    .orElse(null);
            return CompetitorResponse.fromEntity(competitor, metrics, crawlJob);
        });
    }

    /**
     * Restore an archived competitor.
     */
    @Transactional
    public CompetitorResponse restoreCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        if (competitor.getStatus() != CompetitorStatus.ARCHIVED) {
            throw new BadRequestException("Competitor is not archived");
        }

        // Check limit before restoring
        if (!canAddCompetitor(organizationId)) {
            throw new BadRequestException("Competitor limit reached. Cannot restore competitor.");
        }

        competitor.activate();
        competitor = competitorRepository.save(competitor);
        log.info("Restored competitor: {}", competitorId);

        return CompetitorResponse.fromEntity(competitor);
    }

    /**
     * Get competitor limits.
     */
    public Map<String, Object> getCompetitorLimits(UUID organizationId) {
        CompetitorLimitInfo info = getCompetitorLimitInfo(organizationId);
        Map<String, Object> result = new HashMap<>();
        result.put("currentCount", info.getCurrentCount());
        result.put("limit", info.getLimit());
        result.put("canAdd", info.isCanAdd());
        result.put("tier", info.getTier().name());
        result.put("isUnlimited", info.getLimit() == -1);
        return result;
    }

    /**
     * Get competitor metrics with date range filtering.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorMetricsResponse> getCompetitorMetrics(
            UUID organizationId, UUID competitorId,
            LocalDate startDate, LocalDate endDate, Pageable pageable) {

        // Verify competitor belongs to organization
        competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        Page<CompetitorMetrics> metrics;

        if (startDate != null && endDate != null) {
            metrics = metricsRepository.findByCompetitorIdAndDateRange(competitorId, startDate, endDate, pageable);
        } else {
            metrics = metricsRepository.findByCompetitorIdOrderBySnapshotDateDesc(competitorId, pageable);
        }

        return metrics.map(CompetitorMetricsResponse::fromEntity);
    }

    /**
     * Get competitor content.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorContentResponse> getCompetitorContent(
            UUID organizationId, UUID competitorId,
            CompetitorContentType contentType, Pageable pageable) {

        // Verify competitor belongs to organization
        competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        Page<CompetitorContent> content;

        if (contentType != null) {
            content = contentRepository.findByCompetitorIdAndContentType(competitorId, contentType, pageable);
        } else {
            content = contentRepository.findByCompetitorId(competitorId, pageable);
        }

        return content.map(CompetitorContentResponse::fromEntity);
    }

    /**
     * Get competitor keywords.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorKeywordResponse> getCompetitorKeywords(
            UUID organizationId, UUID competitorId,
            String search, Pageable pageable) {

        // Verify competitor belongs to organization
        competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        Page<CompetitorKeyword> keywords;

        if (search != null && !search.isBlank()) {
            keywords = keywordRepository.searchByCompetitorId(competitorId, search, pageable);
        } else {
            keywords = keywordRepository.findByCompetitorId(competitorId, pageable);
        }

        return keywords.map(CompetitorKeywordResponse::fromEntity);
    }

    /**
     * Get competitor backlinks.
     */
    @Transactional(readOnly = true)
    public Page<CompetitorBacklinkResponse> getCompetitorBacklinks(
            UUID organizationId, UUID competitorId,
            Boolean dofollow, Pageable pageable) {

        // Verify competitor belongs to organization
        competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        Page<CompetitorBacklink> backlinks;

        if (dofollow != null) {
            backlinks = backlinkRepository.findByCompetitorIdAndIsDofollow(competitorId, dofollow, pageable);
        } else {
            backlinks = backlinkRepository.findByCompetitorId(competitorId, pageable);
        }

        return backlinks.map(CompetitorBacklinkResponse::fromEntity);
    }

    /**
     * Get dashboard data for competitor module.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardData(UUID organizationId) {
        Map<String, Object> dashboard = new HashMap<>();

        // Competitor counts
        long totalCompetitors = competitorRepository.countByOrganizationIdExcludingArchived(organizationId);
        long activeCompetitors = competitorRepository.countByOrganizationIdAndStatus(organizationId, CompetitorStatus.ACTIVE);

        dashboard.put("totalCompetitors", totalCompetitors);
        dashboard.put("activeCompetitors", activeCompetitors);

        // Get primary competitor
        Optional<Competitor> primary = competitorRepository.findByOrganizationIdAndIsPrimaryTrue(organizationId);
        if (primary.isPresent()) {
            CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(primary.get().getId())
                    .orElse(null);
            dashboard.put("primaryCompetitor", CompetitorResponse.fromEntity(primary.get(), metrics));
        }

        // Content gap summary
        long openContentGaps = contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.IDENTIFIED);
        long plannedContentGaps = contentGapRepository.countByOrganizationIdAndStatus(organizationId, ContentGapStatus.PLANNED);
        dashboard.put("openContentGaps", openContentGaps);
        dashboard.put("plannedContentGaps", plannedContentGaps);

        // Top content gap opportunities
        List<ContentGap> topGaps = contentGapRepository.findTopOpportunities(organizationId, 5);
        dashboard.put("topContentGaps", topGaps.stream()
                .map(ContentGapResponse::fromEntity)
                .collect(Collectors.toList()));

        // Recommendations summary
        long pendingRecommendations = recommendationRepository.countByOrganizationIdAndStatus(
                organizationId, RecommendationStatus.PENDING);
        long inProgressRecommendations = recommendationRepository.countByOrganizationIdAndStatus(
                organizationId, RecommendationStatus.IN_PROGRESS);
        dashboard.put("pendingRecommendations", pendingRecommendations);
        dashboard.put("inProgressRecommendations", inProgressRecommendations);

        // Recent alerts
        long unreadAlerts = alertHistoryRepository.countByOrganizationIdAndIsReadFalse(organizationId);
        dashboard.put("unreadAlerts", unreadAlerts);

        // Competitor limit info
        CompetitorLimitInfo limitInfo = getCompetitorLimitInfo(organizationId);
        dashboard.put("competitorLimit", Map.of(
                "current", limitInfo.getCurrentCount(),
                "limit", limitInfo.getLimit(),
                "canAdd", limitInfo.isCanAdd()
        ));

        return dashboard;
    }

    /**
     * DTO for competitor limit info.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CompetitorLimitInfo {
        private int currentCount;
        private int limit; // -1 for unlimited
        private boolean canAdd;
        private SubscriptionTier tier;
    }
}
