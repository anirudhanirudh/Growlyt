package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.KeywordPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateKeywordRequest {
    private KeywordPriority priority;
    private UUID clusterId;
    private UUID targetArticleId;
    private Boolean isPrimary;
}
