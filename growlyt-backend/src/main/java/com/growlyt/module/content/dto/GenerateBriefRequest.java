package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateBriefRequest {
    @NotNull(message = "Target keyword is required")
    private UUID targetKeywordId;

    @NotNull(message = "Content type is required")
    private ContentType contentType;

    private Integer targetWordCount;
    private String targetAudience;
    private Boolean analyzeCompetitors;
    private List<String> competitorUrls;
}
