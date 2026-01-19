package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Response DTO for lead import operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportLeadsResponse {
    private UUID importId;
    private String status;
    private Integer totalRows;
    private Integer processed;
    private Integer valid;
    private Integer invalid;
    private Integer duplicates;
    private Long estimatedTimeSeconds;
}
