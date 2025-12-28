package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Location-specific landing page entity for local SEO.
 */
@Entity
@Table(name = "location_pages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationPage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id")
    private UUID websiteId;

    @Column(name = "gbp_profile_id")
    private UUID gbpProfileId;

    @Column(name = "page_type", nullable = false)
    private String pageType; // city, neighborhood, service_area, store

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "slug", nullable = false)
    private String slug;

    @Column(name = "location_name", nullable = false)
    private String locationName;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    @Column(name = "zip")
    private String zip;

    @Column(name = "country")
    private String country;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content_sections", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> contentSections = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "local_schema", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> localSchema = new HashMap<>();

    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description")
    private String metaDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_keywords", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> targetKeywords = new ArrayList<>();

    @Column(name = "hero_image_url")
    private String heroImageUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gallery_images", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> galleryImages = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "testimonials", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> testimonials = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "faqs", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, String>> faqs = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "nearby_locations", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> nearbyLocations = new ArrayList<>();

    @Column(name = "status")
    @Builder.Default
    private String status = "draft"; // draft, published, archived

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "published_url")
    private String publishedUrl;

    @Column(name = "traffic_last_30_days")
    @Builder.Default
    private Integer trafficLast30Days = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rankings", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> rankings = new ArrayList<>();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
