package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Video asset library for storing reusable media.
 */
@Entity
@Table(name = "video_assets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(name = "asset_type", nullable = false)
    private String assetType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "file_url", nullable = false, columnDefinition = "TEXT")
    private String fileUrl;

    @Column(name = "file_key", columnDefinition = "TEXT")
    private String fileKey;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "duration_seconds", precision = 10, scale = 2)
    private BigDecimal durationSeconds;

    @Column
    private String dimensions;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    private List<String> tags;

    @Column(name = "is_stock")
    @Builder.Default
    private Boolean isStock = false;

    @Column
    private String source;

    @Column(name = "license_type")
    private String licenseType;

    @Column(columnDefinition = "TEXT")
    private String attribution;

    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public void incrementUseCount() {
        this.useCount = (useCount != null ? useCount : 0) + 1;
    }

    public AssetType getAssetTypeEnum() {
        try {
            return AssetType.valueOf(assetType);
        } catch (Exception e) {
            return AssetType.IMAGE;
        }
    }

    /**
     * Types of video assets.
     */
    public enum AssetType {
        VIDEO,
        IMAGE,
        AUDIO,
        MUSIC,
        LOGO,
        BACKGROUND
    }
}
