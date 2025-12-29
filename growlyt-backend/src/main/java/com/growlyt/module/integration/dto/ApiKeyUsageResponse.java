package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for API Key usage statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "API Key usage response")
public class ApiKeyUsageResponse {

    @Schema(description = "API Key ID")
    private UUID apiKeyId;

    @Schema(description = "Total requests in period")
    private Long totalRequests;

    @Schema(description = "Successful requests")
    private Long successfulRequests;

    @Schema(description = "Failed requests")
    private Long failedRequests;

    @Schema(description = "Average response time in ms")
    private Double averageResponseTimeMs;

    @Schema(description = "Error rate percentage")
    private Double errorRate;

    @Schema(description = "Usage by endpoint")
    private List<EndpointUsage> endpointUsage;

    @Schema(description = "Daily usage")
    private List<DailyUsage> dailyUsage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Endpoint usage")
    public static class EndpointUsage {
        @Schema(description = "Endpoint path")
        private String endpoint;

        @Schema(description = "Request count")
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Daily usage")
    public static class DailyUsage {
        @Schema(description = "Date")
        private String date;

        @Schema(description = "Request count")
        private Long count;
    }
}
