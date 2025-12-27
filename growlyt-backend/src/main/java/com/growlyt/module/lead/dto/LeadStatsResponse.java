package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lead statistics response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead statistics response")
public class LeadStatsResponse {

    @Schema(description = "Total lead count")
    private long total;

    @Schema(description = "Hot lead count (score >= 80)")
    private long hot;

    @Schema(description = "Warm lead count (score 50-79)")
    private long warm;

    @Schema(description = "Cold lead count (score < 50)")
    private long cold;

    @Schema(description = "New leads this week")
    private long newThisWeek;

    @Schema(description = "Unassigned leads")
    private long unassigned;
}
