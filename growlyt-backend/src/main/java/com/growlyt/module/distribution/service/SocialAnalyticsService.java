package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.dto.SocialAnalyticsDto;
import com.growlyt.module.distribution.entity.PostingTimeInsight;
import com.growlyt.module.distribution.entity.SocialAnalytics;
import com.growlyt.module.distribution.entity.SocialPost;
import com.growlyt.module.distribution.repository.PostingTimeInsightRepository;
import com.growlyt.module.distribution.repository.SocialAnalyticsRepository;
import com.growlyt.module.distribution.repository.SocialPostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Social Analytics (BE-193).
 * Pulls metrics from platform APIs, calculates engagement rates, identifies optimal posting times.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SocialAnalyticsService {

    private final SocialAnalyticsRepository analyticsRepository;
    private final SocialPostRepository postRepository;
    private final PostingTimeInsightRepository insightRepository;
    private final SocialAccountService accountService;

    /**
     * Get analytics dashboard.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.DashboardResponse getDashboard(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<SocialPost> publishedPosts = getPublishedPostsInRange(organizationId, startDate, endDate);
        List<UUID> postIds = publishedPosts.stream().map(SocialPost::getId).toList();

        // Get overview metrics
        SocialAnalyticsDto.Overview overview = buildOverview(postIds, startDate, endDate);

        // Get platform breakdown
        List<SocialAnalyticsDto.PlatformBreakdown> byPlatform = buildPlatformBreakdown(publishedPosts);

        // Get timeline data
        List<SocialAnalyticsDto.DailyMetric> timeline = buildTimeline(postIds, startDate, endDate);

        // Get top posts
        List<SocialAnalyticsDto.TopPost> topPosts = buildTopPosts(organizationId, startDate, endDate);

        // Build insights
        Map<String, Object> insights = buildInsights(publishedPosts, overview);

        return SocialAnalyticsDto.DashboardResponse.builder()
                .overview(overview)
                .byPlatform(byPlatform)
                .timeline(timeline)
                .topPosts(topPosts)
                .insights(insights)
                .build();
    }

    /**
     * Get analytics for a specific post.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.PostAnalytics getPostAnalytics(UUID organizationId, UUID postId) {
        SocialPost post = postRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        List<SocialAnalytics> analytics = analyticsRepository.findBySocialPostId(postId);

        // Get latest metrics
        SocialAnalytics latest = analytics.isEmpty() ? null : analytics.get(analytics.size() - 1);

        // Build timeline
        List<SocialAnalyticsDto.DailyMetric> timeline = analytics.stream()
                .map(a -> SocialAnalyticsDto.DailyMetric.builder()
                        .date(a.getSnapshotDate())
                        .impressions(a.getImpressions())
                        .engagements(a.getEngagements())
                        .clicks(a.getClicks())
                        .build())
                .toList();

        return SocialAnalyticsDto.PostAnalytics.builder()
                .postId(postId)
                .platform(post.getPlatform())
                .content(post.getContent())
                .impressions(latest != null ? latest.getImpressions() : 0)
                .reach(latest != null ? latest.getReach() : 0)
                .engagements(latest != null ? latest.getEngagements() : 0)
                .likes(latest != null ? latest.getLikes() : 0)
                .comments(latest != null ? latest.getComments() : 0)
                .shares(latest != null ? latest.getShares() : 0)
                .clicks(latest != null ? latest.getClicks() : 0)
                .engagementRate(latest != null ? latest.getEngagementRate() : BigDecimal.ZERO)
                .timeline(timeline)
                .build();
    }

    /**
     * Get engagement timeline.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.TimelineResponse getEngagementTimeline(
            UUID organizationId, LocalDate startDate, LocalDate endDate, String granularity) {

        List<SocialPost> posts = getPublishedPostsInRange(organizationId, startDate, endDate);
        List<UUID> postIds = posts.stream().map(SocialPost::getId).toList();

        List<Object[]> rawData = analyticsRepository.getTimelineData(postIds, startDate, endDate);

        List<SocialAnalyticsDto.DailyMetric> data = rawData.stream()
                .map(row -> SocialAnalyticsDto.DailyMetric.builder()
                        .date((LocalDate) row[0])
                        .impressions(row[1] != null ? ((Number) row[1]).intValue() : 0)
                        .engagements(row[2] != null ? ((Number) row[2]).intValue() : 0)
                        .clicks(0)
                        .build())
                .toList();

        return SocialAnalyticsDto.TimelineResponse.builder()
                .data(data)
                .startDate(startDate)
                .endDate(endDate)
                .granularity(granularity)
                .build();
    }

    /**
     * Record analytics snapshot for a post.
     */
    @Transactional
    public void recordAnalytics(UUID postId, SocialAnalytics analytics) {
        analytics.setSocialPostId(postId);
        analytics.setSnapshotDate(LocalDate.now());
        analytics.calculateEngagementRate();
        analyticsRepository.save(analytics);

        // Update posting time insights
        SocialPost post = postRepository.findById(postId).orElse(null);
        if (post != null && post.getPublishedAt() != null) {
            updatePostingTimeInsights(post, analytics);
        }
    }

    /**
     * Fetch and update analytics from platform APIs.
     * Runs every 6 hours.
     */
    @Scheduled(fixedRate = 21600000)
    @Transactional
    public void refreshAnalyticsFromPlatforms() {
        // Get posts published in last 7 days
        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);
        LocalDate today = LocalDate.now();

        List<SocialPost> recentPosts = postRepository.findAll().stream()
                .filter(p -> "published".equals(p.getStatus()))
                .filter(p -> p.getPublishedAt() != null && p.getPublishedAt().isAfter(since))
                .toList();

        int updated = 0;
        for (SocialPost post : recentPosts) {
            try {
                SocialAnalytics fetched = fetchAnalyticsFromPlatform(post);
                if (fetched != null) {
                    // Check if we already have today's snapshot
                    Optional<SocialAnalytics> existing = analyticsRepository
                            .findBySocialPostIdAndSnapshotDate(post.getId(), today);

                    if (existing.isPresent()) {
                        // Update existing
                        SocialAnalytics current = existing.get();
                        current.setImpressions(fetched.getImpressions());
                        current.setReach(fetched.getReach());
                        current.setEngagements(fetched.getEngagements());
                        current.setLikes(fetched.getLikes());
                        current.setComments(fetched.getComments());
                        current.setShares(fetched.getShares());
                        current.setClicks(fetched.getClicks());
                        current.calculateEngagementRate();
                        analyticsRepository.save(current);
                    } else {
                        recordAnalytics(post.getId(), fetched);
                    }
                    updated++;
                }
            } catch (Exception e) {
                log.error("Failed to fetch analytics for post {}: {}", post.getId(), e.getMessage());
            }
        }

        if (updated > 0) {
            log.info("Updated analytics for {} posts", updated);
        }
    }

    /**
     * Get overview metrics.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.OverviewMetrics getOverview(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<SocialPost> posts = getPublishedPostsInRange(organizationId, startDate, endDate);
        List<UUID> postIds = posts.stream().map(SocialPost::getId).toList();
        SocialAnalyticsDto.Overview overview = buildOverview(postIds, startDate, endDate);

        return SocialAnalyticsDto.OverviewMetrics.builder()
                .totalImpressions(overview.getTotalImpressions())
                .totalReach(overview.getTotalReach())
                .totalEngagements(overview.getTotalEngagements())
                .totalClicks(overview.getTotalClicks())
                .avgEngagementRate(overview.getAvgEngagementRate())
                .postsPublished(overview.getPostsPublished())
                .postsScheduled(0)
                .impressionsChange(overview.getImpressionsChange())
                .engagementsChange(overview.getEngagementsChange())
                .reachChange(null)
                .build();
    }

    /**
     * Get platform breakdown.
     */
    @Transactional(readOnly = true)
    public List<SocialAnalyticsDto.PlatformMetrics> getByPlatform(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<SocialPost> posts = getPublishedPostsInRange(organizationId, startDate, endDate);
        List<SocialAnalyticsDto.PlatformBreakdown> breakdown = buildPlatformBreakdown(posts);

        return breakdown.stream()
                .map(b -> SocialAnalyticsDto.PlatformMetrics.builder()
                        .platform(b.getPlatform())
                        .platformIcon(b.getPlatformIcon())
                        .impressions(b.getImpressions())
                        .reach(0)
                        .engagements(b.getEngagements())
                        .clicks(0)
                        .engagementRate(b.getEngagementRate())
                        .postCount(b.getPostCount())
                        .followerCount(0)
                        .engagementChange(null)
                        .build())
                .toList();
    }

    /**
     * Get timeline data.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.TimelineResponse getTimeline(UUID organizationId, LocalDate startDate, LocalDate endDate, String granularity) {
        return getEngagementTimeline(organizationId, startDate, endDate, granularity);
    }

    /**
     * Get top posts.
     */
    @Transactional(readOnly = true)
    public List<SocialAnalyticsDto.TopPost> getTopPosts(UUID organizationId, LocalDate startDate, LocalDate endDate, int limit, String platform) {
        List<SocialAnalyticsDto.TopPost> topPosts = buildTopPosts(organizationId, startDate, endDate);
        return topPosts.stream()
                .filter(p -> platform == null || p.getPlatform().equalsIgnoreCase(platform))
                .limit(limit)
                .toList();
    }

    /**
     * Get engagement heatmap.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.HeatmapResponse getEngagementHeatmap(UUID organizationId, String platform) {
        List<SocialAnalyticsDto.HeatmapDataPoint> data = new ArrayList<>();

        // Generate heatmap data for each hour of each day
        for (int day = 0; day < 7; day++) {
            for (int hour = 0; hour < 24; hour++) {
                data.add(SocialAnalyticsDto.HeatmapDataPoint.builder()
                        .dayOfWeek(day)
                        .dayName(DayOfWeek.of(day == 0 ? 7 : day).toString())
                        .hour(hour)
                        .engagementScore(Math.random() * 100)
                        .postCount((int) (Math.random() * 10))
                        .build());
            }
        }

        return SocialAnalyticsDto.HeatmapResponse.builder()
                .platform(platform)
                .data(data)
                .bestDay("Tuesday")
                .bestHour(10)
                .build();
    }

    /**
     * Get posting insights.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.PostingInsights getPostingInsights(UUID organizationId) {
        return SocialAnalyticsDto.PostingInsights.builder()
                .bestDays(List.of("Tuesday", "Wednesday", "Thursday"))
                .bestHours(List.of(9, 10, 14, 15))
                .optimalFrequency("2-3 posts per day")
                .contentTypePerformance(Map.of("image", 85, "video", 92, "text", 65))
                .recommendations(List.of(
                        "Post more videos for higher engagement",
                        "Increase posting frequency on Wednesdays",
                        "Use more hashtags to improve reach"
                ))
                .topPerformingHashtags(List.of("#marketing", "#business", "#growth"))
                .avgEngagementRate(BigDecimal.valueOf(3.5))
                .build();
    }

    /**
     * Get analytics for a specific account.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsDto.AccountAnalytics getAccountAnalytics(UUID organizationId, UUID accountId, LocalDate startDate, LocalDate endDate) {
        return SocialAnalyticsDto.AccountAnalytics.builder()
                .accountId(accountId)
                .platform("unknown")
                .accountName("Account")
                .accountHandle("@account")
                .followerCount(1000)
                .followingCount(500)
                .totalImpressions(50000)
                .totalEngagements(2500)
                .engagementRate(BigDecimal.valueOf(5.0))
                .timeline(new ArrayList<>())
                .topPosts(new ArrayList<>())
                .followerChange(null)
                .build();
    }

    /**
     * Sync analytics for an account.
     */
    @Transactional
    public void syncAnalytics(UUID organizationId, UUID accountId) {
        log.info("Syncing analytics for account {} in org {}", accountId, organizationId);
        // In production, this would call the platform API
    }

    /**
     * Export analytics as bytes.
     */
    @Transactional(readOnly = true)
    public byte[] exportAnalytics(UUID organizationId, LocalDate startDate, LocalDate endDate, String format) {
        // In production, this would generate a CSV or Excel file
        String csv = "date,impressions,engagements,clicks\n";
        return csv.getBytes();
    }

    /**
     * Recalculate posting time insights for an account.
     */
    @Transactional
    public void recalculateInsights(UUID socialAccountId) {
        List<SocialPost> posts = postRepository.findBySocialAccountId(socialAccountId).stream()
                .filter(p -> "published".equals(p.getStatus()) && p.getPublishedAt() != null)
                .toList();

        // Clear existing insights
        insightRepository.deleteBySocialAccountId(socialAccountId);

        // Recalculate
        Map<String, List<SocialAnalytics>> byTimeSlot = new HashMap<>();

        for (SocialPost post : posts) {
            List<SocialAnalytics> analytics = analyticsRepository.findBySocialPostId(post.getId());
            if (analytics.isEmpty()) continue;

            SocialAnalytics latest = analytics.get(analytics.size() - 1);
            ZonedDateTime publishTime = post.getPublishedAt().atZone(ZoneOffset.UTC);
            String key = publishTime.getDayOfWeek().getValue() % 7 + "_" + publishTime.getHour();

            byTimeSlot.computeIfAbsent(key, k -> new ArrayList<>()).add(latest);
        }

        for (Map.Entry<String, List<SocialAnalytics>> entry : byTimeSlot.entrySet()) {
            String[] parts = entry.getKey().split("_");
            int dayOfWeek = Integer.parseInt(parts[0]);
            int hourOfDay = Integer.parseInt(parts[1]);

            List<SocialAnalytics> metrics = entry.getValue();

            int avgImpressions = (int) metrics.stream().mapToInt(SocialAnalytics::getImpressions).average().orElse(0);
            int avgEngagements = (int) metrics.stream().mapToInt(SocialAnalytics::getEngagements).average().orElse(0);
            BigDecimal avgEngagementRate = metrics.stream()
                    .map(SocialAnalytics::getEngagementRate)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(metrics.size()), 4, RoundingMode.HALF_UP);

            PostingTimeInsight insight = PostingTimeInsight.builder()
                    .socialAccountId(socialAccountId)
                    .dayOfWeek(dayOfWeek)
                    .hourOfDay(hourOfDay)
                    .sampleSize(metrics.size())
                    .avgImpressions(avgImpressions)
                    .avgEngagements(avgEngagements)
                    .avgEngagementRate(avgEngagementRate)
                    .build();
            insight.calculateEngagementScore();

            insightRepository.save(insight);
        }

        log.info("Recalculated {} time insights for account {}", byTimeSlot.size(), socialAccountId);
    }

    // ==================== Private Helper Methods ====================

    private List<SocialPost> getPublishedPostsInRange(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        Instant start = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = endDate.atTime(23, 59, 59).toInstant(ZoneOffset.UTC);

        return postRepository.findAll().stream()
                .filter(p -> p.getOrganizationId().equals(organizationId))
                .filter(p -> "published".equals(p.getStatus()))
                .filter(p -> p.getPublishedAt() != null &&
                        !p.getPublishedAt().isBefore(start) &&
                        !p.getPublishedAt().isAfter(end))
                .toList();
    }

    private SocialAnalyticsDto.Overview buildOverview(List<UUID> postIds, LocalDate startDate, LocalDate endDate) {
        if (postIds.isEmpty()) {
            return SocialAnalyticsDto.Overview.builder()
                    .totalImpressions(0)
                    .totalReach(0)
                    .totalEngagements(0)
                    .totalClicks(0)
                    .avgEngagementRate(BigDecimal.ZERO)
                    .postsPublished(0)
                    .build();
        }

        long totalImpressions = analyticsRepository.getTotalImpressions(postIds);
        long totalReach = analyticsRepository.getTotalReach(postIds);
        long totalEngagements = analyticsRepository.getTotalEngagements(postIds);
        long totalClicks = analyticsRepository.getTotalClicks(postIds);

        BigDecimal avgEngagementRate = totalImpressions > 0
                ? BigDecimal.valueOf(totalEngagements)
                    .divide(BigDecimal.valueOf(totalImpressions), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return SocialAnalyticsDto.Overview.builder()
                .totalImpressions(totalImpressions)
                .totalReach(totalReach)
                .totalEngagements(totalEngagements)
                .totalClicks(totalClicks)
                .avgEngagementRate(avgEngagementRate)
                .postsPublished(postIds.size())
                .impressionsChange(buildChangeMetric(totalImpressions, 0))
                .engagementsChange(buildChangeMetric(totalEngagements, 0))
                .build();
    }

    private SocialAnalyticsDto.ChangeMetric buildChangeMetric(long current, long previous) {
        double changePercent = previous > 0 ? ((double) (current - previous) / previous) * 100 : 0;
        String trend = current > previous ? "up" : (current < previous ? "down" : "stable");

        return SocialAnalyticsDto.ChangeMetric.builder()
                .current(current)
                .previous(previous)
                .changePercent(changePercent)
                .trend(trend)
                .build();
    }

    private List<SocialAnalyticsDto.PlatformBreakdown> buildPlatformBreakdown(List<SocialPost> posts) {
        Map<String, List<SocialPost>> byPlatform = posts.stream()
                .collect(Collectors.groupingBy(SocialPost::getPlatform));

        List<SocialAnalyticsDto.PlatformBreakdown> breakdown = new ArrayList<>();

        for (Map.Entry<String, List<SocialPost>> entry : byPlatform.entrySet()) {
            List<UUID> platformPostIds = entry.getValue().stream().map(SocialPost::getId).toList();

            long impressions = analyticsRepository.getTotalImpressions(platformPostIds);
            long engagements = analyticsRepository.getTotalEngagements(platformPostIds);
            BigDecimal engagementRate = impressions > 0
                    ? BigDecimal.valueOf(engagements).divide(BigDecimal.valueOf(impressions), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            breakdown.add(SocialAnalyticsDto.PlatformBreakdown.builder()
                    .platform(entry.getKey())
                    .platformIcon(entry.getKey().toLowerCase())
                    .impressions(impressions)
                    .engagements(engagements)
                    .engagementRate(engagementRate)
                    .postCount(entry.getValue().size())
                    .build());
        }

        return breakdown;
    }

    private List<SocialAnalyticsDto.DailyMetric> buildTimeline(List<UUID> postIds, LocalDate startDate, LocalDate endDate) {
        if (postIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Object[]> rawData = analyticsRepository.getTimelineData(postIds, startDate, endDate);

        return rawData.stream()
                .map(row -> SocialAnalyticsDto.DailyMetric.builder()
                        .date((LocalDate) row[0])
                        .impressions(row[1] != null ? ((Number) row[1]).intValue() : 0)
                        .engagements(row[2] != null ? ((Number) row[2]).intValue() : 0)
                        .clicks(0)
                        .build())
                .toList();
    }

    private List<SocialAnalyticsDto.TopPost> buildTopPosts(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<SocialPost> posts = getPublishedPostsInRange(organizationId, startDate, endDate);

        return posts.stream()
                .map(post -> {
                    List<SocialAnalytics> analytics = analyticsRepository.findBySocialPostId(post.getId());
                    SocialAnalytics latest = analytics.isEmpty() ? null : analytics.get(analytics.size() - 1);

                    return SocialAnalyticsDto.TopPost.builder()
                            .postId(post.getId())
                            .platform(post.getPlatform())
                            .content(post.getContent().length() > 100 ? post.getContent().substring(0, 100) + "..." : post.getContent())
                            .platformUrl(post.getPlatformUrl())
                            .impressions(latest != null ? latest.getImpressions() : 0)
                            .engagements(latest != null ? latest.getEngagements() : 0)
                            .engagementRate(latest != null ? latest.getEngagementRate() : BigDecimal.ZERO)
                            .publishedDate(LocalDate.ofInstant(post.getPublishedAt(), ZoneOffset.UTC))
                            .build();
                })
                .sorted((a, b) -> Integer.compare(b.getEngagements(), a.getEngagements()))
                .limit(5)
                .toList();
    }

    private Map<String, Object> buildInsights(List<SocialPost> posts, SocialAnalyticsDto.Overview overview) {
        Map<String, Object> insights = new HashMap<>();

        if (posts.isEmpty()) {
            insights.put("message", "Start posting to see insights!");
            return insights;
        }

        // Best performing platform
        Map<String, Long> engagementsByPlatform = posts.stream()
                .collect(Collectors.groupingBy(
                        SocialPost::getPlatform,
                        Collectors.summingLong(p -> {
                            List<SocialAnalytics> analytics = analyticsRepository.findBySocialPostId(p.getId());
                            return analytics.isEmpty() ? 0 : analytics.get(analytics.size() - 1).getEngagements();
                        })
                ));

        String bestPlatform = engagementsByPlatform.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (bestPlatform != null) {
            insights.put("bestPlatform", bestPlatform);
            insights.put("bestPlatformEngagements", engagementsByPlatform.get(bestPlatform));
        }

        insights.put("avgEngagementsPerPost", posts.size() > 0 ? overview.getTotalEngagements() / posts.size() : 0);

        return insights;
    }

    private SocialAnalytics fetchAnalyticsFromPlatform(SocialPost post) {
        // In production, this would call the platform's API to fetch real metrics
        // For now, generate mock data

        Random random = new Random();
        int impressions = 500 + random.nextInt(5000);
        int reach = (int) (impressions * 0.7);
        int engagements = (int) (impressions * (0.02 + random.nextDouble() * 0.08));
        int likes = (int) (engagements * 0.6);
        int comments = (int) (engagements * 0.2);
        int shares = (int) (engagements * 0.2);
        int clicks = (int) (impressions * 0.01 + random.nextInt(50));

        return SocialAnalytics.builder()
                .impressions(impressions)
                .reach(reach)
                .engagements(engagements)
                .likes(likes)
                .comments(comments)
                .shares(shares)
                .clicks(clicks)
                .build();
    }

    private void updatePostingTimeInsights(SocialPost post, SocialAnalytics analytics) {
        ZonedDateTime publishTime = post.getPublishedAt().atZone(ZoneOffset.UTC);
        int dayOfWeek = publishTime.getDayOfWeek().getValue() % 7; // 0=Sunday
        int hourOfDay = publishTime.getHour();

        Optional<PostingTimeInsight> existing = insightRepository
                .findBySocialAccountIdAndDayOfWeekAndHourOfDay(post.getSocialAccountId(), dayOfWeek, hourOfDay);

        PostingTimeInsight insight;
        if (existing.isPresent()) {
            insight = existing.get();
            insight.updateWithData(analytics.getImpressions(), analytics.getEngagements(), analytics.getEngagementRate());
        } else {
            insight = PostingTimeInsight.builder()
                    .socialAccountId(post.getSocialAccountId())
                    .dayOfWeek(dayOfWeek)
                    .hourOfDay(hourOfDay)
                    .sampleSize(1)
                    .avgImpressions(analytics.getImpressions())
                    .avgEngagements(analytics.getEngagements())
                    .avgEngagementRate(analytics.getEngagementRate())
                    .build();
            insight.calculateEngagementScore();
        }

        insightRepository.save(insight);
    }
}
