package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateVideoSceneRequest {

    private Integer sceneNumber;

    @NotBlank(message = "Scene type is required")
    private String sceneType;

    private String scriptText;
    private BigDecimal durationSeconds;

    private UUID avatarId;

    private String backgroundType;
    private String backgroundAssetUrl;
    private Map<String, Object> backgroundConfig;

    private UUID voiceId;

    private String backgroundMusicUrl;
    private BigDecimal backgroundMusicVolume;

    private List<Map<String, Object>> textOverlays;
    private List<Map<String, Object>> mediaAssets;

    private String transitionIn;
    private String transitionOut;
    private Integer transitionDurationMs;
}
