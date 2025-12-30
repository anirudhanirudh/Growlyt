package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for triggering a sync.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Trigger sync request")
public class TriggerSyncRequest {

    @Schema(description = "Sync type (full, incremental)")
    @Builder.Default
    private String syncType = "incremental";

    @Schema(description = "Sync direction (inbound, outbound, bidirectional)")
    @Builder.Default
    private String direction = "bidirectional";
}
