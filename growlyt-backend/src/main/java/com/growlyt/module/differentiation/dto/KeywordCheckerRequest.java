package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for keyword checker tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCheckerRequest {

    @NotBlank(message = "Keyword is required")
    @Size(min = 2, max = 100, message = "Keyword must be between 2 and 100 characters")
    private String keyword;

    private String email;
}
