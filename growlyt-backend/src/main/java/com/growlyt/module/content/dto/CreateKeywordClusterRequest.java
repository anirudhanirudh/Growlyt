package com.growlyt.module.content.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CreateKeywordClusterRequest {
    @NotBlank(message = "Cluster name is required")
    private String name;

    private String description;
    private UUID pillarKeywordId;
    private List<UUID> keywordIds;
}
