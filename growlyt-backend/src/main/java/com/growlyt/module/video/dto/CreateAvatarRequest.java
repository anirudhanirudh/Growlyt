package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class CreateAvatarRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @NotBlank(message = "Avatar type is required")
    private String avatarType;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    private String sourcePhotoUrl;
    private String sourcePhotoKey;

    private String gender;
    private String ageRange;
    private String ethnicity;
    private String style;

    private String providerCode;

    private Map<String, Object> realismConfig;

    private UUID defaultVoiceId;

    private Boolean gesturesEnabled;
    private Boolean backgroundRemoval;

    private String emotionStyle;
    private String gestureIntensity;
    private String eyeContactMode;
}
