package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompetitorContent;
import com.growlyt.module.competitor.entity.CompetitorContentType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for competitor content responses.
 */
@Data
@Builder
public class CompetitorContentResponse {

    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private String url;
    private String title;
    private String metaDescription;
    private CompetitorContentType contentType;
    private Integer wordCount;
    private Integer estimatedTraffic;
    private String topKeyword;
    private Integer keywordCount;
    private Integer backlinkCount;
    private Instant publishedAt;
    private Instant discoveredAt;
    private Instant lastCheckedAt;

    public static CompetitorContentResponse fromEntity(CompetitorContent content) {
        return CompetitorContentResponse.builder()
                .id(content.getId())
                .competitorId(content.getCompetitor().getId())
                .competitorName(content.getCompetitor().getName())
                .url(content.getUrl())
                .title(content.getTitle())
                .metaDescription(content.getMetaDescription())
                .contentType(content.getContentType())
                .wordCount(content.getWordCount())
                .estimatedTraffic(content.getEstimatedTraffic())
                .topKeyword(content.getTopKeyword())
                .keywordCount(content.getKeywordCount())
                .backlinkCount(content.getBacklinkCount())
                .publishedAt(content.getPublishedAt())
                .discoveredAt(content.getDiscoveredAt())
                .lastCheckedAt(content.getLastCheckedAt())
                .build();
    }
}
