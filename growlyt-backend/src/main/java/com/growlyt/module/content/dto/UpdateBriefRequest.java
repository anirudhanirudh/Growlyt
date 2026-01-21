package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.content.entity.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for updating a content brief.
 * All fields are optional - only provided fields will be updated.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBriefRequest {
    private String title;
    private UUID targetKeywordId;
    private List<UUID> secondaryKeywordIds;
    private ContentType contentType;
    private Integer targetWordCount;
    private String targetAudience;
    private ContentBrief.BriefOutline outline;
    private List<String> keyPoints;
    private List<String> questionsToAnswer;
    private String status;
}
