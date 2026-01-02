package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.util.UUID;

/**
 * Request DTO for analyzing competitor content.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStealAnalyzeRequest {

    @NotBlank(message = "Source URL is required")
    @URL(message = "Source URL must be a valid URL")
    private String sourceUrl;

    private UUID competitorId;

    private String targetKeyword;
}
