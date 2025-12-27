package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompanySizeEstimate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a competitor.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for creating or updating a competitor")
public class CompetitorRequest {

    @NotBlank(message = "Domain is required")
    @Pattern(regexp = "^([a-zA-Z0-9]([a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$",
             message = "Invalid domain format")
    @Schema(description = "Competitor domain (e.g., example.com)", example = "competitor.com")
    private String domain;

    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Schema(description = "Competitor name (optional, auto-fetched if not provided)", example = "Competitor Inc")
    private String name;

    @Size(max = 100, message = "Industry must not exceed 100 characters")
    @Schema(description = "Competitor industry", example = "SaaS")
    private String industry;

    @Schema(description = "Estimated company size")
    private CompanySizeEstimate estimatedSize;

    @Schema(description = "Mark as primary competitor", example = "false")
    @Builder.Default
    private Boolean isPrimary = false;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Schema(description = "Notes about this competitor")
    private String description;

    /**
     * Normalize the domain (lowercase, remove protocol and www).
     */
    public String getNormalizedDomain() {
        if (domain == null) return null;
        return domain.toLowerCase()
                     .replaceAll("^https?://", "")
                     .replaceAll("^www\\.", "")
                     .replaceAll("/$", "");
    }
}
