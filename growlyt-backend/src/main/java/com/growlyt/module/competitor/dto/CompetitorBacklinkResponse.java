package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompetitorBacklink;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for competitor backlink responses.
 */
@Data
@Builder
public class CompetitorBacklinkResponse {

    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private String sourceUrl;
    private String sourceDomain;
    private String targetUrl;
    private String anchorText;
    private Integer domainRating;
    private Integer pageAuthority;
    private Boolean isDofollow;
    private Boolean isOpportunity;
    private Integer opportunityScore;
    private Boolean weHaveLink;
    private Instant firstSeenAt;
    private Instant lastSeenAt;

    public static CompetitorBacklinkResponse fromEntity(CompetitorBacklink backlink) {
        return CompetitorBacklinkResponse.builder()
                .id(backlink.getId())
                .competitorId(backlink.getCompetitor().getId())
                .competitorName(backlink.getCompetitor().getName())
                .sourceUrl(backlink.getSourceUrl())
                .sourceDomain(backlink.getSourceDomain())
                .targetUrl(backlink.getTargetUrl())
                .anchorText(backlink.getAnchorText())
                .domainRating(backlink.getDomainRating())
                .pageAuthority(backlink.getPageAuthority())
                .isDofollow(backlink.getIsDofollow())
                .isOpportunity(backlink.getIsOpportunity())
                .opportunityScore(backlink.getOpportunityScore())
                .weHaveLink(backlink.getWeHaveLink())
                .firstSeenAt(backlink.getFirstSeenAt())
                .lastSeenAt(backlink.getLastSeenAt())
                .build();
    }
}
