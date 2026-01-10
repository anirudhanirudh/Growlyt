package com.growlyt.module.external.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.UnifiedSiteDto;
import com.growlyt.module.external.entity.CmsConnection;
import com.growlyt.module.external.entity.ExternalSeoAudit;
import com.growlyt.module.external.entity.ExternalSite;
import com.growlyt.module.external.repository.CmsConnectionRepository;
import com.growlyt.module.external.repository.ExternalLeadRepository;
import com.growlyt.module.external.repository.ExternalSeoAuditRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsiteStatus;
import com.growlyt.module.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Unified Site Service (BE-356).
 * Provides a unified abstraction layer for both Growlyt-hosted and external sites.
 * This is the CORE service that enables the unified experience across all features.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedSiteService {

    private final WebsiteRepository websiteRepository;
    private final ExternalSiteRepository externalSiteRepository;
    private final ExternalSeoAuditRepository externalSeoAuditRepository;
    private final ExternalLeadRepository externalLeadRepository;
    private final CmsConnectionRepository cmsConnectionRepository;

    /**
     * Get all sites (both Growlyt and external) with optional filtering.
     */
    @Transactional(readOnly = true)
    public Page<UnifiedSiteDto.Response> getSites(
            UUID organizationId,
            UnifiedSiteDto.ListFilters filters,
            Pageable pageable) {

        List<UnifiedSiteDto.Response> allSites = new ArrayList<>();

        // Get Growlyt sites if not filtered to external only
        if (filters.getHostingType() == null || filters.getHostingType() == UnifiedSiteDto.HostingType.GROWLYT) {
            List<Website> growlytSites = websiteRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId);
            allSites.addAll(growlytSites.stream()
                    .map(this::mapGrowlytSiteToUnified)
                    .toList());
        }

        // Get external sites if not filtered to Growlyt only
        if (filters.getHostingType() == null || filters.getHostingType() == UnifiedSiteDto.HostingType.EXTERNAL) {
            List<ExternalSite> externalSites;

            if (filters.getPlatformType() != null) {
                externalSites = externalSiteRepository.findByOrganizationIdAndSiteType(
                        organizationId, filters.getPlatformType().name());
            } else {
                externalSites = externalSiteRepository.findByOrganizationId(organizationId);
            }

            allSites.addAll(externalSites.stream()
                    .map(this::mapExternalSiteToUnified)
                    .toList());
        }

        // Apply additional filters
        Stream<UnifiedSiteDto.Response> stream = allSites.stream();

        if (filters.getActiveOnly() != null && filters.getActiveOnly()) {
            stream = stream.filter(s -> s.getIsActive() != null && s.getIsActive());
        }

        if (filters.getVerifiedOnly() != null && filters.getVerifiedOnly()) {
            stream = stream.filter(s -> s.getIsVerified() != null && s.getIsVerified());
        }

        if (filters.getSearchQuery() != null && !filters.getSearchQuery().isBlank()) {
            String query = filters.getSearchQuery().toLowerCase();
            stream = stream.filter(s ->
                    (s.getName() != null && s.getName().toLowerCase().contains(query)) ||
                    (s.getUrl() != null && s.getUrl().toLowerCase().contains(query)));
        }

        List<UnifiedSiteDto.Response> filtered = stream.toList();

        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());

        List<UnifiedSiteDto.Response> pageContent = start < filtered.size() ?
                filtered.subList(start, end) : List.of();

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    /**
     * Get a single site by ID (auto-detects type).
     */
    @Transactional(readOnly = true)
    public UnifiedSiteDto.Response getSite(UUID organizationId, UUID siteId) {
        // Try Growlyt site first
        Optional<Website> growlytSite = websiteRepository.findByIdAndOrganization_Id(siteId, organizationId);
        if (growlytSite.isPresent()) {
            return mapGrowlytSiteToUnified(growlytSite.get());
        }

        // Try external site
        Optional<ExternalSite> externalSite = externalSiteRepository.findByOrganizationIdAndId(organizationId, siteId);
        if (externalSite.isPresent()) {
            return mapExternalSiteToUnified(externalSite.get());
        }

        throw new ResourceNotFoundException("Site not found");
    }

    /**
     * Get site selector data for dropdown.
     */
    @Transactional(readOnly = true)
    public UnifiedSiteDto.SelectorResponse getSiteSelector(UUID organizationId) {
        List<Website> growlytSites = websiteRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId);
        List<ExternalSite> externalSites = externalSiteRepository.findByOrganizationIdAndIsActiveTrue(organizationId);

        List<UnifiedSiteDto.SelectorItem> growlytItems = growlytSites.stream()
                .map(this::mapGrowlytSiteToSelectorItem)
                .toList();

        List<UnifiedSiteDto.SelectorItem> externalItems = externalSites.stream()
                .map(this::mapExternalSiteToSelectorItem)
                .toList();

        List<UnifiedSiteDto.SelectorItem> allItems = new ArrayList<>();
        allItems.addAll(growlytItems);
        allItems.addAll(externalItems);

        return UnifiedSiteDto.SelectorResponse.builder()
                .allSites(allItems)
                .growlytSites(growlytItems)
                .externalSites(externalItems)
                .totalCount(allItems.size())
                .growlytCount(growlytItems.size())
                .externalCount(externalItems.size())
                .build();
    }

    /**
     * Get sites summary for dashboard.
     */
    @Transactional(readOnly = true)
    public UnifiedSiteDto.Summary getSitesSummary(UUID organizationId) {
        List<Website> growlytSites = websiteRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId);
        List<ExternalSite> externalSites = externalSiteRepository.findByOrganizationId(organizationId);

        int totalSites = growlytSites.size() + externalSites.size();
        int growlytCount = growlytSites.size();
        int externalCount = externalSites.size();

        // Count active sites (Growlyt sites are active if PUBLISHED, external sites check isActive)
        int activeSites = (int) growlytSites.stream()
                .filter(w -> w.getStatus() == com.growlyt.module.website.entity.WebsiteStatus.PUBLISHED)
                .count();
        activeSites += (int) externalSites.stream()
                .filter(e -> e.getIsActive() != null && e.getIsActive())
                .count();

        // Count sites needing attention (external sites with CMS errors)
        int needsAttention = (int) externalSites.stream()
                .filter(e -> !e.getIsVerified() || !e.getIsActive())
                .count();

        // Aggregate SEO scores
        List<ExternalSeoAudit> latestAudits = externalSites.stream()
                .map(site -> externalSeoAuditRepository
                        .findLatestCompletedByExternalSiteId(site.getId())
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();

        int avgSeoScore = latestAudits.isEmpty() ? 0 :
                (int) latestAudits.stream()
                        .filter(a -> a.getOverallScore() != null)
                        .mapToInt(ExternalSeoAudit::getOverallScore)
                        .average()
                        .orElse(0);

        int totalIssues = latestAudits.stream()
                .mapToInt(a -> a.getTotalIssues() != null ? a.getTotalIssues() : 0)
                .sum();

        int totalCriticalIssues = latestAudits.stream()
                .mapToInt(a -> a.getCriticalIssues() != null ? a.getCriticalIssues() : 0)
                .sum();

        // Count leads
        long totalLeads = externalSites.stream()
                .mapToLong(site -> externalLeadRepository.findByOrganizationIdAndExternalSiteId(
                        organizationId, site.getId()).size())
                .sum();

        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long newLeadsToday = externalSites.stream()
                .mapToLong(site -> externalLeadRepository.findRecentLeads(organizationId, today)
                        .stream()
                        .filter(l -> site.getId().equals(l.getExternalSiteId()))
                        .count())
                .sum();

        // Count by platform
        Map<String, Long> byPlatform = externalSites.stream()
                .collect(Collectors.groupingBy(ExternalSite::getSiteType, Collectors.counting()));

        return UnifiedSiteDto.Summary.builder()
                .totalSites(totalSites)
                .growlytSites(growlytCount)
                .externalSites(externalCount)
                .activeSites(activeSites)
                .needsAttention(needsAttention)
                .avgSeoScore(avgSeoScore)
                .totalIssues(totalIssues)
                .totalCriticalIssues(totalCriticalIssues)
                .totalLeads((int) totalLeads)
                .newLeadsToday((int) newLeadsToday)
                .wordpressSites(byPlatform.getOrDefault("WORDPRESS", 0L).intValue())
                .shopifySites(byPlatform.getOrDefault("SHOPIFY", 0L).intValue())
                .wixSites(byPlatform.getOrDefault("WIX", 0L).intValue())
                .customSites(byPlatform.getOrDefault("CUSTOM", 0L).intValue())
                .build();
    }

    /**
     * Get quick actions for a site.
     */
    @Transactional(readOnly = true)
    public UnifiedSiteDto.QuickActions getQuickActions(UUID organizationId, UUID siteId) {
        UnifiedSiteDto.Response site = getSite(organizationId, siteId);

        String basePath = "/sites/" + siteId;

        return UnifiedSiteDto.QuickActions.builder()
                .siteId(siteId)
                .hostingType(site.getHostingType())
                .canRunSeoAudit(true)
                .canPublishContent(site.getIsCmsConnected() != null && site.getIsCmsConnected())
                .canViewLeads(true)
                .canViewAnalytics(site.getGa4Connected() != null && site.getGa4Connected())
                .canManageCompetitors(true)
                .canGenerateReports(true)
                .seoUrl(basePath + "/seo")
                .contentUrl(basePath + "/content")
                .leadsUrl(basePath + "/leads")
                .analyticsUrl(basePath + "/analytics")
                .competitorsUrl(basePath + "/competitors")
                .reportsUrl(basePath + "/reports")
                .build();
    }

    /**
     * Detect site type by ID (helper for other services).
     */
    public UnifiedSiteDto.HostingType detectSiteType(UUID organizationId, UUID siteId) {
        if (websiteRepository.existsByIdAndOrganization_Id(siteId, organizationId)) {
            return UnifiedSiteDto.HostingType.GROWLYT;
        }
        if (externalSiteRepository.existsByOrganizationIdAndId(organizationId, siteId)) {
            return UnifiedSiteDto.HostingType.EXTERNAL;
        }
        throw new ResourceNotFoundException("Site not found");
    }

    // ===== PRIVATE MAPPERS =====

    private UnifiedSiteDto.Response mapGrowlytSiteToUnified(Website website) {
        // Growlyt sites use liveUrl or construct from subdomain
        String siteUrl = website.getLiveUrl() != null ? website.getLiveUrl() :
                (website.getSubdomain() != null ? website.getSubdomain() + ".growlyt.site" : null);

        // Growlyt sites are active if PUBLISHED
        boolean isActive = website.getStatus() == com.growlyt.module.website.entity.WebsiteStatus.PUBLISHED;

        return UnifiedSiteDto.Response.builder()
                .id(website.getId())
                .organizationId(website.getOrganization() != null ? website.getOrganization().getId() : null)
                .name(website.getName())
                .url(siteUrl)
                .hostingType(UnifiedSiteDto.HostingType.GROWLYT)
                .platformType(null) // Growlyt sites don't have a platform type
                .isActive(isActive)
                .isVerified(true) // Growlyt sites are always verified
                // SEO metrics would come from Growlyt's own SEO audit service
                .seoScore(null) // Would integrate with existing SeoAuditService
                .technicalScore(null)
                .contentScore(null)
                .lastAuditAt(null)
                .totalIssues(null)
                .criticalIssues(null)
                // Lead metrics would come from Growlyt's lead service
                .leadCount(null)
                .newLeadsToday(null)
                // Content metrics
                .publishedContentCount(null)
                .lastPublishAt(website.getLastPublishedAt())
                // Analytics (Growlyt uses googleAnalyticsId, no GSC)
                .ga4Connected(website.getGoogleAnalyticsId() != null)
                .gscConnected(false) // GSC not applicable for Growlyt-hosted sites
                .pageViews30d(null)
                .sessions30d(null)
                // CMS (not applicable for Growlyt sites)
                .isCmsConnected(null)
                .cmsConnectionStatus(null)
                .createdAt(website.getCreatedAt())
                .updatedAt(website.getUpdatedAt())
                .build();
    }

    private UnifiedSiteDto.Response mapExternalSiteToUnified(ExternalSite site) {
        // Get latest audit for SEO metrics
        ExternalSeoAudit latestAudit = externalSeoAuditRepository
                .findLatestCompletedByExternalSiteId(site.getId())
                .orElse(null);

        // Count leads
        long leadCount = externalLeadRepository.findByOrganizationIdAndExternalSiteId(
                site.getOrganizationId(), site.getId()).size();

        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long newLeadsToday = externalLeadRepository.findRecentLeads(site.getOrganizationId(), today)
                .stream()
                .filter(l -> site.getId().equals(l.getExternalSiteId()))
                .count();

        // Get CMS connection
        CmsConnection cmsConnection = cmsConnectionRepository.findByExternalSiteId(site.getId())
                .orElse(null);

        return UnifiedSiteDto.Response.builder()
                .id(site.getId())
                .organizationId(site.getOrganizationId())
                .name(site.getName())
                .url(site.getSiteUrl())
                .hostingType(UnifiedSiteDto.HostingType.EXTERNAL)
                .platformType(toPlatformType(site.getSiteType()))
                .isActive(site.getIsActive())
                .isVerified(site.getIsVerified())
                // SEO metrics from latest audit
                .seoScore(latestAudit != null ? latestAudit.getOverallScore() : null)
                .technicalScore(latestAudit != null ? latestAudit.getTechnicalScore() : null)
                .contentScore(latestAudit != null ? latestAudit.getContentScore() : null)
                .lastAuditAt(latestAudit != null ? latestAudit.getCompletedAt() : null)
                .totalIssues(latestAudit != null ? latestAudit.getTotalIssues() : null)
                .criticalIssues(latestAudit != null ? latestAudit.getCriticalIssues() : null)
                // Lead metrics
                .leadCount((int) leadCount)
                .newLeadsToday((int) newLeadsToday)
                // Content metrics
                .publishedContentCount(null) // Would come from CMS publish log
                .lastPublishAt(site.getLastPublishAt())
                // Analytics
                .ga4Connected(site.getGa4Connected())
                .gscConnected(site.getGscConnected())
                .pageViews30d(null) // Would come from GA4 integration
                .sessions30d(null)
                // CMS connection
                .isCmsConnected(cmsConnection != null && "CONNECTED".equals(cmsConnection.getStatus()))
                .cmsConnectionStatus(cmsConnection != null ?
                        cmsConnection.getStatus() : null)
                .createdAt(site.getCreatedAt())
                .updatedAt(site.getUpdatedAt())
                .build();
    }

    private UnifiedSiteDto.SelectorItem mapGrowlytSiteToSelectorItem(Website website) {
        // Growlyt sites use liveUrl or construct from subdomain
        String siteUrl = website.getLiveUrl() != null ? website.getLiveUrl() :
                (website.getSubdomain() != null ? website.getSubdomain() + ".growlyt.site" : null);

        return UnifiedSiteDto.SelectorItem.builder()
                .id(website.getId())
                .name(website.getName())
                .url(siteUrl)
                .hostingType(UnifiedSiteDto.HostingType.GROWLYT)
                .platformType(null)
                .badge("[G]")
                .build();
    }

    private UnifiedSiteDto.SelectorItem mapExternalSiteToSelectorItem(ExternalSite site) {
        String badge = switch (site.getSiteType().toUpperCase()) {
            case "WORDPRESS" -> "[WP]";
            case "SHOPIFY" -> "[Shopify]";
            case "WIX" -> "[Wix]";
            case "WEBFLOW" -> "[WF]";
            case "SQUARESPACE" -> "[SQ]";
            case "GHOST" -> "[Ghost]";
            case "CUSTOM" -> "[Custom]";
            case "HEADLESS" -> "[API]";
            default -> "[Ext]";
        };

        return UnifiedSiteDto.SelectorItem.builder()
                .id(site.getId())
                .name(site.getName())
                .url(site.getSiteUrl())
                .hostingType(UnifiedSiteDto.HostingType.EXTERNAL)
                .platformType(toPlatformType(site.getSiteType()))
                .badge(badge)
                .build();
    }

    private UnifiedSiteDto.PlatformType toPlatformType(String siteType) {
        if (siteType == null) return null;
        try {
            return UnifiedSiteDto.PlatformType.valueOf(siteType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UnifiedSiteDto.PlatformType.CUSTOM;
        }
    }
}
