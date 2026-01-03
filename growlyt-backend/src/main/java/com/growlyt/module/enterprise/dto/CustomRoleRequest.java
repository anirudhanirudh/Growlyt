package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create/update a custom role")
public class CustomRoleRequest {

    @NotBlank(message = "Role name is required")
    @Size(max = 100, message = "Role name must be at most 100 characters")
    @Schema(description = "Role name", example = "Content Manager")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters")
    @Schema(description = "Role description")
    private String description;

    @Schema(description = "Base role to inherit from", example = "EDITOR")
    private String baseRole;

    @Schema(description = "Permission settings (permission code -> granted)")
    private Map<String, Boolean> permissions;
}
