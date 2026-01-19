package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;

/**
 * Request to connect a social platform for video publishing.
 */
@Data
public class ConnectPlatformRequest {

    @NotBlank(message = "Platform is required")
    private String platform;

    @NotBlank(message = "Access token is required")
    private String accessToken;

    private String refreshToken;

    private Instant tokenExpiresAt;

    private String channelId;

    private String channelName;

    private String channelUrl;

    private String profileImageUrl;
}
