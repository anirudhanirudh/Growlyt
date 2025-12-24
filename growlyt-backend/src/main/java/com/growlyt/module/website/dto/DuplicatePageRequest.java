package com.growlyt.module.website.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for duplicating a page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicatePageRequest {

    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @Size(max = 255, message = "Slug must be at most 255 characters")
    @Pattern(regexp = "^[a-z0-9-/]+$|^/$", message = "Slug must contain only lowercase letters, numbers, hyphens, and slashes")
    private String slug;

    // If true, include child pages in duplication
    @Builder.Default
    private Boolean includeChildren = false;
}
