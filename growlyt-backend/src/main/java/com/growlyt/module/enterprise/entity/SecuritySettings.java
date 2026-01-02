package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Security settings entity for organization-level security configuration.
 */
@Entity
@Table(name = "security_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecuritySettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    @Column(name = "mfa_required")
    @Builder.Default
    private Boolean mfaRequired = false;

    @Type(JsonType.class)
    @Column(name = "mfa_methods", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> mfaMethods = List.of("totp", "sms");

    @Column(name = "password_min_length")
    @Builder.Default
    private Integer passwordMinLength = 8;

    @Column(name = "password_require_uppercase")
    @Builder.Default
    private Boolean passwordRequireUppercase = true;

    @Column(name = "password_require_lowercase")
    @Builder.Default
    private Boolean passwordRequireLowercase = true;

    @Column(name = "password_require_number")
    @Builder.Default
    private Boolean passwordRequireNumber = true;

    @Column(name = "password_require_special")
    @Builder.Default
    private Boolean passwordRequireSpecial = false;

    @Column(name = "password_expiry_days")
    private Integer passwordExpiryDays;

    @Column(name = "session_timeout_minutes")
    @Builder.Default
    private Integer sessionTimeoutMinutes = 480;

    @Column(name = "max_concurrent_sessions")
    @Builder.Default
    private Integer maxConcurrentSessions = 5;

    @Column(name = "ip_whitelist_enabled")
    @Builder.Default
    private Boolean ipWhitelistEnabled = false;

    @Type(JsonType.class)
    @Column(name = "ip_whitelist", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> ipWhitelist = List.of();

    @Column(name = "api_ip_whitelist_enabled")
    @Builder.Default
    private Boolean apiIpWhitelistEnabled = false;

    @Type(JsonType.class)
    @Column(name = "api_ip_whitelist", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> apiIpWhitelist = List.of();

    @Column(name = "login_attempt_limit")
    @Builder.Default
    private Integer loginAttemptLimit = 5;

    @Column(name = "login_lockout_minutes")
    @Builder.Default
    private Integer loginLockoutMinutes = 30;

    @Column(name = "require_email_verification")
    @Builder.Default
    private Boolean requireEmailVerification = true;

    @Type(JsonType.class)
    @Column(name = "allowed_auth_methods", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> allowedAuthMethods = List.of("password", "sso", "magic_link");

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Validate password against policy.
     */
    public boolean isPasswordValid(String password) {
        if (password == null || password.length() < passwordMinLength) {
            return false;
        }
        if (passwordRequireUppercase && !password.matches(".*[A-Z].*")) {
            return false;
        }
        if (passwordRequireLowercase && !password.matches(".*[a-z].*")) {
            return false;
        }
        if (passwordRequireNumber && !password.matches(".*[0-9].*")) {
            return false;
        }
        if (passwordRequireSpecial && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            return false;
        }
        return true;
    }

    /**
     * Get password requirements as a list of strings.
     */
    public List<String> getPasswordRequirements() {
        List<String> requirements = new java.util.ArrayList<>();
        requirements.add("At least " + passwordMinLength + " characters");
        if (passwordRequireUppercase) {
            requirements.add("At least one uppercase letter");
        }
        if (passwordRequireLowercase) {
            requirements.add("At least one lowercase letter");
        }
        if (passwordRequireNumber) {
            requirements.add("At least one number");
        }
        if (passwordRequireSpecial) {
            requirements.add("At least one special character");
        }
        return requirements;
    }

    /**
     * Check if IP is whitelisted.
     */
    public boolean isIpWhitelisted(String ip) {
        if (!ipWhitelistEnabled || ipWhitelist.isEmpty()) {
            return true;
        }
        return ipWhitelist.stream().anyMatch(range -> matchesIpRange(ip, range));
    }

    /**
     * Check if API IP is whitelisted.
     */
    public boolean isApiIpWhitelisted(String ip) {
        if (!apiIpWhitelistEnabled || apiIpWhitelist.isEmpty()) {
            return true;
        }
        return apiIpWhitelist.stream().anyMatch(range -> matchesIpRange(ip, range));
    }

    private boolean matchesIpRange(String ip, String range) {
        if (range.contains("/")) {
            // CIDR notation - simplified check
            String baseIp = range.substring(0, range.indexOf("/"));
            return ip.startsWith(baseIp.substring(0, baseIp.lastIndexOf(".")));
        }
        return ip.equals(range);
    }
}
