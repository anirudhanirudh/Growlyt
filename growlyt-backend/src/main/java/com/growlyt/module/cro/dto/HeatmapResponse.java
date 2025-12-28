package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.DeviceType;
import com.growlyt.module.cro.entity.HeatmapType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for heatmap data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Heatmap data response")
public class HeatmapResponse {

    @Schema(description = "Heatmap ID")
    private UUID id;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Page URL")
    private String pageUrl;

    @Schema(description = "Heatmap type")
    private HeatmapType heatmapType;

    @Schema(description = "Device type")
    private DeviceType deviceType;

    @Schema(description = "Date range start")
    private LocalDate startDate;

    @Schema(description = "Date range end")
    private LocalDate endDate;

    @Schema(description = "Data points")
    private List<Map<String, Object>> dataPoints;

    @Schema(description = "Total sessions included")
    private Integer totalSessions;

    @Schema(description = "Viewport width")
    private Integer viewportWidth;

    @Schema(description = "Viewport height")
    private Integer viewportHeight;

    @Schema(description = "Page height")
    private Integer pageHeight;
}
