package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.AggregatedInsight;
import com.growlyt.module.differentiation.entity.IndustryBenchmark;
import com.growlyt.module.differentiation.entity.IndustryVertical;
import com.growlyt.module.differentiation.repository.AggregatedInsightRepository;
import com.growlyt.module.differentiation.repository.IndustryBenchmarkRepository;
import com.growlyt.module.differentiation.repository.IndustryVerticalRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Service for industry benchmarks and comparisons.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndustryBenchmarkService {

    private final IndustryBenchmarkRepository benchmarkRepository;
    private final IndustryVerticalRepository industryVerticalRepository;
    private final AggregatedInsightRepository insightRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get industry benchmarks for an organization.
     */
    @Transactional(readOnly = true)
    public IndustryBenchmarkResponse getBenchmarks(UUID organizationId, UUID userId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        UUID industryId = organization.getIndustryVerticalId();
        if (industryId == null) {
            // Return empty benchmarks if no industry selected
            return IndustryBenchmarkResponse.builder()
                    .industryId(null)
                    .industryName("Not Selected")
                    .build();
        }

        IndustryVertical industry = industryVerticalRepository.findById(industryId)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryVertical", "id", industryId));

        // Get latest monthly benchmark
        Optional<IndustryBenchmark> latestBenchmark = benchmarkRepository
                .findLatestByIndustryAndPeriodType(industryId, IndustryBenchmark.PeriodType.MONTHLY);

        if (latestBenchmark.isEmpty()) {
            // Return simulated benchmarks if no data exists
            return simulateBenchmarks(industry);
        }

        return mapToBenchmarkResponse(latestBenchmark.get());
    }

    /**
     * Get detailed benchmark comparison.
     */
    @Transactional(readOnly = true)
    public BenchmarkComparisonResponse getComparison(UUID organizationId, UUID userId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        UUID industryId = organization.getIndustryVerticalId();
        if (industryId == null) {
            throw new ResourceNotFoundException("Industry", "not set for organization", organizationId);
        }

        IndustryVertical industry = industryVerticalRepository.findById(industryId)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryVertical", "id", industryId));

        // Get relevant insights
        List<AggregatedInsight> insights = insightRepository
                .findRelevantInsights(industryId, LocalDate.now(), PageRequest.of(0, 5));

        // Build comparison (in real implementation, would compare actual org metrics)
        List<BenchmarkComparisonResponse.MetricComparison> metrics = buildMetricComparisons(organization, industry);
        List<BenchmarkComparisonResponse.Recommendation> recommendations = buildRecommendations(insights);
        List<BenchmarkComparisonResponse.ContentTypePerformance> contentPerformance = buildContentTypePerformance();

        return BenchmarkComparisonResponse.builder()
                .organizationId(organizationId)
                .organizationName(organization.getName())
                .industryId(industryId)
                .industryName(industry.getName())
                .metrics(metrics)
                .recommendations(recommendations)
                .contentTypePerformance(contentPerformance)
                .build();
    }

    // Helper methods

    private IndustryBenchmarkResponse simulateBenchmarks(IndustryVertical industry) {
        // Return simulated benchmarks for industries without data
        return IndustryBenchmarkResponse.builder()
                .id(null)
                .industryId(industry.getId())
                .industryName(industry.getName())
                .periodType("MONTHLY")
                .periodStart(LocalDate.now().withDayOfMonth(1))
                .periodEnd(LocalDate.now())
                .avgArticleWordCount(1800)
                .avgArticlesPerMonth(new BigDecimal("6.5"))
                .avgSeoScore(new BigDecimal("72.5"))
                .avgTimeToRankDays(45)
                .avgTrafficPerArticle(850)
                .avgLeadsPerArticle(new BigDecimal("2.3"))
                .avgConversionRate(new BigDecimal("0.025"))
                .avgRoiMultiplier(new BigDecimal("3.5"))
                .topContentTypes(List.of(
                        Map.of("type", "How-to Guide", "share", 35),
                        Map.of("type", "Listicle", "share", 25),
                        Map.of("type", "Case Study", "share", 20)
                ))
                .avgCompetitorContentVelocity(new BigDecimal("8.2"))
                .avgCompetitorDomainAuthority(45)
                .organizationsSampled(50)
                .articlesSampled(500)
                .build();
    }

    private List<BenchmarkComparisonResponse.MetricComparison> buildMetricComparisons(
            Organization organization, IndustryVertical industry) {
        // In a real implementation, would fetch actual organization metrics
        return List.of(
                BenchmarkComparisonResponse.MetricComparison.builder()
                        .metricName("articles_per_month")
                        .metricLabel("Articles per Month")
                        .yourValue(new BigDecimal("4.0"))
                        .industryAverage(new BigDecimal("6.5"))
                        .percentile(new BigDecimal("35"))
                        .trend("up")
                        .status("below_average")
                        .build(),
                BenchmarkComparisonResponse.MetricComparison.builder()
                        .metricName("avg_seo_score")
                        .metricLabel("Average SEO Score")
                        .yourValue(new BigDecimal("78"))
                        .industryAverage(new BigDecimal("72.5"))
                        .percentile(new BigDecimal("65"))
                        .trend("stable")
                        .status("above_average")
                        .build(),
                BenchmarkComparisonResponse.MetricComparison.builder()
                        .metricName("avg_word_count")
                        .metricLabel("Average Word Count")
                        .yourValue(new BigDecimal("1650"))
                        .industryAverage(new BigDecimal("1800"))
                        .percentile(new BigDecimal("45"))
                        .trend("up")
                        .status("average")
                        .build(),
                BenchmarkComparisonResponse.MetricComparison.builder()
                        .metricName("traffic_per_article")
                        .metricLabel("Traffic per Article")
                        .yourValue(new BigDecimal("720"))
                        .industryAverage(new BigDecimal("850"))
                        .percentile(new BigDecimal("42"))
                        .trend("up")
                        .status("below_average")
                        .build(),
                BenchmarkComparisonResponse.MetricComparison.builder()
                        .metricName("leads_per_article")
                        .metricLabel("Leads per Article")
                        .yourValue(new BigDecimal("1.8"))
                        .industryAverage(new BigDecimal("2.3"))
                        .percentile(new BigDecimal("38"))
                        .trend("stable")
                        .status("below_average")
                        .build()
        );
    }

    private List<BenchmarkComparisonResponse.Recommendation> buildRecommendations(List<AggregatedInsight> insights) {
        List<BenchmarkComparisonResponse.Recommendation> recommendations = new ArrayList<>();

        // Add recommendations based on insights
        for (AggregatedInsight insight : insights) {
            recommendations.add(BenchmarkComparisonResponse.Recommendation.builder()
                    .type(insight.getInsightType().name())
                    .title(insight.getTitle())
                    .description(insight.getRecommendation())
                    .priority(insights.indexOf(insight) + 1)
                    .expectedImpact(insight.getImprovementPercentage() != null ?
                            insight.getImprovementPercentage() + "% improvement" : "Moderate impact")
                    .build());
        }

        // Add default recommendations if none from insights
        if (recommendations.isEmpty()) {
            recommendations.add(BenchmarkComparisonResponse.Recommendation.builder()
                    .type("CONTENT")
                    .title("Increase Content Velocity")
                    .description("Your content production is below industry average. Consider increasing to 6-8 articles per month.")
                    .priority(1)
                    .expectedImpact("25% traffic increase expected")
                    .build());
            recommendations.add(BenchmarkComparisonResponse.Recommendation.builder()
                    .type("CONTENT")
                    .title("Optimize for Lead Capture")
                    .description("Add more CTAs and lead magnets to your content to improve lead generation.")
                    .priority(2)
                    .expectedImpact("30% more leads expected")
                    .build());
        }

        return recommendations;
    }

    private List<BenchmarkComparisonResponse.ContentTypePerformance> buildContentTypePerformance() {
        return List.of(
                BenchmarkComparisonResponse.ContentTypePerformance.builder()
                        .contentType("How-to Guide")
                        .yourPerformance(new BigDecimal("82"))
                        .industryAverage(new BigDecimal("75"))
                        .articleCount(15)
                        .build(),
                BenchmarkComparisonResponse.ContentTypePerformance.builder()
                        .contentType("Listicle")
                        .yourPerformance(new BigDecimal("68"))
                        .industryAverage(new BigDecimal("72"))
                        .articleCount(8)
                        .build(),
                BenchmarkComparisonResponse.ContentTypePerformance.builder()
                        .contentType("Case Study")
                        .yourPerformance(new BigDecimal("88"))
                        .industryAverage(new BigDecimal("78"))
                        .articleCount(5)
                        .build()
        );
    }

    private IndustryBenchmarkResponse mapToBenchmarkResponse(IndustryBenchmark benchmark) {
        return IndustryBenchmarkResponse.builder()
                .id(benchmark.getId())
                .industryId(benchmark.getIndustry().getId())
                .industryName(benchmark.getIndustry().getName())
                .periodType(benchmark.getPeriodType().name())
                .periodStart(benchmark.getPeriodStart())
                .periodEnd(benchmark.getPeriodEnd())
                .avgArticleWordCount(benchmark.getAvgArticleWordCount())
                .avgArticlesPerMonth(benchmark.getAvgArticlesPerMonth())
                .avgSeoScore(benchmark.getAvgSeoScore())
                .avgTimeToRankDays(benchmark.getAvgTimeToRankDays())
                .avgTrafficPerArticle(benchmark.getAvgTrafficPerArticle())
                .avgLeadsPerArticle(benchmark.getAvgLeadsPerArticle())
                .avgConversionRate(benchmark.getAvgConversionRate())
                .avgRoiMultiplier(benchmark.getAvgRoiMultiplier())
                .topContentTypes(benchmark.getTopContentTypes())
                .topKeywords(benchmark.getTopKeywords())
                .topWordCountRange(benchmark.getTopWordCountRange())
                .avgCompetitorContentVelocity(benchmark.getAvgCompetitorContentVelocity())
                .avgCompetitorDomainAuthority(benchmark.getAvgCompetitorDomainAuthority())
                .organizationsSampled(benchmark.getOrganizationsSampled())
                .articlesSampled(benchmark.getArticlesSampled())
                .calculatedAt(benchmark.getCalculatedAt())
                .build();
    }
}
