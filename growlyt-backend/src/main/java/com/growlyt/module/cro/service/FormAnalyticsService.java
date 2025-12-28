package com.growlyt.module.cro.service;

import com.growlyt.module.cro.dto.FormAnalyticsResponse;
import com.growlyt.module.cro.dto.TrackFormEventRequest;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for form analytics.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormAnalyticsService {

    private final FormAnalyticsRepository analyticsRepository;
    private final FormEventRepository eventRepository;

    /**
     * Track a form event.
     */
    @Transactional
    public void trackEvent(UUID organizationId, TrackFormEventRequest request) {
        FormEvent event = FormEvent.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .formId(request.getFormId())
                .visitorId(request.getVisitorId())
                .sessionId(request.getSessionId())
                .eventType(request.getEventType())
                .fieldName(request.getFieldName())
                .fieldType(request.getFieldType())
                .timeSpent(request.getTimeSpent())
                .errorMessage(request.getErrorMessage())
                .pageUrl(request.getPageUrl())
                .build();

        eventRepository.save(event);
        log.debug("Tracked form event: {} for form {}", request.getEventType(), request.getFormId());
    }

    /**
     * Batch track form events.
     */
    @Transactional
    public void batchTrackEvents(UUID organizationId, List<TrackFormEventRequest> requests) {
        List<FormEvent> events = requests.stream()
                .map(request -> FormEvent.builder()
                        .organizationId(organizationId)
                        .websiteId(request.getWebsiteId())
                        .formId(request.getFormId())
                        .visitorId(request.getVisitorId())
                        .sessionId(request.getSessionId())
                        .eventType(request.getEventType())
                        .fieldName(request.getFieldName())
                        .fieldType(request.getFieldType())
                        .timeSpent(request.getTimeSpent())
                        .errorMessage(request.getErrorMessage())
                        .pageUrl(request.getPageUrl())
                        .build())
                .collect(Collectors.toList());

        eventRepository.saveAll(events);
        log.info("Batch tracked {} form events", events.size());
    }

    /**
     * Get form analytics for a website.
     */
    @Transactional(readOnly = true)
    public List<FormAnalyticsResponse> getFormAnalytics(UUID websiteId, LocalDate startDate, LocalDate endDate) {
        List<FormAnalytics> analytics = analyticsRepository.findByWebsiteAndDateRange(websiteId, startDate, endDate);

        // Group by form ID and aggregate
        Map<String, List<FormAnalytics>> byForm = analytics.stream()
                .collect(Collectors.groupingBy(FormAnalytics::getFormId));

        return byForm.entrySet().stream()
                .map(entry -> aggregateFormAnalytics(entry.getKey(), entry.getValue(), startDate, endDate))
                .collect(Collectors.toList());
    }

    /**
     * Get analytics for a specific form.
     */
    @Transactional(readOnly = true)
    public FormAnalyticsResponse getFormAnalytics(UUID websiteId, String formId, LocalDate startDate, LocalDate endDate) {
        List<FormAnalytics> analytics = analyticsRepository.findByWebsiteAndFormAndDateRange(websiteId, formId, startDate, endDate);

        if (analytics.isEmpty()) {
            return FormAnalyticsResponse.builder()
                    .websiteId(websiteId)
                    .formId(formId)
                    .startDate(startDate)
                    .endDate(endDate)
                    .totalViews(0)
                    .totalStarts(0)
                    .totalSubmissions(0)
                    .totalAbandons(0)
                    .startRate(0.0)
                    .conversionRate(0.0)
                    .abandonmentRate(0.0)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();
        }

        return aggregateFormAnalytics(formId, analytics, startDate, endDate);
    }

    /**
     * Get available forms with analytics.
     */
    @Transactional(readOnly = true)
    public List<String> getAvailableForms(UUID websiteId) {
        return analyticsRepository.findDistinctFormIdsByWebsite(websiteId);
    }

    /**
     * Get form performance summary.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getFormPerformanceSummary(UUID websiteId, LocalDate startDate, LocalDate endDate) {
        Object[] metrics = analyticsRepository.sumMetricsByWebsiteAndDateRange(websiteId, startDate, endDate);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalViews", metrics[0] != null ? ((Number) metrics[0]).longValue() : 0L);
        summary.put("totalSubmissions", metrics[1] != null ? ((Number) metrics[1]).longValue() : 0L);

        long views = summary.get("totalViews") != null ? (Long) summary.get("totalViews") : 0L;
        long submissions = summary.get("totalSubmissions") != null ? (Long) summary.get("totalSubmissions") : 0L;

        summary.put("overallConversionRate", views > 0 ? (double) submissions / views : 0.0);

        return summary;
    }

    /**
     * Aggregate raw events into form analytics (scheduled job).
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void aggregateEvents() {
        log.info("Starting form event aggregation");
        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);
        LocalDate today = LocalDate.now();

        // Get all events grouped by form
        List<FormEvent> events = eventRepository.findAll();

        Map<String, List<FormEvent>> byForm = events.stream()
                .collect(Collectors.groupingBy(e -> e.getWebsiteId() + "|" + e.getFormId()));

        for (Map.Entry<String, List<FormEvent>> entry : byForm.entrySet()) {
            List<FormEvent> formEvents = entry.getValue();
            if (formEvents.isEmpty()) continue;

            FormEvent sample = formEvents.get(0);

            // Find or create analytics record
            Optional<FormAnalytics> existing = analyticsRepository.findByWebsiteIdAndFormIdAndDateBucket(
                    sample.getWebsiteId(), sample.getFormId(), today);

            FormAnalytics analytics;
            if (existing.isPresent()) {
                analytics = existing.get();
            } else {
                analytics = FormAnalytics.builder()
                        .organizationId(sample.getOrganizationId())
                        .websiteId(sample.getWebsiteId())
                        .formId(sample.getFormId())
                        .pageUrl(sample.getPageUrl())
                        .dateBucket(today)
                        .totalViews(0)
                        .totalStarts(0)
                        .totalSubmissions(0)
                        .totalAbandons(0)
                        .fieldAnalytics(new ArrayList<>())
                        .dropOffPoints(new ArrayList<>())
                        .build();
            }

            // Count events by type
            Map<FormEventType, Long> eventCounts = formEvents.stream()
                    .collect(Collectors.groupingBy(FormEvent::getEventType, Collectors.counting()));

            analytics.setTotalViews(analytics.getTotalViews() + eventCounts.getOrDefault(FormEventType.VIEW, 0L).intValue());
            analytics.setTotalStarts(analytics.getTotalStarts() + eventCounts.getOrDefault(FormEventType.START, 0L).intValue());
            analytics.setTotalSubmissions(analytics.getTotalSubmissions() + eventCounts.getOrDefault(FormEventType.SUBMIT, 0L).intValue());
            analytics.setTotalAbandons(analytics.getTotalAbandons() + eventCounts.getOrDefault(FormEventType.ABANDON, 0L).intValue());

            // Calculate field analytics
            List<Map<String, Object>> fieldAnalytics = calculateFieldAnalytics(formEvents);
            analytics.setFieldAnalytics(fieldAnalytics);

            // Calculate drop-off points
            List<Map<String, Object>> dropOffPoints = calculateDropOffPoints(formEvents);
            analytics.setDropOffPoints(dropOffPoints);

            // Calculate average time to complete
            List<FormEvent> submits = formEvents.stream()
                    .filter(e -> e.getEventType() == FormEventType.SUBMIT)
                    .collect(Collectors.toList());

            if (!submits.isEmpty()) {
                int totalTime = formEvents.stream()
                        .filter(e -> e.getTimeSpent() != null)
                        .mapToInt(FormEvent::getTimeSpent)
                        .sum();
                analytics.setAvgTimeToComplete(totalTime / submits.size());
            }

            analyticsRepository.save(analytics);
        }

        // Clean up old events
        eventRepository.deleteOldEvents(cutoff);
        log.info("Completed form event aggregation");
    }

    // Private helper methods

    private FormAnalyticsResponse aggregateFormAnalytics(String formId, List<FormAnalytics> analytics, LocalDate startDate, LocalDate endDate) {
        int totalViews = analytics.stream().mapToInt(FormAnalytics::getTotalViews).sum();
        int totalStarts = analytics.stream().mapToInt(FormAnalytics::getTotalStarts).sum();
        int totalSubmissions = analytics.stream().mapToInt(FormAnalytics::getTotalSubmissions).sum();
        int totalAbandons = analytics.stream().mapToInt(FormAnalytics::getTotalAbandons).sum();

        double startRate = totalViews > 0 ? (double) totalStarts / totalViews : 0.0;
        double conversionRate = totalViews > 0 ? (double) totalSubmissions / totalViews : 0.0;
        double abandonmentRate = totalStarts > 0 ? (double) totalAbandons / totalStarts : 0.0;

        // Get the most recent analytics for field details
        FormAnalytics latest = analytics.get(0);

        return FormAnalyticsResponse.builder()
                .id(latest.getId())
                .websiteId(latest.getWebsiteId())
                .formId(formId)
                .pageUrl(latest.getPageUrl())
                .startDate(startDate)
                .endDate(endDate)
                .totalViews(totalViews)
                .totalStarts(totalStarts)
                .totalSubmissions(totalSubmissions)
                .totalAbandons(totalAbandons)
                .startRate(startRate)
                .conversionRate(conversionRate)
                .abandonmentRate(abandonmentRate)
                .avgTimeToComplete(latest.getAvgTimeToComplete())
                .fieldAnalytics(latest.getFieldAnalytics())
                .dropOffPoints(latest.getDropOffPoints())
                .build();
    }

    private List<Map<String, Object>> calculateFieldAnalytics(List<FormEvent> events) {
        Map<String, List<FormEvent>> byField = events.stream()
                .filter(e -> e.getFieldName() != null)
                .collect(Collectors.groupingBy(FormEvent::getFieldName));

        return byField.entrySet().stream()
                .map(entry -> {
                    List<FormEvent> fieldEvents = entry.getValue();
                    Map<String, Object> fieldStats = new HashMap<>();
                    fieldStats.put("name", entry.getKey());
                    fieldStats.put("type", fieldEvents.get(0).getFieldType());

                    long focusCount = fieldEvents.stream().filter(e -> e.getEventType() == FormEventType.FIELD_FOCUS).count();
                    long blurCount = fieldEvents.stream().filter(e -> e.getEventType() == FormEventType.FIELD_BLUR).count();
                    long errorCount = fieldEvents.stream().filter(e -> e.getEventType() == FormEventType.FIELD_ERROR).count();

                    fieldStats.put("interactionRate", focusCount > 0 ? (double) blurCount / focusCount : 0.0);
                    fieldStats.put("errorRate", blurCount > 0 ? (double) errorCount / blurCount : 0.0);

                    int avgTime = (int) fieldEvents.stream()
                            .filter(e -> e.getTimeSpent() != null)
                            .mapToInt(FormEvent::getTimeSpent)
                            .average()
                            .orElse(0);
                    fieldStats.put("avgTime", avgTime);

                    return fieldStats;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> calculateDropOffPoints(List<FormEvent> events) {
        // Group abandons by the last field they interacted with
        List<FormEvent> abandons = events.stream()
                .filter(e -> e.getEventType() == FormEventType.ABANDON)
                .collect(Collectors.toList());

        Map<String, Long> dropOffByField = new HashMap<>();

        for (FormEvent abandon : abandons) {
            // Find the last field this visitor interacted with
            String lastField = events.stream()
                    .filter(e -> e.getVisitorId().equals(abandon.getVisitorId()))
                    .filter(e -> e.getEventType() == FormEventType.FIELD_BLUR || e.getEventType() == FormEventType.FIELD_ERROR)
                    .filter(e -> e.getFieldName() != null)
                    .reduce((a, b) -> b) // Get last one
                    .map(FormEvent::getFieldName)
                    .orElse("unknown");

            dropOffByField.merge(lastField, 1L, Long::sum);
        }

        long totalDropOffs = dropOffByField.values().stream().mapToLong(Long::longValue).sum();

        return dropOffByField.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> dropOff = new HashMap<>();
                    dropOff.put("afterField", entry.getKey());
                    dropOff.put("count", entry.getValue());
                    dropOff.put("percentage", totalDropOffs > 0 ? (double) entry.getValue() / totalDropOffs * 100 : 0.0);
                    return dropOff;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("count"), (Long) a.get("count")))
                .collect(Collectors.toList());
    }
}
