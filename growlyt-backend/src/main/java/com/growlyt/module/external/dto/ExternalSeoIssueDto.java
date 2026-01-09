package com.growlyt.module.external.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTOs for External SEO Issue API operations.
 */
public class ExternalSeoIssueDto {

    /**
     * Issue response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "SEO issue response")
    public static class Response {

        @Schema(description = "Issue ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Audit ID")
        private UUID auditId;

        @Schema(description = "Page ID")
        private UUID pageId;

        @Schema(description = "Issue type")
        private String issueType;

        @Schema(description = "Category")
        private String category;

        @Schema(description = "Severity")
        private String severity;

        @Schema(description = "Title")
        private String title;

        @Schema(description = "Description")
        private String description;

        @Schema(description = "Affected URL")
        private String affectedUrl;

        @Schema(description = "Affected element")
        private String affectedElement;

        @Schema(description = "Recommendation")
        private String recommendation;

        @Schema(description = "Fix effort")
        private String fixEffort;

        @Schema(description = "Fix impact")
        private String fixImpact;

        @Schema(description = "Status")
        private String status;

        @Schema(description = "Notes")
        private String notes;

        @Schema(description = "Occurrences")
        private Integer occurrences;

        @Schema(description = "First detected at")
        private Instant firstDetectedAt;

        @Schema(description = "Last detected at")
        private Instant lastDetectedAt;

        @Schema(description = "Acknowledged at")
        private Instant acknowledgedAt;

        @Schema(description = "Created at")
        private Instant createdAt;
    }

    /**
     * Request to update issue status.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update issue request")
    public static class UpdateRequest {

        @NotBlank(message = "Status is required")
        @Schema(description = "New status", example = "ACKNOWLEDGED")
        private String status; // OPEN, ACKNOWLEDGED, IN_PROGRESS, FIXED, WONT_FIX

        @Schema(description = "Notes")
        private String notes;
    }

    /**
     * Issue list item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Issue list item")
    public static class ListItem {

        @Schema(description = "Issue ID")
        private UUID id;

        @Schema(description = "Issue type")
        private String issueType;

        @Schema(description = "Category")
        private String category;

        @Schema(description = "Severity")
        private String severity;

        @Schema(description = "Title")
        private String title;

        @Schema(description = "Affected URL")
        private String affectedUrl;

        @Schema(description = "Status")
        private String status;

        @Schema(description = "Occurrences")
        private Integer occurrences;

        @Schema(description = "First detected")
        private Instant firstDetectedAt;
    }

    /**
     * Issue filter parameters.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Issue filter parameters")
    public static class FilterParams {

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Severity filter")
        private String severity;

        @Schema(description = "Category filter")
        private String category;

        @Schema(description = "Status filter")
        private String status;

        @Schema(description = "Issue type filter")
        private String issueType;
    }

    /**
     * Issue counts by category.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Issue counts")
    public static class IssueCountsResponse {

        @Schema(description = "Counts by severity")
        private SeverityCounts bySeverity;

        @Schema(description = "Counts by category")
        private CategoryCounts byCategory;

        @Schema(description = "Counts by status")
        private StatusCounts byStatus;

        @Schema(description = "Total issues")
        private Integer total;
    }

    /**
     * Severity counts.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Counts by severity")
    public static class SeverityCounts {

        @Schema(description = "Critical issues")
        private Integer critical;

        @Schema(description = "High issues")
        private Integer high;

        @Schema(description = "Medium issues")
        private Integer medium;

        @Schema(description = "Low issues")
        private Integer low;
    }

    /**
     * Category counts.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Counts by category")
    public static class CategoryCounts {

        @Schema(description = "Technical issues")
        private Integer technical;

        @Schema(description = "Content issues")
        private Integer content;

        @Schema(description = "Performance issues")
        private Integer performance;

        @Schema(description = "Mobile issues")
        private Integer mobile;

        @Schema(description = "Security issues")
        private Integer security;

        @Schema(description = "Accessibility issues")
        private Integer accessibility;
    }

    /**
     * Status counts.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Counts by status")
    public static class StatusCounts {

        @Schema(description = "Open issues")
        private Integer open;

        @Schema(description = "Acknowledged issues")
        private Integer acknowledged;

        @Schema(description = "In progress issues")
        private Integer inProgress;

        @Schema(description = "Fixed issues")
        private Integer fixed;

        @Schema(description = "Won't fix issues")
        private Integer wontFix;
    }

    /**
     * Issue type definition.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Issue type definition")
    public static class IssueTypeDefinition {

        @Schema(description = "Issue type code")
        private String code;

        @Schema(description = "Display name")
        private String name;

        @Schema(description = "Category")
        private String category;

        @Schema(description = "Default severity")
        private String defaultSeverity;

        @Schema(description = "Description")
        private String description;

        @Schema(description = "Default recommendation")
        private String recommendation;
    }

    /**
     * List of issue types.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Issue types response")
    public static class IssueTypesResponse {

        @Schema(description = "Issue types")
        private List<IssueTypeDefinition> issueTypes;
    }
}
