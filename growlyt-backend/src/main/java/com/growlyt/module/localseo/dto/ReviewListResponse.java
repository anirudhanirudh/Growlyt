package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Review list response with pagination and summary.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Review list response with pagination and summary")
public class ReviewListResponse {

    @Schema(description = "List of reviews")
    private List<ReviewResponse> items;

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
        private BigDecimal averageRating;
        private Long totalReviews;
        private Long pendingResponses;
        private Map<String, Long> bySentiment;
    }
}
