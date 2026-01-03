package com.growlyt.module.enterprise.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * User MFA settings entity for multi-factor authentication.
 */
@Entity
@Table(name = "user_mfa_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMfaSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "mfa_enabled")
    @Builder.Default
    private Boolean mfaEnabled = false;

    @Column(name = "mfa_method", length = 30)
    private String mfaMethod;

    @Column(name = "totp_secret", columnDefinition = "text")
    private String totpSecret;

    @Type(JsonType.class)
    @Column(name = "backup_codes", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> backupCodes = List.of();

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "recovery_email")
    private String recoveryEmail;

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
     * Enable MFA with TOTP.
     */
    public void enableTotp(String secret, List<String> codes) {
        this.mfaEnabled = true;
        this.mfaMethod = "totp";
        this.totpSecret = secret;
        this.backupCodes = codes;
        this.lastVerifiedAt = Instant.now();
    }

    /**
     * Enable MFA with SMS.
     */
    public void enableSms(String phone) {
        this.mfaEnabled = true;
        this.mfaMethod = "sms";
        this.phoneNumber = phone;
        this.lastVerifiedAt = Instant.now();
    }

    /**
     * Disable MFA.
     */
    public void disable() {
        this.mfaEnabled = false;
        this.totpSecret = null;
        this.backupCodes = List.of();
    }

    /**
     * Use a backup code.
     */
    public boolean useBackupCode(String code) {
        if (backupCodes.contains(code)) {
            backupCodes = backupCodes.stream()
                    .filter(c -> !c.equals(code))
                    .toList();
            return true;
        }
        return false;
    }

    /**
     * Check if there are backup codes remaining.
     */
    public int getRemainingBackupCodes() {
        return backupCodes != null ? backupCodes.size() : 0;
    }
}
