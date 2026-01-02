package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for content grader tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentGraderRequest {

    @NotBlank(message = "Content is required")
    @Size(min = 100, message = "Content must be at least 100 characters")
    private String content;

    private String targetKeyword;

    private String email;
}
