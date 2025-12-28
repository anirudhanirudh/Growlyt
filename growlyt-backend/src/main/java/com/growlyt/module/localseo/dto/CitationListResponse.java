package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Citation list response with pagination and summary.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Citation list response with summary")
public class CitationListResponse {

    @Schema(description = "List of citations")
    private List<CitationResponse> items;

    @Schema(description = "Pagination info")
    private Pagination pagination;

    @Schema(description = "Summary statistics")
    private Summary summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pagination {
        private Integer page;
        private Integer size;
        private Long total;
        private Integer totalPages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Integer napScore;
        private Long totalCitations;
        private Long liveCitations;
        private Long consistentCitations;
        private Long inconsistentCitations;
        private Map<String, Long> byStatus;
    }
}
