package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for attribution event.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttributionEventResponse {

    private UUID id;
    private UUID contentRoiId;
    private UUID articleId;
    private String articleTitle;
    private String eventType;
    private UUID leadId;
    private String leadEmail;
    private String sessionId;
    private String attributionModel;
    private BigDecimal attributionWeight;
    private BigDecimal attributedValue;
    private Map<String, Object> eventData;
    private Instant createdAt;
}
