package com.growlyt.module.external.service.cms;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.CmsConnection;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Client for custom websites using webhook-based publishing.
 * Content is pushed to a user-defined webhook endpoint.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomWebhookClient implements CmsClient {

    @Override
    public String getCmsType() {
        return ExternalSiteType.CUSTOM.name();
    }

    @Override
    public CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection) {
        // For custom webhook, we just verify the webhook URL is configured
        String webhookUrl = getWebhookUrl(connection);
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Webhook URL not configured")
                    .build();
        }

        return CmsConnectionDto.VerificationResponse.builder()
                .valid(true)
                .status("CONNECTED")
                .message("Webhook configuration verified. Content will be pushed to: " + webhookUrl)
                .capabilities(getCapabilities(connection))
                .lastVerifiedAt(java.time.Instant.now())
                .build();
    }

    @Override
    public CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection) {
        return CmsConnectionDto.Capabilities.builder()
                .canPublishPosts(true)
                .canPublishPages(true)
                .canUploadMedia(false) // Media included inline or as URLs
                .canManageCategories(false)
                .canManageTags(false)
                .canSchedulePosts(true)
                .build();
    }

    @Override
    public PublishResult publishPost(CmsConnection connection, PublishRequest request) {
        // Webhook publishing is handled by CustomWebhookService
        // This client just indicates that webhook should be used
        return new PublishResult(
                false,
                null,
                null,
                "Use CustomWebhookService for webhook-based publishing",
                null
        );
    }

    @Override
    public PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request) {
        return new PublishResult(
                false,
                externalId,
                null,
                "Use CustomWebhookService for webhook-based publishing",
                null
        );
    }

    @Override
    public boolean deletePost(CmsConnection connection, String externalId) {
        return false; // Handled by CustomWebhookService
    }

    @Override
    public MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request) {
        return new MediaUploadResult(
                false,
                null,
                null,
                "Custom webhooks don't support direct media upload. Include media URLs in content."
        );
    }

    @Override
    public List<CmsCategory> getCategories(CmsConnection connection) {
        return List.of();
    }

    @Override
    public List<CmsTag> getTags(CmsConnection connection) {
        return List.of();
    }

    @Override
    public TokenRefreshResult refreshToken(CmsConnection connection) {
        // No tokens for webhook-based auth
        return new TokenRefreshResult(true, null, null, null, null);
    }

    private String getWebhookUrl(CmsConnection connection) {
        if (connection.getCredentials() != null) {
            Object url = connection.getCredentials().get("webhookUrl");
            return url != null ? String.valueOf(url) : null;
        }
        return null;
    }
}
