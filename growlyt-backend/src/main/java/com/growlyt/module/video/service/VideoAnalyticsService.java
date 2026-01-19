package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for video analytics aggregation and reporting.
 * Syncs with platform APIs and provides unified analytics view.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoAnalyticsService {

    private final PublishedVideoRepository publishedVideoRepository;
    private final VideoAnalyticsSnapshotRepository snapshotRepository;
    private final VideoProjectRepository projectRepository;
    private final VideoPlatformConnectionRepository connectionRepository;

    /**
     * Get comprehensive analytics for the organization.
     */
    @Transactional(readOnly = true)
    public VideoAnalyticsResponse getAnalytics(UUID organizationId, String period) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = calculateStartDate(period, endDate);

        // Get overview metrics
        VideoAnalyticsResponse.OverviewMetrics overview = calculateOverviewMetrics(organizationId, startDate, endDate);

        // Get metrics by platform
        List<VideoAnalyticsResponse.PlatformMetrics> byPlatform = calculatePlatformMetrics(organizationId);

        // Get timeline data
        List<VideoAnalyticsResponse.DailyMetrics> timeline = calculateTimelineMetrics(organizationId, startDate, endDate);

        // Get top performers
        List<VideoAnalyticsResponse.TopVideo> topPerformers = getTopPerformingVideos(organizationId, 10);

        return VideoAnalyticsResponse.builder()
                .overview(overview)
                .byPlatform(byPlatform)
                .timeline(timeline)
                .topPerformers(topPerformers)
                .build();
    }

    /**
     * Get analytics for a specific video.
     */
    @Transactional(readOnly = true)
    public VideoDetailedAnalyticsResponse getVideoAnalytics(UUID videoId, UUID organizationId) {
        PublishedVideo video = publishedVideoRepository.findById(videoId)
                .filter(v -> v.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + videoId));

        // Get historical snapshots
        List<VideoAnalyticsSnapshot> snapshots = snapshotRepository
                .findByPublishedVideoIdOrderBySnapshotDateDesc(videoId);

        List<VideoDetailedAnalyticsResponse.DailySnapshot> history = snapshots.stream()
                .map(s -> VideoDetailedAnalyticsResponse.DailySnapshot.builder()
                        .date(s.getSnapshotDate())
                        .views(s.getViews())
                        .likes(s.getLikes())
                        .comments(s.getComments())
                        .shares(s.getShares())
                        .watchTimeSeconds(s.getWatchTimeSeconds())
                        .build())
                .toList();

        return VideoDetailedAnalyticsResponse.builder()
                .videoId(video.getId())
                .title(video.getTitle())
                .platform(video.getPlatform())
                .platformUrl(video.getPlatformUrl())
                .publishedAt(video.getPublishedAt())
                .totalViews(video.getViewCount())
                .totalLikes(video.getLikeCount())
                .totalComments(video.getCommentCount())
                .totalShares(video.getShareCount())
                .totalWatchTimeSeconds(video.getWatchTimeSeconds())
                .avgViewDurationSeconds(video.getAvgViewDurationSeconds())
                .avgViewPercentage(video.getAvgViewPercentage())
                .clickThroughRate(video.getClickThroughRate())
                .subscribersGained(video.getSubscribersGained())
                .subscribersLost(video.getSubscribersLost())
                .engagementRate(BigDecimal.valueOf(video.getEngagementRate()))
                .impressions(video.getImpressions())
                .history(history)
                .lastSyncedAt(video.getLastSyncedAt())
                .build();
    }

    /**
     * Get comparison analytics between videos.
     */
    @Transactional(readOnly = true)
    public VideoComparisonResponse compareVideos(UUID organizationId, List<UUID> videoIds) {
        List<PublishedVideo> videos = videoIds.stream()
                .map(id -> publishedVideoRepository.findById(id)
                        .filter(v -> v.getOrganization().getId().equals(organizationId))
                        .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id)))
                .toList();

        List<VideoComparisonResponse.VideoMetrics> metrics = videos.stream()
                .map(v -> VideoComparisonResponse.VideoMetrics.builder()
                        .videoId(v.getId())
                        .title(v.getTitle())
                        .platform(v.getPlatform())
                        .views(v.getViewCount())
                        .likes(v.getLikeCount())
                        .comments(v.getCommentCount())
                        .watchTimeHours(v.getWatchTimeSeconds() != null ?
                                v.getWatchTimeSeconds() / 3600.0 : 0.0)
                        .engagementRate(v.getEngagementRate())
                        .build())
                .toList();

        // Calculate averages
        double avgViews = metrics.stream().mapToInt(m -> m.getViews() != null ? m.getViews() : 0).average().orElse(0);
        double avgEngagement = metrics.stream().mapToDouble(m -> m.getEngagementRate() != null ? m.getEngagementRate() : 0).average().orElse(0);

        return VideoComparisonResponse.builder()
                .videos(metrics)
                .averageViews(avgViews)
                .averageEngagementRate(avgEngagement)
                .build();
    }

    /**
     * Get performance insights and recommendations.
     */
    @Transactional(readOnly = true)
    public PerformanceInsightsResponse getInsights(UUID organizationId) {
        List<PublishedVideo> recentVideos = publishedVideoRepository
                .findTopPerformingByOrganizationId(organizationId, PageRequest.of(0, 50));

        List<String> insights = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        // Analyze performance patterns
        if (!recentVideos.isEmpty()) {
            // Best performing day analysis
            Map<String, Long> viewsByDayOfWeek = new HashMap<>();
            // Simplified: in production, analyze publish date patterns

            // Platform performance
            Map<String, Double> platformEngagement = recentVideos.stream()
                    .collect(Collectors.groupingBy(
                            PublishedVideo::getPlatform,
                            Collectors.averagingDouble(PublishedVideo::getEngagementRate)));

            String bestPlatform = platformEngagement.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);

            if (bestPlatform != null) {
                insights.add("Your videos perform best on " + bestPlatform +
                        " with an average engagement rate of " +
                        String.format("%.2f%%", platformEngagement.get(bestPlatform)));
            }

            // Average video length analysis
            double avgViewDuration = recentVideos.stream()
                    .filter(v -> v.getAvgViewDurationSeconds() != null)
                    .mapToInt(PublishedVideo::getAvgViewDurationSeconds)
                    .average()
                    .orElse(0);

            if (avgViewDuration > 0) {
                if (avgViewDuration < 60) {
                    recommendations.add("Consider creating longer content - viewers are watching for only " +
                            String.format("%.0f seconds", avgViewDuration) + " on average");
                } else {
                    insights.add("Great retention! Average view duration is " +
                            String.format("%.0f seconds", avgViewDuration));
                }
            }

            // Engagement recommendations
            double avgEngagement = recentVideos.stream()
                    .mapToDouble(PublishedVideo::getEngagementRate)
                    .average()
                    .orElse(0);

            if (avgEngagement < 5) {
                recommendations.add("Try adding calls-to-action in your videos to boost engagement");
                recommendations.add("Consider asking questions in your video descriptions to encourage comments");
            }

            // Consistency recommendation
            insights.add("You've published " + recentVideos.size() + " videos recently");
            if (recentVideos.size() < 10) {
                recommendations.add("Increase posting frequency to grow your audience faster");
            }
        } else {
            insights.add("No published videos yet. Start publishing to see analytics!");
            recommendations.add("Create and publish your first video to start building your audience");
        }

        return PerformanceInsightsResponse.builder()
                .insights(insights)
                .recommendations(recommendations)
                .analyzedVideos(recentVideos.size())
                .generatedAt(LocalDate.now())
                .build();
    }

    /**
     * Sync analytics from platforms (called by scheduler).
     */
    @Transactional
    public SyncResultResponse syncAnalytics(UUID organizationId) {
        List<PublishedVideo> videosToSync = publishedVideoRepository
                .findNeedingSync(java.time.Instant.now().minusSeconds(3600));

        int synced = 0;
        int failed = 0;

        for (PublishedVideo video : videosToSync) {
            if (!video.getOrganization().getId().equals(organizationId)) continue;

            try {
                // In production: call platform APIs to get real metrics
                // For now, simulate with random increments
                simulateSyncFromPlatform(video);
                synced++;
            } catch (Exception e) {
                log.error("Failed to sync video {}: {}", video.getId(), e.getMessage());
                failed++;
            }
        }

        log.info("Analytics sync completed for organization {}: {} synced, {} failed",
                organizationId, synced, failed);

        return SyncResultResponse.builder()
                .totalVideos(videosToSync.size())
                .syncedSuccessfully(synced)
                .failedToSync(failed)
                .syncedAt(java.time.Instant.now())
                .build();
    }

    private void simulateSyncFromPlatform(PublishedVideo video) {
        // Simulate incremental views (in production, fetch from YouTube/TikTok APIs)
        int viewIncrement = new Random().nextInt(100);
        int likeIncrement = new Random().nextInt(10);

        video.updateAnalytics(
                video.getViewCount() + viewIncrement,
                video.getLikeCount() + likeIncrement,
                video.getCommentCount() + new Random().nextInt(5),
                video.getShareCount() + new Random().nextInt(3),
                video.getWatchTimeSeconds() + viewIncrement * 30L
        );
        publishedVideoRepository.save(video);

        // Create daily snapshot
        VideoAnalyticsSnapshot snapshot = VideoAnalyticsSnapshot.builder()
                .publishedVideo(video)
                .organization(video.getOrganization())
                .snapshotDate(LocalDate.now())
                .views(viewIncrement)
                .likes(likeIncrement)
                .comments(new Random().nextInt(5))
                .shares(new Random().nextInt(3))
                .watchTimeSeconds((long) (viewIncrement * 30))
                .build();
        snapshotRepository.save(snapshot);
    }

    // ========== Helper Methods ==========

    private LocalDate calculateStartDate(String period, LocalDate endDate) {
        if (period == null) period = "30d";

        return switch (period.toLowerCase()) {
            case "7d" -> endDate.minusDays(7);
            case "30d" -> endDate.minusDays(30);
            case "90d" -> endDate.minusDays(90);
            case "1y" -> endDate.minusYears(1);
            default -> endDate.minusDays(30);
        };
    }

    private VideoAnalyticsResponse.OverviewMetrics calculateOverviewMetrics(
            UUID organizationId, LocalDate startDate, LocalDate endDate) {

        Object[] stats = publishedVideoRepository.getAggregatedStatsForOrganization(organizationId);

        Long totalViews = 0L;
        Long totalLikes = 0L;
        Long totalComments = 0L;
        Long totalShares = 0L;
        Long totalWatchTime = 0L;
        Long totalVideos = 0L;

        if (stats != null && stats.length > 0 && stats[0] != null) {
            totalViews = ((Number) stats[0]).longValue();
            totalLikes = stats[1] != null ? ((Number) stats[1]).longValue() : 0L;
            totalComments = stats[2] != null ? ((Number) stats[2]).longValue() : 0L;
            totalShares = stats[3] != null ? ((Number) stats[3]).longValue() : 0L;
            totalWatchTime = stats[4] != null ? ((Number) stats[4]).longValue() : 0L;
            totalVideos = stats[5] != null ? ((Number) stats[5]).longValue() : 0L;
        }

        double avgEngagement = totalViews > 0 ?
                (double) (totalLikes + totalComments + totalShares) / totalViews * 100 : 0;

        return VideoAnalyticsResponse.OverviewMetrics.builder()
                .totalViews(totalViews)
                .totalWatchTimeSeconds(totalWatchTime)
                .totalWatchTimeHours(totalWatchTime / 3600.0)
                .totalLikes(totalLikes)
                .totalComments(totalComments)
                .totalShares(totalShares)
                .avgEngagementRate(avgEngagement)
                .totalVideos(totalVideos.intValue())
                .viewsChange(0.0) // Would calculate from historical data
                .watchTimeChange(0.0)
                .engagementChange(0.0)
                .build();
    }

    private List<VideoAnalyticsResponse.PlatformMetrics> calculatePlatformMetrics(UUID organizationId) {
        List<Object[]> platformStats = publishedVideoRepository.getStatsByPlatformForOrganization(organizationId);

        long totalViews = platformStats.stream()
                .mapToLong(row -> row[1] != null ? ((Number) row[1]).longValue() : 0)
                .sum();

        return platformStats.stream()
                .map(row -> {
                    String platform = (String) row[0];
                    long views = row[1] != null ? ((Number) row[1]).longValue() : 0;
                    long likes = row[2] != null ? ((Number) row[2]).longValue() : 0;
                    long count = row[3] != null ? ((Number) row[3]).longValue() : 0;
                    double percentage = totalViews > 0 ? (double) views / totalViews * 100 : 0;

                    return VideoAnalyticsResponse.PlatformMetrics.builder()
                            .platform(platform)
                            .views(views)
                            .likes(likes)
                            .videoCount((int) count)
                            .percentage(percentage)
                            .build();
                })
                .toList();
    }

    private List<VideoAnalyticsResponse.DailyMetrics> calculateTimelineMetrics(
            UUID organizationId, LocalDate startDate, LocalDate endDate) {

        List<Object[]> dailyData = snapshotRepository.getDailyMetricsByOrganization(
                organizationId, startDate, endDate);

        return dailyData.stream()
                .map(row -> VideoAnalyticsResponse.DailyMetrics.builder()
                        .date((LocalDate) row[0])
                        .views(row[1] != null ? ((Number) row[1]).longValue() : 0)
                        .watchTimeSeconds(row[2] != null ? ((Number) row[2]).longValue() : 0)
                        .build())
                .toList();
    }

    private List<VideoAnalyticsResponse.TopVideo> getTopPerformingVideos(UUID organizationId, int limit) {
        List<PublishedVideo> topVideos = publishedVideoRepository
                .findTopPerformingByOrganizationId(organizationId, PageRequest.of(0, limit));

        return topVideos.stream()
                .map(v -> VideoAnalyticsResponse.TopVideo.builder()
                        .id(v.getId().toString())
                        .title(v.getTitle())
                        .thumbnailUrl(v.getThumbnailUrl())
                        .platform(v.getPlatform())
                        .platformUrl(v.getPlatformUrl())
                        .viewCount(v.getViewCount())
                        .watchTimeHours(v.getWatchTimeSeconds() != null ? v.getWatchTimeSeconds() / 3600.0 : 0.0)
                        .engagementCount(
                                (v.getLikeCount() != null ? v.getLikeCount() : 0) +
                                        (v.getCommentCount() != null ? v.getCommentCount() : 0) +
                                        (v.getShareCount() != null ? v.getShareCount() : 0))
                        .avgViewPercentage(v.getAvgViewPercentage())
                        .build())
                .toList();
    }

    // ========== Response DTOs ==========

    @lombok.Data
    @lombok.Builder
    public static class VideoDetailedAnalyticsResponse {
        private UUID videoId;
        private String title;
        private String platform;
        private String platformUrl;
        private java.time.Instant publishedAt;
        private Integer totalViews;
        private Integer totalLikes;
        private Integer totalComments;
        private Integer totalShares;
        private Long totalWatchTimeSeconds;
        private Integer avgViewDurationSeconds;
        private BigDecimal avgViewPercentage;
        private BigDecimal clickThroughRate;
        private Integer subscribersGained;
        private Integer subscribersLost;
        private BigDecimal engagementRate;
        private Integer impressions;
        private List<DailySnapshot> history;
        private java.time.Instant lastSyncedAt;

        @lombok.Data
        @lombok.Builder
        public static class DailySnapshot {
            private LocalDate date;
            private Integer views;
            private Integer likes;
            private Integer comments;
            private Integer shares;
            private Long watchTimeSeconds;
        }
    }

    @lombok.Data
    @lombok.Builder
    public static class VideoComparisonResponse {
        private List<VideoMetrics> videos;
        private Double averageViews;
        private Double averageEngagementRate;

        @lombok.Data
        @lombok.Builder
        public static class VideoMetrics {
            private UUID videoId;
            private String title;
            private String platform;
            private Integer views;
            private Integer likes;
            private Integer comments;
            private Double watchTimeHours;
            private Double engagementRate;
        }
    }

    @lombok.Data
    @lombok.Builder
    public static class PerformanceInsightsResponse {
        private List<String> insights;
        private List<String> recommendations;
        private Integer analyzedVideos;
        private LocalDate generatedAt;
    }

    @lombok.Data
    @lombok.Builder
    public static class SyncResultResponse {
        private Integer totalVideos;
        private Integer syncedSuccessfully;
        private Integer failedToSync;
        private java.time.Instant syncedAt;
    }
}
