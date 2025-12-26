package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.ArticleMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleVersionRepository versionRepository;
    private final ContentBriefRepository briefRepository;
    private final KeywordClusterRepository clusterRepository;
    private final KeywordRepository keywordRepository;
    private final OrganizationRepository organizationRepository;
    private final ArticleMapper articleMapper;
    private final SEOAnalysisService seoAnalysisService;

    @Transactional(readOnly = true)
    public Page<ArticleResponse> getArticles(UUID organizationId, ContentStatus status,
                                               ContentType contentType, UUID clusterId,
                                               String search, Pageable pageable) {
        Page<Article> articles;

        if (search != null && !search.isBlank()) {
            articles = articleRepository.searchArticles(organizationId, search, pageable);
        } else if (clusterId != null) {
            articles = articleRepository.findByClusterId(clusterId, pageable);
        } else if (status != null && contentType != null) {
            articles = articleRepository.findWithFilters(organizationId, null, status, contentType, clusterId, pageable);
        } else if (status != null) {
            articles = articleRepository.findByOrganizationIdAndStatusOrderByUpdatedAtDesc(organizationId, status, pageable);
        } else {
            articles = articleRepository.findByOrganizationIdOrderByUpdatedAtDesc(organizationId, pageable);
        }

        return articles.map(articleMapper::toSummaryResponse);
    }

    @Transactional(readOnly = true)
    public ArticleResponse getArticle(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));
        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse createArticle(UUID organizationId, CreateArticleRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        Article.ArticleBuilder builder = Article.builder()
                .organization(organization)
                .title(request.getTitle())
                .slug(generateSlug(request.getTitle()))
                .content(request.getContent())
                .contentType(request.getContentType() != null ? request.getContentType() : ContentType.BLOG_POST)
                .status(ContentStatus.DRAFT)
                .wordCount(countWords(request.getContent()))
                .version(1);

        if (request.getBriefId() != null) {
            ContentBrief brief = briefRepository.findById(request.getBriefId())
                    .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + request.getBriefId()));
            builder.brief(brief);
            if (brief.getTargetKeyword() != null) {
                builder.targetKeyword(brief.getTargetKeyword());
            }
        }

        if (request.getClusterId() != null) {
            KeywordCluster cluster = clusterRepository.findById(request.getClusterId())
                    .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + request.getClusterId()));
            builder.cluster(cluster);
        }

        if (request.getTargetKeywordId() != null) {
            Keyword keyword = keywordRepository.findById(request.getTargetKeywordId())
                    .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + request.getTargetKeywordId()));
            builder.targetKeyword(keyword);
        }

        if (request.getMetaTitle() != null) {
            builder.metaTitle(request.getMetaTitle());
        }
        if (request.getMetaDescription() != null) {
            builder.metaDescription(request.getMetaDescription());
        }

        Article article = builder.build();
        article = articleRepository.save(article);

        // Create initial version
        createVersion(article, "Initial draft", null);

        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse updateArticle(UUID articleId, UpdateArticleRequest request) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        boolean contentChanged = false;

        if (request.getTitle() != null && !request.getTitle().equals(article.getTitle())) {
            article.setTitle(request.getTitle());
            article.setSlug(generateSlug(request.getTitle()));
            contentChanged = true;
        }

        if (request.getContent() != null && !request.getContent().equals(article.getContent())) {
            article.setContent(request.getContent());
            article.setWordCount(countWords(request.getContent()));
            contentChanged = true;
        }

        if (request.getMetaTitle() != null) {
            article.setMetaTitle(request.getMetaTitle());
        }
        if (request.getMetaDescription() != null) {
            article.setMetaDescription(request.getMetaDescription());
        }

        article.setLastModifiedAt(Instant.now());
        article = articleRepository.save(article);

        // Create new version if content changed
        if (contentChanged) {
            createVersion(article, "Content updated", null);
        }

        return articleMapper.toResponse(article);
    }

    @Transactional
    public void deleteArticle(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        // Delete versions first
        versionRepository.deleteByArticle_Id(articleId);

        // Then delete article
        articleRepository.delete(article);
    }

    @Transactional
    public ArticleResponse publishArticle(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        article.setStatus(ContentStatus.PUBLISHED);
        article.setPublishedAt(Instant.now());
        article.setPublishedVersion(article.getVersion());
        article = articleRepository.save(article);

        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse unpublishArticle(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        article.setStatus(ContentStatus.DRAFT);
        article = articleRepository.save(article);

        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse scheduleArticle(UUID articleId, Instant scheduledAt) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        article.setStatus(ContentStatus.SCHEDULED);
        article.setScheduledAt(scheduledAt);
        article = articleRepository.save(article);

        return articleMapper.toResponse(article);
    }

    private void createVersion(Article article, String changeSummary, UUID changedById) {
        article.setVersion(article.getVersion() + 1);

        ArticleVersion version = ArticleVersion.builder()
                .article(article)
                .version(article.getVersion())
                .title(article.getTitle())
                .content(article.getContent())
                .contentJson(article.getContentJson())
                .changeSummary(changeSummary)
                .build();

        versionRepository.save(version);
        articleRepository.save(article);
    }

    @Transactional
    public SEOAnalysisResponse analyzeSEO(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        String primaryKeyword = article.getTargetKeyword() != null
                ? article.getTargetKeyword().getKeyword()
                : (article.getBrief() != null && article.getBrief().getTargetKeyword() != null
                        ? article.getBrief().getTargetKeyword().getKeyword()
                        : null);

        SEOAnalysisResponse analysis = seoAnalysisService.analyzeContent(
                article.getContent(),
                article.getTitle(),
                article.getMetaTitle(),
                article.getMetaDescription(),
                primaryKeyword
        );

        article.setSeoScore(analysis.getOverallScore());
        // Store analysis as a map
        Map<String, Object> analysisMap = new HashMap<>();
        analysisMap.put("overallScore", analysis.getOverallScore());
        analysisMap.put("checks", analysis.getChecks());
        analysisMap.put("recommendations", analysis.getRecommendations());
        article.setSeoAnalysis(analysisMap);
        articleRepository.save(article);

        return analysis;
    }

    @Transactional(readOnly = true)
    public List<ArticleVersionResponse> getArticleVersions(UUID articleId) {
        List<ArticleVersion> versions = versionRepository.findByArticle_IdOrderByVersionDesc(articleId);
        return versions.stream()
                .map(v -> ArticleVersionResponse.builder()
                        .id(v.getId())
                        .version(v.getVersion())
                        .title(v.getTitle())
                        .changeSummary(v.getChangeSummary())
                        .createdAt(v.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public ArticleResponse restoreVersion(UUID articleId, Integer versionNumber) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article not found: " + articleId));

        ArticleVersion version = versionRepository.findByArticle_IdAndVersion(articleId, versionNumber)
                .orElseThrow(() -> new EntityNotFoundException("Version not found: " + versionNumber));

        article.setTitle(version.getTitle());
        article.setContent(version.getContent());
        article.setContentJson(version.getContentJson());
        article.setLastModifiedAt(Instant.now());

        article = articleRepository.save(article);

        // Create new version from restored content
        createVersion(article, "Restored from version " + versionNumber, null);

        return articleMapper.toResponse(article);
    }

    private String generateSlug(String title) {
        if (title == null) return "";
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private int countWords(String content) {
        if (content == null || content.isBlank()) return 0;
        // Strip HTML tags and count words
        String text = content.replaceAll("<[^>]+>", " ");
        return text.split("\\s+").length;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getArticleStats(UUID organizationId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalArticles", articleRepository.countByOrganizationId(organizationId));
        stats.put("publishedArticles", articleRepository.countByOrganizationIdAndStatus(organizationId, ContentStatus.PUBLISHED));
        stats.put("draftArticles", articleRepository.countByOrganizationIdAndStatus(organizationId, ContentStatus.DRAFT));
        stats.put("scheduledArticles", articleRepository.countByOrganizationIdAndStatus(organizationId, ContentStatus.SCHEDULED));
        stats.put("avgSeoScore", articleRepository.getAverageSeoScore(organizationId));
        stats.put("totalViews", articleRepository.getTotalViews(organizationId));
        return stats;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> getRecentArticles(UUID organizationId, int limit) {
        List<Article> articles = articleRepository.findRecentArticles(organizationId, PageRequest.of(0, limit));
        return articleMapper.toSummaryResponseList(articles);
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> getArticlesNeedingRefresh(UUID organizationId, int limit) {
        Instant threshold = Instant.now().minus(90, ChronoUnit.DAYS);
        List<Article> articles = articleRepository.findArticlesNeedingRefresh(organizationId, threshold);
        return articleMapper.toSummaryResponseList(
                articles.size() > limit ? articles.subList(0, limit) : articles
        );
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> getTopPerformingArticles(UUID organizationId, int limit) {
        List<Article> articles = articleRepository.findTopPerformingArticles(organizationId, PageRequest.of(0, limit));
        return articleMapper.toSummaryResponseList(articles);
    }
}
