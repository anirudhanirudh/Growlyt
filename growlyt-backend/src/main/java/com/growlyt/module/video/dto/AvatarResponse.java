package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AvatarResponse {
    private UUID id;
    private String name;
    private String avatarType;
    private String description;

    private String sourcePhotoUrl;
    private Integer sourcePhotoQualityScore;
    private Map<String, Boolean> photoRequirementsMet;

    private String thumbnailUrl;
    private String previewVideoUrl;

    private String gender;
    private String ageRange;
    private String ethnicity;
    private String style;

    private String providerCode;
    private String providerAvatarId;

    private Map<String, Object> realismConfig;

    private UUID defaultVoiceId;
    private String defaultVoiceName;

    private Boolean gesturesEnabled;
    private Boolean backgroundRemoval;

    private String emotionStyle;
    private String gestureIntensity;
    private String eyeContactMode;

    private Boolean isStock;
    private Boolean isActive;
    private String generationStatus;
    private Integer trainingProgress;
    private String errorMessage;
    private Integer useCount;

    private Instant createdAt;
    private Instant updatedAt;
}
