package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.PageSection;
import com.growlyt.module.website.entity.SectionType;
import com.growlyt.module.website.entity.WebsitePage;
import com.growlyt.module.website.mapper.SectionMapper;
import com.growlyt.module.website.repository.PageSectionRepository;
import com.growlyt.module.website.repository.SectionTypeRepository;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for section type registry and page section management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionTypeRepository sectionTypeRepository;
    private final PageSectionRepository pageSectionRepository;
    private final WebsitePageRepository pageRepository;
    private final WebsiteRepository websiteRepository;
    private final SectionMapper sectionMapper;
    private final AuditService auditService;

    // ========== Section Type Registry ==========

    /**
     * Get all available section types.
     */
    @Transactional(readOnly = true)
    public List<SectionTypeResponse> getAllSectionTypes() {
        List<SectionType> types = sectionTypeRepository.findByIsActiveTrueOrderByDisplayOrderAscNameAsc();
        return sectionMapper.toSectionTypeResponses(types);
    }

    /**
     * Get section types by category.
     */
    @Transactional(readOnly = true)
    public List<SectionTypeResponse> getSectionTypesByCategory(String category) {
        List<SectionType> types = sectionTypeRepository
                .findByCategoryAndIsActiveTrueOrderByDisplayOrderAscNameAsc(category);
        return sectionMapper.toSectionTypeResponses(types);
    }

    /**
     * Get section types allowed for a specific page type.
     */
    @Transactional(readOnly = true)
    public List<SectionTypeResponse> getSectionTypesForPageType(String pageType) {
        List<SectionType> types = sectionTypeRepository.findByAllowedPageType(pageType);
        return sectionMapper.toSectionTypeResponses(types);
    }

    /**
     * Get non-premium section types.
     */
    @Transactional(readOnly = true)
    public List<SectionTypeResponse> getNonPremiumSectionTypes() {
        List<SectionType> types = sectionTypeRepository
                .findByIsActiveTrueAndIsPremiumFalseOrderByDisplayOrderAscNameAsc();
        return sectionMapper.toSectionTypeResponses(types);
    }

    /**
     * Get all section categories.
     */
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return sectionTypeRepository.findAllCategories();
    }

    /**
     * Get section type by key.
     */
    @Transactional(readOnly = true)
    public SectionTypeResponse getSectionType(String typeKey) {
        SectionType type = sectionTypeRepository.findByTypeKey(typeKey)
                .orElseThrow(() -> new ResourceNotFoundException("SectionType", "typeKey", typeKey));
        return sectionMapper.toSectionTypeResponse(type);
    }

    /**
     * Get section types grouped by category.
     */
    @Transactional(readOnly = true)
    public Map<String, List<SectionTypeResponse>> getSectionTypesGroupedByCategory() {
        List<SectionType> types = sectionTypeRepository.findByIsActiveTrueOrderByDisplayOrderAscNameAsc();
        return types.stream()
                .map(sectionMapper::toSectionTypeResponse)
                .collect(Collectors.groupingBy(SectionTypeResponse::getCategory));
    }

    // ========== Page Section Management ==========

    /**
     * List all sections for a page.
     */
    @Transactional(readOnly = true)
    public List<SectionResponse> listSections(UUID websiteId, UUID pageId, UUID organizationId) {
        verifyPageOwnership(websiteId, pageId, organizationId);
        List<PageSection> sections = pageSectionRepository.findByPage_IdOrderBySortOrderAsc(pageId);
        return sectionMapper.toSectionResponses(sections);
    }

    /**
     * Get a section by ID.
     */
    @Transactional(readOnly = true)
    public SectionResponse getSection(UUID websiteId, UUID pageId, UUID sectionId, UUID organizationId) {
        verifyPageOwnership(websiteId, pageId, organizationId);
        PageSection section = pageSectionRepository.findByIdAndPage_Id(sectionId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId));
        return sectionMapper.toSectionResponse(section);
    }

    /**
     * Create a new section.
     */
    @Transactional
    public SectionResponse createSection(UUID websiteId, UUID pageId, CreateSectionRequest request, UUID organizationId) {
        log.info("Creating section of type {} for page {}", request.getSectionType(), pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        // Validate section type exists
        SectionType sectionType = sectionTypeRepository.findByTypeKey(request.getSectionType())
                .orElseThrow(() -> new BusinessException("INVALID_SECTION_TYPE",
                        "Section type '" + request.getSectionType() + "' is not valid"));

        // Check if section type is allowed for this page type
        if (!sectionType.isAllowedForPageType(page.getPageType())) {
            throw new BusinessException("SECTION_NOT_ALLOWED",
                    "Section type '" + request.getSectionType() + "' is not allowed for page type '" + page.getPageType() + "'");
        }

        // Determine sort order
        int sortOrder = request.getSortOrder() != null
                ? request.getSortOrder()
                : pageSectionRepository.getMaxSortOrder(pageId) + 1;

        // Build section with defaults from type if not provided
        Map<String, Object> content = request.getContent() != null
                ? new HashMap<>(request.getContent())
                : new HashMap<>(sectionType.getDefaultContent());

        Map<String, Object> settings = request.getSettings() != null
                ? new HashMap<>(request.getSettings())
                : new HashMap<>(sectionType.getDefaultSettings());

        PageSection section = PageSection.builder()
                .page(page)
                .sectionType(request.getSectionType())
                .name(request.getName() != null ? request.getName() : sectionType.getName())
                .sectionKey(generateSectionKey(request.getSectionType()))
                .content(content)
                .settings(settings)
                .sortOrder(sortOrder)
                .isVisible(request.getIsVisible() != null ? request.getIsVisible() : true)
                .desktopSettings(request.getDesktopSettings() != null ? new HashMap<>(request.getDesktopSettings()) : new HashMap<>())
                .tabletSettings(request.getTabletSettings() != null ? new HashMap<>(request.getTabletSettings()) : new HashMap<>())
                .mobileSettings(request.getMobileSettings() != null ? new HashMap<>(request.getMobileSettings()) : new HashMap<>())
                .build();

        section = pageSectionRepository.save(section);

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        // Log audit event
        auditService.logCreate("PageSection", section.getId(), section);

        log.info("Section created successfully: {}", section.getId());

        return sectionMapper.toSectionResponse(section);
    }

    /**
     * Update a section.
     */
    @Transactional
    public SectionResponse updateSection(UUID websiteId, UUID pageId, UUID sectionId,
                                         UpdateSectionRequest request, UUID organizationId) {
        log.info("Updating section {} in page {}", sectionId, pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        PageSection section = pageSectionRepository.findByIdAndPage_Id(sectionId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId));

        // Update name
        if (request.getName() != null) {
            section.setName(request.getName());
        }

        // Update content
        if (request.getContent() != null) {
            if (Boolean.TRUE.equals(request.getReplaceContent())) {
                section.setContent(new HashMap<>(request.getContent()));
            } else {
                // Merge with existing content
                Map<String, Object> merged = new HashMap<>(section.getContent());
                merged.putAll(request.getContent());
                section.setContent(merged);
            }
        }

        // Update settings
        if (request.getSettings() != null) {
            if (Boolean.TRUE.equals(request.getReplaceSettings())) {
                section.setSettings(new HashMap<>(request.getSettings()));
            } else {
                // Merge with existing settings
                Map<String, Object> merged = new HashMap<>(section.getSettings());
                merged.putAll(request.getSettings());
                section.setSettings(merged);
            }
        }

        // Update visibility
        if (request.getIsVisible() != null) {
            section.setIsVisible(request.getIsVisible());
        }

        // Update responsive settings
        if (request.getDesktopSettings() != null) {
            section.setDesktopSettings(new HashMap<>(request.getDesktopSettings()));
        }
        if (request.getTabletSettings() != null) {
            section.setTabletSettings(new HashMap<>(request.getTabletSettings()));
        }
        if (request.getMobileSettings() != null) {
            section.setMobileSettings(new HashMap<>(request.getMobileSettings()));
        }

        section = pageSectionRepository.save(section);

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        // Log audit event
        auditService.logUpdate("PageSection", section.getId(), null, section);

        log.info("Section updated successfully: {}", sectionId);

        return sectionMapper.toSectionResponse(section);
    }

    /**
     * Delete a section.
     */
    @Transactional
    public void deleteSection(UUID websiteId, UUID pageId, UUID sectionId, UUID organizationId) {
        log.info("Deleting section {} from page {}", sectionId, pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        PageSection section = pageSectionRepository.findByIdAndPage_Id(sectionId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId));

        pageSectionRepository.delete(section);

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        // Log audit event
        auditService.logDelete("PageSection", section.getId(), section);

        log.info("Section deleted successfully: {}", sectionId);
    }

    /**
     * Duplicate a section.
     */
    @Transactional
    public SectionResponse duplicateSection(UUID websiteId, UUID pageId, UUID sectionId, UUID organizationId) {
        log.info("Duplicating section {} in page {}", sectionId, pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        PageSection original = pageSectionRepository.findByIdAndPage_Id(sectionId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId));

        // Clone the section
        PageSection duplicate = original.cloneSection();
        duplicate.setPage(page);
        duplicate.setSortOrder(pageSectionRepository.getMaxSortOrder(pageId) + 1);
        duplicate.setSectionKey(generateSectionKey(original.getSectionType()));
        duplicate.setName(original.getName() + " (Copy)");

        duplicate = pageSectionRepository.save(duplicate);

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        // Log audit event
        auditService.logCreate("PageSection", duplicate.getId(), duplicate);

        log.info("Section duplicated successfully: {} -> {}", sectionId, duplicate.getId());

        return sectionMapper.toSectionResponse(duplicate);
    }

    /**
     * Reorder sections.
     */
    @Transactional
    public List<SectionResponse> reorderSections(UUID websiteId, UUID pageId,
                                                  ReorderSectionsRequest request, UUID organizationId) {
        log.info("Reordering sections for page {}", pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        // Update sort orders
        for (ReorderSectionsRequest.SectionOrder order : request.getSectionOrder()) {
            PageSection section = pageSectionRepository.findByIdAndPage_Id(order.getId(), pageId)
                    .orElseThrow(() -> new ResourceNotFoundException("Section", order.getId()));

            section.setSortOrder(order.getSortOrder());
            pageSectionRepository.save(section);
        }

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        // Log audit event
        auditService.logAsync("WebsitePage", pageId, "SECTIONS_REORDERED", null, request.getSectionOrder());

        log.info("Sections reordered successfully for page {}", pageId);

        return listSections(websiteId, pageId, organizationId);
    }

    /**
     * Toggle section visibility.
     */
    @Transactional
    public SectionResponse toggleSectionVisibility(UUID websiteId, UUID pageId, UUID sectionId, UUID organizationId) {
        log.info("Toggling visibility for section {} in page {}", sectionId, pageId);

        WebsitePage page = findPageByWebsiteAndOrg(websiteId, pageId, organizationId);

        PageSection section = pageSectionRepository.findByIdAndPage_Id(sectionId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId));

        section.setIsVisible(!section.getIsVisible());
        section = pageSectionRepository.save(section);

        // Mark page as having unpublished changes
        page.markAsChanged();
        pageRepository.save(page);

        log.info("Section visibility toggled: {} is now {}", sectionId, section.getIsVisible() ? "visible" : "hidden");

        return sectionMapper.toSectionResponse(section);
    }

    // ========== Private Helper Methods ==========

    private WebsitePage findPageByWebsiteAndOrg(UUID websiteId, UUID pageId, UUID organizationId) {
        // Verify website ownership
        if (!websiteRepository.existsByIdAndOrganization_Id(websiteId, organizationId)) {
            throw new ResourceNotFoundException("Website", websiteId);
        }

        return pageRepository.findByIdAndWebsite_Id(pageId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Page", pageId));
    }

    private void verifyPageOwnership(UUID websiteId, UUID pageId, UUID organizationId) {
        if (!websiteRepository.existsByIdAndOrganization_Id(websiteId, organizationId)) {
            throw new ResourceNotFoundException("Website", websiteId);
        }
        if (!pageRepository.findByIdAndWebsite_Id(pageId, websiteId).isPresent()) {
            throw new ResourceNotFoundException("Page", pageId);
        }
    }

    private String generateSectionKey(String sectionType) {
        return sectionType.toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
