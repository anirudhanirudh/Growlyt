package com.growlyt.module.website.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Page section entity representing content blocks within a page.
 */
@Entity
@Table(name = "page_sections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageSection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private WebsitePage page;

    // ========== Section Info ==========

    @Column(name = "section_type", nullable = false, length = 100)
    private String sectionType;

    @Column
    private String name;

    @Column(name = "section_key", length = 100)
    private String sectionKey;

    // ========== Content ==========

    @Type(JsonType.class)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> content = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = new HashMap<>();

    // ========== Layout ==========

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_visible")
    @Builder.Default
    private Boolean isVisible = true;

    // ========== Responsive Settings ==========

    @Type(JsonType.class)
    @Column(name = "desktop_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> desktopSettings = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "tablet_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> tabletSettings = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "mobile_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> mobileSettings = new HashMap<>();

    // ========== Timestamps ==========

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

    // ========== Helper Methods ==========

    /**
     * Get the page ID.
     */
    public UUID getPageId() {
        return page != null ? page.getId() : null;
    }

    /**
     * Check if the section is visible.
     */
    public boolean isVisible() {
        return Boolean.TRUE.equals(isVisible);
    }

    /**
     * Get a content field value.
     */
    public Object getContentField(String fieldName) {
        return content != null ? content.get(fieldName) : null;
    }

    /**
     * Get the headline from content.
     */
    public String getHeadline() {
        Object headline = getContentField("headline");
        return headline != null ? headline.toString() : null;
    }

    /**
     * Get a setting value.
     */
    public Object getSetting(String settingName) {
        return settings != null ? settings.get(settingName) : null;
    }

    /**
     * Get layout setting.
     */
    public String getLayout() {
        Object layout = getSetting("layout");
        return layout != null ? layout.toString() : null;
    }

    /**
     * Check if this is a hero section.
     */
    public boolean isHeroSection() {
        return "HERO".equals(sectionType);
    }

    /**
     * Check if this is a CTA section.
     */
    public boolean isCtaSection() {
        return sectionType != null && sectionType.startsWith("CTA");
    }

    /**
     * Check if this is a navigation section (header/footer).
     */
    public boolean isNavigationSection() {
        return "HEADER".equals(sectionType) || "FOOTER".equals(sectionType);
    }

    /**
     * Get the display name for this section.
     */
    public String getDisplayName() {
        if (name != null && !name.isBlank()) {
            return name;
        }
        // Fallback to section type with formatting
        return formatSectionType(sectionType);
    }

    /**
     * Format section type for display.
     */
    private String formatSectionType(String type) {
        if (type == null) return "";
        return type.replace("_", " ")
                .toLowerCase()
                .replaceFirst("^(.)", "$1".toUpperCase());
    }

    /**
     * Clone this section with a new ID.
     */
    public PageSection cloneSection() {
        return PageSection.builder()
                .sectionType(this.sectionType)
                .name(this.name)
                .sectionKey(null) // New key will be assigned
                .content(new HashMap<>(this.content))
                .settings(new HashMap<>(this.settings))
                .sortOrder(this.sortOrder)
                .isVisible(this.isVisible)
                .desktopSettings(new HashMap<>(this.desktopSettings))
                .tabletSettings(new HashMap<>(this.tabletSettings))
                .mobileSettings(new HashMap<>(this.mobileSettings))
                .build();
    }
}
