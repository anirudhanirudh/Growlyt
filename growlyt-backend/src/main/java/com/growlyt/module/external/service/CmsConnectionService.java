package com.growlyt.module.external.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.CmsConnectionRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.external.service.cms.CmsClient;
import com.growlyt.module.external.service.cms.CmsClientFactory;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing CMS connections.
 * Handles OAuth, API key, and Application Password based authentication.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsConnectionService {

    private final CmsConnectionRepository connectionRepository;
    private final ExternalSiteRepository siteRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final TokenEncryptionService encryptionService;
    private final CmsClientFactory cmsClientFactory;
    private final AuditService auditService;

    // OAuth state storage (in production, use Redis or database)
    private final Map<String, OAuthStateData> oauthStates = new HashMap<>();

    // ==================== Connection Listing ====================

    /**
     * Get all CMS connections for an organization.
     */
    @Transactional(readOnly = true)
    public List<CmsConnectionDto.Response> getConnections(UUID organizationId) {
        return connectionRepository.findByOrganizationId(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get CMS connection by external site ID.
     */
    @Transactional(readOnly = true)
    public CmsConnectionDto.Response getConnectionBySite(UUID organizationId, UUID siteId) {
        CmsConnection connection = connectionRepository.findByExternalSiteIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found for this site"));
        return mapToResponse(connection);
    }

    /**
     * Get connections summary.
     */
    @Transactional(readOnly = true)
    public CmsConnectionDto.Summary getConnectionsSummary(UUID organizationId) {
        List<CmsConnection> connections = connectionRepository.findByOrganizationId(organizationId);

        long connectedCount = connections.stream()
                .filter(c -> CmsConnectionStatus.CONNECTED.name().equals(c.getStatus()))
                .count();

        long needsAttentionCount = connections.stream()
                .filter(c -> c.getStatusEnum().needsAttention())
                .count();

        Map<String, Integer> byCmsType = connections.stream()
                .collect(Collectors.groupingBy(
                        CmsConnection::getCmsType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return CmsConnectionDto.Summary.builder()
                .totalConnections(connections.size())
                .connectedCount((int) connectedCount)
                .needsAttentionCount((int) needsAttentionCount)
                .byCmsType(byCmsType)
                .connections(connections.stream().map(this::mapToResponse).toList())
                .build();
    }

    // ==================== Application Password Connection (WordPress) ====================

    /**
     * Connect via WordPress Application Password.
     */
    @Transactional
    public CmsConnectionDto.Response connectWithApplicationPassword(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.ApplicationPasswordConnectRequest request,
            UUID userId) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Check if connection already exists
        if (connectionRepository.existsByExternalSiteId(siteId)) {
            throw new ConflictException("CMS connection already exists for this site. Disconnect first to reconnect.");
        }

        // Build API base URL
        String apiBaseUrl = request.getApiBaseUrl();
        if (apiBaseUrl == null || apiBaseUrl.isBlank()) {
            apiBaseUrl = site.getSiteUrl() + "/wp-json/wp/v2";
        }

        // Encrypt credentials
        Map<String, Object> encryptedCredentials = new HashMap<>();
        encryptedCredentials.put("username", request.getUsername());
        encryptedCredentials.put("password", encryptionService.encrypt(request.getApplicationPassword()));

        // Create connection
        CmsConnection connection = CmsConnection.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .cmsType(request.getCmsType().name())
                .authType(CmsAuthType.APPLICATION_PASSWORD.name().toLowerCase())
                .credentials(encryptedCredentials)
                .apiBaseUrl(apiBaseUrl)
                .status(CmsConnectionStatus.PENDING.name())
                .syncPosts(true)
                .syncPages(true)
                .syncMedia(true)
                .syncCategories(true)
                .autoPublish(false)
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(connection::setConnectedBy);
        }

        connection = connectionRepository.save(connection);

        // Verify connection
        CmsConnectionDto.VerificationResponse verification = verifyConnectionInternal(connection);
        if (verification.getValid()) {
            connection.markConnected();
        } else {
            connection.markError(verification.getMessage());
        }

        connection = connectionRepository.save(connection);

        // Update site last crawl time
        site.setLastPublishAt(Instant.now());
        siteRepository.save(site);

        auditService.log("CMS_CONNECTION_CREATED", "cms_connections", connection.getId(),
                Map.of("cmsType", request.getCmsType().name(), "authType", "application_password"));

        log.info("Created CMS connection for site {} via Application Password", siteId);

        return mapToResponse(connection);
    }

    // ==================== API Key Connection (Ghost, Shopify, etc.) ====================

    /**
     * Connect via API Key.
     */
    @Transactional
    public CmsConnectionDto.Response connectWithApiKey(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.ApiKeyConnectRequest request,
            UUID userId) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Check if connection already exists
        if (connectionRepository.existsByExternalSiteId(siteId)) {
            throw new ConflictException("CMS connection already exists for this site. Disconnect first to reconnect.");
        }

        // Build API base URL
        String apiBaseUrl = request.getApiBaseUrl();
        if (apiBaseUrl == null || apiBaseUrl.isBlank()) {
            apiBaseUrl = buildDefaultApiUrl(site.getSiteUrl(), request.getCmsType());
        }

        // Encrypt credentials
        Map<String, Object> encryptedCredentials = new HashMap<>();
        encryptedCredentials.put("apiKey", encryptionService.encrypt(request.getApiKey()));
        if (request.getApiSecret() != null) {
            encryptedCredentials.put("apiSecret", encryptionService.encrypt(request.getApiSecret()));
        }

        // Create connection
        CmsConnection connection = CmsConnection.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .cmsType(request.getCmsType().name())
                .authType(CmsAuthType.API_KEY.name().toLowerCase())
                .credentials(encryptedCredentials)
                .apiBaseUrl(apiBaseUrl)
                .status(CmsConnectionStatus.PENDING.name())
                .syncPosts(true)
                .syncPages(true)
                .syncMedia(true)
                .autoPublish(false)
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(connection::setConnectedBy);
        }

        connection = connectionRepository.save(connection);

        // Verify connection
        CmsConnectionDto.VerificationResponse verification = verifyConnectionInternal(connection);
        if (verification.getValid()) {
            connection.markConnected();
        } else {
            connection.markError(verification.getMessage());
        }

        connection = connectionRepository.save(connection);

        auditService.log("CMS_CONNECTION_CREATED", "cms_connections", connection.getId(),
                Map.of("cmsType", request.getCmsType().name(), "authType", "api_key"));

        log.info("Created CMS connection for site {} via API Key", siteId);

        return mapToResponse(connection);
    }

    // ==================== OAuth Connection (Wix, Shopify, Webflow) ====================

    /**
     * Initiate OAuth connection flow.
     */
    @Transactional
    public CmsConnectionDto.OAuthInitResponse initiateOAuth(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.OAuthInitRequest request) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Check if connection already exists
        if (connectionRepository.existsByExternalSiteId(siteId)) {
            throw new ConflictException("CMS connection already exists for this site. Disconnect first to reconnect.");
        }

        // Generate state
        String state = UUID.randomUUID().toString();

        // Store state data
        OAuthStateData stateData = new OAuthStateData(
                organizationId,
                siteId,
                request.getCmsType(),
                Instant.now().plus(5, ChronoUnit.MINUTES)
        );
        oauthStates.put(state, stateData);

        // Build authorization URL (platform-specific)
        String authorizationUrl = buildAuthorizationUrl(request.getCmsType(), state, request.getRedirectUrl());

        return CmsConnectionDto.OAuthInitResponse.builder()
                .authorizationUrl(authorizationUrl)
                .state(state)
                .expiresIn(300)
                .build();
    }

    /**
     * Handle OAuth callback.
     */
    @Transactional
    public CmsConnectionDto.Response handleOAuthCallback(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.OAuthCallbackRequest request,
            UUID userId) {

        // Validate state
        OAuthStateData stateData = oauthStates.remove(request.getState());
        if (stateData == null) {
            throw new BusinessException("INVALID_STATE", "Invalid or expired OAuth state");
        }
        if (Instant.now().isAfter(stateData.expiresAt())) {
            throw new BusinessException("EXPIRED_STATE", "OAuth state has expired");
        }
        if (!stateData.organizationId().equals(organizationId) || !stateData.siteId().equals(siteId)) {
            throw new BusinessException("STATE_MISMATCH", "OAuth state does not match request");
        }

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Exchange code for tokens (platform-specific, mocked here)
        OAuthTokens tokens = exchangeCodeForTokens(stateData.cmsType(), request.getCode());

        // Encrypt tokens
        String encryptedAccessToken = encryptionService.encrypt(tokens.accessToken());
        String encryptedRefreshToken = tokens.refreshToken() != null ?
                encryptionService.encrypt(tokens.refreshToken()) : null;

        // Create connection
        CmsConnection connection = CmsConnection.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .cmsType(stateData.cmsType().name())
                .authType(CmsAuthType.OAUTH2.name().toLowerCase())
                .credentials(new HashMap<>())
                .accessToken(encryptedAccessToken)
                .refreshToken(encryptedRefreshToken)
                .tokenExpiresAt(tokens.expiresAt())
                .apiBaseUrl(buildDefaultApiUrl(site.getSiteUrl(), stateData.cmsType()))
                .status(CmsConnectionStatus.CONNECTED.name())
                .lastVerifiedAt(Instant.now())
                .syncPosts(true)
                .syncPages(true)
                .syncMedia(true)
                .autoPublish(false)
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(connection::setConnectedBy);
        }

        connection = connectionRepository.save(connection);

        auditService.log("CMS_CONNECTION_CREATED", "cms_connections", connection.getId(),
                Map.of("cmsType", stateData.cmsType().name(), "authType", "oauth2"));

        log.info("Created CMS connection for site {} via OAuth", siteId);

        return mapToResponse(connection);
    }

    // ==================== Connection Management ====================

    /**
     * Verify connection status.
     */
    @Transactional
    public CmsConnectionDto.VerificationResponse verifyConnection(UUID organizationId, UUID siteId) {
        CmsConnection connection = findConnectionOrThrow(organizationId, siteId);
        CmsConnectionDto.VerificationResponse verification = verifyConnectionInternal(connection);

        if (verification.getValid()) {
            connection.markConnected();
        } else {
            connection.markError(verification.getMessage());
        }
        connectionRepository.save(connection);

        return verification;
    }

    /**
     * Update connection settings.
     */
    @Transactional
    public CmsConnectionDto.Response updateSettings(
            UUID organizationId,
            UUID siteId,
            CmsConnectionDto.UpdateSettingsRequest request) {

        CmsConnection connection = findConnectionOrThrow(organizationId, siteId);

        if (request.getSyncPosts() != null) {
            connection.setSyncPosts(request.getSyncPosts());
        }
        if (request.getSyncPages() != null) {
            connection.setSyncPages(request.getSyncPages());
        }
        if (request.getSyncMedia() != null) {
            connection.setSyncMedia(request.getSyncMedia());
        }
        if (request.getSyncCategories() != null) {
            connection.setSyncCategories(request.getSyncCategories());
        }
        if (request.getAutoPublish() != null) {
            connection.setAutoPublish(request.getAutoPublish());
        }

        connection = connectionRepository.save(connection);

        log.info("Updated CMS connection settings for site {}", siteId);

        return mapToResponse(connection);
    }

    /**
     * Refresh OAuth token.
     */
    @Transactional
    public CmsConnectionDto.TokenRefreshResponse refreshToken(UUID organizationId, UUID siteId) {
        CmsConnection connection = findConnectionOrThrow(organizationId, siteId);

        if (connection.getRefreshToken() == null) {
            return CmsConnectionDto.TokenRefreshResponse.builder()
                    .success(false)
                    .errorMessage("No refresh token available")
                    .build();
        }

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
        CmsClient.TokenRefreshResult result = client.refreshToken(connection);

        if (result.success()) {
            if (result.newAccessToken() != null) {
                connection.setAccessToken(encryptionService.encrypt(result.newAccessToken()));
            }
            if (result.newRefreshToken() != null) {
                connection.setRefreshToken(encryptionService.encrypt(result.newRefreshToken()));
            }
            if (result.expiresAt() != null) {
                connection.setTokenExpiresAt(result.expiresAt());
            }
            connectionRepository.save(connection);

            log.info("Refreshed OAuth token for connection {}", connection.getId());
        }

        return CmsConnectionDto.TokenRefreshResponse.builder()
                .success(result.success())
                .newExpiresAt(result.expiresAt())
                .errorMessage(result.errorMessage())
                .build();
    }

    /**
     * Disconnect CMS.
     */
    @Transactional
    public void disconnect(UUID organizationId, UUID siteId) {
        CmsConnection connection = findConnectionOrThrow(organizationId, siteId);

        connectionRepository.delete(connection);

        auditService.log("CMS_CONNECTION_DELETED", "cms_connections", connection.getId(),
                Map.of("cmsType", connection.getCmsType()));

        log.info("Disconnected CMS for site {}", siteId);
    }

    // ==================== Scheduled Tasks ====================

    /**
     * Refresh expiring tokens every hour.
     */
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void refreshExpiringTokens() {
        Instant threshold = Instant.now().plus(24, ChronoUnit.HOURS);
        List<CmsConnection> expiringConnections = connectionRepository.findConnectionsNeedingTokenRefresh(threshold);

        for (CmsConnection connection : expiringConnections) {
            try {
                CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
                CmsClient.TokenRefreshResult result = client.refreshToken(connection);

                if (result.success()) {
                    if (result.newAccessToken() != null) {
                        connection.setAccessToken(encryptionService.encrypt(result.newAccessToken()));
                    }
                    if (result.newRefreshToken() != null) {
                        connection.setRefreshToken(encryptionService.encrypt(result.newRefreshToken()));
                    }
                    if (result.expiresAt() != null) {
                        connection.setTokenExpiresAt(result.expiresAt());
                    }
                    connectionRepository.save(connection);
                } else {
                    log.warn("Failed to auto-refresh token for connection {}: {}",
                            connection.getId(), result.errorMessage());
                }
            } catch (Exception e) {
                log.error("Error auto-refreshing token for connection {}", connection.getId(), e);
            }
        }

        if (!expiringConnections.isEmpty()) {
            log.info("Processed {} expiring CMS connection tokens", expiringConnections.size());
        }
    }

    // ==================== Internal Helpers ====================

    private ExternalSite findSiteOrThrow(UUID organizationId, UUID siteId) {
        return siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private CmsConnection findConnectionOrThrow(UUID organizationId, UUID siteId) {
        return connectionRepository.findByExternalSiteIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("CMS connection not found for this site"));
    }

    private CmsConnectionDto.VerificationResponse verifyConnectionInternal(CmsConnection connection) {
        try {
            // Decrypt credentials for verification
            CmsConnection decryptedConnection = decryptConnectionForUse(connection);

            CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
            return client.verifyConnection(decryptedConnection);
        } catch (Exception e) {
            log.error("Connection verification error: {}", e.getMessage());
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Verification error: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Decrypt connection credentials for API use.
     * Returns a copy with decrypted values - original connection is not modified.
     */
    public CmsConnection decryptConnectionForUse(CmsConnection connection) {
        Map<String, Object> decryptedCredentials = new HashMap<>();
        for (Map.Entry<String, Object> entry : connection.getCredentials().entrySet()) {
            String value = String.valueOf(entry.getValue());
            // Only decrypt if the value appears to be encrypted (valid base64 with sufficient length)
            if (encryptionService.isEncrypted(value)) {
                try {
                    decryptedCredentials.put(entry.getKey(), encryptionService.decrypt(value));
                } catch (Exception e) {
                    log.warn("Failed to decrypt credential '{}', using original value", entry.getKey());
                    decryptedCredentials.put(entry.getKey(), value);
                }
            } else {
                // Value is not encrypted (e.g., username), use as-is
                decryptedCredentials.put(entry.getKey(), value);
            }
        }

        CmsConnection copy = CmsConnection.builder()
                .id(connection.getId())
                .organization(connection.getOrganization())
                .externalSite(connection.getExternalSite())
                .cmsType(connection.getCmsType())
                .authType(connection.getAuthType())
                .credentials(decryptedCredentials)
                .accessToken(connection.getAccessToken() != null && encryptionService.isEncrypted(connection.getAccessToken()) ?
                        encryptionService.decrypt(connection.getAccessToken()) : connection.getAccessToken())
                .refreshToken(connection.getRefreshToken() != null && encryptionService.isEncrypted(connection.getRefreshToken()) ?
                        encryptionService.decrypt(connection.getRefreshToken()) : connection.getRefreshToken())
                .tokenExpiresAt(connection.getTokenExpiresAt())
                .apiBaseUrl(connection.getApiBaseUrl())
                .apiVersion(connection.getApiVersion())
                .status(connection.getStatus())
                .syncPosts(connection.getSyncPosts())
                .syncPages(connection.getSyncPages())
                .syncMedia(connection.getSyncMedia())
                .syncCategories(connection.getSyncCategories())
                .autoPublish(connection.getAutoPublish())
                .build();

        return copy;
    }

    private CmsConnectionDto.Response mapToResponse(CmsConnection connection) {
        ExternalSite site = connection.getExternalSite();

        CmsClient client = cmsClientFactory.getClient(connection.getCmsType());
        CmsConnectionDto.Capabilities capabilities = client.getCapabilities(connection);

        return CmsConnectionDto.Response.builder()
                .id(connection.getId())
                .externalSiteId(site.getId())
                .siteName(site.getName())
                .siteUrl(site.getSiteUrl())
                .cmsType(connection.getCmsType())
                .authType(connection.getAuthType())
                .status(connection.getStatus())
                .apiBaseUrl(connection.getApiBaseUrl())
                .apiVersion(connection.getApiVersion())
                .lastVerifiedAt(connection.getLastVerifiedAt())
                .errorMessage(connection.getErrorMessage())
                .capabilities(capabilities)
                .syncSettings(CmsConnectionDto.SyncSettings.builder()
                        .syncPosts(connection.getSyncPosts())
                        .syncPages(connection.getSyncPages())
                        .syncMedia(connection.getSyncMedia())
                        .syncCategories(connection.getSyncCategories())
                        .autoPublish(connection.getAutoPublish())
                        .build())
                .createdAt(connection.getCreatedAt())
                .updatedAt(connection.getUpdatedAt())
                .build();
    }

    private String buildDefaultApiUrl(String siteUrl, ExternalSiteType cmsType) {
        return switch (cmsType) {
            case WORDPRESS -> siteUrl + "/wp-json/wp/v2";
            case GHOST -> siteUrl + "/ghost/api/admin";
            case SHOPIFY -> siteUrl + "/admin/api/2024-01";
            case WEBFLOW -> "https://api.webflow.com";
            case WIX -> "https://www.wixapis.com";
            default -> siteUrl;
        };
    }

    private String buildAuthorizationUrl(ExternalSiteType cmsType, String state, String redirectUrl) {
        // In production, these would use actual OAuth client IDs and configurations
        return switch (cmsType) {
            case WIX -> String.format(
                    "https://www.wix.com/oauth/authorize?response_type=code&client_id=%s&redirect_uri=%s&state=%s",
                    "wix_client_id", redirectUrl, state);
            case SHOPIFY -> String.format(
                    "https://accounts.shopify.com/oauth/authorize?response_type=code&client_id=%s&redirect_uri=%s&state=%s",
                    "shopify_client_id", redirectUrl, state);
            case WEBFLOW -> String.format(
                    "https://webflow.com/oauth/authorize?response_type=code&client_id=%s&redirect_uri=%s&state=%s",
                    "webflow_client_id", redirectUrl, state);
            default -> throw new BusinessException("OAUTH_NOT_SUPPORTED",
                    "OAuth is not supported for CMS type: " + cmsType);
        };
    }

    private OAuthTokens exchangeCodeForTokens(ExternalSiteType cmsType, String code) {
        // In production, this would call the platform's token endpoint
        // For now, return mock tokens
        log.info("Exchanging OAuth code for tokens on {}", cmsType);
        return new OAuthTokens(
                "mock_access_token_" + UUID.randomUUID(),
                "mock_refresh_token_" + UUID.randomUUID(),
                Instant.now().plus(60, ChronoUnit.DAYS)
        );
    }

    // ==================== Internal Records ====================

    private record OAuthStateData(
            UUID organizationId,
            UUID siteId,
            ExternalSiteType cmsType,
            Instant expiresAt
    ) {}

    private record OAuthTokens(
            String accessToken,
            String refreshToken,
            Instant expiresAt
    ) {}
}
