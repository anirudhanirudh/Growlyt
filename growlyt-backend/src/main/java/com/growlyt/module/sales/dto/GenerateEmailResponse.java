package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for AI generated email.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateEmailResponse {
    private String subject;
    private String body;
    private PersonalizationInfo personalization;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalizationInfo {
        private List<String> usedFields;
        private String sentiment;
    }
}
