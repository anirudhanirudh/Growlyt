package com.growlyt.module.differentiation.entity;

import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Free tool usage tracking for lead generation.
 */
@Entity
@Table(name = "free_tool_usage")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreeToolUsage {

    public enum ToolType {
        SEO_AUDIT, CONTENT_GRADER, HEADLINE_ANALYZER, KEYWORD_CHECKER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tool_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ToolType toolType;

    @Column(name = "session_id")
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column
    private String email;

    @Column(name = "input_url", length = 2000)
    private String inputUrl;

    @Column(name = "input_text", columnDefinition = "TEXT")
    private String inputText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "input_data", columnDefinition = "jsonb")
    private Map<String, Object> inputData;

    @Column(name = "output_score")
    private Integer outputScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "output_summary", columnDefinition = "jsonb")
    private Map<String, Object> outputSummary;

    @Column(name = "showed_upgrade_prompt")
    @Builder.Default
    private Boolean showedUpgradePrompt = false;

    @Column(name = "clicked_upgrade")
    @Builder.Default
    private Boolean clickedUpgrade = false;

    @Column(name = "converted_to_trial")
    @Builder.Default
    private Boolean convertedToTrial = false;

    @Column(name = "referrer_url", length = 2000)
    private String referrerUrl;

    @Column(name = "utm_source")
    private String utmSource;

    @Column(name = "utm_medium")
    private String utmMedium;

    @Column(name = "utm_campaign")
    private String utmCampaign;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(length = 100)
    private String country;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
