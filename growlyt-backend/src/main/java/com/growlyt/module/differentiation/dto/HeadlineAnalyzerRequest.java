package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for headline analyzer tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeadlineAnalyzerRequest {

    @NotBlank(message = "Headline is required")
    @Size(min = 5, max = 200, message = "Headline must be between 5 and 200 characters")
    private String headline;

    private String email;
}
