package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Business citation entity across directories.
 */
@Entity
@Table(name = "citations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Citation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "gbp_profile_id")
    private UUID gbpProfileId;

    @Column(name = "directory_id")
    private UUID directoryId;

    @Column(name = "directory_name", nullable = false)
    private String directoryName;

    @Column(name = "directory_domain", nullable = false)
    private String directoryDomain;

    @Column(name = "listing_url")
    private String listingUrl;

    @Column(name = "business_name")
    private String businessName;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    @Column(name = "zip")
    private String zip;

    @Column(name = "country")
    private String country;

    @Column(name = "phone")
    private String phone;

    @Column(name = "website")
    private String website;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "categories", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> categories = new ArrayList<>();

    @Column(name = "nap_match_score")
    private Integer napMatchScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "nap_issues", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> napIssues = new ArrayList<>();

    @Column(name = "status")
    @Builder.Default
    private String status = "pending"; // pending, submitted, live, error, not_found, needs_update

    @Column(name = "submission_type")
    private String submissionType; // manual, automated

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "last_check_result")
    private String lastCheckResult;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
