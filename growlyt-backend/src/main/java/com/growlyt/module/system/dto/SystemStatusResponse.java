package com.growlyt.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Response DTO for system status endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "System status information")
public class SystemStatusResponse {

    @Schema(description = "Overall system status", example = "UP")
    private String status;

    @Schema(description = "Application version", example = "1.0.0")
    private String version;

    @Schema(description = "Application environment", example = "development")
    private String environment;

    @Schema(description = "Application start time")
    private Instant startedAt;

    @Schema(description = "Uptime in seconds", example = "86400")
    private long uptimeSeconds;

    @Schema(description = "Status of individual components")
    private Map<String, ComponentStatus> components;

    @Schema(description = "System metrics")
    private SystemMetrics metrics;

    /**
     * Status of an individual component.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Component status information")
    public static class ComponentStatus {

        @Schema(description = "Component name", example = "PostgreSQL")
        private String name;

        @Schema(description = "Component status", example = "UP")
        private String status;

        @Schema(description = "Additional details", example = "Connected to growlyt database")
        private String details;

        @Schema(description = "Last health check time")
        private Instant lastChecked;
    }

    /**
     * System metrics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "System performance metrics")
    public static class SystemMetrics {

        @Schema(description = "JVM heap memory used (MB)", example = "256")
        private long heapMemoryUsedMb;

        @Schema(description = "JVM heap memory max (MB)", example = "1024")
        private long heapMemoryMaxMb;

        @Schema(description = "Memory usage percentage", example = "62.3")
        private double memoryUsagePercent;

        @Schema(description = "Available processors", example = "8")
        private int availableProcessors;

        @Schema(description = "System load average", example = "1.5")
        private double systemLoadAverage;

        @Schema(description = "Active thread count", example = "25")
        private int activeThreads;

        @Schema(description = "Database connection pool active", example = "5")
        private int dbConnectionsActive;

        @Schema(description = "Database connection pool idle", example = "5")
        private int dbConnectionsIdle;
    }
}
