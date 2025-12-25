package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.*;
import com.growlyt.module.website.mapper.PublishMapper;
import com.growlyt.module.website.repository.*;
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
 * Service for website publishing operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebsitePublishService {

    private final WebsiteRepository websiteRepository;
    private final WebsitePageRepository pageRepository;
    private final PublishHistoryRepository publishHistoryRepository;
    private final PageVersionRepository pageVersionRepository;
    private final PublishMapper publishMapper;
    private final AuditService auditService;

    /**
     * Publish a website.
     */
    @Transactional
    public PublishResponse publishWebsite(UUID websiteId, PublishRequest request, UUID organizationId) {
        log.info("Publishing website: {} with type: {}", websiteId, request.getPublishType());

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Check for in-progress publish
        Optional<PublishHistory> inProgress = publishHistoryRepository.findInProgressByWebsiteId(websiteId);
        if (inProgress.isPresent()) {
            throw new BusinessException("PUBLISH_IN_PROGRESS",
                    "A publish is already in progress. Please wait for it to complete.");
        }

        // Get next version number
        int nextVersion = publishHistoryRepository.getMaxVersion(websiteId) + 1;

        // Create publish history record
        PublishHistory publish = PublishHistory.builder()
                .website(website)
                .version(nextVersion)
                .publishType(request.getPublishType())
                .status(PublishStatus.PENDING)
                .build();

        publish = publishHistoryRepository.save(publish);

        // Start async publishing process
        executePublishAsync(publish.getId(), request);

        // Return initial response
        return PublishResponse.builder()
                .publishId(publish.getId())
                .version(nextVersion)
                .status(PublishStatus.PENDING)
                .publishType(request.getPublishType())
                .message("Publishing " + (request.getPublishType().equals("FULL") ? "all pages" : "changed pages") + "...")
                .estimatedTimeSeconds(30)
                .build();
    }

    /**
     * Execute the publish process asynchronously.
     */
    @Async("websiteGenerationExecutor")
    public void executePublishAsync(UUID publishId, PublishRequest request) {
        try {
            Thread.sleep(500); // Small delay to ensure transaction commits

            PublishHistory publish = publishHistoryRepository.findById(publishId)
                    .orElseThrow(() -> new ResourceNotFoundException("Publish", publishId));

            publish.start();
            publishHistoryRepository.save(publish);

            Website website = publish.getWebsite();
            List<WebsitePage> pagesToPublish;

            // Determine pages to publish based on type
            switch (request.getPublishType()) {
                case "FULL":
                    pagesToPublish = pageRepository.findByWebsite_IdOrderBySortOrderAsc(website.getId());
                    break;
                case "INCREMENTAL":
                    pagesToPublish = pageRepository.findByWebsite_IdAndHasUnpublishedChangesTrue(website.getId());
                    break;
                case "PAGE_ONLY":
                    if (request.getPageIds() == null || request.getPageIds().isEmpty()) {
                        throw new BusinessException("INVALID_REQUEST", "Page IDs required for PAGE_ONLY publish");
                    }
                    pagesToPublish = new ArrayList<>();
                    for (UUID pageId : request.getPageIds()) {
                        pageRepository.findByIdAndWebsite_Id(pageId, website.getId())
                                .ifPresent(pagesToPublish::add);
                    }
                    break;
                default:
                    pagesToPublish = pageRepository.findByWebsite_IdOrderBySortOrderAsc(website.getId());
            }

            // Filter out drafts unless requested
            if (!Boolean.TRUE.equals(request.getIncludeUnpublishedPages())) {
                pagesToPublish = pagesToPublish.stream()
                        .filter(p -> p.getStatus() == PageStatus.PUBLISHED || p.getHasUnpublishedChanges())
                        .toList();
            }

            log.info("Publishing {} pages for website {}", pagesToPublish.size(), website.getId());

            // Process each page
            int publishedCount = 0;
            for (WebsitePage page : pagesToPublish) {
                try {
                    // Simulate publishing (in production, this would deploy to CDN)
                    Thread.sleep(100);

                    // Determine action
                    String action;
                    if (!page.isPublished() && page.getPublishedVersion() == null) {
                        action = "CREATED";
                    } else if (page.getHasUnpublishedChanges()) {
                        action = "UPDATED";
                    } else {
                        action = "NO_CHANGE";
                    }

                    // Mark page as published
                    page.publish();
                    pageRepository.save(page);

                    // Create published version snapshot
                    PageVersion snapshot = PageVersion.createPublishedSnapshot(page, null);
                    pageVersionRepository.save(snapshot);

                    // Record change
                    publish.addChange(page.getId(), page.getTitle(), action, null);
                    publishedCount++;

                    log.debug("Published page: {} ({})", page.getTitle(), action);

                } catch (Exception e) {
                    log.error("Error publishing page {}: {}", page.getId(), e.getMessage());
                    publish.addChange(page.getId(), page.getTitle(), "FAILED", e.getMessage());
                }
            }

            // Update website status
            website.setStatus(WebsiteStatus.PUBLISHED);
            website.setPublishedAt(Instant.now());
            website.setLastPublishedAt(Instant.now());
            website.setPublishedVersion(publish.getVersion());
            websiteRepository.save(website);

            // Mark all pages as not having unpublished changes
            pageRepository.markAllAsPublished(website.getId());

            // Complete the publish
            String deploymentUrl = website.getCustomDomain() != null
                    ? "https://" + website.getCustomDomain()
                    : website.getPreviewUrl();

            publish.complete(deploymentUrl, publishedCount);
            publishHistoryRepository.save(publish);

            // Audit log
            auditService.logAsync("Website", website.getId(), "PUBLISHED", null,
                    Map.of("version", publish.getVersion(), "pagesPublished", publishedCount));

            log.info("Website {} published successfully. Version: {}, Pages: {}",
                    website.getId(), publish.getVersion(), publishedCount);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            handlePublishError(publishId, "Publish was interrupted");
        } catch (Exception e) {
            log.error("Error during publish: {}", e.getMessage(), e);
            handlePublishError(publishId, e.getMessage());
        }
    }

    /**
     * Handle publish error.
     */
    private void handlePublishError(UUID publishId, String errorMessage) {
        try {
            PublishHistory publish = publishHistoryRepository.findById(publishId).orElse(null);
            if (publish != null) {
                publish.fail(errorMessage);
                publishHistoryRepository.save(publish);
            }
        } catch (Exception e) {
            log.error("Failed to record publish failure: {}", e.getMessage());
        }
    }

    /**
     * Get publish status.
     */
    @Transactional(readOnly = true)
    public PublishResponse getPublishStatus(UUID websiteId, UUID publishId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        PublishHistory publish = publishHistoryRepository.findByIdAndWebsite_Id(publishId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish", publishId));

        return publishMapper.toPublishResponse(publish);
    }

    /**
     * Unpublish a website.
     */
    @Transactional
    public void unpublishWebsite(UUID websiteId, UUID organizationId) {
        log.info("Unpublishing website: {}", websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        if (website.getStatus() != WebsiteStatus.PUBLISHED) {
            throw new BusinessException("NOT_PUBLISHED", "Website is not currently published");
        }

        // Set website to paused
        website.setStatus(WebsiteStatus.PAUSED);
        websiteRepository.save(website);

        // Audit log
        auditService.logAsync("Website", website.getId(), "UNPUBLISHED", null, null);

        log.info("Website {} unpublished successfully", websiteId);
    }

    /**
     * Get preview URL for a website.
     */
    @Transactional(readOnly = true)
    public PreviewResponse getPreviewUrl(UUID websiteId, UUID organizationId) {
        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        String previewUrl = website.getPreviewUrl();
        if (previewUrl == null) {
            previewUrl = "https://" + website.getSubdomain() + ".growlyt.site";
        }

        return PreviewResponse.builder()
                .websiteId(websiteId)
                .previewUrl(previewUrl)
                .liveUrl(website.getCustomDomain() != null ? "https://" + website.getCustomDomain() : null)
                .status(website.getStatus())
                .lastPublishedAt(website.getLastPublishedAt())
                .hasUnpublishedChanges(hasUnpublishedChanges(websiteId))
                .build();
    }

    /**
     * Get publish history for a website.
     */
    @Transactional(readOnly = true)
    public Page<PublishHistoryResponse> getPublishHistory(UUID websiteId, UUID organizationId, Pageable pageable) {
        verifyWebsiteOwnership(websiteId, organizationId);

        Page<PublishHistory> history = publishHistoryRepository
                .findByWebsite_IdOrderByCreatedAtDesc(websiteId, pageable);

        return history.map(publishMapper::toHistoryResponse);
    }

    /**
     * Get recent publish history.
     */
    @Transactional(readOnly = true)
    public List<PublishHistoryResponse> getRecentPublishHistory(UUID websiteId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        List<PublishHistory> history = publishHistoryRepository
                .findTop10ByWebsite_IdOrderByCreatedAtDesc(websiteId);

        return publishMapper.toHistoryResponses(history);
    }

    /**
     * Rollback to a previous version.
     */
    @Transactional
    public PublishResponse rollbackToVersion(UUID websiteId, Integer version, UUID organizationId) {
        log.info("Rolling back website {} to version {}", websiteId, version);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        PublishHistory targetPublish = publishHistoryRepository
                .findByWebsite_IdAndVersion(websiteId, version)
                .orElseThrow(() -> new ResourceNotFoundException("Publish version", "version", version));

        if (targetPublish.getStatus() != PublishStatus.COMPLETED) {
            throw new BusinessException("INVALID_VERSION", "Cannot rollback to a failed or incomplete publish");
        }

        // For each page, restore content from that version's snapshot
        // This is a simplified implementation - in production you'd restore full page versions

        // Create a new publish for the rollback
        PublishRequest rollbackRequest = PublishRequest.builder()
                .publishType("FULL")
                .message("Rollback to version " + version)
                .build();

        return publishWebsite(websiteId, rollbackRequest, organizationId);
    }

    /**
     * Check if website has unpublished changes.
     */
    @Transactional(readOnly = true)
    public boolean hasUnpublishedChanges(UUID websiteId) {
        return pageRepository.findByWebsite_IdAndHasUnpublishedChangesTrue(websiteId).size() > 0;
    }

    // ========== Private Helper Methods ==========

    private Website findWebsiteByIdAndOrg(UUID websiteId, UUID organizationId) {
        return websiteRepository.findByIdAndOrganization_Id(websiteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", websiteId));
    }

    private void verifyWebsiteOwnership(UUID websiteId, UUID organizationId) {
        if (!websiteRepository.existsByIdAndOrganization_Id(websiteId, organizationId)) {
            throw new ResourceNotFoundException("Website", websiteId);
        }
    }

    /**
     * Preview URL response.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PreviewResponse {
        private UUID websiteId;
        private String previewUrl;
        private String liveUrl;
        private WebsiteStatus status;
        private Instant lastPublishedAt;
        private Boolean hasUnpublishedChanges;
    }
}
