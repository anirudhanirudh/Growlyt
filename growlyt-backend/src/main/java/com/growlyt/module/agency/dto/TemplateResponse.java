package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for agency template.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateResponse {

    private UUID id;
    private UUID agencyId;
    private String type;
    private String name;
    private String description;
    private String industry;
    private Map<String, Object> templateData;
    private Boolean isPublic;
    private Integer usageCount;
    private Integer version;
    private CreatedByInfo createdBy;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreatedByInfo {
        private UUID id;
        private String name;
        private String email;
    }
}
