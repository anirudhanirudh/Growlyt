package com.growlyt.common.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Metadata for a file stored in object storage.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadata {

    /**
     * Bucket name where the file is stored.
     */
    private String bucket;

    /**
     * Object key (path) within the bucket.
     */
    private String objectName;

    /**
     * File size in bytes.
     */
    private long size;

    /**
     * MIME content type.
     */
    private String contentType;

    /**
     * Entity tag (MD5 hash).
     */
    private String etag;

    /**
     * Last modification timestamp.
     */
    private Instant lastModified;

    /**
     * Whether this represents a directory.
     */
    private boolean isDirectory;

    /**
     * Custom user metadata.
     */
    private Map<String, String> userMetadata;

    /**
     * Get human-readable file size.
     */
    public String getHumanReadableSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * Get file extension from object name.
     */
    public String getExtension() {
        if (objectName == null || objectName.isEmpty()) {
            return "";
        }
        int lastDotIndex = objectName.lastIndexOf('.');
        return lastDotIndex >= 0 ? objectName.substring(lastDotIndex + 1) : "";
    }

    /**
     * Get filename from object name.
     */
    public String getFilename() {
        if (objectName == null || objectName.isEmpty()) {
            return "";
        }
        int lastSlashIndex = objectName.lastIndexOf('/');
        return lastSlashIndex >= 0 ? objectName.substring(lastSlashIndex + 1) : objectName;
    }
}
