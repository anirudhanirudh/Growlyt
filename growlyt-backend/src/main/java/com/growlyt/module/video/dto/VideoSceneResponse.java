package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class VideoSceneResponse {
    private UUID id;
    private UUID projectId;

    private Integer sceneNumber;
    private String sceneType;

    private String scriptText;
    private BigDecimal durationSeconds;

    private UUID avatarId;
    private String avatarName;

    private String backgroundType;
    private String backgroundAssetUrl;
    private Map<String, Object> backgroundConfig;

    private UUID voiceId;
    private String voiceName;
    private String audioUrl;

    private String backgroundMusicUrl;
    private BigDecimal backgroundMusicVolume;

    private List<Map<String, Object>> textOverlays;
    private List<Map<String, Object>> mediaAssets;

    private String transitionIn;
    private String transitionOut;
    private Integer transitionDurationMs;

    private Boolean isGenerated;
    private String sceneUrl;
    private String generationStatus;
    private String errorMessage;

    private Instant createdAt;
    private Instant updatedAt;
}
