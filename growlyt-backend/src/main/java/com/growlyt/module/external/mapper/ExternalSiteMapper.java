package com.growlyt.module.external.mapper;

import com.growlyt.module.external.dto.ExternalSiteDto;
import com.growlyt.module.external.entity.ExternalSite;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between ExternalSite entity and DTOs.
 */
@Component
public class ExternalSiteMapper {

    /**
     * Convert ExternalSite entity to Response DTO.
     */
    public ExternalSiteDto.Response toResponse(ExternalSite entity) {
        return toResponse(entity, false);
    }

    /**
     * Convert ExternalSite entity to Response DTO with CMS connection status.
     */
    public ExternalSiteDto.Response toResponse(ExternalSite entity, boolean cmsConnected) {
        if (entity == null) {
            return null;
        }

        return ExternalSiteDto.Response.builder()
                .id(entity.getId())
                .organizationId(entity.getOrganizationId())
                .name(entity.getName())
                .siteUrl(entity.getSiteUrl())
                .siteType(entity.getSiteType())
                .detectedCms(entity.getDetectedCms())
                .detectedCmsVersion(entity.getDetectedCmsVersion())
                .hasSsl(entity.getHasSsl())
                .isMobileFriendly(entity.getIsMobileFriendly())
                .ga4PropertyId(entity.getGa4PropertyId())
                .gscPropertyUrl(entity.getGscPropertyUrl())
                .ga4Connected(entity.getGa4Connected())
                .gscConnected(entity.getGscConnected())
                .isActive(entity.getIsActive())
                .cmsConnected(cmsConnected)
                .isVerified(entity.getIsVerified())
                .lastCrawlAt(entity.getLastCrawlAt())
                .lastPublishAt(entity.getLastPublishAt())
                .verifiedAt(entity.getVerifiedAt())
                .settings(entity.getSettings())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Convert ExternalSite entity to ListItem DTO.
     */
    public ExternalSiteDto.ListItem toListItem(ExternalSite entity, boolean cmsConnected) {
        if (entity == null) {
            return null;
        }

        return ExternalSiteDto.ListItem.builder()
                .id(entity.getId())
                .name(entity.getName())
                .siteUrl(entity.getSiteUrl())
                .siteType(entity.getSiteType())
                .isActive(entity.getIsActive())
                .cmsConnected(cmsConnected)
                .build();
    }
}
