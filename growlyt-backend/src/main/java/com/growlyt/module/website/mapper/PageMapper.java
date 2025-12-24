package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.PageListResponse;
import com.growlyt.module.website.dto.PageResponse;
import com.growlyt.module.website.entity.WebsitePage;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MapStruct mapper for WebsitePage entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PageMapper {

    /**
     * Map WebsitePage entity to list response DTO.
     */
    @Mapping(target = "websiteId", expression = "java(page.getWebsiteId())")
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "childCount", expression = "java(page.hasChildren() ? page.getChildren().size() : 0)")
    @Mapping(target = "sectionCount", expression = "java(page.getSectionCount())")
    PageListResponse toListResponse(WebsitePage page);

    /**
     * Map list of WebsitePage entities to list response DTOs.
     */
    List<PageListResponse> toListResponses(List<WebsitePage> pages);

    /**
     * Map WebsitePage entity to full response DTO.
     */
    @Mapping(target = "websiteId", expression = "java(page.getWebsiteId())")
    @Mapping(target = "seo", expression = "java(mapSeoSettings(page))")
    @Mapping(target = "template", expression = "java(mapTemplateInfo(page))")
    @Mapping(target = "hierarchy", expression = "java(mapHierarchyInfo(page))")
    @Mapping(target = "navigation", expression = "java(mapNavigationInfo(page))")
    @Mapping(target = "sectionCount", expression = "java(page.getSectionCount())")
    PageResponse toResponse(WebsitePage page);

    /**
     * Map SEO settings from page.
     */
    default PageResponse.SeoSettings mapSeoSettings(WebsitePage page) {
        return PageResponse.SeoSettings.builder()
                .metaTitle(page.getMetaTitle())
                .metaDescription(page.getMetaDescription())
                .ogTitle(page.getOgTitle())
                .ogDescription(page.getOgDescription())
                .ogImageUrl(page.getOgImageUrl())
                .canonicalUrl(page.getCanonicalUrl())
                .noIndex(page.getNoIndex())
                .build();
    }

    /**
     * Map template info from page.
     */
    default PageResponse.TemplateInfo mapTemplateInfo(WebsitePage page) {
        if (page.getTemplateId() == null) {
            return null;
        }
        return PageResponse.TemplateInfo.builder()
                .id(page.getTemplateId())
                .settings(page.getTemplateSettings())
                .build();
    }

    /**
     * Map hierarchy info from page.
     */
    default PageResponse.HierarchyInfo mapHierarchyInfo(WebsitePage page) {
        List<PageResponse.ChildPageInfo> children = null;
        if (page.hasChildren()) {
            children = page.getChildren().stream()
                    .map(child -> PageResponse.ChildPageInfo.builder()
                            .id(child.getId())
                            .title(child.getTitle())
                            .slug(child.getSlug())
                            .sortOrder(child.getSortOrder())
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResponse.HierarchyInfo.builder()
                .parentId(page.getParent() != null ? page.getParent().getId() : null)
                .parentTitle(page.getParent() != null ? page.getParent().getTitle() : null)
                .children(children)
                .build();
    }

    /**
     * Map navigation info from page.
     */
    default PageResponse.NavigationInfo mapNavigationInfo(WebsitePage page) {
        return PageResponse.NavigationInfo.builder()
                .isInNavigation(page.getIsInNavigation())
                .label(page.getNavigationDisplayLabel())
                .sortOrder(page.getSortOrder())
                .build();
    }
}
