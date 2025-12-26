package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.RefreshTaskMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentRefreshService {

    private final ContentRefreshTaskRepository refreshTaskRepository;
    private final ArticleRepository articleRepository;
    private final OrganizationRepository organizationRepository;
    private final RefreshTaskMapper refreshTaskMapper;
    private final SEOAnalysisService seoAnalysisService;

    private static final int STALE_CONTENT_DAYS = 90;

    @Transactional(readOnly = true)
    public Page<RefreshTaskResponse> getRefreshQueue(UUID organizationId, String status, Pageable pageable) {
        Page<ContentRefreshTask> tasks;

        if (status != null && !status.isBlank()) {
            tasks = refreshTaskRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            tasks = refreshTaskRepository.findByOrganizationIdOrderByPriorityDesc(organizationId, pageable);
        }

        return tasks.map(refreshTaskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public RefreshTaskResponse getRefreshTask(UUID taskId) {
        ContentRefreshTask task = refreshTaskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Refresh task not found: " + taskId));
        return refreshTaskMapper.toResponse(task);
    }

    @Transactional
    public RefreshTaskResponse createRefreshTask(UUID articleId, String triggerType, Map<String, Object> details) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        // Check if task already exists for this article
        Optional<ContentRefreshTask> existingTask = refreshTaskRepository
                .findByArticleIdAndStatus(articleId, ContentRefreshTask.STATUS_PENDING);
        if (existingTask.isPresent()) {
            return refreshTaskMapper.toResponse(existingTask.get());
        }

        ContentRefreshTask task = ContentRefreshTask.builder()
                .organization(article.getOrganization())
                .article(article)
                .triggerType(triggerType)
                .triggerDetails(details != null ? details : new HashMap<>())
                .status(ContentRefreshTask.STATUS_PENDING)
                .priority(calculatePriority(article, triggerType))
                .impactScore(calculateImpactScore(article))
                .recommendations(generateRecommendations(article, triggerType))
                .build();

        task = refreshTaskRepository.save(task);

        log.info("Refresh task created for article {}: {}", articleId, triggerType);

        return refreshTaskMapper.toResponse(task);
    }

    @Transactional
    public RefreshTaskResponse applyRefresh(UUID taskId, ApplyRefreshRequest request) {
        ContentRefreshTask task = refreshTaskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Refresh task not found: " + taskId));

        Article article = task.getArticle();

        // Capture before metrics
        task.setBeforeMetrics(captureMetrics(article));
        task.start();
        refreshTaskRepository.save(task);

        try {
            // Apply refresh based on options - placeholder for actual AI-based refresh
            // In a real implementation, this would integrate with AI service

            // Run SEO analysis on content
            String primaryKeyword = article.getTargetKeyword() != null
                    ? article.getTargetKeyword().getKeyword()
                    : null;
            SEOAnalysisResponse analysis = seoAnalysisService.analyzeContent(
                    article.getContent(),
                    article.getTitle(),
                    article.getMetaTitle(),
                    article.getMetaDescription(),
                    primaryKeyword
            );
            article.setSeoScore(analysis.getOverallScore());
            article.setLastModifiedAt(Instant.now());
            articleRepository.save(article);

            // Complete task
            task.complete(captureMetrics(article));
            refreshTaskRepository.save(task);

            log.info("Refresh applied to article {}", article.getId());

            return refreshTaskMapper.toResponse(task);

        } catch (Exception e) {
            log.error("Failed to apply refresh to article {}", article.getId(), e);
            task.skip("Error: " + e.getMessage());
            refreshTaskRepository.save(task);
            throw new RuntimeException("Failed to apply refresh: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void dismissRefreshTask(UUID taskId) {
        ContentRefreshTask task = refreshTaskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Refresh task not found: " + taskId));

        task.skip("Dismissed by user");
        refreshTaskRepository.save(task);
    }

    @Scheduled(cron = "0 0 2 * * *") // Daily at 2 AM
    @Transactional
    public void scanForStaleContent() {
        log.info("Starting stale content scan");

        List<Organization> organizations = organizationRepository.findAll();

        for (Organization org : organizations) {
            try {
                scanOrganizationForRefresh(org);
            } catch (Exception e) {
                log.error("Failed to scan organization {} for stale content", org.getId(), e);
            }
        }

        log.info("Stale content scan completed");
    }

    @Transactional
    public void scanOrganizationForRefresh(Organization organization) {
        Instant threshold = Instant.now().minus(STALE_CONTENT_DAYS, ChronoUnit.DAYS);
        List<Article> staleArticles = articleRepository.findArticlesNeedingRefresh(
                organization.getId(), threshold);

        for (Article article : staleArticles) {
            // Check if task already exists
            if (refreshTaskRepository.findByArticleIdAndStatus(article.getId(), ContentRefreshTask.STATUS_PENDING).isEmpty()) {
                String triggerType = determineTriggerType(article);
                Map<String, Object> details = buildTriggerDetails(article);

                ContentRefreshTask task = ContentRefreshTask.builder()
                        .organization(organization)
                        .article(article)
                        .triggerType(triggerType)
                        .triggerDetails(details)
                        .status(ContentRefreshTask.STATUS_PENDING)
                        .priority(calculatePriority(article, triggerType))
                        .impactScore(calculateImpactScore(article))
                        .recommendations(generateRecommendations(article, triggerType))
                        .build();

                refreshTaskRepository.save(task);
                log.debug("Created refresh task for article {}: {}", article.getId(), triggerType);
            }
        }
    }

    private String determineTriggerType(Article article) {
        Instant lastModified = article.getLastModifiedAt() != null
                ? article.getLastModifiedAt()
                : article.getPublishedAt();

        if (lastModified == null) {
            return ContentRefreshTask.TRIGGER_OUTDATED;
        }

        long daysSinceModified = ChronoUnit.DAYS.between(lastModified, Instant.now());

        if (daysSinceModified > 180) {
            return ContentRefreshTask.TRIGGER_OUTDATED;
        }

        if (article.getSeoScore() != null && article.getSeoScore() < 60) {
            return ContentRefreshTask.TRIGGER_CONTENT_DECAY;
        }

        if (article.getTotalViews() != null && article.getTotalViews() < 10) {
            return ContentRefreshTask.TRIGGER_TRAFFIC_DECLINE;
        }

        return ContentRefreshTask.TRIGGER_OUTDATED;
    }

    private Map<String, Object> buildTriggerDetails(Article article) {
        Map<String, Object> details = new HashMap<>();

        Instant lastModified = article.getLastModifiedAt() != null
                ? article.getLastModifiedAt()
                : article.getPublishedAt();

        if (lastModified != null) {
            details.put("daysSinceModified", ChronoUnit.DAYS.between(lastModified, Instant.now()));
        }

        details.put("currentSeoScore", article.getSeoScore());
        details.put("wordCount", article.getWordCount());
        details.put("totalViews", article.getTotalViews());

        return details;
    }

    private int calculatePriority(Article article, String triggerType) {
        int priority = 50; // Base priority

        // Increase priority based on trigger type
        switch (triggerType) {
            case ContentRefreshTask.TRIGGER_RANKING_DROP -> priority += 30;
            case ContentRefreshTask.TRIGGER_TRAFFIC_DECLINE -> priority += 20;
            case ContentRefreshTask.TRIGGER_CONTENT_DECAY -> priority += 20;
            case ContentRefreshTask.TRIGGER_OUTDATED -> priority += 10;
        }

        // Increase priority for high-performing content
        if (article.getTotalViews() != null && article.getTotalViews() > 100) {
            priority += 20;
        }

        return Math.min(priority, 100);
    }

    private int calculateImpactScore(Article article) {
        int score = 50; // Base score

        // SEO improvement potential
        if (article.getSeoScore() != null) {
            score += Math.max(0, 100 - article.getSeoScore()) / 2;
        }

        // Traffic potential
        if (article.getTotalViews() != null && article.getTotalViews() > 50) {
            score += 20;
        }

        return Math.min(score, 100);
    }

    private List<ContentRefreshTask.RefreshRecommendation> generateRecommendations(Article article, String triggerType) {
        List<ContentRefreshTask.RefreshRecommendation> recommendations = new ArrayList<>();

        // Based on trigger type
        switch (triggerType) {
            case ContentRefreshTask.TRIGGER_OUTDATED -> {
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("UPDATE_STATS")
                        .description("Update statistics and data with current information")
                        .effort("MEDIUM")
                        .impact("HIGH")
                        .build());
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("REVIEW_LINKS")
                        .description("Check and update all external links")
                        .effort("LOW")
                        .impact("MEDIUM")
                        .build());
            }
            case ContentRefreshTask.TRIGGER_CONTENT_DECAY -> {
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("OPTIMIZE_TITLE")
                        .description("Improve title tag for better click-through rate")
                        .effort("LOW")
                        .impact("HIGH")
                        .build());
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("ADD_KEYWORDS")
                        .description("Incorporate more relevant keywords naturally")
                        .effort("MEDIUM")
                        .impact("HIGH")
                        .build());
            }
            case ContentRefreshTask.TRIGGER_TRAFFIC_DECLINE -> {
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("EXPAND_CONTENT")
                        .description("Add more comprehensive coverage of the topic")
                        .effort("HIGH")
                        .impact("HIGH")
                        .build());
                recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                        .type("ADD_INTERNAL_LINKS")
                        .description("Add more internal links to boost visibility")
                        .effort("LOW")
                        .impact("MEDIUM")
                        .build());
            }
        }

        // General recommendations
        if (article.getWordCount() != null && article.getWordCount() < 1500) {
            recommendations.add(ContentRefreshTask.RefreshRecommendation.builder()
                    .type("EXPAND_CONTENT")
                    .description("Content is below recommended length. Consider expanding.")
                    .effort("HIGH")
                    .impact("MEDIUM")
                    .build());
        }

        return recommendations;
    }

    private Map<String, Object> captureMetrics(Article article) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("seoScore", article.getSeoScore());
        metrics.put("wordCount", article.getWordCount());
        metrics.put("totalViews", article.getTotalViews());
        metrics.put("uniqueViews", article.getUniqueViews());
        return metrics;
    }

    @Transactional(readOnly = true)
    public List<RefreshTaskResponse> getTopPriorityTasks(UUID organizationId, int limit) {
        List<ContentRefreshTask> tasks = refreshTaskRepository.findTopPriorityByOrganizationId(organizationId, limit);
        return refreshTaskMapper.toResponseList(tasks);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getRefreshStats(UUID organizationId) {
        Map<String, Object> stats = new HashMap<>();

        stats.put("pending", refreshTaskRepository.countByOrganizationIdAndStatus(
                organizationId, ContentRefreshTask.STATUS_PENDING));
        stats.put("inProgress", refreshTaskRepository.countByOrganizationIdAndStatus(
                organizationId, ContentRefreshTask.STATUS_IN_PROGRESS));
        stats.put("completed", refreshTaskRepository.countByOrganizationIdAndStatus(
                organizationId, ContentRefreshTask.STATUS_COMPLETED));

        List<ContentRefreshTask> highPriority = refreshTaskRepository.findTopPriorityByOrganizationId(organizationId, 5);
        stats.put("highPriorityCount", highPriority.size());

        return stats;
    }
}
