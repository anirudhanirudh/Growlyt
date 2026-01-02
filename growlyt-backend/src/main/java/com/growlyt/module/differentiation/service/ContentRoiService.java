package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.ContentRoi;
import com.growlyt.module.differentiation.entity.RoiAttributionEvent;
import com.growlyt.module.differentiation.repository.ContentRoiRepository;
import com.growlyt.module.differentiation.repository.RoiAttributionEventRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for content ROI tracking and attribution.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentRoiService {

    private final ContentRoiRepository contentRoiRepository;
    private final RoiAttributionEventRepository roiAttributionEventRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    /**
     * Get ROI dashboard for an organization.
     */
    @Transactional(readOnly = true)
    public ContentRoiDashboardResponse getDashboard(UUID organizationId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        // Get summary stats
        BigDecimal totalInvestment = contentRoiRepository.sumTotalCostByOrganization(organizationId);
        BigDecimal totalRevenue = contentRoiRepository.sumRevenueByOrganization(organizationId);
        BigDecimal avgRoiMultiplier = contentRoiRepository.avgRoiMultiplierByOrganization(organizationId);
        long articlesTracked = contentRoiRepository.countByOrganization_Id(organizationId);

        // Calculate overall ROI
        BigDecimal overallRoi = BigDecimal.ZERO;
        if (totalInvestment != null && totalInvestment.compareTo(BigDecimal.ZERO) > 0 && totalRevenue != null) {
            overallRoi = totalRevenue.subtract(totalInvestment)
                    .divide(totalInvestment, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        // Get top and bottom performers
        List<ContentRoi> topPerformers = contentRoiRepository.findTopPerformers(organizationId, PageRequest.of(0, 5));
        List<ContentRoi> bottomPerformers = contentRoiRepository.findBottomPerformers(organizationId, PageRequest.of(0, 5));

        // Get recent attribution events
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        List<RoiAttributionEvent> recentEvents = roiAttributionEventRepository
                .findRecentByOrganization(organizationId, thirtyDaysAgo, PageRequest.of(0, 10));

        // Calculate totals from events
        int leadsGenerated = topPerformers.stream().mapToInt(cr -> cr.getLeadsCaptured() != null ? cr.getLeadsCaptured() : 0).sum()
                + bottomPerformers.stream().mapToInt(cr -> cr.getLeadsCaptured() != null ? cr.getLeadsCaptured() : 0).sum();
        int conversions = topPerformers.stream().mapToInt(cr -> cr.getCustomersConverted() != null ? cr.getCustomersConverted() : 0).sum()
                + bottomPerformers.stream().mapToInt(cr -> cr.getCustomersConverted() != null ? cr.getCustomersConverted() : 0).sum();

        return ContentRoiDashboardResponse.builder()
                .summary(ContentRoiDashboardResponse.SummaryStats.builder()
                        .totalInvestment(totalInvestment != null ? totalInvestment : BigDecimal.ZERO)
                        .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                        .overallRoi(overallRoi)
                        .avgRoiMultiplier(avgRoiMultiplier != null ? avgRoiMultiplier : BigDecimal.ZERO)
                        .articlesTracked((int) articlesTracked)
                        .leadsGenerated(leadsGenerated)
                        .conversions(conversions)
                        .build())
                .topPerformers(topPerformers.stream().map(this::mapToRoiResponse).collect(Collectors.toList()))
                .bottomPerformers(bottomPerformers.stream().map(this::mapToRoiResponse).collect(Collectors.toList()))
                .roiTrend(generateRoiTrend(organizationId))
                .recentEvents(recentEvents.stream().map(this::mapToEventResponse).collect(Collectors.toList()))
                .build();
    }

    /**
     * Get ROI details for a specific article.
     */
    @Transactional(readOnly = true)
    public ContentRoiResponse getArticleRoi(UUID organizationId, UUID articleId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        ContentRoi roi = contentRoiRepository.findByOrganization_IdAndArticle_Id(organizationId, articleId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentRoi", "articleId", articleId));

        return mapToRoiResponse(roi);
    }

    /**
     * Force recalculation of ROI for all articles.
     */
    @Transactional
    public Map<String, Object> forceRecalculate(UUID organizationId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        List<ContentRoi> allRoi = contentRoiRepository.findByOrganization_IdOrderByRoiMultiplierDesc(organizationId);
        int recalculated = 0;

        for (ContentRoi roi : allRoi) {
            roi.recalculate();
            contentRoiRepository.save(roi);
            recalculated++;
        }

        auditService.logAsync("ContentRoi", null, "FORCE_RECALCULATE", userId.toString(),
                Map.of("organizationId", organizationId.toString(), "count", recalculated));

        log.info("Force recalculated ROI for {} articles in organization {}", recalculated, organizationId);

        return Map.of(
                "message", "ROI recalculated for " + recalculated + " articles",
                "articlesRecalculated", recalculated
        );
    }

    /**
     * Record an attribution event.
     */
    @Transactional
    public void recordAttributionEvent(UUID contentRoiId, RoiAttributionEvent.EventType eventType,
                                       UUID leadId, String sessionId, BigDecimal value) {
        ContentRoi roi = contentRoiRepository.findById(contentRoiId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentRoi", "id", contentRoiId));

        RoiAttributionEvent event = RoiAttributionEvent.builder()
                .contentRoi(roi)
                .organization(roi.getOrganization())
                .eventType(eventType)
                .sessionId(sessionId)
                .attributedValue(value != null ? value : BigDecimal.ZERO)
                .build();

        roiAttributionEventRepository.save(event);

        // Update ROI metrics based on event type
        switch (eventType) {
            case PAGEVIEW:
                roi.setTotalPageviews(roi.getTotalPageviews() + 1);
                break;
            case LEAD_CAPTURE:
                roi.setLeadsCaptured(roi.getLeadsCaptured() + 1);
                roi.setLeadsValue(roi.getLeadsValue().add(value != null ? value : BigDecimal.ZERO));
                if (roi.getDaysToFirstLead() == null) {
                    long days = ChronoUnit.DAYS.between(
                            roi.getTrackingStartedAt().atZone(ZoneOffset.UTC).toLocalDate(),
                            LocalDate.now()
                    );
                    roi.setDaysToFirstLead((int) days);
                }
                break;
            case CONVERSION:
                roi.setCustomersConverted(roi.getCustomersConverted() + 1);
                if (roi.getDaysToFirstConversion() == null) {
                    long days = ChronoUnit.DAYS.between(
                            roi.getTrackingStartedAt().atZone(ZoneOffset.UTC).toLocalDate(),
                            LocalDate.now()
                    );
                    roi.setDaysToFirstConversion((int) days);
                }
                break;
            case REVENUE:
                roi.setRevenueAttributed(roi.getRevenueAttributed().add(value != null ? value : BigDecimal.ZERO));
                break;
        }

        roi.recalculate();
        contentRoiRepository.save(roi);

        log.debug("Recorded {} attribution event for content ROI {}", eventType, contentRoiId);
    }

    /**
     * Get attribution events for an article.
     */
    @Transactional(readOnly = true)
    public Page<AttributionEventResponse> getArticleEvents(UUID organizationId, UUID articleId,
                                                            UUID userId, Pageable pageable) {
        verifyOrganizationAccess(organizationId, userId);

        ContentRoi roi = contentRoiRepository.findByOrganization_IdAndArticle_Id(organizationId, articleId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentRoi", "articleId", articleId));

        Page<RoiAttributionEvent> events = roiAttributionEventRepository
                .findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable);

        return events.map(this::mapToEventResponse);
    }

    /**
     * Update ROI metrics asynchronously.
     */
    @Async
    @Transactional
    public void updateMetricsAsync(UUID organizationId, UUID articleId, Integer pageviews,
                                   Integer avgTimeOnPage, BigDecimal bounceRate) {
        contentRoiRepository.findByOrganization_IdAndArticle_Id(organizationId, articleId)
                .ifPresent(roi -> {
                    if (pageviews != null) {
                        roi.setTotalPageviews(roi.getTotalPageviews() + pageviews);
                    }
                    if (avgTimeOnPage != null) {
                        roi.setAvgTimeOnPage(avgTimeOnPage);
                    }
                    if (bounceRate != null) {
                        roi.setBounceRate(bounceRate);
                    }
                    roi.recalculate();
                    contentRoiRepository.save(roi);
                });
    }

    // Helper methods

    private void verifyOrganizationAccess(UUID organizationId, UUID userId) {
        // In a real implementation, this would verify user has access to the organization
        if (!organizationRepository.existsById(organizationId)) {
            throw new ResourceNotFoundException("Organization", "id", organizationId);
        }
    }

    private List<ContentRoiDashboardResponse.RoiTrendPoint> generateRoiTrend(UUID organizationId) {
        // Generate last 6 months trend (simplified - in production would aggregate from actual data)
        List<ContentRoiDashboardResponse.RoiTrendPoint> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            trend.add(ContentRoiDashboardResponse.RoiTrendPoint.builder()
                    .period(month.getMonth().toString().substring(0, 3) + " " + month.getYear())
                    .investment(BigDecimal.ZERO)
                    .revenue(BigDecimal.ZERO)
                    .roi(BigDecimal.ZERO)
                    .build());
        }

        return trend;
    }

    private ContentRoiResponse mapToRoiResponse(ContentRoi roi) {
        return ContentRoiResponse.builder()
                .id(roi.getId())
                .articleId(roi.getArticle().getId())
                .articleTitle(roi.getArticle().getTitle())
                .articleSlug(roi.getArticle().getSlug())
                .creationCost(roi.getCreationCost())
                .aiCost(roi.getAiCost())
                .timeSpentMinutes(roi.getTimeSpentMinutes())
                .estimatedHourlyRate(roi.getEstimatedHourlyRate())
                .totalCost(roi.getTotalCost())
                .totalPageviews(roi.getTotalPageviews())
                .uniqueVisitors(roi.getUniqueVisitors())
                .avgTimeOnPage(roi.getAvgTimeOnPage())
                .bounceRate(roi.getBounceRate())
                .scrollDepthAvg(roi.getScrollDepthAvg())
                .socialShares(roi.getSocialShares())
                .comments(roi.getComments())
                .backlinksEarned(roi.getBacklinksEarned())
                .leadsCaptured(roi.getLeadsCaptured())
                .leadsValue(roi.getLeadsValue())
                .customersConverted(roi.getCustomersConverted())
                .revenueAttributed(roi.getRevenueAttributed())
                .roiPercentage(roi.getRoiPercentage())
                .roiMultiplier(roi.getRoiMultiplier())
                .daysToFirstLead(roi.getDaysToFirstLead())
                .daysToFirstConversion(roi.getDaysToFirstConversion())
                .trackingStartedAt(roi.getTrackingStartedAt())
                .lastCalculatedAt(roi.getLastCalculatedAt())
                .build();
    }

    private AttributionEventResponse mapToEventResponse(RoiAttributionEvent event) {
        return AttributionEventResponse.builder()
                .id(event.getId())
                .contentRoiId(event.getContentRoi().getId())
                .articleId(event.getContentRoi().getArticle().getId())
                .articleTitle(event.getContentRoi().getArticle().getTitle())
                .eventType(event.getEventType().name())
                .leadId(event.getLead() != null ? event.getLead().getId() : null)
                .sessionId(event.getSessionId())
                .attributionModel(event.getAttributionModel().name())
                .attributionWeight(event.getAttributionWeight())
                .attributedValue(event.getAttributedValue())
                .eventData(event.getEventData())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
