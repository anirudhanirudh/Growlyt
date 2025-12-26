package com.growlyt.module.content.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordResearchRequest {
    @NotEmpty(message = "At least one seed keyword is required")
    private List<String> seedKeywords;

    private List<String> competitorUrls;
    private String location;
    private String language;
    private Boolean includeQuestions;
    private Boolean includeRelated;
    private Integer maxKeywords;
}
