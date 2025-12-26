package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.MediaAsset;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.mapper.MediaAssetMapper;
import com.growlyt.module.website.repository.MediaAssetRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * Service for media asset management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MediaAssetService {

    private final MediaAssetRepository mediaAssetRepository;
    private final WebsiteRepository websiteRepository;
    private final OrganizationRepository organizationRepository;
    private final MediaAssetMapper mediaAssetMapper;
    private final AuditService auditService;

    // Storage limits by tier (in bytes)
    private static final Map<SubscriptionTier, Long> TIER_STORAGE_LIMITS = Map.of(
            SubscriptionTier.STARTER, 500L * 1024 * 1024, // 500 MB
            SubscriptionTier.GROWTH, 2L * 1024 * 1024 * 1024, // 2 GB
            SubscriptionTier.SCALE, 10L * 1024 * 1024 * 1024, // 10 GB
            SubscriptionTier.ENTERPRISE, -1L, // Unlimited
            SubscriptionTier.AGENCY, -1L // Unlimited
    );

    // Allowed file types
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml"
    );
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
            "video/mp4", "video/webm", "video/ogg"
    );
    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final int MAX_FILE_SIZE = 50 * 1024 * 1024; // 50 MB

    /**
     * List media assets for an organization.
     */
    @Transactional(readOnly = true)
    public Page<MediaAssetResponse> listAssets(UUID organizationId, String fileType, String folder, String search, Pageable pageable) {
        Page<MediaAsset> assets;

        if (search != null && !search.isBlank()) {
            assets = mediaAssetRepository.searchByName(organizationId, search, pageable);
        } else if (folder != null) {
            assets = mediaAssetRepository.findByOrganization_IdAndFolderOrderByCreatedAtDesc(organizationId, folder, pageable);
        } else if (fileType != null) {
            assets = mediaAssetRepository.findByOrganization_IdAndFileTypeOrderByCreatedAtDesc(organizationId, fileType, pageable);
        } else {
            assets = mediaAssetRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable);
        }

        return assets.map(mediaAssetMapper::toResponse);
    }

    /**
     * List assets for a specific website.
     */
    @Transactional(readOnly = true)
    public Page<MediaAssetResponse> listWebsiteAssets(UUID websiteId, UUID organizationId, Pageable pageable) {
        verifyWebsiteOwnership(websiteId, organizationId);

        Page<MediaAsset> assets = mediaAssetRepository
                .findByOrganization_IdAndWebsite_IdOrderByCreatedAtDesc(organizationId, websiteId, pageable);

        return assets.map(mediaAssetMapper::toResponse);
    }

    /**
     * Get asset by ID.
     */
    @Transactional(readOnly = true)
    public MediaAssetResponse getAsset(UUID assetId, UUID organizationId) {
        MediaAsset asset = mediaAssetRepository.findByIdAndOrganization_Id(assetId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("MediaAsset", assetId));

        return mediaAssetMapper.toResponse(asset);
    }

    /**
     * Upload a media asset.
     */
    @Transactional
    public MediaAssetResponse uploadAsset(MultipartFile file, UUID websiteId, String folder, String altText, UUID organizationId) throws IOException {
        log.info("Uploading media asset: {} for organization: {}", file.getOriginalFilename(), organizationId);

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        // Validate file
        validateFile(file);

        // Check storage limits
        validateStorageLimits(organization, file.getSize());

        // Determine file type
        String mimeType = file.getContentType();
        String fileType = determineFileType(mimeType);

        // Generate unique file name
        String originalName = file.getOriginalFilename();
        String fileName = generateUniqueFileName(organizationId, originalName);

        // In production, this would upload to cloud storage (S3, GCS, etc.)
        // For now, we'll simulate the upload
        String storageKey = "media/" + organizationId + "/" + fileName;
        String storageUrl = "https://storage.growlyt.site/" + storageKey;
        String cdnUrl = "https://cdn.growlyt.site/" + storageKey;

        // Get image dimensions if applicable
        Integer width = null;
        Integer height = null;
        String thumbnailUrl = null;

        if (isImage(mimeType)) {
            // In production, we'd extract dimensions and generate thumbnail
            // For now, simulate some dimensions
            width = 1920;
            height = 1080;
            thumbnailUrl = cdnUrl + "?w=200&h=200&fit=crop";
        }

        // Get website if provided
        Website website = null;
        if (websiteId != null) {
            website = websiteRepository.findByIdAndOrganization_Id(websiteId, organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Website", websiteId));
        }

        // Create media asset
        MediaAsset asset = MediaAsset.builder()
                .organization(organization)
                .website(website)
                .fileName(fileName)
                .originalName(originalName)
                .fileType(fileType)
                .mimeType(mimeType)
                .fileSize((int) file.getSize())
                .storageBucket("growlyt-media")
                .storageKey(storageKey)
                .storageUrl(storageUrl)
                .cdnUrl(cdnUrl)
                .thumbnailUrl(thumbnailUrl)
                .width(width)
                .height(height)
                .altText(altText)
                .folder(folder)
                .build();

        asset = mediaAssetRepository.save(asset);

        // Log audit event
        auditService.logCreate("MediaAsset", asset.getId(), asset);

        log.info("Media asset uploaded successfully: {}", asset.getId());

        return mediaAssetMapper.toResponse(asset);
    }

    /**
     * Update asset metadata.
     */
    @Transactional
    public MediaAssetResponse updateAsset(UUID assetId, UpdateMediaAssetRequest request, UUID organizationId) {
        log.info("Updating media asset: {}", assetId);

        MediaAsset asset = mediaAssetRepository.findByIdAndOrganization_Id(assetId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("MediaAsset", assetId));

        // Update fields
        if (request.getFileName() != null) {
            // Check uniqueness
            if (!request.getFileName().equals(asset.getFileName()) &&
                mediaAssetRepository.existsByOrganization_IdAndFileName(organizationId, request.getFileName())) {
                throw new BusinessException("DUPLICATE_FILE_NAME", "A file with this name already exists");
            }
            asset.setFileName(request.getFileName());
        }
        if (request.getAltText() != null) {
            asset.setAltText(request.getAltText());
        }
        if (request.getFolder() != null) {
            asset.setFolder(request.getFolder());
        }
        if (request.getTags() != null) {
            asset.setTags(new ArrayList<>(request.getTags()));
        }
        if (request.getMetadata() != null) {
            asset.setMetadata(new HashMap<>(request.getMetadata()));
        }
        if (request.getWebsiteId() != null) {
            Website website = websiteRepository.findByIdAndOrganization_Id(request.getWebsiteId(), organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Website", request.getWebsiteId()));
            asset.setWebsite(website);
        }

        asset = mediaAssetRepository.save(asset);

        // Log audit event
        auditService.logUpdate("MediaAsset", asset.getId(), null, asset);

        log.info("Media asset updated: {}", assetId);

        return mediaAssetMapper.toResponse(asset);
    }

    /**
     * Delete an asset.
     */
    @Transactional
    public void deleteAsset(UUID assetId, UUID organizationId) {
        log.info("Deleting media asset: {}", assetId);

        MediaAsset asset = mediaAssetRepository.findByIdAndOrganization_Id(assetId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("MediaAsset", assetId));

        // In production, also delete from cloud storage
        // storageService.delete(asset.getStorageKey());

        mediaAssetRepository.delete(asset);

        // Log audit event
        auditService.logDelete("MediaAsset", asset.getId(), asset);

        log.info("Media asset deleted: {}", assetId);
    }

    /**
     * Get storage statistics.
     */
    @Transactional(readOnly = true)
    public StorageStatsResponse getStorageStats(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        long usedStorage = mediaAssetRepository.getTotalStorageUsed(organizationId);
        long assetCount = mediaAssetRepository.countByOrganization_Id(organizationId);
        long imageCount = mediaAssetRepository.countByOrganization_IdAndFileType(organizationId, "image");
        long videoCount = mediaAssetRepository.countByOrganization_IdAndFileType(organizationId, "video");
        long documentCount = mediaAssetRepository.countByOrganization_IdAndFileType(organizationId, "document");

        SubscriptionTier tier = organization.getSubscriptionTier();
        long storageLimit = TIER_STORAGE_LIMITS.getOrDefault(tier, 500L * 1024 * 1024);

        return StorageStatsResponse.builder()
                .usedBytes(usedStorage)
                .usedFormatted(formatBytes(usedStorage))
                .limitBytes(storageLimit)
                .limitFormatted(storageLimit > 0 ? formatBytes(storageLimit) : "Unlimited")
                .percentUsed(storageLimit > 0 ? (int) ((usedStorage * 100) / storageLimit) : 0)
                .totalAssets(assetCount)
                .imageCount(imageCount)
                .videoCount(videoCount)
                .documentCount(documentCount)
                .build();
    }

    /**
     * Get all folders.
     */
    @Transactional(readOnly = true)
    public List<String> getFolders(UUID organizationId) {
        return mediaAssetRepository.findAllFolders(organizationId);
    }

    /**
     * Get all tags.
     */
    @Transactional(readOnly = true)
    public List<String> getTags(UUID organizationId) {
        return mediaAssetRepository.findAllTags(organizationId);
    }

    // ========== Private Helper Methods ==========

    private void verifyWebsiteOwnership(UUID websiteId, UUID organizationId) {
        if (!websiteRepository.existsByIdAndOrganization_Id(websiteId, organizationId)) {
            throw new ResourceNotFoundException("Website", websiteId);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("EMPTY_FILE", "File is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("FILE_TOO_LARGE", "File size exceeds the maximum limit of 50 MB");
        }

        String mimeType = file.getContentType();
        if (!isAllowedMimeType(mimeType)) {
            throw new BusinessException("INVALID_FILE_TYPE", "File type is not allowed: " + mimeType);
        }
    }

    private void validateStorageLimits(Organization organization, long fileSize) {
        SubscriptionTier tier = organization.getSubscriptionTier();
        long limit = TIER_STORAGE_LIMITS.getOrDefault(tier, 500L * 1024 * 1024);

        // Unlimited
        if (limit < 0) {
            return;
        }

        long usedStorage = mediaAssetRepository.getTotalStorageUsed(organization.getId());

        if (usedStorage + fileSize > limit) {
            throw new BusinessException("STORAGE_LIMIT_EXCEEDED",
                    "Storage limit exceeded. Your " + tier.name() + " plan includes " +
                    formatBytes(limit) + " of storage. Please upgrade to upload more files.");
        }
    }

    private boolean isAllowedMimeType(String mimeType) {
        return ALLOWED_IMAGE_TYPES.contains(mimeType) ||
               ALLOWED_VIDEO_TYPES.contains(mimeType) ||
               ALLOWED_DOCUMENT_TYPES.contains(mimeType);
    }

    private boolean isImage(String mimeType) {
        return ALLOWED_IMAGE_TYPES.contains(mimeType);
    }

    private String determineFileType(String mimeType) {
        if (mimeType == null) return "unknown";
        if (mimeType.startsWith("image/")) return "image";
        if (mimeType.startsWith("video/")) return "video";
        if (mimeType.startsWith("audio/")) return "audio";
        if (mimeType.contains("pdf") || mimeType.contains("document") || mimeType.contains("word")) {
            return "document";
        }
        return "other";
    }

    private String generateUniqueFileName(UUID organizationId, String originalName) {
        String extension = "";
        int lastDot = originalName.lastIndexOf('.');
        if (lastDot >= 0) {
            extension = originalName.substring(lastDot);
        }

        String baseName = UUID.randomUUID().toString().substring(0, 8);
        String fileName = baseName + extension;

        // Check uniqueness
        int counter = 1;
        while (mediaAssetRepository.existsByOrganization_IdAndFileName(organizationId, fileName)) {
            fileName = baseName + "_" + counter + extension;
            counter++;
        }

        return fileName;
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /**
     * Storage stats response.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StorageStatsResponse {
        private Long usedBytes;
        private String usedFormatted;
        private Long limitBytes;
        private String limitFormatted;
        private Integer percentUsed;
        private Long totalAssets;
        private Long imageCount;
        private Long videoCount;
        private Long documentCount;
    }
}
