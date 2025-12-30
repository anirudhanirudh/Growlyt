package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.RevenueAttributionMapper;
import com.growlyt.module.reporting.repository.RevenueAttributionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for revenue attribution analysis.
 * Supports multiple attribution models: first touch, last touch, linear, time decay.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RevenueAttributionService {

    private final RevenueAttributionRepository attributionRepository;
    private final RevenueAttributionMapper attributionMapper;

    /**
     * Record a new revenue attribution when a deal is closed.
     */
    @Transactional
    public RevenueAttributionResponse recordAttribution(UUID organizationId, UUID leadId, String dealId,
                                                        BigDecimal dealValue, Instant dealClosedAt,
                                                        List<Map<String, Object>> touchpoints,
                                                        AttributionModel model) {
        // Validate touchpoints
        if (touchpoints == null || touchpoints.isEmpty()) {
            throw new IllegalArgumentException("At least one touchpoint is required");
        }

        // Identify first and last touch content
        UUID firstTouchContentId = extractContentId(touchpoints.get(0));
        UUID lastTouchContentId = extractContentId(touchpoints.get(touchpoints.size() - 1));

        // Calculate attributed content based on model
        List<Map<String, Object>> attributedContent = calculateAttribution(
                touchpoints, dealValue, model);

        RevenueAttribution attribution = RevenueAttribution.builder()
                .organizationId(organizationId)
                .leadId(leadId)
                .dealId(dealId)
                .dealValue(dealValue)
                .dealClosedAt(dealClosedAt != null ? dealClosedAt : Instant.now())
                .attributionModel(model)
                .touchpoints(touchpoints)
                .firstTouchContentId(firstTouchContentId)
                .lastTouchContentId(lastTouchContentId)
                .attributedContent(attributedContent)
                .build();

        RevenueAttribution saved = attributionRepository.save(attribution);
        log.info("Recorded revenue attribution {} for lead {} with deal value {}",
                saved.getId(), leadId, dealValue);

        return buildFullResponse(saved);
    }

    /**
     * Get an attribution by ID.
     */
    @Transactional(readOnly = true)
    public RevenueAttributionResponse getAttribution(UUID attributionId) {
        RevenueAttribution attribution = attributionRepository.findById(attributionId)
                .orElseThrow(() -> new EntityNotFoundException("Attribution not found: " + attributionId));
        return buildFullResponse(attribution);
    }

    /**
     * Get all attributions for an organization.
     */
    @Transactional(readOnly = true)
    public Page<RevenueAttributionResponse> getAttributions(UUID organizationId, Pageable pageable) {
        Page<RevenueAttribution> attributions = attributionRepository.findByOrganizationId(
                organizationId, pageable);
        return attributions.map(this::buildFullResponse);
    }

    /**
     * Get attributions for a lead.
     */
    @Transactional(readOnly = true)
    public List<RevenueAttributionResponse> getAttributionsForLead(UUID leadId) {
        List<RevenueAttribution> attributions = attributionRepository.findByLeadId(leadId);
        return attributions.stream()
                .map(this::buildFullResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get attributions for a content piece (first touch).
     */
    @Transactional(readOnly = true)
    public List<RevenueAttributionResponse> getAttributionsForContent(UUID contentId) {
        List<RevenueAttribution> attributions = new ArrayList<>();
        attributions.addAll(attributionRepository.findByFirstTouchContentId(contentId));
        attributions.addAll(attributionRepository.findByLastTouchContentId(contentId));

        // Remove duplicates
        return attributions.stream()
                .distinct()
                .map(this::buildFullResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get revenue overview for a date range.
     */
    @Transactional(readOnly = true)
    public RevenueOverviewResponse getRevenueOverview(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        Instant startInstant = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endInstant = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

        // Get total revenue
        BigDecimal totalRevenue = attributionRepository.sumRevenueByDateRange(
                organizationId, startInstant, endInstant);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        // Get previous period for comparison
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDate prevStartDate = startDate.minusDays(daysBetween);
        LocalDate prevEndDate = startDate.minusDays(1);
        Instant prevStartInstant = prevStartDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant prevEndInstant = prevEndDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

        BigDecimal prevRevenue = attributionRepository.sumRevenueByDateRange(
                organizationId, prevStartInstant, prevEndInstant);
        if (prevRevenue == null) prevRevenue = BigDecimal.ZERO;

        BigDecimal revenueChange = totalRevenue.subtract(prevRevenue);
        BigDecimal changePercentage = prevRevenue.compareTo(BigDecimal.ZERO) > 0
                ? revenueChange.divide(prevRevenue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        // Get deal count and average
        long dealsCount = attributionRepository.countDealsByDateRange(
                organizationId, startInstant, endInstant);
        BigDecimal avgDealValue = attributionRepository.avgDealValueByDateRange(
                organizationId, startInstant, endInstant);
        if (avgDealValue == null) avgDealValue = BigDecimal.ZERO;

        // Get top content by revenue
        List<Object[]> topContentData = attributionRepository.sumRevenueByFirstTouchContent(
                organizationId, startInstant, endInstant, PageRequest.of(0, 10));

        List<RevenueOverviewResponse.ContentRevenueItem> topContent = topContentData.stream()
                .map(row -> {
                    UUID articleId = (UUID) row[0];
                    BigDecimal revenue = (BigDecimal) row[1];
                    return RevenueOverviewResponse.ContentRevenueItem.builder()
                            .articleId(articleId)
                            .revenue(revenue)
                            .build();
                })
                .collect(Collectors.toList());

        // Build revenue timeline
        List<RevenueAttribution> attributions = attributionRepository.findByDateRange(
                organizationId, startInstant, endInstant);

        Map<LocalDate, List<RevenueAttribution>> byDate = attributions.stream()
                .filter(a -> a.getDealClosedAt() != null)
                .collect(Collectors.groupingBy(a ->
                        a.getDealClosedAt().atZone(ZoneOffset.UTC).toLocalDate()));

        List<RevenueOverviewResponse.RevenueTimePoint> timeline = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            List<RevenueAttribution> dayAttributions = byDate.getOrDefault(date, List.of());
            BigDecimal dayRevenue = dayAttributions.stream()
                    .map(RevenueAttribution::getDealValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            timeline.add(RevenueOverviewResponse.RevenueTimePoint.builder()
                    .date(date)
                    .revenue(dayRevenue)
                    .deals(dayAttributions.size())
                    .build());
        }

        return RevenueOverviewResponse.builder()
                .totalRevenue(totalRevenue)
                .revenueChange(revenueChange)
                .changePercentage(changePercentage)
                .dealsCount(dealsCount)
                .avgDealValue(avgDealValue.setScale(2, RoundingMode.HALF_UP))
                .topContentByRevenue(topContent)
                .revenueTimeline(timeline)
                .build();
    }

    /**
     * Recalculate attribution with a different model.
     */
    @Transactional
    public RevenueAttributionResponse recalculateAttribution(UUID attributionId, AttributionModel newModel) {
        RevenueAttribution attribution = attributionRepository.findById(attributionId)
                .orElseThrow(() -> new EntityNotFoundException("Attribution not found: " + attributionId));

        // Recalculate attributed content
        List<Map<String, Object>> newAttributedContent = calculateAttribution(
                attribution.getTouchpoints(),
                attribution.getDealValue(),
                newModel
        );

        attribution.setAttributionModel(newModel);
        attribution.setAttributedContent(newAttributedContent);

        RevenueAttribution saved = attributionRepository.save(attribution);
        log.info("Recalculated attribution {} with model {}", attributionId, newModel);

        return buildFullResponse(saved);
    }

    /**
     * Calculate content attribution based on model.
     */
    private List<Map<String, Object>> calculateAttribution(List<Map<String, Object>> touchpoints,
                                                           BigDecimal dealValue,
                                                           AttributionModel model) {
        if (touchpoints.isEmpty()) {
            return List.of();
        }

        // Filter to only content touchpoints
        List<Map<String, Object>> contentTouchpoints = touchpoints.stream()
                .filter(t -> "content".equals(t.get("type")) || "article".equals(t.get("type")))
                .toList();

        if (contentTouchpoints.isEmpty()) {
            return List.of();
        }

        List<Map<String, Object>> attributed = new ArrayList<>();

        switch (model) {
            case FIRST_TOUCH:
                // 100% to first content touchpoint
                Map<String, Object> first = contentTouchpoints.get(0);
                attributed.add(Map.of(
                        "article_id", first.get("entity_id"),
                        "weight", BigDecimal.ONE,
                        "value", dealValue
                ));
                break;

            case LAST_TOUCH:
                // 100% to last content touchpoint
                Map<String, Object> last = contentTouchpoints.get(contentTouchpoints.size() - 1);
                attributed.add(Map.of(
                        "article_id", last.get("entity_id"),
                        "weight", BigDecimal.ONE,
                        "value", dealValue
                ));
                break;

            case LINEAR:
                // Equal distribution across all content touchpoints
                BigDecimal weight = BigDecimal.ONE.divide(
                        BigDecimal.valueOf(contentTouchpoints.size()), 4, RoundingMode.HALF_UP);
                BigDecimal value = dealValue.divide(
                        BigDecimal.valueOf(contentTouchpoints.size()), 2, RoundingMode.HALF_UP);

                for (Map<String, Object> tp : contentTouchpoints) {
                    attributed.add(Map.of(
                            "article_id", tp.get("entity_id"),
                            "weight", weight,
                            "value", value
                    ));
                }
                break;

            case TIME_DECAY:
                // More weight to recent touchpoints (decay rate of 0.5 per touchpoint)
                double decayRate = 0.5;
                double totalWeight = 0;
                double[] weights = new double[contentTouchpoints.size()];

                for (int i = 0; i < contentTouchpoints.size(); i++) {
                    // More recent touchpoints get higher weight
                    weights[i] = Math.pow(1 + decayRate, i);
                    totalWeight += weights[i];
                }

                for (int i = 0; i < contentTouchpoints.size(); i++) {
                    BigDecimal normalizedWeight = BigDecimal.valueOf(weights[i] / totalWeight)
                            .setScale(4, RoundingMode.HALF_UP);
                    BigDecimal attributedValue = dealValue.multiply(normalizedWeight)
                            .setScale(2, RoundingMode.HALF_UP);

                    attributed.add(Map.of(
                            "article_id", contentTouchpoints.get(i).get("entity_id"),
                            "weight", normalizedWeight,
                            "value", attributedValue
                    ));
                }
                break;
        }

        return attributed;
    }

    /**
     * Extract content ID from a touchpoint.
     */
    private UUID extractContentId(Map<String, Object> touchpoint) {
        Object entityId = touchpoint.get("entity_id");
        if (entityId == null) {
            return null;
        }
        if (entityId instanceof UUID) {
            return (UUID) entityId;
        }
        try {
            return UUID.fromString(entityId.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Build a full response with touchpoint details.
     */
    private RevenueAttributionResponse buildFullResponse(RevenueAttribution attribution) {
        RevenueAttributionResponse response = attributionMapper.toResponse(attribution);

        // Map touchpoints
        if (attribution.getTouchpoints() != null) {
            List<RevenueAttributionResponse.TouchpointData> touchpointData = attribution.getTouchpoints().stream()
                    .map(tp -> RevenueAttributionResponse.TouchpointData.builder()
                            .type((String) tp.get("type"))
                            .entityId(extractContentId(tp))
                            .entityTitle((String) tp.get("title"))
                            .timestamp(parseInstant(tp.get("timestamp")))
                            .weight(parseBigDecimal(tp.get("weight")))
                            .build())
                    .collect(Collectors.toList());
            response.setTouchpoints(touchpointData);
        }

        // Map attributed content
        if (attribution.getAttributedContent() != null) {
            List<RevenueAttributionResponse.ContentAttributionItem> contentItems = attribution.getAttributedContent().stream()
                    .map(ac -> RevenueAttributionResponse.ContentAttributionItem.builder()
                            .articleId(extractContentId(Map.of("entity_id", ac.get("article_id"))))
                            .weight(parseBigDecimal(ac.get("weight")))
                            .attributedRevenue(parseBigDecimal(ac.get("value")))
                            .build())
                    .collect(Collectors.toList());
            response.setAttributedContent(contentItems);
        }

        return response;
    }

    private Instant parseInstant(Object value) {
        if (value == null) return null;
        if (value instanceof Instant) return (Instant) value;
        try {
            return Instant.parse(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return null;
        }
    }
}
