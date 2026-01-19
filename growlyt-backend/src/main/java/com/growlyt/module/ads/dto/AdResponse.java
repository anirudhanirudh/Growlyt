package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class AdResponse {
    private UUID id;
    private UUID adSetId;
    private String adSetName;
    private String platformAdId;
    private String name;
    private String adFormat;
    private String adFormatDisplayName;

    // Creative
    private UUID creativeId;
    private String creativeName;
    private String creativeType;
    private String imageUrl;
    private String videoUrl;
    private String thumbnailUrl;

    // Content
    private List<String> headlines;
    private List<String> descriptions;

    // URLs
    private String finalUrl;
    private String displayUrl;
    private String trackingUrl;

    // CTA
    private String ctaType;

    // Status
    private String status;
    private String statusDisplayName;
    private String approvalStatus;
    private String rejectionReason;

    // Performance
    private Long impressions;
    private Long clicks;
    private BigDecimal spend;
    private BigDecimal conversions;
    private BigDecimal ctr;
    private BigDecimal cpc;
    private BigDecimal cpa;
    private BigDecimal roas;

    private Instant createdAt;
    private Instant updatedAt;
}
