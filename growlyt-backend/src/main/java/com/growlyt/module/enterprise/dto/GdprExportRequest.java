package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "GDPR data export request")
public class GdprExportRequest {

    @NotBlank(message = "Subject email is required")
    @Email(message = "Valid email is required")
    @Schema(description = "Data subject's email address")
    private String subjectEmail;

    @Schema(description = "Data subject's name")
    private String subjectName;

    @Schema(description = "Include all related data")
    @Builder.Default
    private boolean includeAllData = true;

    @Schema(description = "Additional notes")
    private String notes;
}
