package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Voice agent configuration for AI sales calls.
 * Represents an AI-powered sales development representative.
 */
@Entity
@Table(name = "voice_agents")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Agent Info
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String persona;

    // Voice Settings
    @Column(name = "voice_provider", nullable = false)
    private String voiceProvider;

    @Column(name = "voice_id", nullable = false)
    private String voiceId;

    @Column(name = "voice_name")
    private String voiceName;

    @Column(name = "voice_gender")
    private String voiceGender;

    @Column(name = "voice_language")
    @Builder.Default
    private String voiceLanguage = "en-US";

    @Column(name = "voice_accent")
    private String voiceAccent;

    // Speech Settings
    @Column(name = "speech_rate", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal speechRate = new BigDecimal("1.0");

    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal pitch = new BigDecimal("1.0");

    @Column
    @Builder.Default
    private String emotion = "PROFESSIONAL";

    // Behavior
    @Column(name = "interruption_sensitivity", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal interruptionSensitivity = new BigDecimal("0.5");

    @Column(name = "response_delay_ms")
    @Builder.Default
    private Integer responseDelayMs = 300;

    @Column(name = "filler_words_enabled")
    @Builder.Default
    private Boolean fillerWordsEnabled = true;

    @Column(name = "backchannel_enabled")
    @Builder.Default
    private Boolean backchannelEnabled = true;

    @Column(name = "natural_fillers_enabled")
    @Builder.Default
    private Boolean naturalFillersEnabled = true;

    @Column(name = "emotion_control_enabled")
    @Builder.Default
    private Boolean emotionControlEnabled = true;

    // Default Script
    @Column(name = "default_script_id")
    private UUID defaultScriptId;

    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "calls_made")
    @Builder.Default
    private Integer callsMade = 0;

    @Column(name = "meetings_booked")
    @Builder.Default
    private Integer meetingsBooked = 0;

    @Column(name = "conversion_rate", precision = 5, scale = 4)
    private BigDecimal conversionRate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public AgentPersona getPersonaEnum() {
        try {
            return AgentPersona.valueOf(persona);
        } catch (Exception e) {
            return AgentPersona.PROFESSIONAL;
        }
    }

    public void incrementCallsMade() {
        this.callsMade = (this.callsMade != null ? this.callsMade : 0) + 1;
        updateConversionRate();
    }

    public void incrementMeetingsBooked() {
        this.meetingsBooked = (this.meetingsBooked != null ? this.meetingsBooked : 0) + 1;
        updateConversionRate();
    }

    private void updateConversionRate() {
        if (callsMade != null && callsMade > 0 && meetingsBooked != null) {
            this.conversionRate = BigDecimal.valueOf(meetingsBooked)
                    .divide(BigDecimal.valueOf(callsMade), 4, java.math.RoundingMode.HALF_UP);
        }
    }

    public boolean isChatterboxVoice() {
        return "CHATTERBOX".equalsIgnoreCase(voiceProvider);
    }

    public boolean isOrpheusVoice() {
        return "ORPHEUS".equalsIgnoreCase(voiceProvider);
    }

    public boolean supportsEmotionControl() {
        return isChatterboxVoice() || isOrpheusVoice();
    }
}
