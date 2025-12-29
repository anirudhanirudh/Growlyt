package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for starting an import job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Start import request")
public class StartImportRequest {

    @NotBlank(message = "Import type is required")
    @Schema(description = "Import type (leads, content, keywords)", required = true)
    private String importType;

    @Schema(description = "Field mapping from source to target")
    private Map<String, String> fieldMapping;

    @Schema(description = "Import options")
    private ImportOptions options;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Import options")
    public static class ImportOptions {
        @Schema(description = "Skip duplicate records")
        @Builder.Default
        private Boolean skipDuplicates = true;

        @Schema(description = "Update existing records")
        @Builder.Default
        private Boolean updateExisting = false;

        @Schema(description = "Field to use for duplicate detection")
        private String duplicateField;
    }
}
