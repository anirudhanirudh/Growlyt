package com.growlyt.module.seo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class GscOAuthRequest {
    @NotNull(message = "Website ID is required")
    private UUID websiteId;

    @NotBlank(message = "Redirect URI is required")
    private String redirectUri;
}
