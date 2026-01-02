package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Audit log retention settings request")
public class RetentionSettingsRequest {

    @NotNull(message = "Retention days is required")
    @Min(value = 730, message = "Retention period must be at least 730 days (2 years) for compliance")
    @Max(value = 3650, message = "Retention period must be at most 3650 days (10 years)")
    @Schema(description = "Number of days to retain audit logs", example = "730")
    private Integer retentionDays;
}
