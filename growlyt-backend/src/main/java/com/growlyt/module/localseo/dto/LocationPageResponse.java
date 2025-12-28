package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Location page response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Location page details")
public class LocationPageResponse {

    @Schema(description = "Page ID")
    private UUID id;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "GBP Profile ID")
    private UUID gbpProfileId;

    @Schema(description = "Page type: city, neighborhood, service_area, store")
    private String pageType;

    @Schema(description = "Page title")
    private String title;

    @Schema(description = "URL slug")
    private String slug;

    @Schema(description = "Location name")
    private String locationName;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State")
    private String state;

    @Schema(description = "ZIP code")
    private String zip;

    @Schema(description = "Country")
    private String country;

    @Schema(description = "Latitude")
    private BigDecimal latitude;

    @Schema(description = "Longitude")
    private BigDecimal longitude;

    @Schema(description = "Content sections")
    private List<Map<String, Object>> contentSections;

    @Schema(description = "LocalBusiness schema")
    private Map<String, Object> localSchema;

    @Schema(description = "Meta title")
    private String metaTitle;

    @Schema(description = "Meta description")
    private String metaDescription;

    @Schema(description = "Target keywords")
    private List<String> targetKeywords;

    @Schema(description = "Hero image URL")
    private String heroImageUrl;

    @Schema(description = "Gallery images")
    private List<String> galleryImages;

    @Schema(description = "Testimonials")
    private List<Testimonial> testimonials;

    @Schema(description = "FAQs")
    private List<Faq> faqs;

    @Schema(description = "Nearby locations")
    private List<NearbyLocation> nearbyLocations;

    @Schema(description = "Page status: draft, published, archived")
    private String status;

    @Schema(description = "Published timestamp")
    private Instant publishedAt;

    @Schema(description = "Published URL")
    private String publishedUrl;

    @Schema(description = "Traffic in last 30 days")
    private Integer trafficLast30Days;

    @Schema(description = "Keyword rankings")
    private List<KeywordRanking> rankings;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Testimonial {
        private String author;
        private String text;
        private Integer rating;
        private String source;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Faq {
        private String question;
        private String answer;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NearbyLocation {
        private UUID pageId;
        private String name;
        private String slug;
        private Double distance;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordRanking {
        private String keyword;
        private Integer position;
        private Integer change;
    }
}
