package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for industry template.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryTemplateResponse {

    private UUID id;
    private UUID industryId;
    private String industryName;
    private String name;
    private String description;
    private String templateType;
    private String titleTemplate;
    private Map<String, Object> outlineTemplate;
    private String contentTemplate;
    private String metaTitleTemplate;
    private String metaDescriptionTemplate;
    private List<Map<String, Object>> variables;
    private String targetKeywordPattern;
    private Integer suggestedWordCount;
    private Integer suggestedHeadings;
    private Integer usageCount;
    private BigDecimal avgSeoScore;
    private Integer avgTrafficGenerated;
    private Boolean isFeatured;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
