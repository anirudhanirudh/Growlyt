package com.growlyt.module.competitor.service.gap;

import com.growlyt.module.competitor.entity.ComparisonGap;
import com.growlyt.module.competitor.entity.GapCategory;
import com.growlyt.module.competitor.entity.RoadmapCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Engine for calculating opportunity scores, effort scores, and priority scores for SEO gaps.
 * Uses proxy metrics since we don't have access to paid SEO API data.
 */
@Service
@Slf4j
public class GapScoringEngine {

    // Base effort scores by category
    private static final Map<GapCategory, Integer> BASE_EFFORT_SCORES = Map.of(
            GapCategory.TECHNICAL, 20,
            GapCategory.SCHEMA, 25,
            GapCategory.INTERNAL_LINKING, 30,
            GapCategory.CONTENT_DEPTH, 60,
            GapCategory.TOPIC_CLUSTER, 80
    );

    // Scoring weights
    private static final double COMPETITOR_COUNT_WEIGHT = 20.0;
    private static final double DEPTH_RATIO_WEIGHT = 20.0;
    private static final double INTERNAL_LINK_WEIGHT = 15.0;
    private static final double SCHEMA_BOOST = 1.1;
    private static final double CONTENT_AGE_BOOST = 0.01;

    /**
     * Calculate opportunity score for a gap.
     * Uses proxy metrics to estimate the value of fixing this gap.
     *
     * @param gap The gap to score
     */
    public void calculateOpportunityScore(ComparisonGap gap) {
        Map<String, Object> metrics = gap.getProxyMetrics();
        double score = 0;

        switch (gap.getCategory()) {
            case TOPIC_CLUSTER -> score = calculateTopicClusterOpportunity(metrics);
            case CONTENT_DEPTH -> score = calculateContentDepthOpportunity(metrics);
            case INTERNAL_LINKING -> score = calculateInternalLinkingOpportunity(metrics);
            case SCHEMA -> score = calculateSchemaOpportunity(metrics);
            case TECHNICAL -> score = calculateTechnicalOpportunity(metrics);
        }

        // Normalize to 0-100
        gap.setOpportunityScore((int) Math.min(100, Math.max(0, score)));
    }

    /**
     * Calculate opportunity for topic cluster gaps.
     */
    private double calculateTopicClusterOpportunity(Map<String, Object> metrics) {
        double score = 0;

        // Competitor count (more competitors = more validated opportunity)
        int competitorCount = getInt(metrics, "competitorCount", 0);
        score += Math.min(COMPETITOR_COUNT_WEIGHT, competitorCount * 6);

        // Average word count (higher = more established topic)
        int avgWordCount = getInt(metrics, "avgWordCount", 0);
        score += Math.min(20, avgWordCount / 100.0);

        // Average internal links (higher = better topic integration)
        double avgInternalLinks = getDouble(metrics, "avgInternalLinks", 0);
        score += Math.min(INTERNAL_LINK_WEIGHT, avgInternalLinks * 3);

        // Estimated traffic potential
        int estimatedTraffic = getInt(metrics, "estimatedTraffic", 0);
        score += Math.min(30, estimatedTraffic / 100.0);

        return score;
    }

    /**
     * Calculate opportunity for content depth gaps.
     */
    private double calculateContentDepthOpportunity(Map<String, Object> metrics) {
        double score = 0;

        // Depth ratio (lower = bigger gap = bigger opportunity)
        double depthRatio = getDouble(metrics, "depthRatio", 1.0);
        score += (1 - depthRatio) * DEPTH_RATIO_WEIGHT * 2;

        // Our word count vs competitor average
        int ourWordCount = getInt(metrics, "ourWordCount", 0);
        int competitorAvgWordCount = getInt(metrics, "competitorAvgWordCount", 0);
        if (competitorAvgWordCount > ourWordCount) {
            double gap = competitorAvgWordCount - ourWordCount;
            score += Math.min(30, gap / 50.0);
        }

        // Number of competitors with deeper content
        int competitorCount = getInt(metrics, "competitorCount", 0);
        score += Math.min(15, competitorCount * 5);

        // Existing traffic on this content (more traffic = more value in improving)
        int existingTraffic = getInt(metrics, "existingTraffic", 0);
        score += Math.min(25, existingTraffic / 50.0);

        return score;
    }

    /**
     * Calculate opportunity for internal linking gaps.
     */
    private double calculateInternalLinkingOpportunity(Map<String, Object> metrics) {
        double score = 0;

        // Number of affected pages
        int affectedPages = getInt(metrics, "affectedPages", 0);
        score += Math.min(40, affectedPages * 2);

        // Our average vs competitor average
        double ourAvg = getDouble(metrics, "ourAvgInternalLinks", 0);
        double competitorAvg = getDouble(metrics, "competitorAvgInternalLinks", 0);
        if (competitorAvg > ourAvg) {
            double gap = competitorAvg - ourAvg;
            score += Math.min(30, gap * 5);
        }

        // Orphan page specific bonus
        String gapType = getString(metrics, "gapType", "");
        if ("orphan_pages".equals(gapType)) {
            score += 20; // Orphan pages are high priority
        }

        return score;
    }

    /**
     * Calculate opportunity for schema gaps.
     */
    private double calculateSchemaOpportunity(Map<String, Object> metrics) {
        double score = 0;

        // Competitor schema usage rate
        double competitorUsageRate = getDouble(metrics, "competitorSchemaUsage", 0);
        score += competitorUsageRate * 50; // Higher competitor usage = bigger opportunity

        // Number of missing schemas
        Object missingSchemas = metrics.get("missingSchemas");
        if (missingSchemas instanceof java.util.List<?> list) {
            score += Math.min(30, list.size() * 10);

            // Bonus for high-value schemas
            if (list.contains("FAQPage")) score += 10;
            if (list.contains("HowTo")) score += 10;
            if (list.contains("BreadcrumbList")) score += 5;
        }

        return score;
    }

    /**
     * Calculate opportunity for technical gaps.
     */
    private double calculateTechnicalOpportunity(Map<String, Object> metrics) {
        double score = 0;

        // Number of affected pages
        int affectedPages = getInt(metrics, "affectedPages", 0);
        score += Math.min(50, affectedPages * 3);

        // Issue severity
        String issueType = getString(metrics, "issueType", "");
        switch (issueType) {
            case "missing_meta" -> score += 20;
            case "duplicate_titles" -> score += 25;
            case "slow_pages" -> score += 30;
            case "mobile_issues" -> score += 25;
            case "missing_canonical" -> score += 15;
        }

        return score;
    }

    /**
     * Calculate effort score based on category and specific gap type.
     */
    public void calculateEffortScore(ComparisonGap gap) {
        int baseEffort = BASE_EFFORT_SCORES.getOrDefault(gap.getCategory(), 50);
        Map<String, Object> metrics = gap.getProxyMetrics();

        // Adjust based on scale of work
        switch (gap.getCategory()) {
            case TOPIC_CLUSTER -> {
                // More content to create = more effort
                int contentToCreate = getInt(metrics, "estimatedContentToCreate", 1);
                baseEffort += Math.min(15, contentToCreate * 3);
            }
            case CONTENT_DEPTH -> {
                // Larger word count gap = more effort
                int competitorAvgWordCount = getInt(metrics, "competitorAvgWordCount", 0);
                int ourWordCount = getInt(metrics, "ourWordCount", 0);
                int wordGap = competitorAvgWordCount - ourWordCount;
                baseEffort += Math.min(20, wordGap / 200);
            }
            case INTERNAL_LINKING -> {
                // More pages to update = more effort
                int affectedPages = getInt(metrics, "affectedPages", 0);
                baseEffort += Math.min(15, affectedPages / 5);
            }
            case SCHEMA -> {
                // Multiple schemas = more effort
                Object missingSchemas = metrics.get("missingSchemas");
                if (missingSchemas instanceof java.util.List<?> list) {
                    baseEffort += Math.min(10, list.size() * 2);
                }
            }
            case TECHNICAL -> {
                // More pages = more effort
                int affectedPages = getInt(metrics, "affectedPages", 0);
                baseEffort += Math.min(15, affectedPages / 10);
            }
        }

        gap.setEffortScore(Math.min(100, baseEffort));
    }

    /**
     * Calculate priority score and roadmap category.
     */
    public void calculatePriorityAndCategorize(ComparisonGap gap) {
        // Priority = opportunity / max(effort, 10) * 50
        int effort = Math.max(gap.getEffortScore(), 10);
        int priority = (int) ((double) gap.getOpportunityScore() / effort * 50);
        gap.setPriorityScore(priority);

        // Categorize for roadmap
        if (priority >= 70 && gap.getEffortScore() <= 40) {
            gap.setRoadmapCategory(RoadmapCategory.QUICK_WIN);
        } else if (gap.getEffortScore() >= 70) {
            gap.setRoadmapCategory(RoadmapCategory.LONG_TERM);
        } else {
            gap.setRoadmapCategory(RoadmapCategory.MID_TERM);
        }
    }

    /**
     * Calculate estimated traffic gain.
     */
    public void calculateEstimatedTrafficGain(ComparisonGap gap) {
        Map<String, Object> metrics = gap.getProxyMetrics();

        int estimatedGain = switch (gap.getCategory()) {
            case TOPIC_CLUSTER -> {
                // Estimate based on competitor traffic in this topic
                int competitorTraffic = getInt(metrics, "competitorTraffic", 0);
                yield (int) (competitorTraffic * 0.3); // Assume we can capture 30%
            }
            case CONTENT_DEPTH -> {
                // Estimate based on improving existing content
                int existingTraffic = getInt(metrics, "existingTraffic", 0);
                double improvement = 1 - getDouble(metrics, "depthRatio", 1.0);
                yield (int) (existingTraffic * improvement);
            }
            case INTERNAL_LINKING, SCHEMA, TECHNICAL -> {
                // Fixed estimates based on industry benchmarks
                int affectedPages = getInt(metrics, "affectedPages", 1);
                yield affectedPages * 10; // ~10 visits per page improvement
            }
        };

        gap.setEstimatedTrafficGain(estimatedGain);
    }

    /**
     * Calculate estimated time in weeks.
     */
    public void calculateEstimatedTimeWeeks(ComparisonGap gap) {
        int effort = gap.getEffortScore();

        int weeks;
        if (effort <= 25) {
            weeks = 1;
        } else if (effort <= 40) {
            weeks = 2;
        } else if (effort <= 60) {
            weeks = 4;
        } else if (effort <= 80) {
            weeks = 8;
        } else {
            weeks = 12;
        }

        gap.setEstimatedTimeWeeks(weeks);
    }

    /**
     * Score a gap completely.
     */
    public void scoreGap(ComparisonGap gap) {
        calculateOpportunityScore(gap);
        calculateEffortScore(gap);
        calculatePriorityAndCategorize(gap);
        calculateEstimatedTrafficGain(gap);
        calculateEstimatedTimeWeeks(gap);
    }

    // Helper methods
    private int getInt(Map<String, Object> map, String key, int defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }

    private double getDouble(Map<String, Object> map, String key, double defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }

    private String getString(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        if (value instanceof String) {
            return (String) value;
        }
        return defaultValue;
    }
}
