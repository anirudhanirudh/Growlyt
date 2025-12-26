package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.content.entity.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentBriefResponse {
    private UUID id;
    private String title;
    private ContentType contentType;
    private Integer targetWordCount;
    private String targetAudience;
    private String status;

    private KeywordSummary targetKeyword;
    private List<KeywordSummary> secondaryKeywords;

    private ContentBrief.BriefOutline outline;
    private List<String> keyPoints;
    private List<String> questionsToAnswer;

    private List<String> titleSuggestions;
    private String metaDescriptionSuggestion;
    private List<ContentBrief.InternalLinkSuggestion> internalLinksSuggested;
    private List<ContentBrief.ExternalSource> externalSources;
    private List<ContentBrief.CompetitorContent> competitorContent;
    private List<String> contentGaps;
    private Map<String, Object> aiRecommendations;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordSummary {
        private UUID id;
        private String keyword;
        private Integer searchVolume;
    }
}
