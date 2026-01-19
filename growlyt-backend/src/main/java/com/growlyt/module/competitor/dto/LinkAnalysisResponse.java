package com.growlyt.module.competitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for internal link analysis results.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkAnalysisResponse {

    private UUID competitorId;
    private String competitorName;

    // Summary stats
    private int totalPages;
    private int totalInternalLinks;
    private double avgInternalLinksPerPage;
    private int hubPageCount;
    private int orphanPageCount;

    // Hub pages (high in-links + out-links)
    private List<HubPageInfo> hubPages;

    // Orphan pages (no in-links)
    private List<OrphanPageInfo> orphanPages;

    // Authority distribution
    private AuthorityDistribution authorityDistribution;

    private Instant analyzedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HubPageInfo {
        private UUID contentId;
        private String title;
        private String url;
        private int inLinkCount;
        private int outLinkCount;
        private double authorityScore;
        private double hubScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrphanPageInfo {
        private UUID contentId;
        private String title;
        private String url;
        private int wordCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorityDistribution {
        private int highAuthority;   // score >= 0.7
        private int mediumAuthority; // score >= 0.3
        private int lowAuthority;    // score < 0.3
    }
}
