package com.growlyt.module.external.service.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

/**
 * PageSpeed Insights API Integration Service (INT-164).
 * Integrates with Google PageSpeed Insights API to measure Core Web Vitals
 * and performance metrics for external websites.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PageSpeedIntegrationService {

    private static final String PAGESPEED_API_URL = "https://www.googleapis.com/pagespeedonline/v5/runPagespeed";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.google.pagespeed.api-key:}")
    private String apiKey;

    /**
     * Analyze a URL using PageSpeed Insights API.
     */
    public PageSpeedAnalysis analyzeUrl(String url, Strategy strategy) {
        try {
            log.info("Analyzing URL with PageSpeed: {} ({})", url, strategy);

            String requestUrl = UriComponentsBuilder.fromUriString(PAGESPEED_API_URL)
                    .queryParam("url", url)
                    .queryParam("strategy", strategy.name().toLowerCase())
                    .queryParam("category", "PERFORMANCE")
                    .queryParam("category", "ACCESSIBILITY")
                    .queryParam("category", "BEST_PRACTICES")
                    .queryParam("category", "SEO")
                    .queryParamIfPresent("key", Optional.ofNullable(apiKey).filter(k -> !k.isBlank()))
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parsePageSpeedResponse(url, strategy, response.getBody());
            }

            return createErrorResult(url, strategy, "PageSpeed API returned non-success status");

        } catch (Exception e) {
            log.error("PageSpeed analysis failed for {}: {}", url, e.getMessage());
            return createErrorResult(url, strategy, e.getMessage());
        }
    }

    /**
     * Get Core Web Vitals for a URL.
     */
    public CoreWebVitals getCoreWebVitals(String url) {
        // Prefer mobile strategy for Core Web Vitals as it's the primary ranking signal
        PageSpeedAnalysis mobileAnalysis = analyzeUrl(url, Strategy.MOBILE);

        if (!mobileAnalysis.success) {
            return CoreWebVitals.builder()
                    .url(url)
                    .fetchedAt(Instant.now())
                    .success(false)
                    .errorMessage(mobileAnalysis.errorMessage)
                    .build();
        }

        return CoreWebVitals.builder()
                .url(url)
                .fetchedAt(Instant.now())
                .success(true)
                .lcpMs(mobileAnalysis.metrics.lcpMs)
                .lcpRating(mobileAnalysis.metrics.lcpRating)
                .fidMs(mobileAnalysis.metrics.fidMs)
                .fidRating(mobileAnalysis.metrics.fidRating)
                .clsScore(mobileAnalysis.metrics.clsScore)
                .clsRating(mobileAnalysis.metrics.clsRating)
                .fcpMs(mobileAnalysis.metrics.fcpMs)
                .fcpRating(mobileAnalysis.metrics.fcpRating)
                .ttfbMs(mobileAnalysis.metrics.ttfbMs)
                .inpMs(mobileAnalysis.metrics.inpMs)
                .inpRating(mobileAnalysis.metrics.inpRating)
                .overallScore(mobileAnalysis.scores.performance)
                .build();
    }

    /**
     * Analyze both desktop and mobile for comprehensive report.
     */
    public ComprehensiveAnalysis analyzeComprehensive(String url) {
        PageSpeedAnalysis mobileAnalysis = analyzeUrl(url, Strategy.MOBILE);
        PageSpeedAnalysis desktopAnalysis = analyzeUrl(url, Strategy.DESKTOP);

        return ComprehensiveAnalysis.builder()
                .url(url)
                .analyzedAt(Instant.now())
                .mobile(mobileAnalysis)
                .desktop(desktopAnalysis)
                .recommendations(generateRecommendations(mobileAnalysis, desktopAnalysis))
                .build();
    }

    /**
     * Batch analyze multiple URLs.
     */
    public List<PageSpeedAnalysis> analyzeUrls(List<String> urls, Strategy strategy) {
        List<PageSpeedAnalysis> results = new ArrayList<>();

        for (String url : urls) {
            results.add(analyzeUrl(url, strategy));

            // Rate limiting - PageSpeed API has quotas
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        return results;
    }

    // ==================== Private Methods ====================

    private PageSpeedAnalysis parsePageSpeedResponse(String url, Strategy strategy, String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode lighthouseResult = root.path("lighthouseResult");

            if (lighthouseResult.isMissingNode()) {
                return createErrorResult(url, strategy, "No Lighthouse result in response");
            }

            // Parse category scores
            JsonNode categories = lighthouseResult.path("categories");
            Scores scores = Scores.builder()
                    .performance(extractScore(categories.path("performance")))
                    .accessibility(extractScore(categories.path("accessibility")))
                    .bestPractices(extractScore(categories.path("best-practices")))
                    .seo(extractScore(categories.path("seo")))
                    .build();

            // Parse audits/metrics
            JsonNode audits = lighthouseResult.path("audits");
            Metrics metrics = parseMetrics(audits);

            // Parse opportunities
            List<Opportunity> opportunities = parseOpportunities(audits);

            // Parse diagnostics
            List<Diagnostic> diagnostics = parseDiagnostics(audits);

            return PageSpeedAnalysis.builder()
                    .url(url)
                    .strategy(strategy)
                    .fetchedAt(Instant.now())
                    .success(true)
                    .scores(scores)
                    .metrics(metrics)
                    .opportunities(opportunities)
                    .diagnostics(diagnostics)
                    .labDataAvailable(true)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse PageSpeed response: {}", e.getMessage());
            return createErrorResult(url, strategy, "Failed to parse response: " + e.getMessage());
        }
    }

    private int extractScore(JsonNode categoryNode) {
        if (categoryNode.isMissingNode()) return 0;
        double score = categoryNode.path("score").asDouble(0);
        return (int) Math.round(score * 100);
    }

    private Metrics parseMetrics(JsonNode audits) {
        Metrics.MetricsBuilder builder = Metrics.builder();

        // Largest Contentful Paint (LCP)
        JsonNode lcp = audits.path("largest-contentful-paint");
        if (!lcp.isMissingNode()) {
            builder.lcpMs(lcp.path("numericValue").asInt());
            builder.lcpRating(getRating(lcp.path("score").asDouble()));
        }

        // First Input Delay (FID) - now largely replaced by INP
        JsonNode fid = audits.path("max-potential-fid");
        if (!fid.isMissingNode()) {
            builder.fidMs(fid.path("numericValue").asInt());
            builder.fidRating(getRating(fid.path("score").asDouble()));
        }

        // Cumulative Layout Shift (CLS)
        JsonNode cls = audits.path("cumulative-layout-shift");
        if (!cls.isMissingNode()) {
            builder.clsScore(BigDecimal.valueOf(cls.path("numericValue").asDouble())
                    .setScale(3, RoundingMode.HALF_UP));
            builder.clsRating(getRating(cls.path("score").asDouble()));
        }

        // First Contentful Paint (FCP)
        JsonNode fcp = audits.path("first-contentful-paint");
        if (!fcp.isMissingNode()) {
            builder.fcpMs(fcp.path("numericValue").asInt());
            builder.fcpRating(getRating(fcp.path("score").asDouble()));
        }

        // Time to First Byte (TTFB)
        JsonNode ttfb = audits.path("server-response-time");
        if (!ttfb.isMissingNode()) {
            builder.ttfbMs(ttfb.path("numericValue").asInt());
        }

        // Interaction to Next Paint (INP) - replacement for FID
        JsonNode inp = audits.path("interaction-to-next-paint");
        if (!inp.isMissingNode()) {
            builder.inpMs(inp.path("numericValue").asInt());
            builder.inpRating(getRating(inp.path("score").asDouble()));
        }

        // Speed Index
        JsonNode si = audits.path("speed-index");
        if (!si.isMissingNode()) {
            builder.speedIndexMs(si.path("numericValue").asInt());
        }

        // Time to Interactive
        JsonNode tti = audits.path("interactive");
        if (!tti.isMissingNode()) {
            builder.ttiMs(tti.path("numericValue").asInt());
        }

        // Total Blocking Time
        JsonNode tbt = audits.path("total-blocking-time");
        if (!tbt.isMissingNode()) {
            builder.tbtMs(tbt.path("numericValue").asInt());
        }

        return builder.build();
    }

    private String getRating(double score) {
        if (score >= 0.9) return "GOOD";
        if (score >= 0.5) return "NEEDS_IMPROVEMENT";
        return "POOR";
    }

    private List<Opportunity> parseOpportunities(JsonNode audits) {
        List<Opportunity> opportunities = new ArrayList<>();

        // Key performance opportunities
        String[] opportunityIds = {
                "render-blocking-resources",
                "unused-css-rules",
                "unused-javascript",
                "offscreen-images",
                "unminified-css",
                "unminified-javascript",
                "efficient-animated-content",
                "uses-webp-images",
                "uses-optimized-images",
                "uses-responsive-images",
                "uses-text-compression",
                "uses-rel-preconnect",
                "server-response-time",
                "redirects",
                "preload-lcp-image",
                "uses-http2",
                "lcp-lazy-loaded"
        };

        for (String id : opportunityIds) {
            JsonNode audit = audits.path(id);
            if (!audit.isMissingNode() && audit.path("score").asDouble(1) < 1) {
                int savingsMs = audit.path("numericValue").asInt();
                String displayValue = audit.path("displayValue").asText("");

                opportunities.add(Opportunity.builder()
                        .id(id)
                        .title(audit.path("title").asText())
                        .description(audit.path("description").asText())
                        .savingsMs(savingsMs)
                        .displayValue(displayValue)
                        .score(audit.path("score").asDouble())
                        .build());
            }
        }

        // Sort by potential savings
        opportunities.sort((a, b) -> Integer.compare(b.savingsMs, a.savingsMs));

        return opportunities;
    }

    private List<Diagnostic> parseDiagnostics(JsonNode audits) {
        List<Diagnostic> diagnostics = new ArrayList<>();

        // Key diagnostics
        String[] diagnosticIds = {
                "dom-size",
                "critical-request-chains",
                "mainthread-work-breakdown",
                "bootup-time",
                "font-display",
                "third-party-summary",
                "uses-passive-event-listeners",
                "no-document-write",
                "uses-long-cache-ttl",
                "total-byte-weight",
                "no-unload-listeners",
                "legacy-javascript"
        };

        for (String id : diagnosticIds) {
            JsonNode audit = audits.path(id);
            if (!audit.isMissingNode()) {
                double score = audit.path("score").asDouble(1);

                diagnostics.add(Diagnostic.builder()
                        .id(id)
                        .title(audit.path("title").asText())
                        .description(audit.path("description").asText())
                        .displayValue(audit.path("displayValue").asText(""))
                        .score(score)
                        .passed(score >= 0.9)
                        .build());
            }
        }

        return diagnostics;
    }

    private List<Recommendation> generateRecommendations(
            PageSpeedAnalysis mobile,
            PageSpeedAnalysis desktop) {

        List<Recommendation> recommendations = new ArrayList<>();

        // Core Web Vitals recommendations
        if (mobile.success && mobile.metrics != null) {
            // LCP
            if ("POOR".equals(mobile.metrics.lcpRating)) {
                recommendations.add(Recommendation.builder()
                        .category("Core Web Vitals")
                        .metric("LCP")
                        .priority("CRITICAL")
                        .title("Improve Largest Contentful Paint")
                        .description("LCP is above 4 seconds, which is poor. Optimize the largest content element on your page.")
                        .suggestions(List.of(
                                "Optimize and compress images",
                                "Use a CDN to serve assets closer to users",
                                "Preload critical resources",
                                "Remove render-blocking resources"
                        ))
                        .build());
            } else if ("NEEDS_IMPROVEMENT".equals(mobile.metrics.lcpRating)) {
                recommendations.add(Recommendation.builder()
                        .category("Core Web Vitals")
                        .metric("LCP")
                        .priority("HIGH")
                        .title("Optimize Largest Contentful Paint")
                        .description("LCP is between 2.5-4 seconds. Consider optimizations to reach the good threshold.")
                        .suggestions(List.of(
                                "Optimize server response time",
                                "Use efficient image formats (WebP)",
                                "Implement lazy loading for below-fold images"
                        ))
                        .build());
            }

            // CLS
            if ("POOR".equals(mobile.metrics.clsRating)) {
                recommendations.add(Recommendation.builder()
                        .category("Core Web Vitals")
                        .metric("CLS")
                        .priority("CRITICAL")
                        .title("Fix Cumulative Layout Shift Issues")
                        .description("CLS is above 0.25, causing significant layout shifts. This hurts user experience.")
                        .suggestions(List.of(
                                "Set explicit dimensions for images and videos",
                                "Reserve space for ads and embeds",
                                "Avoid inserting content above existing content",
                                "Use transform animations instead of changing layout properties"
                        ))
                        .build());
            }

            // INP/FID
            if ("POOR".equals(mobile.metrics.inpRating) || "POOR".equals(mobile.metrics.fidRating)) {
                recommendations.add(Recommendation.builder()
                        .category("Core Web Vitals")
                        .metric("INP/FID")
                        .priority("CRITICAL")
                        .title("Improve Interactivity")
                        .description("Page is slow to respond to user interactions.")
                        .suggestions(List.of(
                                "Break up long JavaScript tasks",
                                "Reduce JavaScript bundle size",
                                "Remove unused JavaScript",
                                "Use web workers for heavy computations"
                        ))
                        .build());
            }
        }

        // Performance score recommendations
        if (mobile.success && mobile.scores.performance < 50) {
            recommendations.add(Recommendation.builder()
                    .category("Performance")
                    .metric("Overall Score")
                    .priority("CRITICAL")
                    .title("Critical Performance Issues")
                    .description("Mobile performance score is below 50. This will significantly impact SEO and user experience.")
                    .suggestions(List.of(
                            "Review and implement all opportunity suggestions",
                            "Consider a performance audit",
                            "Implement progressive loading strategies"
                    ))
                    .build());
        }

        // Mobile vs Desktop comparison
        if (mobile.success && desktop.success) {
            int scoreDiff = desktop.scores.performance - mobile.scores.performance;
            if (scoreDiff > 30) {
                recommendations.add(Recommendation.builder()
                        .category("Mobile Optimization")
                        .metric("Score Difference")
                        .priority("HIGH")
                        .title("Large Mobile/Desktop Performance Gap")
                        .description(String.format("Mobile score (%d) is significantly lower than desktop (%d). " +
                                        "Focus on mobile-specific optimizations.",
                                mobile.scores.performance, desktop.scores.performance))
                        .suggestions(List.of(
                                "Implement responsive images",
                                "Reduce JavaScript for mobile",
                                "Consider AMP for content pages"
                        ))
                        .build());
            }
        }

        // Sort by priority
        Map<String, Integer> priorityOrder = Map.of("CRITICAL", 0, "HIGH", 1, "MEDIUM", 2, "LOW", 3);
        recommendations.sort((a, b) ->
                Integer.compare(
                        priorityOrder.getOrDefault(a.priority, 4),
                        priorityOrder.getOrDefault(b.priority, 4)
                ));

        return recommendations;
    }

    private PageSpeedAnalysis createErrorResult(String url, Strategy strategy, String error) {
        return PageSpeedAnalysis.builder()
                .url(url)
                .strategy(strategy)
                .fetchedAt(Instant.now())
                .success(false)
                .errorMessage(error)
                .build();
    }

    // ==================== DTOs ====================

    public enum Strategy {
        MOBILE,
        DESKTOP
    }

    @lombok.Builder
    public record PageSpeedAnalysis(
            String url,
            Strategy strategy,
            Instant fetchedAt,
            boolean success,
            String errorMessage,
            Scores scores,
            Metrics metrics,
            List<Opportunity> opportunities,
            List<Diagnostic> diagnostics,
            boolean labDataAvailable
    ) {}

    @lombok.Builder
    public record Scores(
            int performance,
            int accessibility,
            int bestPractices,
            int seo
    ) {}

    @lombok.Builder
    public record Metrics(
            Integer lcpMs,
            String lcpRating,
            Integer fidMs,
            String fidRating,
            BigDecimal clsScore,
            String clsRating,
            Integer fcpMs,
            String fcpRating,
            Integer ttfbMs,
            Integer inpMs,
            String inpRating,
            Integer speedIndexMs,
            Integer ttiMs,
            Integer tbtMs
    ) {}

    @lombok.Builder
    public record CoreWebVitals(
            String url,
            Instant fetchedAt,
            boolean success,
            String errorMessage,
            Integer lcpMs,
            String lcpRating,
            Integer fidMs,
            String fidRating,
            BigDecimal clsScore,
            String clsRating,
            Integer fcpMs,
            String fcpRating,
            Integer ttfbMs,
            Integer inpMs,
            String inpRating,
            int overallScore
    ) {}

    @lombok.Builder
    public record Opportunity(
            String id,
            String title,
            String description,
            int savingsMs,
            String displayValue,
            double score
    ) {}

    @lombok.Builder
    public record Diagnostic(
            String id,
            String title,
            String description,
            String displayValue,
            double score,
            boolean passed
    ) {}

    @lombok.Builder
    public record Recommendation(
            String category,
            String metric,
            String priority,
            String title,
            String description,
            List<String> suggestions
    ) {}

    @lombok.Builder
    public record ComprehensiveAnalysis(
            String url,
            Instant analyzedAt,
            PageSpeedAnalysis mobile,
            PageSpeedAnalysis desktop,
            List<Recommendation> recommendations
    ) {}
}
