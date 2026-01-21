package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for executing content steal.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStealExecuteRequest {

    @NotNull(message = "Job ID is required")
    private UUID jobId;

    // Optional - website to publish the generated content to
    private UUID websiteId;

    private String improvementStrategy;

    private Integer targetWordCount;

    private List<String> additionalSections;

    private Boolean includeStatistics;

    private Boolean includeExamples;

    private Boolean updateYearReferences;

    private Boolean generateArticle;

    private Boolean generateBriefOnly;
}
