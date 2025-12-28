package com.growlyt.module.cro.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.HeatmapResponse;
import com.growlyt.module.cro.dto.TrackHeatmapEventRequest;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for heatmap data collection and retrieval.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HeatmapService {

    private final HeatmapDataRepository heatmapDataRepository;
    private final HeatmapEventRepository heatmapEventRepository;

    /**
     * Track a heatmap event.
     */
    @Transactional
    public void trackEvent(UUID organizationId, TrackHeatmapEventRequest request) {
        String pageUrlHash = hashUrl(request.getPageUrl());

        HeatmapEvent event = HeatmapEvent.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .pageUrl(request.getPageUrl())
                .pageUrlHash(pageUrlHash)
                .visitorId(request.getVisitorId())
                .sessionId(request.getSessionId())
                .eventType(request.getEventType())
                .xPosition(request.getXPosition())
                .yPosition(request.getYPosition())
                .viewportWidth(request.getViewportWidth())
                .viewportHeight(request.getViewportHeight())
                .pageHeight(request.getPageHeight())
                .elementSelector(request.getElementSelector())
                .deviceType(request.getDeviceType() != null ? request.getDeviceType() : DeviceType.DESKTOP)
                .build();

        heatmapEventRepository.save(event);
        log.debug("Tracked heatmap event: {} at ({}, {}) for {}", request.getEventType(), request.getXPosition(), request.getYPosition(), request.getPageUrl());
    }

    /**
     * Batch track heatmap events.
     */
    @Transactional
    public void batchTrackEvents(UUID organizationId, List<TrackHeatmapEventRequest> requests) {
        List<HeatmapEvent> events = requests.stream()
                .map(request -> HeatmapEvent.builder()
                        .organizationId(organizationId)
                        .websiteId(request.getWebsiteId())
                        .pageUrl(request.getPageUrl())
                        .pageUrlHash(hashUrl(request.getPageUrl()))
                        .visitorId(request.getVisitorId())
                        .sessionId(request.getSessionId())
                        .eventType(request.getEventType())
                        .xPosition(request.getXPosition())
                        .yPosition(request.getYPosition())
                        .viewportWidth(request.getViewportWidth())
                        .viewportHeight(request.getViewportHeight())
                        .pageHeight(request.getPageHeight())
                        .elementSelector(request.getElementSelector())
                        .deviceType(request.getDeviceType() != null ? request.getDeviceType() : DeviceType.DESKTOP)
                        .build())
                .collect(Collectors.toList());

        heatmapEventRepository.saveAll(events);
        log.info("Batch tracked {} heatmap events", events.size());
    }

    /**
     * Get heatmap data for a page.
     */
    @Transactional(readOnly = true)
    public HeatmapResponse getHeatmap(UUID websiteId, String pageUrl, HeatmapType type, DeviceType device, LocalDate startDate, LocalDate endDate) {
        String pageUrlHash = hashUrl(pageUrl);

        List<HeatmapData> data = heatmapDataRepository.findByWebsiteAndPageAndTypeAndDeviceAndDateRange(
                websiteId, pageUrlHash, type, device, startDate, endDate);

        if (data.isEmpty()) {
            return HeatmapResponse.builder()
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .heatmapType(type)
                    .deviceType(device)
                    .startDate(startDate)
                    .endDate(endDate)
                    .dataPoints(new ArrayList<>())
                    .totalSessions(0)
                    .build();
        }

        // Merge data points from multiple days
        List<Map<String, Object>> mergedPoints = mergeDataPoints(data);
        int totalSessions = data.stream().mapToInt(HeatmapData::getTotalSessions).sum();

        // Get viewport dimensions from most recent data
        HeatmapData latest = data.get(0);

        return HeatmapResponse.builder()
                .id(latest.getId())
                .websiteId(websiteId)
                .pageUrl(pageUrl)
                .heatmapType(type)
                .deviceType(device)
                .startDate(startDate)
                .endDate(endDate)
                .dataPoints(mergedPoints)
                .totalSessions(totalSessions)
                .viewportWidth(latest.getViewportWidth())
                .viewportHeight(latest.getViewportHeight())
                .pageHeight(latest.getPageHeight())
                .build();
    }

    /**
     * Get available pages with heatmap data.
     */
    @Transactional(readOnly = true)
    public List<String> getAvailablePages(UUID websiteId) {
        return heatmapDataRepository.findDistinctPageUrlsByWebsite(websiteId);
    }

    /**
     * Aggregate raw events into heatmap data (scheduled job).
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void aggregateEvents() {
        log.info("Starting heatmap event aggregation");
        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);
        LocalDate today = LocalDate.now();

        // Get all events from the last hour grouped by page
        List<HeatmapEvent> events = heatmapEventRepository.findAll();

        // Group by website, page, type, device
        Map<String, List<HeatmapEvent>> grouped = events.stream()
                .collect(Collectors.groupingBy(e ->
                    e.getWebsiteId() + "|" + e.getPageUrlHash() + "|" + e.getEventType() + "|" + e.getDeviceType()
                ));

        for (Map.Entry<String, List<HeatmapEvent>> entry : grouped.entrySet()) {
            List<HeatmapEvent> groupEvents = entry.getValue();
            if (groupEvents.isEmpty()) continue;

            HeatmapEvent sample = groupEvents.get(0);
            HeatmapType heatmapType = HeatmapType.valueOf(sample.getEventType().toUpperCase());

            // Find or create aggregated data
            Optional<HeatmapData> existing = heatmapDataRepository.findByWebsiteIdAndPageUrlHashAndHeatmapTypeAndDeviceTypeAndDateBucket(
                    sample.getWebsiteId(), sample.getPageUrlHash(), heatmapType, sample.getDeviceType(), today);

            HeatmapData heatmapData;
            if (existing.isPresent()) {
                heatmapData = existing.get();
            } else {
                heatmapData = HeatmapData.builder()
                        .organizationId(sample.getOrganizationId())
                        .websiteId(sample.getWebsiteId())
                        .pageUrl(sample.getPageUrl())
                        .pageUrlHash(sample.getPageUrlHash())
                        .heatmapType(heatmapType)
                        .deviceType(sample.getDeviceType())
                        .dateBucket(today)
                        .dataPoints(new ArrayList<>())
                        .totalSessions(0)
                        .viewportWidth(sample.getViewportWidth())
                        .viewportHeight(sample.getViewportHeight())
                        .pageHeight(sample.getPageHeight())
                        .build();
            }

            // Aggregate points
            Map<String, Integer> pointCounts = new HashMap<>();
            Set<String> sessions = new HashSet<>();

            for (HeatmapEvent event : groupEvents) {
                String key = event.getXPosition() + "," + event.getYPosition();
                pointCounts.merge(key, 1, Integer::sum);
                if (event.getSessionId() != null) {
                    sessions.add(event.getSessionId());
                }
            }

            // Convert to data points list
            List<Map<String, Object>> dataPoints = pointCounts.entrySet().stream()
                    .map(e -> {
                        String[] coords = e.getKey().split(",");
                        Map<String, Object> point = new HashMap<>();
                        point.put("x", Integer.parseInt(coords[0]));
                        point.put("y", Integer.parseInt(coords[1]));
                        point.put("count", e.getValue());
                        return point;
                    })
                    .collect(Collectors.toList());

            // Merge with existing data points
            List<Map<String, Object>> existingPoints = heatmapData.getDataPoints();
            Map<String, Integer> mergedCounts = new HashMap<>();

            for (Map<String, Object> point : existingPoints) {
                String key = point.get("x") + "," + point.get("y");
                mergedCounts.put(key, (Integer) point.get("count"));
            }

            for (Map<String, Object> point : dataPoints) {
                String key = point.get("x") + "," + point.get("y");
                mergedCounts.merge(key, (Integer) point.get("count"), Integer::sum);
            }

            List<Map<String, Object>> finalPoints = mergedCounts.entrySet().stream()
                    .map(e -> {
                        String[] coords = e.getKey().split(",");
                        Map<String, Object> point = new HashMap<>();
                        point.put("x", Integer.parseInt(coords[0]));
                        point.put("y", Integer.parseInt(coords[1]));
                        point.put("count", e.getValue());
                        return point;
                    })
                    .collect(Collectors.toList());

            heatmapData.setDataPoints(finalPoints);
            heatmapData.setTotalSessions(heatmapData.getTotalSessions() + sessions.size());

            heatmapDataRepository.save(heatmapData);
        }

        // Clean up old raw events
        heatmapEventRepository.deleteOldEvents(cutoff);
        log.info("Completed heatmap event aggregation");
    }

    /**
     * Delete old heatmap data.
     */
    @Scheduled(cron = "0 0 2 * * ?") // 2 AM daily
    @Transactional
    public void cleanupOldData() {
        LocalDate cutoff = LocalDate.now().minusDays(90);
        heatmapDataRepository.deleteByDateBucketBefore(cutoff);
        log.info("Cleaned up heatmap data before {}", cutoff);
    }

    // Private helper methods

    private String hashUrl(String url) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return Integer.toHexString(url.hashCode());
        }
    }

    private List<Map<String, Object>> mergeDataPoints(List<HeatmapData> dataList) {
        Map<String, Integer> mergedCounts = new HashMap<>();

        for (HeatmapData data : dataList) {
            for (Map<String, Object> point : data.getDataPoints()) {
                String key = point.get("x") + "," + point.get("y");
                int count = point.get("count") instanceof Integer ? (Integer) point.get("count") : 1;
                mergedCounts.merge(key, count, Integer::sum);
            }
        }

        return mergedCounts.entrySet().stream()
                .map(e -> {
                    String[] coords = e.getKey().split(",");
                    Map<String, Object> point = new HashMap<>();
                    point.put("x", Integer.parseInt(coords[0]));
                    point.put("y", Integer.parseInt(coords[1]));
                    point.put("count", e.getValue());
                    return point;
                })
                .sorted((a, b) -> Integer.compare((Integer) b.get("count"), (Integer) a.get("count")))
                .collect(Collectors.toList());
    }
}
