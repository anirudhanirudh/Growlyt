package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Security settings response")
public class SecuritySettingsResponse {

    // MFA Settings
    private boolean mfaRequired;
    private List<String> mfaMethods;

    // Password Policy
    private int passwordMinLength;
    private boolean passwordRequireUppercase;
    private boolean passwordRequireLowercase;
    private boolean passwordRequireNumber;
    private boolean passwordRequireSpecial;
    private Integer passwordExpiryDays;
    private List<String> passwordRequirements;

    // Session Settings
    private int sessionTimeoutMinutes;
    private int maxConcurrentSessions;

    // IP Whitelist
    private boolean ipWhitelistEnabled;
    private List<String> ipWhitelist;
    private boolean apiIpWhitelistEnabled;
    private List<String> apiIpWhitelist;

    // Login Security
    private int loginAttemptLimit;
    private int loginLockoutMinutes;
    private boolean requireEmailVerification;
    private List<String> allowedAuthMethods;

    private Instant updatedAt;
    private List<String> warnings;
    private String message;
}
