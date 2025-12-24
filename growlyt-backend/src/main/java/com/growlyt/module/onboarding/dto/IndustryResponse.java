package com.growlyt.module.onboarding.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Industry.
 */
@Data
@Builder
public class IndustryResponse {
    private UUID id;
    private String name;
    private String slug;
    private String icon;
    private String description;
    private UUID parentId;
    private String parentName;
    private List<IndustryResponse> children;
}
