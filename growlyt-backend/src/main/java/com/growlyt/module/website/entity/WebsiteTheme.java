package com.growlyt.module.website.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Website theme entity for visual customization.
 */
@Entity
@Table(name = "website_themes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteTheme {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "preview_image_url", columnDefinition = "TEXT")
    private String previewImageUrl;

    @Column(name = "preview_url", columnDefinition = "TEXT")
    private String previewUrl;

    // Classification
    @Column(length = 100)
    private String category;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> industries = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    // Theme Files
    @Column(name = "css_url", columnDefinition = "TEXT")
    private String cssUrl;

    @Column(name = "js_url", columnDefinition = "TEXT")
    private String jsUrl;

    @Column(name = "assets_base_url", columnDefinition = "TEXT")
    private String assetsBaseUrl;

    // Defaults
    @Type(JsonType.class)
    @Column(name = "default_colors", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> defaultColors = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "default_typography", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> defaultTypography = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "default_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> defaultSettings = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "page_templates", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> pageTemplates = new ArrayList<>();

    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_premium")
    @Builder.Default
    private Boolean isPremium = false;

    @Column(name = "premium_price", precision = 10, scale = 2)
    private BigDecimal premiumPrice;

    // Timestamps
    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if the theme is available for use.
     */
    public boolean isAvailable() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * Get the primary color from defaults.
     */
    public String getPrimaryColor() {
        return defaultColors != null ? defaultColors.get("primary") : null;
    }

    /**
     * Get the heading font from typography.
     */
    public String getHeadingFont() {
        if (defaultTypography == null) return null;
        Object font = defaultTypography.get("headingFont");
        return font != null ? font.toString() : null;
    }
}
