package com.growlyt.module.website.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Domain configuration entity for custom domain management.
 */
@Entity
@Table(name = "domain_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // ========== Domain Info ==========

    @Column(nullable = false, unique = true)
    private String domain;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "domain_type", columnDefinition = "domain_type", nullable = false)
    private DomainType domainType;

    // ========== DNS ==========

    @Column(name = "dns_configured")
    @Builder.Default
    private Boolean dnsConfigured = false;

    @Type(JsonType.class)
    @Column(name = "dns_records", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, String>> dnsRecords = new ArrayList<>();

    @Column(name = "dns_verified_at")
    private Instant dnsVerifiedAt;

    @Column(name = "dns_check_count")
    @Builder.Default
    private Integer dnsCheckCount = 0;

    @Column(name = "last_dns_check_at")
    private Instant lastDnsCheckAt;

    // ========== SSL ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "ssl_status", columnDefinition = "ssl_status")
    @Builder.Default
    private SslStatus sslStatus = SslStatus.PENDING;

    @Column(name = "ssl_certificate_id")
    private String sslCertificateId;

    @Column(name = "ssl_issued_at")
    private Instant sslIssuedAt;

    @Column(name = "ssl_expires_at")
    private Instant sslExpiresAt;

    @Column(name = "ssl_auto_renew")
    @Builder.Default
    private Boolean sslAutoRenew = true;

    // ========== Status ==========

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "verification_token")
    private String verificationToken;

    // ========== Timestamps ==========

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

    // ========== Helper Methods ==========

    /**
     * Get the website ID.
     */
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }

    /**
     * Check if DNS is verified.
     */
    public boolean isDnsVerified() {
        return Boolean.TRUE.equals(dnsConfigured) && dnsVerifiedAt != null;
    }

    /**
     * Check if SSL is active.
     */
    public boolean isSslActive() {
        return sslStatus == SslStatus.ACTIVE &&
               sslExpiresAt != null &&
               Instant.now().isBefore(sslExpiresAt);
    }

    /**
     * Check if SSL is expiring soon (within 30 days).
     */
    public boolean isSslExpiringSoon() {
        if (sslExpiresAt == null) return false;
        Instant thirtyDaysFromNow = Instant.now().plusSeconds(30 * 24 * 60 * 60);
        return sslExpiresAt.isBefore(thirtyDaysFromNow);
    }

    /**
     * Check if this is a subdomain.
     */
    public boolean isSubdomain() {
        return domainType == DomainType.SUBDOMAIN;
    }

    /**
     * Check if this is a custom domain.
     */
    public boolean isCustomDomain() {
        return domainType == DomainType.CUSTOM;
    }

    /**
     * Check if ready for SSL provisioning.
     */
    public boolean isReadyForSsl() {
        return isDnsVerified() && sslStatus == SslStatus.PENDING;
    }

    /**
     * Get the full URL for this domain.
     */
    public String getFullUrl() {
        return "https://" + domain;
    }

    /**
     * Mark DNS as verified.
     */
    public void verifyDns() {
        this.dnsConfigured = true;
        this.dnsVerifiedAt = Instant.now();
    }

    /**
     * Record a DNS check.
     */
    public void recordDnsCheck() {
        this.dnsCheckCount = (this.dnsCheckCount != null ? this.dnsCheckCount : 0) + 1;
        this.lastDnsCheckAt = Instant.now();
    }

    /**
     * Start SSL provisioning.
     */
    public void startSslProvisioning() {
        this.sslStatus = SslStatus.PROVISIONING;
    }

    /**
     * Complete SSL provisioning.
     */
    public void completeSslProvisioning(String certificateId, Instant expiresAt) {
        this.sslStatus = SslStatus.ACTIVE;
        this.sslCertificateId = certificateId;
        this.sslIssuedAt = Instant.now();
        this.sslExpiresAt = expiresAt;
    }

    /**
     * Mark SSL as failed.
     */
    public void failSslProvisioning() {
        this.sslStatus = SslStatus.FAILED;
    }

    /**
     * Mark SSL as expired.
     */
    public void expireSsl() {
        this.sslStatus = SslStatus.EXPIRED;
    }

    /**
     * Set as primary domain.
     */
    public void makePrimary() {
        this.isPrimary = true;
    }

    /**
     * Unset as primary domain.
     */
    public void removePrimary() {
        this.isPrimary = false;
    }

    /**
     * Generate required DNS records for verification.
     */
    public void generateDnsRecords() {
        List<Map<String, String>> records = new ArrayList<>();

        if (domainType == DomainType.CUSTOM) {
            // CNAME record for www subdomain
            Map<String, String> cnameRecord = new HashMap<>();
            cnameRecord.put("type", "CNAME");
            cnameRecord.put("name", domain.startsWith("www.") ? "www" : "@");
            cnameRecord.put("value", "custom.growlyt.site");
            cnameRecord.put("status", "PENDING");
            records.add(cnameRecord);

            // TXT record for verification
            Map<String, String> txtRecord = new HashMap<>();
            txtRecord.put("type", "TXT");
            txtRecord.put("name", "_growlyt-verification");
            txtRecord.put("value", this.verificationToken != null ? this.verificationToken : UUID.randomUUID().toString());
            txtRecord.put("status", "PENDING");
            records.add(txtRecord);
        }

        this.dnsRecords = records;
    }
}
