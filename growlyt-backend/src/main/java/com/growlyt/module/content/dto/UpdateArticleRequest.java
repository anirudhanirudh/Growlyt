package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateArticleRequest {
    private String title;
    private String slug;
    private String content;
    private Map<String, Object> contentJson;
    private String excerpt;

    private UUID targetKeywordId;
    private List<UUID> secondaryKeywordIds;
    private String metaTitle;
    private String metaDescription;

    private String category;
    private List<String> tags;
    private UUID clusterId;

    private UUID featuredImageId;
    private String featuredImageAlt;
    private UUID authorId;

    private String changeSummary; // For version tracking
}
