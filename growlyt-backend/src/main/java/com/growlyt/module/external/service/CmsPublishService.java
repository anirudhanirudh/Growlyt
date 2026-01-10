package com.growlyt.module.external.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.repository.ArticleRepository;
import com.growlyt.module.external.dto.CmsPublishDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.CmsConnectionRepository;
import com.growlyt.module.external.repository.CmsPublishLogRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.external.service.cms.CmsClient;
import com.growlyt.module.external.service.cms.CmsClientFactory;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for publishing content to external CMS platforms.
 * Handles immediate publishing, scheduled publishing, updates, and deletions.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsPublishService {

    private final CmsPublishLogRepository publishLogRepository;
    private final CmsConnectionRepository connectionRepository;
    private final ExternalSiteRepository siteRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CmsClientFactory cmsClientFactory;
    private final CmsConnectionService connectionService;
    private final AuditService auditService;

    // ==================== Publishing Operations ====================

    /**
     * Publish content to external CMS immediately.
     */
    @Transactional
    public CmsPublishDto.Response publish(
            UUID organizationId,
            CmsPublishDto.PublishRequest request,
            UUID userId) {

        // Validate and get entities
        ExternalSite site = findSiteOrThrow(organizationId, request.getExternalSiteId());
        CmsConnection connection = findConnectionOrThrow(request.getExternalSiteId());
        Article article = findArticleOrThrow(organizationId, request.getSourceArticleId());

        // Verify connection is active
        if (!connection.isConnected()) {
            throw new BusinessException("CONNECTION_NOT_ACTIVE",
                    "CMS connection is not active. Status: " + connection.getStatus());
        }

        // Create publish log entry
        CmsPublishLog publishLog = CmsPublishLog.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .cmsConnection(connection)
                .sourceArticle(article)
                .sourceType("ARTICLE")
                .title(request.getPublishOptions() != null && request.getPublishOptions().getTitle() != null ?
                        request.getPublishOptions().getTitle() : article.getTitle())
                .status(CmsPublishStatus.PUBLISHING.name())
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(publishLog::setCreatedBy);
        }

        publishLog = publishLogRepository.save(publishLog);

        // Build merged publish options - use request's direct fields, then options overrides
        CmsPublishDto.PublishOptions mergedOptions = CmsPublishDto.PublishOptions.builder()
                .title(request.getTitle() != null ? request.getTitle() : article.getTitle())
                .excerpt(request.getExcerpt() != null ? request.getExcerpt() : article.getMetaDescription())
                .slug(request.getSlug() != null ? request.getSlug() : article.getSlug())
                .status(request.getStatus() != null ? request.getStatus() : "publish")
                .featuredImageUrl(request.getFeaturedImageUrl())
                .categories(request.getCategories())
                .tags(request.getTags())
                .meta(request.getMeta())
                .build();

        // Override with publishOptions if provided
        if (request.getPublishOptions() != null) {
            CmsPublishDto.PublishOptions opts = request.getPublishOptions();
            if (opts.getTitle() != null) mergedOptions.setTitle(opts.getTitle());
            if (opts.getExcerpt() != null) mergedOptions.setExcerpt(opts.getExcerpt());
            if (opts.getSlug() != null) mergedOptions.setSlug(opts.getSlug());
            if (opts.getStatus() != null) mergedOptions.setStatus(opts.getStatus());
            if (opts.getFeaturedImageUrl() != null) mergedOptions.setFeaturedImageUrl(opts.getFeaturedImageUrl());
            if (opts.getCategories() != null) mergedOptions.setCategories(opts.getCategories());
            if (opts.getTags() != null) mergedOptions.setTags(opts.getTags());
            if (opts.getMeta() != null) mergedOptions.setMeta(opts.getMeta());
        }

        // Use request's content if provided and not empty, otherwise use article's content
        String contentToPublish = (request.getContent() != null && !request.getContent().isBlank())
                ? request.getContent()
                : article.getContent();

        // Debug logging
        log.info("=== CMS PUBLISH DEBUG ===");
        log.info("Request content null: {}, Request content length: {}",
                request.getContent() == null,
                request.getContent() != null ? request.getContent().length() : 0);
        log.info("Article content null: {}, Article content length: {}",
                article.getContent() == null,
                article.getContent() != null ? article.getContent().length() : 0);
        log.info("Final content to publish length: {}", contentToPublish != null ? contentToPublish.length() : 0);
        log.info("Title from mergedOptions: '{}'", mergedOptions.getTitle());
        log.info("Excerpt from mergedOptions: '{}'", mergedOptions.getExcerpt());

        // Execute publish with merged options and content
        CmsPublishDto.Response response = executePublishWithContent(publishLog, contentToPublish, mergedOptions);

        // Update site last publish timestamp
        site.setLastPublishAt(Instant.now());
        siteRepository.save(site);

        auditService.log("CMS_CONTENT_PUBLISHED", "cms_publish_log", publishLog.getId(),
                Map.of("siteId", site.getId().toString(), "articleId", article.getId().toString(), "status", response.getStatus()));

        return response;
    }

    /**
     * Schedule content for future publishing.
     */
    @Transactional
    public CmsPublishDto.Response schedulePublish(
            UUID organizationId,
            CmsPublishDto.ScheduleRequest request,
            UUID userId) {

        // Validate scheduled time is in the future
        if (request.getScheduledAt().isBefore(Instant.now())) {
            throw new BusinessException("INVALID_SCHEDULE_TIME",
                    "Scheduled time must be in the future");
        }

        // Validate and get entities
        ExternalSite site = findSiteOrThrow(organizationId, request.getExternalSiteId());
        CmsConnection connection = findConnectionOrThrow(request.getExternalSiteId());
        Article article = findArticleOrThrow(organizationId, request.getSourceArticleId());

        // Create publish log entry
        CmsPublishLog publishLog = CmsPublishLog.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .cmsConnection(connection)
                .sourceArticle(article)
                .sourceType("ARTICLE")
                .title(request.getPublishOptions() != null && request.getPublishOptions().getTitle() != null ?
                        request.getPublishOptions().getTitle() : article.getTitle())
                .status(CmsPublishStatus.PENDING.name())
                .scheduledAt(request.getScheduledAt())
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(publishLog::setCreatedBy);
        }

        publishLog = publishLogRepository.save(publishLog);

        log.info("Scheduled publish {} for {} at {}", publishLog.getId(), site.getName(), request.getScheduledAt());

        return mapToResponse(publishLog, "Publish scheduled for " + request.getScheduledAt());
    }

    /**
     * Get publish status.
     */
    @Transactional(readOnly = true)
    public CmsPublishDto.DetailedResponse getPublishStatus(UUID organizationId, UUID publishId) {
        CmsPublishLog publishLog = publishLogRepository.findByIdAndOrganizationId(publishId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish log not found"));
        return mapToDetailedResponse(publishLog);
    }

    /**
     * Update published content.
     */
    @Transactional
    public CmsPublishDto.Response updatePublished(
            UUID organizationId,
            UUID publishId,
            CmsPublishDto.UpdateRequest request) {

        CmsPublishLog publishLog = publishLogRepository.findByIdAndOrganizationId(publishId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish log not found"));

        if (!CmsPublishStatus.PUBLISHED.name().equals(publishLog.getStatus())) {
            throw new BusinessException("NOT_PUBLISHED",
                    "Content is not published. Current status: " + publishLog.getStatus());
        }

        CmsConnection connection = publishLog.getCmsConnection();
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

        // Build update request
        CmsClient.PublishRequest publishRequest = new CmsClient.PublishRequest(
                request.getTitle(),
                request.getContent(),
                request.getExcerpt(),
                null, // slug cannot be changed
                "publish",
                request.getFeaturedImageUrl(),
                request.getCategories(),
                request.getTags(),
                null,
                null
        );

        CmsClient.PublishResult result = client.updatePost(
                decryptedConnection,
                publishLog.getExternalPostId(),
                publishRequest
        );

        if (result.success()) {
            publishLog.markUpdated(result.publishedUrl(), result.responseData());
        } else {
            publishLog.markFailed(result.errorMessage(), null);
        }

        publishLogRepository.save(publishLog);

        return mapToResponse(publishLog, result.success() ? "Content updated successfully" : result.errorMessage());
    }

    /**
     * Delete published content from CMS.
     */
    @Transactional
    public CmsPublishDto.Response deletePublished(UUID organizationId, UUID publishId) {
        CmsPublishLog publishLog = publishLogRepository.findByIdAndOrganizationId(publishId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish log not found"));

        if (!CmsPublishStatus.PUBLISHED.name().equals(publishLog.getStatus()) &&
                !CmsPublishStatus.UPDATED.name().equals(publishLog.getStatus())) {
            throw new BusinessException("NOT_PUBLISHED",
                    "Content is not published. Current status: " + publishLog.getStatus());
        }

        CmsConnection connection = publishLog.getCmsConnection();
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

        boolean deleted = client.deletePost(decryptedConnection, publishLog.getExternalPostId());

        if (deleted) {
            publishLog.markDeleted();
        } else {
            publishLog.markFailed("Failed to delete content from CMS", null);
        }

        publishLogRepository.save(publishLog);

        return mapToResponse(publishLog, deleted ? "Content deleted from CMS" : "Failed to delete content");
    }

    // ==================== History & Status ====================

    /**
     * Get publish history for an organization.
     */
    @Transactional(readOnly = true)
    public Page<CmsPublishDto.Response> getPublishHistory(UUID organizationId, Pageable pageable) {
        Page<CmsPublishLog> logs = publishLogRepository.findByOrganizationId(organizationId, pageable);
        return logs.map(log -> mapToResponse(log, null));
    }

    /**
     * Get publish history for a specific site.
     */
    @Transactional(readOnly = true)
    public Page<CmsPublishDto.Response> getPublishHistoryBySite(
            UUID organizationId,
            UUID siteId,
            Pageable pageable) {
        Page<CmsPublishLog> logs = publishLogRepository.findByOrganizationIdAndExternalSiteId(
                organizationId, siteId, pageable);
        return logs.map(log -> mapToResponse(log, null));
    }

    /**
     * Get publish summary.
     */
    @Transactional(readOnly = true)
    public CmsPublishDto.Summary getPublishSummary(UUID organizationId) {
        long total = publishLogRepository.countByOrganizationId(organizationId);
        long successful = publishLogRepository.countSuccessfulByOrganizationId(organizationId);
        long failed = publishLogRepository.countByOrganizationIdAndStatus(organizationId, CmsPublishStatus.FAILED.name());
        long pending = publishLogRepository.countByOrganizationIdAndStatus(organizationId, CmsPublishStatus.PENDING.name());

        // Get recent publishes
        Pageable recentPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CmsPublishLog> recentLogs = publishLogRepository.findByOrganizationId(organizationId, recentPageable);

        // Count by site
        List<CmsPublishLog> allLogs = publishLogRepository.findLatestPublishPerArticle(organizationId);
        Map<String, Integer> countBySite = allLogs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getExternalSite().getName(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return CmsPublishDto.Summary.builder()
                .totalPublishes((int) total)
                .successfulPublishes((int) successful)
                .failedPublishes((int) failed)
                .pendingPublishes((int) pending)
                .countBySite(countBySite)
                .recentPublishes(recentLogs.stream()
                        .map(log -> mapToResponse(log, null))
                        .toList())
                .build();
    }

    /**
     * Get article publish status across all sites.
     */
    @Transactional(readOnly = true)
    public CmsPublishDto.ArticlePublishStatus getArticlePublishStatus(UUID organizationId, UUID articleId) {
        Article article = findArticleOrThrow(organizationId, articleId);
        List<ExternalSite> sites = siteRepository.findByOrganizationIdAndIsActiveTrue(organizationId);
        List<CmsPublishLog> logs = publishLogRepository.findBySourceArticleId(articleId);

        // Map logs by site ID for quick lookup
        Map<UUID, CmsPublishLog> logBySite = logs.stream()
                .collect(Collectors.toMap(
                        log -> log.getExternalSiteId(),
                        log -> log,
                        (existing, replacement) -> replacement.getCreatedAt().isAfter(existing.getCreatedAt()) ?
                                replacement : existing
                ));

        List<CmsPublishDto.SitePublishInfo> siteInfos = sites.stream()
                .filter(site -> connectionRepository.existsByExternalSiteId(site.getId()))
                .map(site -> {
                    CmsPublishLog log = logBySite.get(site.getId());
                    return CmsPublishDto.SitePublishInfo.builder()
                            .siteId(site.getId())
                            .siteName(site.getName())
                            .siteUrl(site.getSiteUrl())
                            .cmsType(site.getSiteType())
                            .isPublished(log != null && log.isSuccess())
                            .publishedUrl(log != null ? log.getPublishedUrl() : null)
                            .lastStatus(log != null ? log.getStatus() : null)
                            .lastPublishedAt(log != null ? log.getPublishedAt() : null)
                            .build();
                })
                .toList();

        return CmsPublishDto.ArticlePublishStatus.builder()
                .articleId(articleId)
                .title(article.getTitle())
                .sites(siteInfos)
                .build();
    }

    // ==================== Scheduled Task ====================

    /**
     * Process scheduled publishes every minute.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processScheduledPublishes() {
        List<CmsPublishLog> scheduledLogs = publishLogRepository.findScheduledReady(Instant.now());

        for (CmsPublishLog publishLog : scheduledLogs) {
            try {
                processScheduledPublish(publishLog);
            } catch (Exception e) {
                log.error("Failed to process scheduled publish {}: {}", publishLog.getId(), e.getMessage());
                publishLog.markFailed("Scheduled publish failed: " + e.getMessage(), null);
                publishLogRepository.save(publishLog);
            }
        }

        if (!scheduledLogs.isEmpty()) {
            log.info("Processed {} scheduled publishes", scheduledLogs.size());
        }
    }

    @Async
    protected void processScheduledPublish(CmsPublishLog publishLog) {
        Article article = publishLog.getSourceArticle();
        if (article == null) {
            publishLog.markFailed("Source article not found", null);
            publishLogRepository.save(publishLog);
            return;
        }

        publishLog.markPublishing();
        publishLogRepository.save(publishLog);

        executePublish(publishLog, article, null);
    }

    // ==================== WordPress Taxonomy Operations ====================

    /**
     * Get WordPress categories from an external site.
     */
    @Transactional(readOnly = true)
    public List<CmsPublishDto.WordPressCategory> getWordPressCategories(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);
        CmsConnection connection = findConnectionOrThrow(siteId);
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
        List<CmsClient.CmsCategory> categories = client.getCategories(decryptedConnection);

        return categories.stream()
                .map(cat -> CmsPublishDto.WordPressCategory.builder()
                        .id(cat.id())
                        .name(cat.name())
                        .slug(cat.slug())
                        .parentId(cat.parentId())
                        .build())
                .toList();
    }

    /**
     * Get WordPress tags from an external site.
     */
    @Transactional(readOnly = true)
    public List<CmsPublishDto.WordPressTag> getWordPressTags(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);
        CmsConnection connection = findConnectionOrThrow(siteId);
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
        List<CmsClient.CmsTag> tags = client.getTags(decryptedConnection);

        return tags.stream()
                .map(tag -> CmsPublishDto.WordPressTag.builder()
                        .id(tag.id())
                        .name(tag.name())
                        .slug(tag.slug())
                        .build())
                .toList();
    }

    /**
     * Create a new WordPress category.
     */
    @Transactional
    public CmsPublishDto.WordPressCategory createWordPressCategory(
            UUID organizationId,
            UUID siteId,
            CmsPublishDto.CreateCategoryRequest request) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);
        CmsConnection connection = findConnectionOrThrow(siteId);
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        // Use the internal method in WordPressClient to create category
        // For now, we'll publish a dummy request that triggers category creation
        // and then fetch the category
        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

        // First, check if category already exists
        List<CmsClient.CmsCategory> existing = client.getCategories(decryptedConnection);
        String normalizedName = request.getName().trim().toLowerCase();

        for (CmsClient.CmsCategory cat : existing) {
            if (cat.name().toLowerCase().equals(normalizedName) ||
                cat.slug().toLowerCase().equals(normalizedName)) {
                return CmsPublishDto.WordPressCategory.builder()
                        .id(cat.id())
                        .name(cat.name())
                        .slug(cat.slug())
                        .parentId(cat.parentId())
                        .build();
            }
        }

        // Category doesn't exist - we'll create it by publishing a post with this category
        // then immediately fetch categories again
        // This is a workaround since CmsClient interface doesn't have createCategory method
        // The WordPressClient.buildPostBody method will create the category

        // For now, return null to indicate creation wasn't possible through this path
        // The frontend will send category names during publish, and they'll be created then
        throw new BusinessException("CATEGORY_CREATION_DEFERRED",
                "Category will be created automatically when publishing. Use category name in publish request.");
    }

    /**
     * Upload media to WordPress from URL.
     */
    @Transactional
    public CmsPublishDto.MediaUploadResponse uploadMediaFromUrl(
            UUID organizationId,
            UUID siteId,
            String imageUrl) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);
        CmsConnection connection = findConnectionOrThrow(siteId);
        CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

        try {
            // Download image from URL
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<byte[]> imageResponse = restTemplate.exchange(
                    imageUrl,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    byte[].class
            );

            if (!imageResponse.getStatusCode().is2xxSuccessful() || imageResponse.getBody() == null) {
                return CmsPublishDto.MediaUploadResponse.builder()
                        .success(false)
                        .errorMessage("Failed to download image from URL")
                        .build();
            }

            byte[] imageData = imageResponse.getBody();
            String contentType = imageResponse.getHeaders().getContentType() != null
                    ? imageResponse.getHeaders().getContentType().toString()
                    : "image/jpeg";

            // Extract filename from URL
            String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
            if (fileName.contains("?")) {
                fileName = fileName.substring(0, fileName.indexOf('?'));
            }
            if (!fileName.contains(".")) {
                fileName = fileName + ".jpg";
            }

            CmsClient.MediaUploadResult result = client.uploadMedia(
                    decryptedConnection,
                    new CmsClient.MediaUploadRequest(fileName, contentType, imageData, null, null)
            );

            return CmsPublishDto.MediaUploadResponse.builder()
                    .success(result.success())
                    .mediaId(result.mediaId())
                    .mediaUrl(result.mediaUrl())
                    .errorMessage(result.errorMessage())
                    .build();

        } catch (Exception e) {
            log.error("Failed to upload media from URL: {}", e.getMessage());
            return CmsPublishDto.MediaUploadResponse.builder()
                    .success(false)
                    .errorMessage("Failed to upload media: " + e.getMessage())
                    .build();
        }
    }

    // ==================== Internal Helpers ====================

    /**
     * Execute publish with explicit content (used when content comes from request, not article).
     */
    private CmsPublishDto.Response executePublishWithContent(CmsPublishLog publishLog, String content, CmsPublishDto.PublishOptions options) {
        try {
            CmsConnection connection = publishLog.getCmsConnection();
            CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

            CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

            // Build publish request directly from options and content
            CmsClient.PublishRequest publishRequest = new CmsClient.PublishRequest(
                    options.getTitle(),
                    content,
                    options.getExcerpt(),
                    options.getSlug(),
                    options.getStatus(),
                    options.getFeaturedImageUrl(),
                    options.getCategories(),
                    options.getTags(),
                    options.getMeta(),
                    null // scheduledAt
            );

            log.info("Publishing to WordPress - title: '{}', content length: {}, excerpt: '{}'",
                    options.getTitle(),
                    content != null ? content.length() : 0,
                    options.getExcerpt() != null ? options.getExcerpt().substring(0, Math.min(50, options.getExcerpt().length())) : "null");

            // Check if already published (for updates)
            Article sourceArticle = publishLog.getSourceArticle();
            Optional<CmsPublishLog> existingPublish = Optional.empty();
            if (sourceArticle != null) {
                existingPublish = publishLogRepository
                        .findFirstBySourceArticle_IdAndExternalSite_IdAndStatusInOrderByCreatedAtDesc(
                                sourceArticle.getId(),
                                publishLog.getExternalSiteId(),
                                List.of(CmsPublishStatus.PUBLISHED.name(), CmsPublishStatus.UPDATED.name()));
            }

            CmsClient.PublishResult result;
            if (existingPublish.isPresent() && existingPublish.get().getExternalPostId() != null
                    && existingPublish.get().isSuccess()) {
                // Update existing
                result = client.updatePost(decryptedConnection, existingPublish.get().getExternalPostId(), publishRequest);
                if (result.success()) {
                    publishLog.markUpdated(result.publishedUrl(), result.responseData());
                }
            } else {
                // Create new
                result = client.publishPost(decryptedConnection, publishRequest);
                if (result.success()) {
                    publishLog.markPublished(result.publishedUrl(), result.externalId(), result.responseData());
                }
            }

            if (!result.success()) {
                publishLog.markFailed(result.errorMessage(), null);
            }

            publishLogRepository.save(publishLog);

            return mapToResponse(publishLog, result.success() ?
                    "Content published successfully" : result.errorMessage());

        } catch (Exception e) {
            log.error("Publish execution failed: {}", e.getMessage(), e);
            publishLog.markFailed(e.getMessage(), null);
            publishLogRepository.save(publishLog);
            return mapToResponse(publishLog, "Publish failed: " + e.getMessage());
        }
    }

    private CmsPublishDto.Response executePublish(CmsPublishLog publishLog, Article article, CmsPublishDto.PublishOptions options) {
        try {
            CmsConnection connection = publishLog.getCmsConnection();
            CmsConnection decryptedConnection = connectionService.decryptConnectionForUse(connection);

            CmsClient client = cmsClientFactory.getClient(connection.getCmsType());

            // Build publish request from article and options
            CmsClient.PublishRequest publishRequest = buildPublishRequest(article, options);

            // Check if already published (for updates) - only look at successful publishes
            Optional<CmsPublishLog> existingPublish = publishLogRepository
                    .findFirstBySourceArticle_IdAndExternalSite_IdAndStatusInOrderByCreatedAtDesc(
                            article.getId(),
                            publishLog.getExternalSiteId(),
                            List.of(CmsPublishStatus.PUBLISHED.name(), CmsPublishStatus.UPDATED.name()));

            CmsClient.PublishResult result;
            if (existingPublish.isPresent() && existingPublish.get().getExternalPostId() != null
                    && existingPublish.get().isSuccess()) {
                // Update existing
                result = client.updatePost(decryptedConnection, existingPublish.get().getExternalPostId(), publishRequest);
                if (result.success()) {
                    publishLog.markUpdated(result.publishedUrl(), result.responseData());
                }
            } else {
                // Create new
                result = client.publishPost(decryptedConnection, publishRequest);
                if (result.success()) {
                    publishLog.markPublished(result.publishedUrl(), result.externalId(), result.responseData());
                }
            }

            if (!result.success()) {
                publishLog.markFailed(result.errorMessage(), null);
            }

            publishLogRepository.save(publishLog);

            return mapToResponse(publishLog, result.success() ?
                    "Content published successfully" : result.errorMessage());

        } catch (Exception e) {
            log.error("Publish execution failed: {}", e.getMessage(), e);
            publishLog.markFailed(e.getMessage(), null);
            publishLogRepository.save(publishLog);
            return mapToResponse(publishLog, "Publish failed: " + e.getMessage());
        }
    }

    private CmsClient.PublishRequest buildPublishRequest(Article article, CmsPublishDto.PublishOptions options) {
        String title = article.getTitle();
        String content = article.getContent();
        String excerpt = article.getMetaDescription();
        String slug = article.getSlug();
        String status = "publish";
        String featuredImageUrl = article.getFeaturedImage() != null ? article.getFeaturedImage().getUrl() : null;
        List<String> categories = null;
        List<String> tags = null;
        Instant scheduledAt = null;

        if (options != null) {
            if (options.getTitle() != null) title = options.getTitle();
            if (options.getExcerpt() != null) excerpt = options.getExcerpt();
            if (options.getSlug() != null) slug = options.getSlug();
            if (options.getStatus() != null) status = options.getStatus();
            if (options.getFeaturedImageUrl() != null) featuredImageUrl = options.getFeaturedImageUrl();
            categories = options.getCategories();
            tags = options.getTags();
        }

        return new CmsClient.PublishRequest(
                title,
                content,
                excerpt,
                slug,
                status,
                featuredImageUrl,
                categories,
                tags,
                options != null ? options.getMeta() : null,
                scheduledAt
        );
    }

    private ExternalSite findSiteOrThrow(UUID organizationId, UUID siteId) {
        return siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private CmsConnection findConnectionOrThrow(UUID siteId) {
        return connectionRepository.findByExternalSiteId(siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found for this site"));
    }

    private Article findArticleOrThrow(UUID organizationId, UUID articleId) {
        return articleRepository.findByIdAndOrganizationId(articleId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
    }

    private CmsPublishDto.Response mapToResponse(CmsPublishLog log, String message) {
        return CmsPublishDto.Response.builder()
                .publishId(log.getId())
                .status(log.getStatus())
                .externalSiteId(log.getExternalSiteId())
                .siteName(log.getExternalSite().getName())
                .sourceArticleId(log.getSourceArticleId())
                .title(log.getTitle())
                .publishedUrl(log.getPublishedUrl())
                .externalPostId(log.getExternalPostId())
                .message(message)
                .errorMessage(log.getErrorMessage())
                .scheduledAt(log.getScheduledAt())
                .publishedAt(log.getPublishedAt())
                .createdAt(log.getCreatedAt())
                .build();
    }

    private CmsPublishDto.DetailedResponse mapToDetailedResponse(CmsPublishLog log) {
        ExternalSite site = log.getExternalSite();
        return CmsPublishDto.DetailedResponse.builder()
                .publishId(log.getId())
                .status(log.getStatus())
                .sourceType(log.getSourceType())
                .externalSiteId(site.getId())
                .siteName(site.getName())
                .siteUrl(site.getSiteUrl())
                .cmsType(site.getSiteType())
                .sourceArticleId(log.getSourceArticleId())
                .title(log.getTitle())
                .publishedUrl(log.getPublishedUrl())
                .externalPostId(log.getExternalPostId())
                .responseCode(log.getResponseCode())
                .responseData(log.getResponseData())
                .errorMessage(log.getErrorMessage())
                .scheduledAt(log.getScheduledAt())
                .publishedAt(log.getPublishedAt())
                .createdAt(log.getCreatedAt())
                .createdBy(log.getCreatedBy() != null ? log.getCreatedBy().getId() : null)
                .build();
    }
}
