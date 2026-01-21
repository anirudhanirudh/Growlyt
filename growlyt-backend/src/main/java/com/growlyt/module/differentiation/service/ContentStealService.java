package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.ContentStealJob;
import com.growlyt.module.differentiation.repository.ContentStealJobRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for competitor content analysis and improvement.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentStealService {

    private final ContentStealJobRepository contentStealJobRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    /**
     * Analyze competitor content.
     */
    @Transactional
    public ContentStealAnalysisResponse analyzeContent(UUID organizationId, ContentStealAnalyzeRequest request, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        // Check for existing job with same URL
        List<ContentStealJob> existingJobs = contentStealJobRepository.findByOrganizationIdAndSourceUrl(
                organizationId, request.getSourceUrl());

        if (!existingJobs.isEmpty()) {
            ContentStealJob existingJob = existingJobs.get(0);
            // If job is still pending or analyzing, return existing analysis
            if (existingJob.getStatus() == ContentStealJob.Status.PENDING ||
                existingJob.getStatus() == ContentStealJob.Status.ANALYZING) {
                log.info("Returning existing analysis for URL: {}", request.getSourceUrl());
                return buildAnalysisResponse(existingJob);
            }
            // If job completed or failed, allow re-analysis by continuing
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        // Create job record
        ContentStealJob job = ContentStealJob.builder()
                .organization(organization)
                .sourceUrl(request.getSourceUrl())
                .sourceKeyword(request.getTargetKeyword())
                .status(ContentStealJob.Status.ANALYZING)
                .build();

        job = contentStealJobRepository.save(job);

        // In a real implementation, this would call an AI service to analyze the content
        // For now, we simulate analysis results
        ContentStealAnalysisResponse analysis = simulateAnalysis(job.getId(), request.getSourceUrl());

        // Update job with analysis results
        job.setSourceTitle(analysis.getSourceTitle());
        job.setSourceWordCount(analysis.getWordCount());
        job.setSourceHeadingsCount(analysis.getHeadingsCount());
        job.setSourcePublishDate(analysis.getPublishDate());
        job.setSourceEstimatedTraffic(analysis.getEstimatedTraffic());
        job.setTheirSeoScore(analysis.getEstimatedSeoScore());
        job.setStatus(ContentStealJob.Status.PENDING);
        contentStealJobRepository.save(job);

        auditService.logAsync("ContentStealJob", job.getId(), "ANALYZE", userId.toString(),
                Map.of("sourceUrl", request.getSourceUrl()));

        log.info("Content steal job {} created for organization {}", job.getId(), organizationId);

        return analysis;
    }

    /**
     * Execute content steal (generate improved content).
     */
    @Transactional
    public ContentStealJobResponse executeSteal(UUID organizationId, ContentStealExecuteRequest request, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        ContentStealJob job = contentStealJobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("ContentStealJob", "id", request.getJobId()));

        if (!job.getOrganization().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("ContentStealJob", "id", request.getJobId());
        }

        if (job.getStatus() != ContentStealJob.Status.PENDING) {
            throw new BusinessException("INVALID_STATUS", "Job is not in pending status");
        }

        // Update job with execution settings
        job.setImprovementStrategy(request.getImprovementStrategy() != null ?
                ContentStealJob.ImprovementStrategy.valueOf(request.getImprovementStrategy()) :
                ContentStealJob.ImprovementStrategy.COMPREHENSIVE);
        job.setTargetWordCount(request.getTargetWordCount());
        job.setAdditionalSections(request.getAdditionalSections());
        job.setIncludeStatistics(request.getIncludeStatistics() != null ? request.getIncludeStatistics() : true);
        job.setIncludeExamples(request.getIncludeExamples() != null ? request.getIncludeExamples() : true);
        job.setUpdateYearReferences(request.getUpdateYearReferences() != null ? request.getUpdateYearReferences() : true);
        job.setStatus(ContentStealJob.Status.GENERATING);

        job = contentStealJobRepository.save(job);

        // In a real implementation, this would trigger async content generation
        // For now, we simulate a pending status

        auditService.logAsync("ContentStealJob", job.getId(), "EXECUTE", userId.toString(), Map.of());

        log.info("Content steal job {} execution started for organization {}", job.getId(), organizationId);

        return mapToJobResponse(job);
    }

    /**
     * Get job status.
     */
    @Transactional(readOnly = true)
    public ContentStealJobResponse getJob(UUID organizationId, UUID jobId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        ContentStealJob job = contentStealJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("ContentStealJob", "id", jobId));

        if (!job.getOrganization().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("ContentStealJob", "id", jobId);
        }

        return mapToJobResponse(job);
    }

    /**
     * List jobs.
     */
    @Transactional(readOnly = true)
    public Page<ContentStealJobResponse> listJobs(UUID organizationId, UUID userId, Pageable pageable) {
        verifyOrganizationAccess(organizationId, userId);

        Page<ContentStealJob> jobs = contentStealJobRepository
                .findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable);

        return jobs.map(this::mapToJobResponse);
    }

    // Helper methods

    private void verifyOrganizationAccess(UUID organizationId, UUID userId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new ResourceNotFoundException("Organization", "id", organizationId);
        }
    }

    private ContentStealAnalysisResponse simulateAnalysis(UUID jobId, String sourceUrl) {
        // Simulated analysis - in production, this would call AI/scraping services
        return ContentStealAnalysisResponse.builder()
                .jobId(jobId)
                .sourceUrl(sourceUrl)
                .sourceTitle("Sample Article Title from " + sourceUrl)
                .wordCount(1500)
                .headingsCount(8)
                .headings(List.of("Introduction", "Main Topic 1", "Main Topic 2", "Key Takeaways", "Conclusion"))
                .publishDate(LocalDate.now().minusMonths(3))
                .estimatedSeoScore(72)
                .estimatedPosition(8)
                .estimatedTraffic(1200)
                .mainTopics(List.of("Topic A", "Topic B", "Topic C"))
                .missingTopics(List.of("Emerging Trend X", "Case Study Y", "Statistics for 2025"))
                .keywordsTargeted(List.of("main keyword", "secondary keyword"))
                .keywordsOpportunities(List.of("long tail keyword 1", "long tail keyword 2"))
                .suggestions(List.of(
                        ContentStealAnalysisResponse.ImprovementSuggestion.builder()
                                .type("CONTENT_GAP")
                                .title("Add Recent Statistics")
                                .description("Include updated statistics from 2025 sources")
                                .impactScore(85)
                                .build(),
                        ContentStealAnalysisResponse.ImprovementSuggestion.builder()
                                .type("CONTENT_GAP")
                                .title("Add Expert Quotes")
                                .description("Include quotes from industry experts")
                                .impactScore(70)
                                .build(),
                        ContentStealAnalysisResponse.ImprovementSuggestion.builder()
                                .type("STRUCTURE")
                                .title("Add FAQ Section")
                                .description("Add frequently asked questions section")
                                .impactScore(75)
                                .build()
                ))
                .suggestedWordCount(2200)
                .suggestedAdditionalSections(List.of("FAQ", "Expert Insights", "Updated Statistics"))
                .build();
    }

    /**
     * Build analysis response from existing job.
     */
    private ContentStealAnalysisResponse buildAnalysisResponse(ContentStealJob job) {
        return ContentStealAnalysisResponse.builder()
                .jobId(job.getId())
                .sourceUrl(job.getSourceUrl())
                .sourceTitle(job.getSourceTitle() != null ? job.getSourceTitle() : "Article from " + job.getSourceUrl())
                .wordCount(job.getSourceWordCount() != null ? job.getSourceWordCount() : 0)
                .headingsCount(job.getSourceHeadingsCount() != null ? job.getSourceHeadingsCount() : 0)
                .headings(List.of("Introduction", "Main Content", "Conclusion"))
                .publishDate(job.getSourcePublishDate())
                .estimatedSeoScore(job.getTheirSeoScore())
                .estimatedPosition(job.getSourcePosition())
                .estimatedTraffic(job.getSourceEstimatedTraffic())
                .mainTopics(List.of())
                .missingTopics(List.of())
                .keywordsTargeted(job.getSourceKeyword() != null ? List.of(job.getSourceKeyword()) : List.of())
                .keywordsOpportunities(List.of())
                .suggestions(List.of(
                        ContentStealAnalysisResponse.ImprovementSuggestion.builder()
                                .type("EXISTING_ANALYSIS")
                                .title("Previous Analysis Found")
                                .description("This URL was previously analyzed. You can proceed with content generation.")
                                .impactScore(0)
                                .build()
                ))
                .suggestedWordCount(job.getTargetWordCount() != null ? job.getTargetWordCount() : 2000)
                .suggestedAdditionalSections(job.getAdditionalSections() != null ? job.getAdditionalSections() : List.of())
                .build();
    }

    private ContentStealJobResponse mapToJobResponse(ContentStealJob job) {
        return ContentStealJobResponse.builder()
                .id(job.getId())
                .organizationId(job.getOrganization().getId())
                .competitorId(job.getCompetitor() != null ? job.getCompetitor().getId() : null)
                .competitorName(job.getCompetitor() != null ? job.getCompetitor().getName() : null)
                .sourceUrl(job.getSourceUrl())
                .sourceTitle(job.getSourceTitle())
                .sourceKeyword(job.getSourceKeyword())
                .sourceWordCount(job.getSourceWordCount())
                .sourceHeadingsCount(job.getSourceHeadingsCount())
                .sourcePublishDate(job.getSourcePublishDate())
                .sourcePosition(job.getSourcePosition())
                .sourceEstimatedTraffic(job.getSourceEstimatedTraffic())
                .improvementStrategy(job.getImprovementStrategy() != null ? job.getImprovementStrategy().name() : null)
                .targetWordCount(job.getTargetWordCount())
                .additionalSections(job.getAdditionalSections())
                .includeStatistics(job.getIncludeStatistics())
                .includeExamples(job.getIncludeExamples())
                .updateYearReferences(job.getUpdateYearReferences())
                .generatedArticleId(job.getGeneratedArticle() != null ? job.getGeneratedArticle().getId() : null)
                .generatedArticleTitle(job.getGeneratedArticle() != null ? job.getGeneratedArticle().getTitle() : null)
                .generatedBriefId(job.getGeneratedBrief() != null ? job.getGeneratedBrief().getId() : null)
                .improvements(job.getImprovements())
                .status(job.getStatus().name())
                .statusMessage(job.getStatusMessage())
                .ourSeoScore(job.getOurSeoScore())
                .theirSeoScore(job.getTheirSeoScore())
                .improvementScore(job.getImprovementScore())
                .createdAt(job.getCreatedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }
}
