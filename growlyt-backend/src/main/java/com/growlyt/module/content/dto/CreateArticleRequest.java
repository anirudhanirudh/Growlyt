package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateArticleRequest {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Slug is required")
    private String slug;

    @NotNull(message = "Content type is required")
    private ContentType contentType;

    private UUID briefId;
    private UUID websiteId;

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
}
