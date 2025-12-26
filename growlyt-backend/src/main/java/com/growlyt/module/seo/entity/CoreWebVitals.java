package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Core Web Vitals measurements entity.
 */
@Entity
@Table(name = "core_web_vitals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoreWebVitals {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id")
    private WebsitePage page;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "device_type", columnDefinition = "device_type")
    @Builder.Default
    private DeviceType deviceType = DeviceType.DESKTOP;

    // Core Metrics
    @Column(name = "lcp_value", precision = 10, scale = 2)
    private BigDecimal lcpValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "lcp_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating lcpRating;

    @Column(name = "fid_value", precision = 10, scale = 2)
    private BigDecimal fidValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "fid_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating fidRating;

    @Column(name = "cls_value", precision = 10, scale = 4)
    private BigDecimal clsValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "cls_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating clsRating;

    @Column(name = "inp_value", precision = 10, scale = 2)
    private BigDecimal inpValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "inp_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating inpRating;

    @Column(name = "ttfb_value", precision = 10, scale = 2)
    private BigDecimal ttfbValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "ttfb_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating ttfbRating;

    // Overall
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "overall_rating", columnDefinition = "web_vitals_rating")
    private WebVitalsRating overallRating;

    @Column(length = 50)
    @Builder.Default
    private String source = "LIGHTHOUSE";

    @Column(name = "measured_at")
    @Builder.Default
    private Instant measuredAt = Instant.now();

    // Thresholds for rating calculation
    private static final BigDecimal LCP_GOOD_THRESHOLD = new BigDecimal("2.5");
    private static final BigDecimal LCP_POOR_THRESHOLD = new BigDecimal("4.0");
    private static final BigDecimal FID_GOOD_THRESHOLD = new BigDecimal("100");
    private static final BigDecimal FID_POOR_THRESHOLD = new BigDecimal("300");
    private static final BigDecimal CLS_GOOD_THRESHOLD = new BigDecimal("0.1");
    private static final BigDecimal CLS_POOR_THRESHOLD = new BigDecimal("0.25");
    private static final BigDecimal INP_GOOD_THRESHOLD = new BigDecimal("200");
    private static final BigDecimal INP_POOR_THRESHOLD = new BigDecimal("500");
    private static final BigDecimal TTFB_GOOD_THRESHOLD = new BigDecimal("800");
    private static final BigDecimal TTFB_POOR_THRESHOLD = new BigDecimal("1800");

    // Business methods

    public void calculateRatings() {
        if (lcpValue != null) {
            lcpRating = calculateRating(lcpValue, LCP_GOOD_THRESHOLD, LCP_POOR_THRESHOLD);
        }
        if (fidValue != null) {
            fidRating = calculateRating(fidValue, FID_GOOD_THRESHOLD, FID_POOR_THRESHOLD);
        }
        if (clsValue != null) {
            clsRating = calculateRating(clsValue, CLS_GOOD_THRESHOLD, CLS_POOR_THRESHOLD);
        }
        if (inpValue != null) {
            inpRating = calculateRating(inpValue, INP_GOOD_THRESHOLD, INP_POOR_THRESHOLD);
        }
        if (ttfbValue != null) {
            ttfbRating = calculateRating(ttfbValue, TTFB_GOOD_THRESHOLD, TTFB_POOR_THRESHOLD);
        }

        calculateOverallRating();
    }

    private WebVitalsRating calculateRating(BigDecimal value, BigDecimal goodThreshold, BigDecimal poorThreshold) {
        if (value.compareTo(goodThreshold) <= 0) {
            return WebVitalsRating.GOOD;
        } else if (value.compareTo(poorThreshold) > 0) {
            return WebVitalsRating.POOR;
        } else {
            return WebVitalsRating.NEEDS_IMPROVEMENT;
        }
    }

    private void calculateOverallRating() {
        // Overall rating is based on the worst of LCP, FID/INP, and CLS
        WebVitalsRating worst = WebVitalsRating.GOOD;

        if (lcpRating == WebVitalsRating.POOR ||
            fidRating == WebVitalsRating.POOR ||
            clsRating == WebVitalsRating.POOR ||
            inpRating == WebVitalsRating.POOR) {
            worst = WebVitalsRating.POOR;
        } else if (lcpRating == WebVitalsRating.NEEDS_IMPROVEMENT ||
                   fidRating == WebVitalsRating.NEEDS_IMPROVEMENT ||
                   clsRating == WebVitalsRating.NEEDS_IMPROVEMENT ||
                   inpRating == WebVitalsRating.NEEDS_IMPROVEMENT) {
            worst = WebVitalsRating.NEEDS_IMPROVEMENT;
        }

        this.overallRating = worst;
    }
}
