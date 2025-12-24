package com.growlyt.module.website.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Media asset entity for uploaded files (images, videos, documents).
 */
@Entity
@Table(name = "media_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id")
    private Website website;

    // ========== File Info ==========

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "original_name", nullable = false)
    private String originalName;

    @Column(name = "file_type", nullable = false, length = 100)
    private String fileType; // image, video, document, audio

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private Integer fileSize; // bytes

    // ========== Storage ==========

    @Column(name = "storage_bucket", nullable = false)
    private String storageBucket;

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @Column(name = "storage_url", nullable = false, columnDefinition = "TEXT")
    private String storageUrl;

    @Column(name = "cdn_url", columnDefinition = "TEXT")
    private String cdnUrl;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    // ========== Image Specific ==========

    @Column
    private Integer width;

    @Column
    private Integer height;

    @Column(name = "alt_text", columnDefinition = "TEXT")
    private String altText;

    // ========== Metadata ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Column
    private String folder;

    // ========== Usage ==========

    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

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
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the website ID.
     */
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }

    /**
     * Check if the asset is an image.
     */
    public boolean isImage() {
        return "image".equalsIgnoreCase(fileType) ||
               (mimeType != null && mimeType.startsWith("image/"));
    }

    /**
     * Check if the asset is a video.
     */
    public boolean isVideo() {
        return "video".equalsIgnoreCase(fileType) ||
               (mimeType != null && mimeType.startsWith("video/"));
    }

    /**
     * Check if the asset is a document.
     */
    public boolean isDocument() {
        return "document".equalsIgnoreCase(fileType);
    }

    /**
     * Get the URL to use (prefer CDN, fallback to storage).
     */
    public String getUrl() {
        return cdnUrl != null && !cdnUrl.isBlank() ? cdnUrl : storageUrl;
    }

    /**
     * Get file size in kilobytes.
     */
    public double getFileSizeKb() {
        return fileSize != null ? fileSize / 1024.0 : 0;
    }

    /**
     * Get file size in megabytes.
     */
    public double getFileSizeMb() {
        return fileSize != null ? fileSize / (1024.0 * 1024.0) : 0;
    }

    /**
     * Get formatted file size string.
     */
    public String getFileSizeFormatted() {
        if (fileSize == null) return "0 B";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", getFileSizeKb());
        return String.format("%.2f MB", getFileSizeMb());
    }

    /**
     * Get file extension.
     */
    public String getFileExtension() {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot >= 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }

    /**
     * Get aspect ratio (for images).
     */
    public String getAspectRatio() {
        if (width == null || height == null || height == 0) return null;
        double ratio = (double) width / height;
        if (Math.abs(ratio - 16.0/9.0) < 0.1) return "16:9";
        if (Math.abs(ratio - 4.0/3.0) < 0.1) return "4:3";
        if (Math.abs(ratio - 1.0) < 0.1) return "1:1";
        if (Math.abs(ratio - 3.0/2.0) < 0.1) return "3:2";
        return String.format("%.2f:1", ratio);
    }

    /**
     * Increment usage count.
     */
    public void incrementUsage() {
        this.usageCount = (this.usageCount != null ? this.usageCount : 0) + 1;
    }

    /**
     * Decrement usage count.
     */
    public void decrementUsage() {
        if (this.usageCount != null && this.usageCount > 0) {
            this.usageCount--;
        }
    }
}
