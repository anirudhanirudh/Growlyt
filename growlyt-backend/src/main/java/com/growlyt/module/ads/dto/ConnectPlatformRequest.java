package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConnectPlatformRequest {
    @NotBlank(message = "Platform is required")
    private String platform;

    private String authorizationCode;
    private String redirectUri;
    private String accountId;
    private String accessToken;
    private String refreshToken;
}
