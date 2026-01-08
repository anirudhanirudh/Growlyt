package com.growlyt.module.external.service.cms;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.CmsConnection;

import java.util.List;
import java.util.Map;

/**
 * Interface for CMS platform clients.
 * Implementations handle platform-specific API communication.
 */
public interface CmsClient {

    /**
     * Get the supported CMS type.
     */
    String getCmsType();

    /**
     * Verify the connection credentials.
     */
    CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection);

    /**
     * Get platform capabilities.
     */
    CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection);

    /**
     * Publish content to the CMS.
     */
    PublishResult publishPost(CmsConnection connection, PublishRequest request);

    /**
     * Update published content.
     */
    PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request);

    /**
     * Delete published content.
     */
    boolean deletePost(CmsConnection connection, String externalId);

    /**
     * Upload media to the CMS.
     */
    MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request);

    /**
     * Get categories from the CMS.
     */
    List<CmsCategory> getCategories(CmsConnection connection);

    /**
     * Get tags from the CMS.
     */
    List<CmsTag> getTags(CmsConnection connection);

    /**
     * Refresh OAuth token.
     */
    TokenRefreshResult refreshToken(CmsConnection connection);

    // ==================== Inner Classes ====================

    /**
     * Request for publishing content.
     */
    record PublishRequest(
            String title,
            String content,
            String excerpt,
            String slug,
            String status, // publish, draft, scheduled
            String featuredImageUrl,
            List<String> categories,
            List<String> tags,
            Map<String, Object> meta,
            java.time.Instant scheduledAt
    ) {}

    /**
     * Result of publishing content.
     */
    record PublishResult(
            boolean success,
            String externalId,
            String publishedUrl,
            String errorMessage,
            Map<String, Object> responseData
    ) {}

    /**
     * Request for uploading media.
     */
    record MediaUploadRequest(
            String fileName,
            String contentType,
            byte[] data,
            String altText,
            String caption
    ) {}

    /**
     * Result of media upload.
     */
    record MediaUploadResult(
            boolean success,
            String mediaId,
            String mediaUrl,
            String errorMessage
    ) {}

    /**
     * CMS category.
     */
    record CmsCategory(
            String id,
            String name,
            String slug,
            String parentId
    ) {}

    /**
     * CMS tag.
     */
    record CmsTag(
            String id,
            String name,
            String slug
    ) {}

    /**
     * Token refresh result.
     */
    record TokenRefreshResult(
            boolean success,
            String newAccessToken,
            String newRefreshToken,
            java.time.Instant expiresAt,
            String errorMessage
    ) {}
}
