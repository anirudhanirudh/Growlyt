package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for importing leads from CSV.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportLeadsRequest {

    @NotBlank(message = "Source is required")
    private String source;

    @NotNull(message = "Column mapping is required")
    private Map<String, String> mapping;

    private ImportOptions options;

    @NotBlank(message = "File URL is required")
    private String fileUrl;

    private String fileName;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportOptions {
        private boolean validateImmediately;
        private boolean enrichAfterValidation;
        private boolean deduplicateByEmail;
        private boolean skipInvalid;
    }
}
