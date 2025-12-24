package com.growlyt.module.website.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Section type entity - registry of available section types for page building.
 */
@Entity
@Table(name = "section_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SectionType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "type_key", nullable = false, unique = true, length = 100)
    private String typeKey;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 100)
    private String category; // LAYOUT, CONTENT, MARKETING, SOCIAL_PROOF, CONVERSION, NAVIGATION, BLOG, SEO, CUSTOM

    @Column(length = 100)
    private String icon;

    // ========== Schema ==========

    @Type(JsonType.class)
    @Column(name = "content_schema", nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> contentSchema = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "settings_schema", nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settingsSchema = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "default_content", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> defaultContent = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "default_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> defaultSettings = new HashMap<>();

    // ========== Preview ==========

    @Column(name = "preview_image_url", columnDefinition = "TEXT")
    private String previewImageUrl;

    // ========== Availability ==========

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_premium")
    @Builder.Default
    private Boolean isPremium = false;

    @Type(ListArrayType.class)
    @Column(name = "allowed_page_types", columnDefinition = "TEXT[]")
    private List<String> allowedPageTypes; // NULL means all page types

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ========== Helper Methods ==========

    /**
     * Check if active.
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * Check if premium.
     */
    public boolean isPremium() {
        return Boolean.TRUE.equals(isPremium);
    }

    /**
     * Check if allowed for a specific page type.
     */
    public boolean isAllowedForPageType(String pageType) {
        if (allowedPageTypes == null || allowedPageTypes.isEmpty()) {
            return true; // Allowed for all page types
        }
        return allowedPageTypes.contains(pageType);
    }

    /**
     * Check if this is a layout section.
     */
    public boolean isLayoutSection() {
        return "LAYOUT".equals(category);
    }

    /**
     * Check if this is a content section.
     */
    public boolean isContentSection() {
        return "CONTENT".equals(category);
    }

    /**
     * Check if this is a marketing section.
     */
    public boolean isMarketingSection() {
        return "MARKETING".equals(category);
    }

    /**
     * Check if this is a conversion section.
     */
    public boolean isConversionSection() {
        return "CONVERSION".equals(category);
    }

    /**
     * Check if this is a blog section.
     */
    public boolean isBlogSection() {
        return "BLOG".equals(category);
    }

    /**
     * Create a new section with default content from this type.
     */
    public PageSection createDefaultSection() {
        return PageSection.builder()
                .sectionType(this.typeKey)
                .name(this.name)
                .content(this.defaultContent != null ? new HashMap<>(this.defaultContent) : new HashMap<>())
                .settings(this.defaultSettings != null ? new HashMap<>(this.defaultSettings) : new HashMap<>())
                .isVisible(true)
                .build();
    }
}
