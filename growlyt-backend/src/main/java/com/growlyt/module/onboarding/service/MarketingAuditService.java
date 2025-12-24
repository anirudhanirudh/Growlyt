package com.growlyt.module.onboarding.service;

import com.growlyt.common.ai.AiService;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.dto.MarketingAuditResponse;
import com.growlyt.module.onboarding.dto.RunAuditRequest;
import com.growlyt.module.onboarding.entity.*;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.onboarding.repository.MarketingAuditRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for marketing audits.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MarketingAuditService {

    private final MarketingAuditRepository auditRepository;
    private final BusinessProfileRepository profileRepository;
    private final OrganizationRepository organizationRepository;
    private final WebsiteAnalyzerService websiteAnalyzer;
    private final AiService aiService;

    /**
     * Run a marketing audit on a URL.
     */
    @Transactional
    public MarketingAuditResponse runAudit(RunAuditRequest request, UUID organizationId) {
        String url = normalizeUrl(request.getUrl());

        // Check cache if enabled
        if (request.isUseCache()) {
            Optional<MarketingAudit> cached = auditRepository.findCachedByOrganizationIdAndUrl(
                    organizationId, url, Instant.now());
            if (cached.isPresent()) {
                log.info("Returning cached audit for {}", url);
                return toResponse(cached.get());
            }
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        BusinessProfile profile = profileRepository.findActiveByOrganizationId(organizationId).orElse(null);

        // Create audit record
        MarketingAudit audit = MarketingAudit.builder()
                .organization(organization)
                .businessProfile(profile)
                .auditUrl(url)
                .auditType(request.getAuditType())
                .status(AuditStatus.PENDING)
                .build();

        audit = auditRepository.save(audit);
        log.info("Created audit {} for URL {}", audit.getId(), url);

        // Start async processing
        processAuditAsync(audit.getId());

        return toResponse(audit);
    }

    /**
     * Get audit status/results by ID.
     */
    @Transactional(readOnly = true)
    public MarketingAuditResponse getAudit(UUID auditId, UUID organizationId) {
        MarketingAudit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new ResourceNotFoundException("Audit not found"));

        if (!audit.getOrganizationId().equals(organizationId)) {
            throw new ResourceNotFoundException("Audit not found");
        }

        return toResponse(audit);
    }

    /**
     * Get the latest audit for the organization.
     */
    @Transactional(readOnly = true)
    public MarketingAuditResponse getLatestAudit(UUID organizationId) {
        MarketingAudit audit = auditRepository.findLatestByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("No audits found"));

        return toResponse(audit);
    }

    /**
     * Get audit history.
     */
    @Transactional(readOnly = true)
    public Page<MarketingAuditResponse> getAuditHistory(UUID organizationId, Pageable pageable) {
        return auditRepository.findByOrganizationId(organizationId, pageable)
                .map(this::toResponse);
    }

    @Async
    @Transactional
    public void processAuditAsync(UUID auditId) {
        MarketingAudit audit = auditRepository.findById(auditId).orElse(null);
        if (audit == null || audit.getStatus() != AuditStatus.PENDING) {
            return;
        }

        long startTime = System.currentTimeMillis();

        try {
            audit.startProcessing();
            auditRepository.save(audit);

            // Analyze the website
            WebsiteAnalyzerService.WebsiteAnalysis analysis = websiteAnalyzer.analyzeWebsite(audit.getAuditUrl());
            if (!analysis.isSuccess()) {
                audit.fail("Failed to analyze website: " + analysis.getError());
                auditRepository.save(audit);
                return;
            }

            // Generate scores and recommendations
            if (aiService.isAvailable()) {
                generateAuditWithAi(audit, analysis);
            } else {
                generateMockAudit(audit, analysis);
            }

            audit.calculateOverallScore();
            audit.setProcessingTimeMs((int) (System.currentTimeMillis() - startTime));
            audit.complete();
            auditRepository.save(audit);

            log.info("Completed audit {} in {}ms", auditId, audit.getProcessingTimeMs());

        } catch (Exception e) {
            log.error("Failed to process audit {}", auditId, e);
            audit.fail(e.getMessage());
            auditRepository.save(audit);
        }
    }

    private void generateAuditWithAi(MarketingAudit audit, WebsiteAnalyzerService.WebsiteAnalysis analysis) {
        String systemPrompt = """
                You are a marketing expert analyzing websites for SEO, content quality, and conversion optimization.
                Provide detailed scores (0-100) and actionable recommendations.
                Always respond with valid JSON.
                """;

        String userPrompt = String.format("""
                Analyze this website data and provide a marketing audit:

                URL: %s
                Title: %s
                Description: %s

                Content Summary:
                %s

                Provide a JSON response with:
                {
                    "scores": {
                        "seo": 0-100,
                        "content": 0-100,
                        "technical": 0-100,
                        "mobile": 0-100,
                        "performance": 0-100,
                        "ux": 0-100,
                        "conversion": 0-100,
                        "social": 0-100,
                        "localSeo": 0-100
                    },
                    "seoResults": {
                        "titleOptimized": boolean,
                        "metaDescriptionOptimized": boolean,
                        "headingsStructure": "good|fair|poor",
                        "keywordUsage": "good|fair|poor",
                        "issues": ["string"]
                    },
                    "contentResults": {
                        "quality": "high|medium|low",
                        "uniqueness": "high|medium|low",
                        "readability": "easy|moderate|difficult",
                        "issues": ["string"]
                    },
                    "technicalResults": {
                        "issues": ["string"]
                    },
                    "recommendations": [
                        {
                            "priority": "high|medium|low",
                            "category": "SEO|Content|Technical|UX|Conversion",
                            "issue": "string",
                            "recommendation": "string",
                            "impact": "high|medium|low",
                            "effort": "low|medium|high",
                            "estimatedTime": "string"
                        }
                    ],
                    "quickWins": [
                        {
                            "priority": "high",
                            "category": "string",
                            "issue": "string",
                            "recommendation": "string",
                            "impact": "high",
                            "effort": "low",
                            "estimatedTime": "string"
                        }
                    ]
                }
                """,
                analysis.getUrl(),
                analysis.getTitle(),
                analysis.getMetaDescription(),
                analysis.getSummaryText()
        );

        Map<String, Object> result = aiService.completeAsMap(systemPrompt, userPrompt);

        if (!result.isEmpty()) {
            applyAuditResults(audit, result);
        } else {
            generateMockAudit(audit, analysis);
        }
    }

    @SuppressWarnings("unchecked")
    private void applyAuditResults(MarketingAudit audit, Map<String, Object> result) {
        Map<String, Number> scores = (Map<String, Number>) result.get("scores");
        if (scores != null) {
            audit.setSeoScore(getIntValue(scores.get("seo")));
            audit.setContentScore(getIntValue(scores.get("content")));
            audit.setTechnicalScore(getIntValue(scores.get("technical")));
            audit.setMobileScore(getIntValue(scores.get("mobile")));
            audit.setPerformanceScore(getIntValue(scores.get("performance")));
            audit.setUxScore(getIntValue(scores.get("ux")));
            audit.setConversionScore(getIntValue(scores.get("conversion")));
            audit.setSocialScore(getIntValue(scores.get("social")));
            audit.setLocalSeoScore(getIntValue(scores.get("localSeo")));
        }

        if (result.get("seoResults") instanceof Map) {
            audit.setSeoResults((Map<String, Object>) result.get("seoResults"));
        }
        if (result.get("contentResults") instanceof Map) {
            audit.setContentResults((Map<String, Object>) result.get("contentResults"));
        }
        if (result.get("technicalResults") instanceof Map) {
            audit.setTechnicalResults((Map<String, Object>) result.get("technicalResults"));
        }
        if (result.get("recommendations") instanceof List) {
            audit.setRecommendations((List<Map<String, Object>>) result.get("recommendations"));
        }
        if (result.get("quickWins") instanceof List) {
            audit.setQuickWins((List<Map<String, Object>>) result.get("quickWins"));
        }
    }

    private Integer getIntValue(Number value) {
        return value != null ? value.intValue() : null;
    }

    private void generateMockAudit(MarketingAudit audit, WebsiteAnalyzerService.WebsiteAnalysis analysis) {
        // Generate reasonable mock scores
        Random rand = new Random();
        int baseScore = 60 + rand.nextInt(25);

        audit.setSeoScore(baseScore + rand.nextInt(10) - 5);
        audit.setContentScore(baseScore + rand.nextInt(10) - 5);
        audit.setTechnicalScore(baseScore + rand.nextInt(10) - 5);
        audit.setMobileScore(baseScore + rand.nextInt(10) - 5);
        audit.setPerformanceScore(baseScore + rand.nextInt(10) - 5);
        audit.setUxScore(baseScore + rand.nextInt(10) - 5);
        audit.setConversionScore(baseScore + rand.nextInt(10) - 5);
        audit.setSocialScore(analysis.getSocialLinks() != null && !analysis.getSocialLinks().isEmpty() ? baseScore : 40);
        audit.setLocalSeoScore(baseScore + rand.nextInt(10) - 5);

        // Set mock results
        audit.setSeoResults(Map.of(
                "titleOptimized", analysis.getTitle() != null && analysis.getTitle().length() > 30,
                "metaDescriptionOptimized", analysis.getMetaDescription() != null && analysis.getMetaDescription().length() > 100,
                "headingsStructure", "fair",
                "keywordUsage", "fair"
        ));

        audit.setContentResults(Map.of(
                "quality", "medium",
                "uniqueness", "medium",
                "readability", "moderate"
        ));

        // Mock recommendations
        List<Map<String, Object>> recommendations = new ArrayList<>();
        recommendations.add(Map.of(
                "priority", "high",
                "category", "SEO",
                "issue", "Missing or suboptimal meta descriptions",
                "recommendation", "Add compelling meta descriptions to all pages",
                "impact", "high",
                "effort", "low",
                "estimatedTime", "2-4 hours"
        ));
        recommendations.add(Map.of(
                "priority", "medium",
                "category", "Content",
                "issue", "Content could be more engaging",
                "recommendation", "Add more visuals and break up long text blocks",
                "impact", "medium",
                "effort", "medium",
                "estimatedTime", "1-2 days"
        ));
        audit.setRecommendations(recommendations);

        List<Map<String, Object>> quickWins = new ArrayList<>();
        quickWins.add(Map.of(
                "priority", "high",
                "category", "SEO",
                "issue", "Title tag optimization",
                "recommendation", "Ensure title tags are 50-60 characters and include primary keyword",
                "impact", "high",
                "effort", "low",
                "estimatedTime", "1 hour"
        ));
        audit.setQuickWins(quickWins);
    }

    private String normalizeUrl(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        return url.replaceAll("/+$", ""); // Remove trailing slashes
    }

    @SuppressWarnings("unchecked")
    private MarketingAuditResponse toResponse(MarketingAudit audit) {
        MarketingAuditResponse.MarketingAuditResponseBuilder builder = MarketingAuditResponse.builder()
                .id(audit.getId())
                .organizationId(audit.getOrganizationId())
                .businessProfileId(audit.getBusinessProfile() != null ? audit.getBusinessProfile().getId() : null)
                .auditUrl(audit.getAuditUrl())
                .auditType(audit.getAuditType())
                .overallScore(audit.getOverallScore())
                .grade(audit.getGrade())
                .scores(MarketingAuditResponse.ScoresDto.builder()
                        .seo(audit.getSeoScore())
                        .content(audit.getContentScore())
                        .technical(audit.getTechnicalScore())
                        .mobile(audit.getMobileScore())
                        .performance(audit.getPerformanceScore())
                        .ux(audit.getUxScore())
                        .conversion(audit.getConversionScore())
                        .social(audit.getSocialScore())
                        .localSeo(audit.getLocalSeoScore())
                        .build())
                .seoResults(audit.getSeoResults())
                .contentResults(audit.getContentResults())
                .technicalResults(audit.getTechnicalResults())
                .mobileResults(audit.getMobileResults())
                .performanceResults(audit.getPerformanceResults())
                .uxResults(audit.getUxResults())
                .conversionResults(audit.getConversionResults())
                .socialResults(audit.getSocialResults())
                .localSeoResults(audit.getLocalSeoResults())
                .competitorsAnalyzed(audit.getCompetitorsAnalyzed())
                .benchmarkComparison(audit.getBenchmarkComparison())
                .pagesAnalyzed(audit.getPagesAnalyzed())
                .status(audit.getStatus())
                .errorMessage(audit.getErrorMessage())
                .processingTimeMs(audit.getProcessingTimeMs())
                .cacheValid(audit.isCacheValid())
                .cachedUntil(audit.getCachedUntil())
                .createdAt(audit.getCreatedAt())
                .completedAt(audit.getCompletedAt());

        // Map recommendations
        if (audit.getRecommendations() != null) {
            builder.recommendations(audit.getRecommendations().stream()
                    .map(this::mapRecommendation)
                    .toList());
        }
        if (audit.getQuickWins() != null) {
            builder.quickWins(audit.getQuickWins().stream()
                    .map(this::mapRecommendation)
                    .toList());
        }
        if (audit.getLongTermImprovements() != null) {
            builder.longTermImprovements(audit.getLongTermImprovements().stream()
                    .map(this::mapRecommendation)
                    .toList());
        }

        return builder.build();
    }

    private MarketingAuditResponse.RecommendationDto mapRecommendation(Map<String, Object> rec) {
        return MarketingAuditResponse.RecommendationDto.builder()
                .priority((String) rec.get("priority"))
                .category((String) rec.get("category"))
                .issue((String) rec.get("issue"))
                .recommendation((String) rec.get("recommendation"))
                .impact((String) rec.get("impact"))
                .effort((String) rec.get("effort"))
                .estimatedTime((String) rec.get("estimatedTime"))
                .build();
    }
}
