package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Security settings update request")
public class SecuritySettingsRequest {

    @Schema(description = "Require MFA for all users")
    private Boolean mfaRequired;

    @Schema(description = "Allowed MFA methods")
    private List<String> mfaMethods;

    @Min(value = 6, message = "Minimum password length must be at least 6")
    @Max(value = 128, message = "Minimum password length must be at most 128")
    @Schema(description = "Minimum password length")
    private Integer passwordMinLength;

    @Schema(description = "Require uppercase letter in password")
    private Boolean passwordRequireUppercase;

    @Schema(description = "Require lowercase letter in password")
    private Boolean passwordRequireLowercase;

    @Schema(description = "Require number in password")
    private Boolean passwordRequireNumber;

    @Schema(description = "Require special character in password")
    private Boolean passwordRequireSpecial;

    @Min(value = 0, message = "Password expiry days must be non-negative")
    @Max(value = 365, message = "Password expiry days must be at most 365")
    @Schema(description = "Password expiry days (0 = never)")
    private Integer passwordExpiryDays;

    @Min(value = 15, message = "Session timeout must be at least 15 minutes")
    @Max(value = 10080, message = "Session timeout must be at most 7 days")
    @Schema(description = "Session timeout in minutes")
    private Integer sessionTimeoutMinutes;

    @Min(value = 1, message = "Max concurrent sessions must be at least 1")
    @Max(value = 20, message = "Max concurrent sessions must be at most 20")
    @Schema(description = "Maximum concurrent sessions per user")
    private Integer maxConcurrentSessions;

    @Schema(description = "Enable IP whitelist")
    private Boolean ipWhitelistEnabled;

    @Schema(description = "IP whitelist")
    private List<String> ipWhitelist;

    @Min(value = 1, message = "Login attempt limit must be at least 1")
    @Max(value = 20, message = "Login attempt limit must be at most 20")
    @Schema(description = "Maximum login attempts before lockout")
    private Integer loginAttemptLimit;

    @Min(value = 1, message = "Login lockout must be at least 1 minute")
    @Max(value = 1440, message = "Login lockout must be at most 24 hours")
    @Schema(description = "Login lockout duration in minutes")
    private Integer loginLockoutMinutes;
}
