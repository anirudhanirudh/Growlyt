package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.content.entity.ContentType;
import jakarta.validation.constraints.NotBlank;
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
public class CreateBriefRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private UUID targetKeywordId;
    private List<UUID> secondaryKeywordIds;

    @NotNull(message = "Content type is required")
    private ContentType contentType;

    private Integer targetWordCount;
    private String targetAudience;
    private ContentBrief.BriefOutline outline;
    private List<String> keyPoints;
    private List<String> questionsToAnswer;
}
