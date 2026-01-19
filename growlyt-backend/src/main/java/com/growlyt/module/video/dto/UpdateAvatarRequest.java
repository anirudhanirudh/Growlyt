package com.growlyt.module.video.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class UpdateAvatarRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    private String style;

    private Map<String, Object> realismConfig;

    private UUID defaultVoiceId;

    private Boolean gesturesEnabled;
    private Boolean backgroundRemoval;

    private String emotionStyle;
    private String gestureIntensity;
    private String eyeContactMode;

    private Boolean isActive;
}
