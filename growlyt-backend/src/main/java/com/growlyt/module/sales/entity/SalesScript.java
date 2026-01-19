package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sales script entity for AI voice calls.
 * Contains opening lines, objection handlers, and closing strategies.
 */
@Entity
@Table(name = "sales_scripts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesScript {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Script Info
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "script_type", nullable = false)
    private String scriptType;

    // Script Content
    @Type(JsonType.class)
    @Column(name = "opening_lines", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> openingLines = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "discovery_questions", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> discoveryQuestions = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "value_propositions", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> valuePropositions = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "objection_handlers", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, List<String>> objectionHandlers = Map.of();

    @Type(JsonType.class)
    @Column(name = "closing_lines", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> closingLines = new ArrayList<>();

    @Column(name = "voicemail_script", columnDefinition = "TEXT")
    private String voicemailScript;

    // Personalization
    @Column(name = "personalization_fields", columnDefinition = "TEXT[]")
    @Type(ListArrayType.class)
    private List<String> personalizationFields;

    @Type(JsonType.class)
    @Column(name = "industry_variants", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> industryVariants = Map.of();

    // Performance
    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;

    @Column(name = "avg_call_duration_seconds")
    private Integer avgCallDurationSeconds;

    @Column(name = "meeting_conversion_rate", precision = 5, scale = 4)
    private BigDecimal meetingConversionRate;

    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public ScriptType getScriptTypeEnum() {
        try {
            return ScriptType.valueOf(scriptType);
        } catch (Exception e) {
            return ScriptType.COLD_CALL;
        }
    }

    public void incrementUseCount() {
        this.useCount = (this.useCount != null ? this.useCount : 0) + 1;
    }

    public String getRandomOpeningLine() {
        if (openingLines == null || openingLines.isEmpty()) {
            return "Hello, how are you today?";
        }
        int index = (int) (Math.random() * openingLines.size());
        Map<String, Object> line = openingLines.get(index);
        return (String) line.getOrDefault("text", "Hello, how are you today?");
    }

    public List<String> getObjectionResponses(String objectionType) {
        if (objectionHandlers == null || !objectionHandlers.containsKey(objectionType)) {
            return List.of("I understand. Let me address that concern.");
        }
        return objectionHandlers.get(objectionType);
    }

    public String getRandomClosingLine() {
        if (closingLines == null || closingLines.isEmpty()) {
            return "Would you be interested in learning more?";
        }
        int index = (int) (Math.random() * closingLines.size());
        return closingLines.get(index);
    }
}
