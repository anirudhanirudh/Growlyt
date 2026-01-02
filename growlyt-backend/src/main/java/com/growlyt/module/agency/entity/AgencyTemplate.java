package com.growlyt.module.agency.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * AgencyTemplate entity for reusable templates.
 */
@Entity
@Table(name = "agency_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyTemplate {

    public enum TemplateType {
        CONTENT_STRATEGY("content_strategy"),
        WEBSITE_THEME("website_theme"),
        EMAIL_SEQUENCE("email_sequence"),
        REPORT("report"),
        SEO_SETTINGS("seo_settings"),
        LEAD_CAPTURE("lead_capture");

        private final String value;

        TemplateType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static TemplateType fromValue(String value) {
            for (TemplateType type : values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown template type: " + value);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @Column(name = "template_type", nullable = false, length = 50)
    private String templateType;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String industry;

    @Type(JsonType.class)
    @Column(name = "template_data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> templateData;

    @Column(name = "is_public")
    @Builder.Default
    private Boolean isPublic = false;

    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

    @Column
    @Builder.Default
    private Integer version = 1;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Get the template type as an enum.
     */
    public TemplateType getTemplateTypeEnum() {
        return TemplateType.fromValue(templateType);
    }

    /**
     * Set the template type from an enum.
     */
    public void setTemplateTypeEnum(TemplateType type) {
        this.templateType = type.getValue();
    }

    /**
     * Increment usage count.
     */
    public void incrementUsage() {
        this.usageCount++;
    }

    /**
     * Create a new version of the template.
     */
    public void incrementVersion() {
        this.version++;
        this.updatedAt = Instant.now();
    }
}
