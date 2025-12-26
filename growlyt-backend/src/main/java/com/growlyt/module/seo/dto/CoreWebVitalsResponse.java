package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.DeviceType;
import com.growlyt.module.seo.entity.WebVitalsRating;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class CoreWebVitalsResponse {
    private UUID id;
    private UUID websiteId;
    private UUID pageId;
    private String url;
    private DeviceType deviceType;

    // Metrics
    private BigDecimal lcpValue;
    private WebVitalsRating lcpRating;
    private BigDecimal fidValue;
    private WebVitalsRating fidRating;
    private BigDecimal clsValue;
    private WebVitalsRating clsRating;
    private BigDecimal inpValue;
    private WebVitalsRating inpRating;
    private BigDecimal ttfbValue;
    private WebVitalsRating ttfbRating;

    private WebVitalsRating overallRating;
    private String source;
    private Instant measuredAt;
}
