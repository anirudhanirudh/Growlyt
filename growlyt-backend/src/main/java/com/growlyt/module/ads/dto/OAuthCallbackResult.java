package com.growlyt.module.ads.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of OAuth callback processing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthCallbackResult {
    private boolean success;
    private String platform;
    private String accountId;
    private String accountName;
    private String connectionId;
    private String error;
}
