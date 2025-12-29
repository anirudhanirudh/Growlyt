package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.AttributionModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for revenue attribution data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Revenue attribution response")
public class RevenueAttributionResponse {

    @Schema(description = "Attribution ID")
    private UUID id;

    @Schema(description = "Lead ID")
    private UUID leadId;

    @Schema(description = "Lead name")
    private String leadName;

    @Schema(description = "Deal ID (from CRM)")
    private String dealId;

    @Schema(description = "Deal value")
    private BigDecimal dealValue;

    @Schema(description = "Deal closed at")
    private Instant dealClosedAt;

    @Schema(description = "Attribution model used")
    private AttributionModel attributionModel;

    @Schema(description = "Content touchpoints")
    private List<TouchpointData> touchpoints;

    @Schema(description = "First touch content")
    private ContentAttributionItem firstTouchContent;

    @Schema(description = "Last touch content")
    private ContentAttributionItem lastTouchContent;

    @Schema(description = "All attributed content")
    private List<ContentAttributionItem> attributedContent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TouchpointData {
        private String type;
        private UUID entityId;
        private String entityTitle;
        private Instant timestamp;
        private BigDecimal weight;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentAttributionItem {
        private UUID articleId;
        private String articleTitle;
        private String articleUrl;
        private BigDecimal weight;
        private BigDecimal attributedRevenue;
    }
}
