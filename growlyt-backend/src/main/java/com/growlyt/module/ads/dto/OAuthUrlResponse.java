package com.growlyt.module.ads.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response containing OAuth authorization URL for ad platform connection.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthUrlResponse {
    private String platform;
    private String authUrl;
    private String state;
    private Integer expiresIn; // seconds
}
