package com.growlyt.module.competitor.service.gap;

import com.growlyt.common.ai.AiService;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.StrategyRecommendationRepository;
import com.growlyt.module.organization.entity.Organization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for generating AI-powered recommendations from identified gaps.
 * Uses LLM to create actionable, natural language recommendations.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiRecommendationGeneratorService {

    private final AiService aiService;
    private final StrategyRecommendationRepository recommendationRepository;

    /**
     * Generate a recommendation from a gap.
     *
     * @param gap The gap to generate a recommendation for
     * @return The generated recommendation
     */
    @Transactional
    public StrategyRecommendation generateRecommendation(ComparisonGap gap) {
        log.debug("Generating recommendation for gap: {}", gap.getTitle());

        StrategyRecommendation recommendation = StrategyRecommendation.builder()
                .organization(gap.getOrganization())
                .recommendationType(mapCategoryToRecommendationType(gap.getCategory()))
                .title(gap.getTitle())
                .priority(gap.getPriorityScore())
                .expectedImpact(mapPriorityToImpact(gap.getPriorityScore()))
                .effortLevel(mapEffortToLevel(gap.getEffortScore()))
                .estimatedTrafficGain(gap.getEstimatedTrafficGain())
                .estimatedTimeWeeks(gap.getEstimatedTimeWeeks())
                .build();

        // Try to generate AI description and action items
        if (aiService.isAvailable()) {
            try {
                generateAiContent(gap, recommendation);
            } catch (Exception e) {
                log.warn("Failed to generate AI content, using template: {}", e.getMessage());
                generateTemplateContent(gap, recommendation);
            }
        } else {
            generateTemplateContent(gap, recommendation);
        }

        recommendation = recommendationRepository.save(recommendation);
        return recommendation;
    }

    /**
     * Generate AI-powered description and action items.
     */
    private void generateAiContent(ComparisonGap gap, StrategyRecommendation recommendation) {
        String systemPrompt = """
            You are an SEO strategist. Generate a concise recommendation based on the gap analysis data.
            Focus on actionable insights. Be specific and data-driven.
            Format your response as JSON with these fields:
            - description: A 2-3 sentence explanation of why this matters
            - reasoning: Brief explanation of the opportunity
            - actionItems: Array of 3-5 specific action steps
            """;

        String userPrompt = String.format("""
            Gap Type: %s
            Category: %s
            Title: %s
            Current Description: %s
            Metrics: %s
            Priority Score: %d
            Effort Score: %d
            Estimated Traffic Gain: %d

            Generate a recommendation.
            """,
                gap.getGapType(),
                gap.getCategory(),
                gap.getTitle(),
                gap.getDescription(),
                gap.getProxyMetrics().toString(),
                gap.getPriorityScore(),
                gap.getEffortScore(),
                gap.getEstimatedTrafficGain()
        );

        try {
            Map<String, Object> response = aiService.completeAsMap(systemPrompt, userPrompt);

            if (response != null) {
                if (response.containsKey("description")) {
                    recommendation.setDescription(response.get("description").toString());
                }
                if (response.containsKey("reasoning")) {
                    recommendation.setReasoning(response.get("reasoning").toString());
                }
                if (response.containsKey("actionItems") && response.get("actionItems") instanceof List<?> items) {
                    List<String> actionItems = new ArrayList<>();
                    for (Object item : items) {
                        actionItems.add(item.toString());
                    }
                    recommendation.setActionItems(actionItems);
                }
            }
        } catch (Exception e) {
            log.warn("AI content generation failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Generate template-based content when AI is unavailable.
     */
    private void generateTemplateContent(ComparisonGap gap, StrategyRecommendation recommendation) {
        // Generate description based on category
        String description = switch (gap.getCategory()) {
            case TOPIC_CLUSTER -> generateTopicClusterDescription(gap);
            case CONTENT_DEPTH -> generateContentDepthDescription(gap);
            case INTERNAL_LINKING -> generateInternalLinkingDescription(gap);
            case SCHEMA -> generateSchemaDescription(gap);
            case TECHNICAL -> generateTechnicalDescription(gap);
        };

        recommendation.setDescription(description);
        recommendation.setReasoning(gap.getDescription());

        // Generate action items based on category
        List<String> actionItems = switch (gap.getCategory()) {
            case TOPIC_CLUSTER -> generateTopicClusterActions(gap);
            case CONTENT_DEPTH -> generateContentDepthActions(gap);
            case INTERNAL_LINKING -> generateInternalLinkingActions(gap);
            case SCHEMA -> generateSchemaActions(gap);
            case TECHNICAL -> generateTechnicalActions(gap);
        };

        recommendation.setActionItems(actionItems);
    }

    // Template generators for each category
    private String generateTopicClusterDescription(ComparisonGap gap) {
        int competitorCount = getMetricInt(gap, "competitorCount", 0);
        return String.format(
                "Create content to establish presence in this topic area. %d competitors are " +
                "already ranking for this topic, indicating validated search demand. " +
                "Building a content cluster here can capture this traffic opportunity.",
                competitorCount
        );
    }

    private List<String> generateTopicClusterActions(ComparisonGap gap) {
        return Arrays.asList(
                "Research the top-ranking competitor content for this topic",
                "Create a pillar page covering the main topic comprehensively",
                "Plan 3-5 supporting articles targeting related subtopics",
                "Build internal links between the pillar and supporting content",
                "Monitor rankings and iterate based on performance"
        );
    }

    private String generateContentDepthDescription(ComparisonGap gap) {
        int competitorAvg = getMetricInt(gap, "competitorAvgWordCount", 0);
        return String.format(
                "Expand content to match competitor depth. Competitors average %d words per article, " +
                "providing more comprehensive coverage that search engines favor. " +
                "Deeper content typically ranks higher and earns more backlinks.",
                competitorAvg
        );
    }

    private List<String> generateContentDepthActions(ComparisonGap gap) {
        return Arrays.asList(
                "Audit existing content for expansion opportunities",
                "Identify sections that could be elaborated with more detail",
                "Add supporting data, examples, and case studies",
                "Include FAQ sections to capture long-tail queries",
                "Update outdated information and statistics"
        );
    }

    private String generateInternalLinkingDescription(ComparisonGap gap) {
        double avgLinks = getMetricDouble(gap, "competitorAvgInternalLinks", 0);
        return String.format(
                "Improve internal linking structure. Competitors average %.1f internal links per page, " +
                "creating better site architecture for both users and search engines. " +
                "Strong internal linking distributes page authority and improves crawlability.",
                avgLinks
        );
    }

    private List<String> generateInternalLinkingActions(ComparisonGap gap) {
        return Arrays.asList(
                "Identify orphan pages with no internal links pointing to them",
                "Create hub pages that link to related content clusters",
                "Add contextual links within article body content",
                "Update navigation to feature important pages",
                "Use descriptive anchor text for internal links"
        );
    }

    private String generateSchemaDescription(ComparisonGap gap) {
        @SuppressWarnings("unchecked")
        List<String> schemas = (List<String>) gap.getProxyMetrics().get("missingSchemas");
        String schemaList = schemas != null ? String.join(", ", schemas) : "structured data";
        return String.format(
                "Implement %s markup on relevant pages. Competitors using structured data " +
                "achieve better search visibility through rich snippets. This can increase " +
                "click-through rates by 20-30%% in search results.",
                schemaList
        );
    }

    private List<String> generateSchemaActions(ComparisonGap gap) {
        return Arrays.asList(
                "Audit pages for appropriate schema types",
                "Implement Article schema on blog posts",
                "Add FAQ schema to pages with question-answer content",
                "Add HowTo schema to tutorial and guide content",
                "Implement BreadcrumbList for navigation",
                "Test implementation with Google's Rich Results Test"
        );
    }

    private String generateTechnicalDescription(ComparisonGap gap) {
        int affectedPages = getMetricInt(gap, "affectedPages", 0);
        return String.format(
                "Address technical SEO issues affecting %d pages. Technical SEO provides " +
                "the foundation for search visibility. Fixing these issues can improve " +
                "crawling, indexing, and ranking performance.",
                affectedPages
        );
    }

    private List<String> generateTechnicalActions(ComparisonGap gap) {
        return Arrays.asList(
                "Run a technical SEO audit to identify all issues",
                "Fix critical issues affecting indexability first",
                "Optimize page speed and Core Web Vitals",
                "Ensure mobile-friendly design across all pages",
                "Submit updated XML sitemap to search engines"
        );
    }

    // Helper methods
    private RecommendationType mapCategoryToRecommendationType(GapCategory category) {
        return switch (category) {
            case TOPIC_CLUSTER, CONTENT_DEPTH -> RecommendationType.CONTENT;
            case INTERNAL_LINKING, SCHEMA, TECHNICAL -> RecommendationType.SEO;
        };
    }

    private ImpactLevel mapPriorityToImpact(int priority) {
        if (priority >= 70) return ImpactLevel.HIGH;
        if (priority >= 40) return ImpactLevel.MEDIUM;
        return ImpactLevel.LOW;
    }

    private ImpactLevel mapEffortToLevel(int effort) {
        if (effort >= 70) return ImpactLevel.HIGH;
        if (effort >= 40) return ImpactLevel.MEDIUM;
        return ImpactLevel.LOW;
    }

    private int getMetricInt(ComparisonGap gap, String key, int defaultValue) {
        Object value = gap.getProxyMetrics().get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }

    private double getMetricDouble(ComparisonGap gap, String key, double defaultValue) {
        Object value = gap.getProxyMetrics().get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }
}
