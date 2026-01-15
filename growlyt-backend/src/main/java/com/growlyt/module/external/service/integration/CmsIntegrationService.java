package com.growlyt.module.external.service.integration;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.dto.CmsPublishDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.external.service.cms.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * CMS Integration Service (INT-160, INT-161, INT-162).
 * Provides unified interface for WordPress, Wix, and Shopify integrations.
 * Handles OAuth flows, connection management, and content publishing.
 *
 * <h2>Authentication Architecture</h2>
 *
 * <h3>OAuth 2.0 Platforms (Wix, Shopify)</h3>
 * <p>
 * For OAuth-based platforms, the user authentication flow works as follows:
 * <ol>
 *   <li>User clicks "Connect with [Platform]" in Growlyt UI</li>
 *   <li>Growlyt generates an authorization URL using its registered OAuth app credentials
 *       (client_id, client_secret from credentials-template.yml)</li>
 *   <li>User is REDIRECTED to the external platform's website (e.g., wix.com)</li>
 *   <li>User logs in with THEIR OWN credentials ON THE EXTERNAL PLATFORM</li>
 *   <li>User grants Growlyt permission to access their account</li>
 *   <li>Platform redirects back to Growlyt with an authorization code</li>
 *   <li>Growlyt exchanges the code for access/refresh tokens</li>
 *   <li>Tokens are encrypted and stored in the database</li>
 * </ol>
 *
 * <b>IMPORTANT:</b> Growlyt NEVER sees or stores the user's platform login credentials.
 * Users enter their credentials directly on the external platform's website.
 * </p>
 *
 * <h3>Application Password (WordPress)</h3>
 * <p>
 * WordPress uses Application Passwords instead of standard OAuth:
 * <ol>
 *   <li>User generates an Application Password in WordPress Admin (Users > Profile)</li>
 *   <li>This is NOT the user's WordPress login password - it's a special API credential</li>
 *   <li>User enters the Application Password in Growlyt's connection wizard</li>
 *   <li>The Application Password is encrypted and stored for API calls</li>
 * </ol>
 *
 * Application Passwords can be revoked from WordPress without changing the user's login password.
 * </p>
 *
 * <h3>Credential Types Summary</h3>
 * <table>
 *   <tr><th>Type</th><th>Location</th><th>Who Configures</th></tr>
 *   <tr><td>Growlyt OAuth App Credentials</td><td>credentials-template.yml / env vars</td><td>Platform Admin (once)</td></tr>
 *   <tr><td>User Platform Credentials</td><td>External platform's website</td><td>End user (during OAuth)</td></tr>
 *   <tr><td>Access Tokens / App Passwords</td><td>Encrypted in database</td><td>Automatically after auth</td></tr>
 * </table>
 *
 * @see com.growlyt.module.integration.service.IntegrationService
 * @see <a href="../../../resources/credentials-template.yml">credentials-template.yml</a>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsIntegrationService {

    private final CmsConnectionRepository connectionRepository;
    private final CmsPublishLogRepository publishLogRepository;
    private final ExternalSiteRepository siteRepository;
    private final CmsClientFactory clientFactory;
    private final AuditService auditService;

    // Platform-specific clients for OAuth operations
    private final WordPressClient wordPressClient;
    private final WixClient wixClient;
    private final ShopifyClient shopifyClient;

    // OAuth state storage (in production, use Redis)
    private final Map<String, OAuthStateData> oauthStates = new java.util.concurrent.ConcurrentHashMap<>();

    // ==================== Connection Management ====================

    /**
     * Initiate OAuth connection for a CMS platform.
     */
    @Transactional
    public CmsConnectionDto.OAuthInitiateResponse initiateOAuthConnection(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.ConnectRequest request,
            UUID userId) {

        ExternalSite site = siteRepository.findByOrganizationIdAndId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        String state = UUID.randomUUID().toString();
        String authUrl;

        switch (site.getSiteTypeEnum()) {
            case WIX -> authUrl = wixClient.getAuthorizationUrl(request.getRedirectUrl(), state);
            case SHOPIFY -> {
                String shopDomain = extractShopDomain(site.getSiteUrl());
                authUrl = shopifyClient.getAuthorizationUrl(
                        shopDomain,
                        request.getRedirectUrl(),
                        state,
                        request.getScopes() != null ? request.getScopes().toArray(new String[0]) : null
                );
            }
            default -> throw new BusinessException("OAuth not supported for " + site.getSiteType() +
                    ". Use API key or Application Password authentication.");
        }

        // Store state for callback verification
        oauthStates.put(state, new OAuthStateData(
                organizationId,
                siteId,
                userId,
                site.getSiteType(),
                request.getRedirectUrl(),
                Instant.now().plus(10, ChronoUnit.MINUTES)
        ));

        log.info("Initiated OAuth for {} site {} (org: {})", site.getSiteType(), siteId, organizationId);

        return CmsConnectionDto.OAuthInitiateResponse.builder()
                .authorizationUrl(authUrl)
                .state(state)
                .expiresIn(600)
                .build();
    }

    /**
     * Handle OAuth callback.
     */
    @Transactional
    public CmsConnectionDto.ConnectionResponse handleOAuthCallback(
            String state,
            String code,
            String error,
            String errorDescription) {

        if (error != null) {
            log.warn("OAuth error: {} - {}", error, errorDescription);
            throw new BusinessException("OAuth authorization failed: " + errorDescription);
        }

        OAuthStateData stateData = oauthStates.remove(state);
        if (stateData == null || stateData.expiresAt.isBefore(Instant.now())) {
            throw new BusinessException("Invalid or expired OAuth state");
        }

        ExternalSite site = siteRepository.findById(stateData.siteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        CmsClient.TokenRefreshResult tokenResult;

        switch (ExternalSiteType.valueOf(stateData.cmsType)) {
            case WIX -> tokenResult = wixClient.exchangeCode(code, stateData.redirectUrl);
            case SHOPIFY -> {
                String shopDomain = extractShopDomain(site.getSiteUrl());
                tokenResult = shopifyClient.exchangeCode(shopDomain, code);
            }
            default -> throw new BusinessException("OAuth not supported for " + stateData.cmsType);
        }

        if (!tokenResult.success()) {
            throw new BusinessException("Failed to exchange OAuth code: " + tokenResult.errorMessage());
        }

        // Create or update connection
        CmsConnection connection = connectionRepository.findByExternalSiteId(stateData.siteId)
                .orElse(CmsConnection.builder()
                        .organization(site.getOrganization())
                        .externalSite(site)
                        .build());

        connection.setCmsTypeEnum(ExternalSiteType.valueOf(stateData.cmsType));
        connection.setAuthTypeEnum(CmsAuthType.OAUTH2);
        connection.setAccessToken(tokenResult.newAccessToken());
        connection.setRefreshToken(tokenResult.newRefreshToken());
        connection.setTokenExpiresAt(tokenResult.expiresAt());
        connection.setStatusEnum(CmsConnectionStatus.CONNECTED);
        connection.setLastVerifiedAt(Instant.now());
        connection.setApiBaseUrl(site.getSiteUrl());
        // Note: connectedBy requires a User entity, setting to null for OAuth flow

        CmsConnection saved = connectionRepository.save(connection);

        log.info("Successfully connected {} CMS for site {}", stateData.cmsType, stateData.siteId);
        auditService.logAction("CMS_CONNECTED", stateData.organizationId,
                Map.of("siteId", stateData.siteId.toString(), "cmsType", stateData.cmsType));

        return mapToConnectionResponse(saved);
    }

    /**
     * Connect using API key or Application Password.
     */
    @Transactional
    public CmsConnectionDto.ConnectionResponse connectWithCredentials(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.ApiKeyConnectRequest request,
            UUID userId) {

        ExternalSite site = siteRepository.findByOrganizationIdAndId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Build credentials map
        Map<String, Object> credentials = new HashMap<>();

        CmsAuthType authType;
        String apiBaseUrl = site.getSiteUrl();

        switch (site.getSiteTypeEnum()) {
            case WORDPRESS -> {
                authType = CmsAuthType.APPLICATION_PASSWORD;
                credentials.put("username", request.getUsername());
                credentials.put("password", request.getApiKey()); // Application password
                apiBaseUrl = site.getSiteUrl().replaceAll("/$", "") + "/wp-json/wp/v2";
            }
            case GHOST -> {
                authType = CmsAuthType.API_KEY;
                credentials.put("admin_api_key", request.getApiKey());
                apiBaseUrl = site.getSiteUrl().replaceAll("/$", "") + "/ghost/api/admin";
            }
            case SHOPIFY -> {
                authType = CmsAuthType.API_KEY;
                credentials.put("api_key", request.getApiKey());
                credentials.put("shop_domain", extractShopDomain(site.getSiteUrl()));
            }
            default -> {
                authType = CmsAuthType.API_KEY;
                credentials.put("api_key", request.getApiKey());
            }
        }

        // Create or update connection
        CmsConnection connection = connectionRepository.findByExternalSiteId(siteId)
                .orElse(CmsConnection.builder()
                        .organization(site.getOrganization())
                        .externalSite(site)
                        .build());

        connection.setCmsTypeEnum(site.getSiteTypeEnum());
        connection.setAuthTypeEnum(authType);
        connection.setCredentials(credentials);
        connection.setApiBaseUrl(apiBaseUrl);
        connection.setStatusEnum(CmsConnectionStatus.PENDING);
        // Note: connectedBy requires a User entity

        // For WordPress, store access info directly
        if (site.getSiteTypeEnum() == ExternalSiteType.WORDPRESS) {
            String auth = request.getUsername() + ":" + request.getApiKey();
            connection.setAccessToken(Base64.getEncoder().encodeToString(auth.getBytes()));
        }

        CmsConnection saved = connectionRepository.save(connection);

        // Verify the connection
        CmsClient client = clientFactory.getClient(site.getSiteType());
        CmsConnectionDto.VerificationResponse verification = client.verifyConnection(saved);

        if (verification.isValid()) {
            saved.setStatusEnum(CmsConnectionStatus.CONNECTED);
            saved.setLastVerifiedAt(Instant.now());
        } else {
            saved.setStatusEnum(CmsConnectionStatus.ERROR);
            saved.setErrorMessage(verification.getMessage());
        }

        saved = connectionRepository.save(saved);

        log.info("Connected {} CMS with API key for site {} - status: {}",
                site.getSiteType(), siteId, saved.getStatus());

        auditService.logAction("CMS_CONNECTED", organizationId,
                Map.of("siteId", siteId.toString(), "cmsType", site.getSiteType(), "status", saved.getStatus()));

        return mapToConnectionResponse(saved);
    }

    /**
     * Verify existing connection.
     */
    @Transactional
    public CmsConnectionDto.VerificationResponse verifyConnection(UUID organizationId, UUID siteId) {
        CmsConnection connection = connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found"));

        CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());

        // Refresh token if needed
        if (connection.needsTokenRefresh()) {
            CmsClient.TokenRefreshResult refreshResult = client.refreshToken(connection);
            if (refreshResult.success()) {
                connection.setAccessToken(refreshResult.newAccessToken());
                if (refreshResult.newRefreshToken() != null) {
                    connection.setRefreshToken(refreshResult.newRefreshToken());
                }
                connection.setTokenExpiresAt(refreshResult.expiresAt());
                connectionRepository.save(connection);
            }
        }

        CmsConnectionDto.VerificationResponse verification = client.verifyConnection(connection);

        connection.setStatusEnum(verification.isValid() ? CmsConnectionStatus.CONNECTED : CmsConnectionStatus.ERROR);
        connection.setLastVerifiedAt(Instant.now());
        if (!verification.isValid()) {
            connection.setErrorMessage(verification.getMessage());
            connection.incrementErrorCount();
        } else {
            connection.setErrorMessage(null);
            connection.resetErrorCount();
        }

        connectionRepository.save(connection);

        return verification;
    }

    /**
     * Disconnect CMS.
     */
    @Transactional
    public void disconnect(UUID organizationId, UUID siteId) {
        CmsConnection connection = connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found"));

        connection.setStatusEnum(CmsConnectionStatus.DISCONNECTED);
        connection.setAccessToken(null);
        connection.setRefreshToken(null);
        connectionRepository.save(connection);

        log.info("Disconnected CMS for site {}", siteId);
        auditService.logAction("CMS_DISCONNECTED", organizationId,
                Map.of("siteId", siteId.toString()));
    }

    // ==================== Content Publishing ====================

    /**
     * Publish content to CMS.
     */
    @Transactional
    public CmsPublishDto.PublishResponse publishContent(
            UUID organizationId,
            UUID siteId,
            CmsPublishDto.PublishRequest request,
            UUID userId) {

        CmsConnection connection = connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found"));

        if (!connection.isConnected()) {
            throw new BusinessException("CMS is not connected. Current status: " + connection.getStatus());
        }

        // Create publish log
        CmsPublishLog publishLog = CmsPublishLog.builder()
                .organization(connection.getExternalSite().getOrganization())
                .externalSite(connection.getExternalSite())
                .cmsConnection(connection)
                .sourceType(request.getSourceType())
                .title(request.getTitle())
                .status(CmsPublishStatus.PENDING.name())
                .build();

        publishLog = publishLogRepository.save(publishLog);

        try {
            // Build publish request
            CmsClient.PublishRequest cmsRequest = new CmsClient.PublishRequest(
                    request.getTitle(),
                    request.getContent(),
                    request.getExcerpt(),
                    request.getSlug(),
                    request.getStatus(),
                    request.getFeaturedImageUrl(),
                    request.getCategories(),
                    request.getTags(),
                    request.getMeta(),
                    request.getScheduledAt()
            );

            // Publish
            CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
            CmsClient.PublishResult result = client.publishPost(connection, cmsRequest);

            if (result.success()) {
                publishLog.setStatusEnum(CmsPublishStatus.PUBLISHED);
                publishLog.setExternalPostId(result.externalId());
                publishLog.setPublishedUrl(result.publishedUrl());
                publishLog.setResponseData(result.responseData());
                publishLog.setPublishedAt(Instant.now());

                // Update site last publish time
                ExternalSite site = connection.getExternalSite();
                site.setLastPublishAt(Instant.now());
                siteRepository.save(site);

                log.info("Published content to {} - URL: {}", connection.getCmsType(), result.publishedUrl());
            } else {
                publishLog.setStatusEnum(CmsPublishStatus.FAILED);
                publishLog.setErrorMessage(result.errorMessage());
                log.error("Failed to publish to {}: {}", connection.getCmsType(), result.errorMessage());
            }

        } catch (Exception e) {
            publishLog.setStatusEnum(CmsPublishStatus.FAILED);
            publishLog.setErrorMessage(e.getMessage());
            log.error("Exception during publish to {}", connection.getCmsType(), e);
        }

        publishLog = publishLogRepository.save(publishLog);

        return mapToPublishResponse(publishLog);
    }

    /**
     * Update published content.
     */
    @Transactional
    public CmsPublishDto.PublishResponse updatePublishedContent(
            UUID organizationId,
            UUID publishId,
            CmsPublishDto.PublishRequest request) {

        CmsPublishLog publishLog = publishLogRepository.findByOrganizationIdAndId(organizationId, publishId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish log not found"));

        if (publishLog.getExternalPostId() == null) {
            throw new BusinessException("Content was not successfully published. Cannot update.");
        }

        CmsConnection connection = publishLog.getCmsConnection();

        try {
            CmsClient.PublishRequest cmsRequest = new CmsClient.PublishRequest(
                    request.getTitle() != null ? request.getTitle() : publishLog.getTitle(),
                    request.getContent(),
                    request.getExcerpt(),
                    request.getSlug(),
                    request.getStatus(),
                    request.getFeaturedImageUrl(),
                    request.getCategories(),
                    request.getTags(),
                    request.getMeta(),
                    null
            );

            CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
            CmsClient.PublishResult result = client.updatePost(connection, publishLog.getExternalPostId(), cmsRequest);

            if (result.success()) {
                publishLog.setStatusEnum(CmsPublishStatus.UPDATED);
                publishLog.setResponseData(result.responseData());
                log.info("Updated content on {} - ID: {}", connection.getCmsType(), publishLog.getExternalPostId());
            } else {
                publishLog.setStatusEnum(CmsPublishStatus.FAILED);
                publishLog.setErrorMessage(result.errorMessage());
            }

        } catch (Exception e) {
            publishLog.setErrorMessage(e.getMessage());
            log.error("Exception during update on {}", connection.getCmsType(), e);
        }

        publishLog = publishLogRepository.save(publishLog);
        return mapToPublishResponse(publishLog);
    }

    /**
     * Delete published content.
     */
    @Transactional
    public void deletePublishedContent(UUID organizationId, UUID publishId) {
        CmsPublishLog publishLog = publishLogRepository.findByOrganizationIdAndId(organizationId, publishId)
                .orElseThrow(() -> new ResourceNotFoundException("Publish log not found"));

        if (publishLog.getExternalPostId() == null) {
            throw new BusinessException("Content was not successfully published. Nothing to delete.");
        }

        CmsConnection connection = publishLog.getCmsConnection();
        CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());

        boolean deleted = client.deletePost(connection, publishLog.getExternalPostId());

        if (deleted) {
            publishLog.setStatusEnum(CmsPublishStatus.DELETED);
            log.info("Deleted content from {} - ID: {}", connection.getCmsType(), publishLog.getExternalPostId());
        } else {
            throw new BusinessException("Failed to delete content from CMS");
        }

        publishLogRepository.save(publishLog);
    }

    // ==================== CMS Data Retrieval ====================

    /**
     * Get categories from CMS.
     */
    @Transactional(readOnly = true)
    public List<CmsClient.CmsCategory> getCategories(UUID organizationId, UUID siteId) {
        CmsConnection connection = connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found"));

        CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
        return client.getCategories(connection);
    }

    /**
     * Get tags from CMS.
     */
    @Transactional(readOnly = true)
    public List<CmsClient.CmsTag> getTags(UUID organizationId, UUID siteId) {
        CmsConnection connection = connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found"));

        CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
        return client.getTags(connection);
    }

    // ==================== Scheduled Tasks ====================

    /**
     * Scheduled task to refresh expiring tokens.
     */
    @Scheduled(fixedRate = 1800000) // Every 30 minutes
    @Transactional
    public void refreshExpiringTokens() {
        Instant threshold = Instant.now().plus(30, ChronoUnit.MINUTES);
        List<CmsConnection> connections = connectionRepository.findConnectionsNeedingTokenRefresh(threshold);

        for (CmsConnection connection : connections) {
            try {
                CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
                CmsClient.TokenRefreshResult result = client.refreshToken(connection);

                if (result.success()) {
                    connection.setAccessToken(result.newAccessToken());
                    if (result.newRefreshToken() != null) {
                        connection.setRefreshToken(result.newRefreshToken());
                    }
                    connection.setTokenExpiresAt(result.expiresAt());
                    connection.setErrorMessage(null);
                    connectionRepository.save(connection);
                    log.debug("Refreshed token for {} connection: {}", connection.getCmsType(), connection.getId());
                }
            } catch (Exception e) {
                log.error("Failed to refresh token for connection {}: {}", connection.getId(), e.getMessage());
                connection.setErrorMessage("Token refresh failed: " + e.getMessage());
                connection.incrementErrorCount();
                connectionRepository.save(connection);
            }
        }
    }

    /**
     * Cleanup expired OAuth states.
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void cleanupExpiredStates() {
        Instant now = Instant.now();
        oauthStates.entrySet().removeIf(entry -> entry.getValue().expiresAt.isBefore(now));
    }

    // ==================== Private Methods ====================

    private String extractShopDomain(String url) {
        return url.replaceAll("https?://", "")
                .replaceAll("/.*", "")
                .replaceAll("^www\\.", "");
    }

    private CmsConnectionDto.ConnectionResponse mapToConnectionResponse(CmsConnection connection) {
        return CmsConnectionDto.ConnectionResponse.builder()
                .id(connection.getId())
                .externalSiteId(connection.getExternalSite().getId())
                .cmsType(connection.getCmsType())
                .authType(connection.getAuthType())
                .status(connection.getStatus())
                .lastVerifiedAt(connection.getLastVerifiedAt())
                .errorMessage(connection.getErrorMessage())
                .capabilities(getCapabilitiesForConnection(connection))
                .syncSettings(CmsConnectionDto.SyncSettings.builder()
                        .syncPosts(connection.getSyncPosts())
                        .syncPages(connection.getSyncPages())
                        .syncMedia(connection.getSyncMedia())
                        .syncCategories(connection.getSyncCategories())
                        .autoPublish(connection.getAutoPublish())
                        .build())
                .createdAt(connection.getCreatedAt())
                .build();
    }

    private CmsConnectionDto.Capabilities getCapabilitiesForConnection(CmsConnection connection) {
        try {
            CmsClient client = clientFactory.getClient(connection.getCmsTypeEnum());
            return client.getCapabilities(connection);
        } catch (Exception e) {
            return CmsConnectionDto.Capabilities.builder().build();
        }
    }

    private CmsPublishDto.PublishResponse mapToPublishResponse(CmsPublishLog log) {
        return CmsPublishDto.PublishResponse.builder()
                .publishId(log.getId())
                .status(log.getStatus())
                .externalSiteId(log.getExternalSite().getId())
                .sourceArticleId(log.getSourceArticleId())
                .title(log.getTitle())
                .publishedUrl(log.getPublishedUrl())
                .externalPostId(log.getExternalPostId())
                .publishedAt(log.getPublishedAt())
                .errorMessage(log.getErrorMessage())
                .responseData(log.getResponseData())
                .build();
    }

    /**
     * OAuth state data for callback verification.
     */
    private record OAuthStateData(
            UUID organizationId,
            UUID siteId,
            UUID userId,
            String cmsType,
            String redirectUrl,
            Instant expiresAt
    ) {}
}
