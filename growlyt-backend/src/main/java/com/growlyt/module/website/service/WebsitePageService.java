package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.*;
import com.growlyt.module.website.mapper.PageMapper;
import com.growlyt.module.website.repository.PageVersionRepository;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for website page management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebsitePageService {

    private final WebsitePageRepository pageRepository;
    private final WebsiteRepository websiteRepository;
    private final PageVersionRepository versionRepository;
    private final PageMapper pageMapper;
    private final AuditService auditService;

    // Maximum number of versions to keep per page
    private static final int MAX_VERSIONS_TO_KEEP = 50;

    /**
     * List all pages for a website.
     */
    @Transactional(readOnly = true)
    public List<PageListResponse> listPages(UUID websiteId, UUID organizationId) {
        // Verify website ownership
        verifyWebsiteOwnership(websiteId, organizationId);

        List<WebsitePage> pages = pageRepository.findByWebsite_IdOrderBySortOrderAsc(websiteId);
        return pageMapper.toListResponses(pages);
    }

    /**
     * List pages for a website with pagination.
     */
    @Transactional(readOnly = true)
    public Page<PageListResponse> listPagesPaginated(UUID websiteId, UUID organizationId, Pageable pageable) {
        // Verify website ownership
        verifyWebsiteOwnership(websiteId, organizationId);

        Page<WebsitePage> pages = pageRepository.findByWebsite_Id(websiteId, pageable);
        return pages.map(pageMapper::toListResponse);
    }

    /**
     * Get page by ID.
     */
    @Transactional(readOnly = true)
    public PageResponse getPage(UUID websiteId, UUID pageId, UUID organizationId) {
        // Verify website ownership and get page
        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);
        return pageMapper.toResponse(page);
    }

    /**
     * Get navigation pages for a website.
     */
    @Transactional(readOnly = true)
    public List<PageListResponse> getNavigationPages(UUID websiteId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        List<WebsitePage> pages = pageRepository
                .findByWebsite_IdAndIsInNavigationTrueOrderBySortOrderAsc(websiteId);
        return pageMapper.toListResponses(pages);
    }

    /**
     * Get pages with unpublished changes.
     */
    @Transactional(readOnly = true)
    public List<PageListResponse> getUnpublishedPages(UUID websiteId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        List<WebsitePage> pages = pageRepository
                .findByWebsite_IdAndHasUnpublishedChangesTrue(websiteId);
        return pageMapper.toListResponses(pages);
    }

    /**
     * Create a new page.
     */
    @Transactional
    public PageResponse createPage(UUID websiteId, CreatePageRequest request, UUID organizationId) {
        log.info("Creating page: {} for website: {}", request.getTitle(), websiteId);

        // Get website and verify ownership
        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Validate slug uniqueness
        if (pageRepository.existsByWebsite_IdAndSlug(websiteId, request.getSlug())) {
            throw new ConflictException("Page", "slug", request.getSlug());
        }

        // Get parent page if provided
        WebsitePage parent = null;
        if (request.getParentId() != null) {
            parent = pageRepository.findByIdAndWebsite_Id(request.getParentId(), websiteId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent page", request.getParentId()));
        }

        // Get next sort order
        int sortOrder = pageRepository.getMaxSortOrder(websiteId) + 1;

        // Build page
        WebsitePage page = WebsitePage.builder()
                .website(website)
                .title(request.getTitle())
                .slug(normalizeSlug(request.getSlug()))
                .pageType(request.getPageType())
                .description(request.getDescription())
                .parent(parent)
                .sortOrder(sortOrder)
                .isInNavigation(request.getIsInNavigation() != null ? request.getIsInNavigation() : true)
                .navigationLabel(request.getNavigationLabel())
                .status(PageStatus.DRAFT)
                .version(1)
                .hasUnpublishedChanges(true)
                .build();

        // Set content
        if (request.getContent() != null) {
            page.setContent(new HashMap<>(request.getContent()));
        }

        // Set template
        if (request.getTemplateId() != null) {
            page.setTemplateId(request.getTemplateId());
            if (request.getTemplateSettings() != null) {
                page.setTemplateSettings(new HashMap<>(request.getTemplateSettings()));
            }
        }

        // Set SEO
        if (request.getSeo() != null) {
            applySeoSettings(page, request.getSeo());
        }

        // Save page
        page = pageRepository.save(page);

        // Create initial version
        createVersion(page, "Initial creation");

        // Log audit event
        auditService.logCreate("WebsitePage", page.getId(), page);

        log.info("Page created successfully: {}", page.getId());

        return pageMapper.toResponse(page);
    }

    /**
     * Update a page.
     */
    @Transactional
    public PageResponse updatePage(UUID websiteId, UUID pageId, UpdatePageRequest request, UUID organizationId) {
        log.info("Updating page: {} for website: {}", pageId, websiteId);

        // Get page and verify ownership
        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        // Store old state for audit
        Map<String, Object> oldContent = page.getContent() != null
                ? new HashMap<>(page.getContent()) : new HashMap<>();

        // Check slug uniqueness if changing
        if (request.getSlug() != null && !request.getSlug().equals(page.getSlug())) {
            if (pageRepository.existsByWebsiteIdAndSlugExcluding(websiteId, request.getSlug(), pageId)) {
                throw new ConflictException("Page", "slug", request.getSlug());
            }
            page.setSlug(normalizeSlug(request.getSlug()));
        }

        // Update basic fields
        if (request.getTitle() != null) {
            page.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            page.setDescription(request.getDescription());
        }

        // Update content
        if (request.getContent() != null) {
            page.setContent(new HashMap<>(request.getContent()));
        }

        // Update template
        if (request.getTemplateId() != null) {
            page.setTemplateId(request.getTemplateId());
        }
        if (request.getTemplateSettings() != null) {
            page.setTemplateSettings(new HashMap<>(request.getTemplateSettings()));
        }

        // Update navigation
        if (request.getIsInNavigation() != null) {
            page.setIsInNavigation(request.getIsInNavigation());
        }
        if (request.getNavigationLabel() != null) {
            page.setNavigationLabel(request.getNavigationLabel());
        }

        // Update hierarchy
        if (request.getRemoveParent() != null && request.getRemoveParent()) {
            page.setParent(null);
        } else if (request.getParentId() != null) {
            // Prevent circular references
            if (request.getParentId().equals(pageId)) {
                throw new BusinessException("INVALID_PARENT", "Page cannot be its own parent");
            }
            WebsitePage newParent = pageRepository.findByIdAndWebsite_Id(request.getParentId(), websiteId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent page", request.getParentId()));

            // Check for circular reference
            if (wouldCreateCircularReference(page, newParent)) {
                throw new BusinessException("CIRCULAR_REFERENCE", "This would create a circular page hierarchy");
            }
            page.setParent(newParent);
        }

        // Update SEO
        if (request.getSeo() != null) {
            applySeoSettings(page, request.getSeo());
        }

        // Increment version and mark as having unpublished changes
        page.setVersion(page.getVersion() + 1);
        page.setHasUnpublishedChanges(true);

        // Save page
        page = pageRepository.save(page);

        // Create version snapshot
        createVersion(page, "Content update");

        // Log audit event
        auditService.logUpdate("WebsitePage", page.getId(), oldContent, page);

        log.info("Page updated successfully: {}", page.getId());

        return pageMapper.toResponse(page);
    }

    /**
     * Delete a page.
     */
    @Transactional
    public void deletePage(UUID websiteId, UUID pageId, UUID organizationId) {
        log.info("Deleting page: {} from website: {}", pageId, websiteId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        // Check if page is home page (cannot be deleted)
        if (page.isHomePage()) {
            throw new BusinessException("CANNOT_DELETE_HOME", "The home page cannot be deleted");
        }

        // Re-parent children to parent of deleted page
        if (page.hasChildren()) {
            WebsitePage newParent = page.getParent();
            for (WebsitePage child : page.getChildren()) {
                child.setParent(newParent);
                pageRepository.save(child);
            }
        }

        // Delete page (cascade will delete versions and sections)
        pageRepository.delete(page);

        // Log audit event
        auditService.logDelete("WebsitePage", page.getId(), page);

        log.info("Page deleted successfully: {}", pageId);
    }

    /**
     * Duplicate a page.
     */
    @Transactional
    public PageResponse duplicatePage(UUID websiteId, UUID pageId, DuplicatePageRequest request, UUID organizationId) {
        log.info("Duplicating page: {} in website: {}", pageId, websiteId);

        WebsitePage originalPage = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        // Generate new title and slug
        String newTitle = request.getTitle() != null
                ? request.getTitle()
                : originalPage.getTitle() + " (Copy)";

        String newSlug = request.getSlug() != null
                ? normalizeSlug(request.getSlug())
                : generateUniqueSlug(websiteId, originalPage.getSlug() + "-copy");

        // Validate slug uniqueness
        if (pageRepository.existsByWebsite_IdAndSlug(websiteId, newSlug)) {
            throw new ConflictException("Page", "slug", newSlug);
        }

        // Get next sort order
        int sortOrder = pageRepository.getMaxSortOrder(websiteId) + 1;

        // Create duplicate
        WebsitePage duplicate = WebsitePage.builder()
                .website(originalPage.getWebsite())
                .title(newTitle)
                .slug(newSlug)
                .pageType(originalPage.getPageType())
                .description(originalPage.getDescription())
                .content(originalPage.getContent() != null ? new HashMap<>(originalPage.getContent()) : new HashMap<>())
                .templateId(originalPage.getTemplateId())
                .templateSettings(originalPage.getTemplateSettings() != null
                        ? new HashMap<>(originalPage.getTemplateSettings()) : new HashMap<>())
                .parent(originalPage.getParent())
                .sortOrder(sortOrder)
                .isInNavigation(false) // Don't add duplicate to navigation by default
                .navigationLabel(newTitle)
                .metaTitle(originalPage.getMetaTitle())
                .metaDescription(originalPage.getMetaDescription())
                .ogTitle(originalPage.getOgTitle())
                .ogDescription(originalPage.getOgDescription())
                .ogImageUrl(originalPage.getOgImageUrl())
                .status(PageStatus.DRAFT)
                .version(1)
                .hasUnpublishedChanges(true)
                .build();

        duplicate = pageRepository.save(duplicate);

        // Duplicate sections (via separate PageSection repository if needed)
        // For now, sections are in content JSON

        // Create initial version
        createVersion(duplicate, "Duplicated from: " + originalPage.getTitle());

        // Log audit event
        auditService.logCreate("WebsitePage", duplicate.getId(), duplicate);

        log.info("Page duplicated successfully: {} -> {}", pageId, duplicate.getId());

        // Recursively duplicate children if requested
        if (Boolean.TRUE.equals(request.getIncludeChildren()) && originalPage.hasChildren()) {
            for (WebsitePage child : originalPage.getChildren()) {
                DuplicatePageRequest childRequest = DuplicatePageRequest.builder()
                        .title(child.getTitle() + " (Copy)")
                        .includeChildren(true)
                        .build();

                // Create child duplicate with new parent
                PageResponse childDuplicate = duplicatePage(websiteId, child.getId(), childRequest, organizationId);

                // Update parent reference
                WebsitePage childPage = pageRepository.findById(childDuplicate.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Page", childDuplicate.getId()));
                childPage.setParent(duplicate);
                pageRepository.save(childPage);
            }
        }

        return pageMapper.toResponse(duplicate);
    }

    /**
     * Reorder pages.
     */
    @Transactional
    public List<PageListResponse> reorderPages(UUID websiteId, ReorderPagesRequest request, UUID organizationId) {
        log.info("Reordering pages for website: {}", websiteId);

        // Verify website ownership
        verifyWebsiteOwnership(websiteId, organizationId);

        // Update sort orders
        for (ReorderPagesRequest.PageOrder order : request.getPageOrder()) {
            WebsitePage page = pageRepository.findByIdAndWebsite_Id(order.getId(), websiteId)
                    .orElseThrow(() -> new ResourceNotFoundException("Page", order.getId()));

            page.setSortOrder(order.getSortOrder());

            // Update parent if specified
            if (order.getParentId() != null) {
                if (order.getParentId().equals(page.getId())) {
                    throw new BusinessException("INVALID_PARENT", "Page cannot be its own parent");
                }
                WebsitePage newParent = pageRepository.findByIdAndWebsite_Id(order.getParentId(), websiteId)
                        .orElseThrow(() -> new ResourceNotFoundException("Parent page", order.getParentId()));

                if (wouldCreateCircularReference(page, newParent)) {
                    throw new BusinessException("CIRCULAR_REFERENCE", "This would create a circular page hierarchy");
                }
                page.setParent(newParent);
            }

            pageRepository.save(page);
        }

        // Log audit event
        auditService.logAsync("Website", websiteId, "PAGES_REORDERED", null, request.getPageOrder());

        log.info("Pages reordered successfully for website: {}", websiteId);

        // Return updated list
        return listPages(websiteId, organizationId);
    }

    /**
     * Publish a single page.
     */
    @Transactional
    public PageResponse publishPage(UUID websiteId, UUID pageId, UUID organizationId) {
        log.info("Publishing page: {} in website: {}", pageId, websiteId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        page.publish();
        page = pageRepository.save(page);

        // Create published version snapshot
        PageVersion publishedVersion = PageVersion.createPublishedSnapshot(page, null);
        versionRepository.save(publishedVersion);

        // Log audit event
        auditService.logAsync("WebsitePage", page.getId(), "PUBLISHED", null, page);

        log.info("Page published successfully: {}", pageId);

        return pageMapper.toResponse(page);
    }

    /**
     * Unpublish a page (set to draft).
     */
    @Transactional
    public PageResponse unpublishPage(UUID websiteId, UUID pageId, UUID organizationId) {
        log.info("Unpublishing page: {} in website: {}", pageId, websiteId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        page.unpublish();
        page = pageRepository.save(page);

        // Log audit event
        auditService.logAsync("WebsitePage", page.getId(), "UNPUBLISHED", null, page);

        log.info("Page unpublished successfully: {}", pageId);

        return pageMapper.toResponse(page);
    }

    /**
     * Get page count for website.
     */
    @Transactional(readOnly = true)
    public long getPageCount(UUID websiteId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);
        return pageRepository.countByWebsite_Id(websiteId);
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

    private WebsitePage findPageByWebsiteAndOrg(UUID websiteId, UUID pageId, UUID organizationId) {
        // First verify website ownership
        verifyWebsiteOwnership(websiteId, organizationId);

        // Then get page
        return pageRepository.findByIdAndWebsite_Id(pageId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Page", pageId));
    }

    private String normalizeSlug(String slug) {
        if (slug == null) return null;

        // Normalize slug: lowercase, remove leading/trailing slashes
        String normalized = slug.toLowerCase().trim();

        // Special case for home page
        if (normalized.equals("/") || normalized.isEmpty()) {
            return "/";
        }

        // Remove leading slash but keep trailing
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }

        return "/" + normalized;
    }

    private String generateUniqueSlug(UUID websiteId, String baseSlug) {
        String slug = normalizeSlug(baseSlug);
        int counter = 1;

        while (pageRepository.existsByWebsite_IdAndSlug(websiteId, slug)) {
            slug = normalizeSlug(baseSlug + "-" + counter);
            counter++;
        }

        return slug;
    }

    private boolean wouldCreateCircularReference(WebsitePage page, WebsitePage newParent) {
        // Check if newParent is a descendant of page
        WebsitePage current = newParent;
        while (current != null) {
            if (current.getId().equals(page.getId())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private void applySeoSettings(WebsitePage page, CreatePageRequest.SeoSettings seo) {
        if (seo.getMetaTitle() != null) {
            page.setMetaTitle(seo.getMetaTitle());
        }
        if (seo.getMetaDescription() != null) {
            page.setMetaDescription(seo.getMetaDescription());
        }
        if (seo.getOgTitle() != null) {
            page.setOgTitle(seo.getOgTitle());
        }
        if (seo.getOgDescription() != null) {
            page.setOgDescription(seo.getOgDescription());
        }
        if (seo.getOgImageUrl() != null) {
            page.setOgImageUrl(seo.getOgImageUrl());
        }
        if (seo.getCanonicalUrl() != null) {
            page.setCanonicalUrl(seo.getCanonicalUrl());
        }
        if (seo.getNoIndex() != null) {
            page.setNoIndex(seo.getNoIndex());
        }
    }

    private void applySeoSettings(WebsitePage page, UpdatePageRequest.SeoSettings seo) {
        if (seo.getMetaTitle() != null) {
            page.setMetaTitle(seo.getMetaTitle());
        }
        if (seo.getMetaDescription() != null) {
            page.setMetaDescription(seo.getMetaDescription());
        }
        if (seo.getOgTitle() != null) {
            page.setOgTitle(seo.getOgTitle());
        }
        if (seo.getOgDescription() != null) {
            page.setOgDescription(seo.getOgDescription());
        }
        if (seo.getOgImageUrl() != null) {
            page.setOgImageUrl(seo.getOgImageUrl());
        }
        if (seo.getCanonicalUrl() != null) {
            page.setCanonicalUrl(seo.getCanonicalUrl());
        }
        if (seo.getNoIndex() != null) {
            page.setNoIndex(seo.getNoIndex());
        }
    }

    private void createVersion(WebsitePage page, String changeSummary) {
        try {
            PageVersion version = PageVersion.fromPage(page, null, changeSummary);
            versionRepository.save(version);

            // Clean up old versions if needed
            long versionCount = versionRepository.countByPage_Id(page.getId());
            if (versionCount > MAX_VERSIONS_TO_KEEP) {
                // Note: This is a simplified cleanup - in production you'd want to keep published snapshots
                log.debug("Page {} has {} versions, cleanup may be needed", page.getId(), versionCount);
            }
        } catch (Exception e) {
            log.warn("Failed to create page version: {}", e.getMessage());
            // Don't fail the main operation
        }
    }
}
