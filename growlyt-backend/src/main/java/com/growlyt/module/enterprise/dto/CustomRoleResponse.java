package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Custom role response")
public class CustomRoleResponse {

    private UUID id;
    private String name;
    private String description;
    private String baseRole;
    private List<String> permissions;
    private Map<String, Boolean> permissionMap;
    private int permissionCount;
    private int memberCount;
    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdByName;
}
