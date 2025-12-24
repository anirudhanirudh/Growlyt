package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.WebsiteListResponse;
import com.growlyt.module.website.dto.WebsiteResponse;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import com.growlyt.module.website.entity.WebsiteTheme;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Website entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WebsiteMapper {

    /**
     * Map Website entity to list response DTO.
     */
    @Mapping(target = "pageCount", expression = "java(website.getPageCount())")
    @Mapping(target = "themeName", source = "theme.name")
    WebsiteListResponse toListResponse(Website website);

    /**
     * Map list of Website entities to list response DTOs.
     */
    List<WebsiteListResponse> toListResponses(List<Website> websites);

    /**
     * Map Website entity to full response DTO.
     */
    @Mapping(target = "organizationId", expression = "java(website.getOrganizationId())")
    @Mapping(target = "businessProfileId", source = "businessProfile.id")
    @Mapping(target = "theme", source = "theme")
    @Mapping(target = "seo", expression = "java(mapSeoSettings(website))")
    @Mapping(target = "analytics", expression = "java(mapAnalyticsSettings(website))")
    @Mapping(target = "pages", source = "pages")
    @Mapping(target = "pageCount", expression = "java(website.getPageCount())")
    WebsiteResponse toResponse(Website website);

    /**
     * Map theme to summary.
     */
    @Mapping(target = "previewImageUrl", source = "previewImageUrl")
    WebsiteResponse.ThemeSummary toThemeSummary(WebsiteTheme theme);

    /**
     * Map page to summary.
     */
    @Mapping(target = "status", expression = "java(page.getStatus().name())")
    WebsiteResponse.PageSummary toPageSummary(WebsitePage page);

    /**
     * Map pages to summaries.
     */
    List<WebsiteResponse.PageSummary> toPageSummaries(List<WebsitePage> pages);

    /**
     * Map SEO settings from website.
     */
    default WebsiteResponse.SeoSettings mapSeoSettings(Website website) {
        return WebsiteResponse.SeoSettings.builder()
                .siteTitle(website.getSiteTitle())
                .siteDescription(website.getSiteDescription())
                .faviconUrl(website.getFaviconUrl())
                .ogImageUrl(website.getOgImageUrl())
                .robotsTxt(website.getRobotsTxt())
                .sitemapUrl(website.getSitemapUrl())
                .build();
    }

    /**
     * Map analytics settings from website.
     */
    default WebsiteResponse.AnalyticsSettings mapAnalyticsSettings(Website website) {
        return WebsiteResponse.AnalyticsSettings.builder()
                .googleAnalyticsId(website.getGoogleAnalyticsId())
                .googleTagManagerId(website.getGoogleTagManagerId())
                .facebookPixelId(website.getFacebookPixelId())
                .customHeadScripts(website.getCustomHeadScripts())
                .customBodyScripts(website.getCustomBodyScripts())
                .build();
    }
}
