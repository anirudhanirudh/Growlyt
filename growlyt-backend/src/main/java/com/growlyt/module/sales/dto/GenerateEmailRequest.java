package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for AI email generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateEmailRequest {

    @NotNull(message = "Lead ID is required")
    private UUID leadId;

    @NotNull(message = "Context is required")
    private EmailContext context;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailContext {
        private String purpose;
        private String previousInteraction;
        private String tone;
    }
}
