package com.growlyt.module.ads.integration;

import com.growlyt.module.ads.dto.OAuthCallbackResult;
import com.growlyt.module.ads.dto.OAuthUrlResponse;
import com.growlyt.module.ads.entity.AdPlatform;
import com.growlyt.module.ads.entity.AdPlatformConnection;
import com.growlyt.module.ads.repository.AdPlatformConnectionRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Meta (Facebook/Instagram) Ads OAuth 2.0 integration service.
 * Handles authentication flow for connecting Meta Business accounts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetaAdsOAuthService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final OrganizationRepository organizationRepository;
    private final RestTemplate restTemplate;

    @Value("${growlyt.ads.meta.app-id:}")
    private String appId;

    @Value("${growlyt.ads.meta.app-secret:}")
    private String appSecret;

    @Value("${growlyt.ads.meta.redirect-uri:${META_ADS_REDIRECT_URI:http://localhost:3000/api/ads/oauth/meta/callback}}")
    private String redirectUri;

    private static final String AUTH_URL = "https://www.facebook.com/v19.0/dialog/oauth";
    private static final String TOKEN_URL = "https://graph.facebook.com/v19.0/oauth/access_token";
    private static final String GRAPH_API_BASE = "https://graph.facebook.com/v19.0";

    // Meta Marketing API permissions
    private static final String SCOPE = "ads_management,ads_read,business_management,pages_read_engagement";

    /**
     * Generate OAuth authorization URL for Meta Ads.
     */
    public OAuthUrlResponse getAuthorizationUrl(UUID organizationId) {
        String state = generateState(organizationId);

        String authUrl = AUTH_URL +
            "?client_id=" + urlEncode(appId) +
            "&redirect_uri=" + urlEncode(redirectUri) +
            "&response_type=code" +
            "&scope=" + urlEncode(SCOPE) +
            "&state=" + urlEncode(state);

        return OAuthUrlResponse.builder()
            .platform(AdPlatform.META.name())
            .authUrl(authUrl)
            .state(state)
            .expiresIn(600) // 10 minutes
            .build();
    }

    /**
     * Handle OAuth callback and exchange code for tokens.
     */
    @Transactional
    public OAuthCallbackResult handleCallback(String code, String state) {
        try {
            UUID organizationId = extractOrganizationId(state);

            Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

            // Exchange code for short-lived token
            Map<String, Object> tokenResponse = exchangeCodeForTokens(code);

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                return OAuthCallbackResult.builder()
                    .success(false)
                    .error("Failed to obtain access token from Meta")
                    .platform(AdPlatform.META.name())
                    .build();
            }

            String shortLivedToken = (String) tokenResponse.get("access_token");

            // Exchange short-lived token for long-lived token
            Map<String, Object> longLivedResponse = exchangeForLongLivedToken(shortLivedToken);
            String accessToken = longLivedResponse != null ?
                (String) longLivedResponse.get("access_token") : shortLivedToken;
            Integer expiresIn = longLivedResponse != null ?
                (Integer) longLivedResponse.get("expires_in") : 3600;

            // Get user and ad accounts info
            Map<String, Object> userInfo = getUserInfo(accessToken);
            String userId = userInfo != null ? (String) userInfo.get("id") : "unknown";
            String userName = userInfo != null ? (String) userInfo.get("name") : "Meta User";

            // Get accessible ad accounts
            List<Map<String, Object>> adAccounts = getAdAccounts(accessToken);
            String accountId = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("account_id") : userId;
            String accountName = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("name") : userName;

            // Create or update connection
            AdPlatformConnection connection = connectionRepository
                .findByOrganizationIdAndPlatform(organizationId, AdPlatform.META.name())
                .orElse(AdPlatformConnection.builder()
                    .organization(org)
                    .platform(AdPlatform.META.name())
                    .build());

            connection.setAccountId(accountId);
            connection.setAccountName(accountName);
            connection.setAccessToken(accessToken);
            connection.setTokenExpiresAt(Instant.now().plus(expiresIn, ChronoUnit.SECONDS));
            connection.setIsConnected(true);
            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);

            connectionRepository.save(connection);

            log.info("Successfully connected Meta Ads account {} for organization {}",
                accountId, organizationId);

            return OAuthCallbackResult.builder()
                .success(true)
                .platform(AdPlatform.META.name())
                .accountId(accountId)
                .accountName(accountName)
                .connectionId(connection.getId().toString())
                .build();

        } catch (Exception e) {
            log.error("Error handling Meta Ads OAuth callback", e);
            return OAuthCallbackResult.builder()
                .success(false)
                .error("Failed to connect Meta Ads: " + e.getMessage())
                .platform(AdPlatform.META.name())
                .build();
        }
    }

    /**
     * Refresh access token (Meta long-lived tokens typically last 60 days).
     */
    @Transactional
    public boolean refreshAccessToken(UUID connectionId) {
        try {
            AdPlatformConnection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

            if (connection.getAccessToken() == null) {
                log.warn("No access token available for connection {}", connectionId);
                return false;
            }

            // For Meta, we exchange the existing token for a new long-lived token
            String url = GRAPH_API_BASE + "/oauth/access_token" +
                "?grant_type=fb_exchange_token" +
                "&client_id=" + urlEncode(appId) +
                "&client_secret=" + urlEncode(appSecret) +
                "&fb_exchange_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> tokenData = response.getBody();
                String newAccessToken = (String) tokenData.get("access_token");
                Integer expiresIn = tokenData.get("expires_in") != null ?
                    ((Number) tokenData.get("expires_in")).intValue() : 5184000; // 60 days default

                connection.setAccessToken(newAccessToken);
                connection.setTokenExpiresAt(Instant.now().plus(expiresIn, ChronoUnit.SECONDS));
                connectionRepository.save(connection);

                log.info("Successfully refreshed access token for Meta connection {}", connectionId);
                return true;
            }

            return false;

        } catch (Exception e) {
            log.error("Error refreshing Meta access token for connection {}", connectionId, e);
            return false;
        }
    }

    /**
     * Exchange authorization code for tokens.
     */
    private Map<String, Object> exchangeCodeForTokens(String code) {
        try {
            String url = TOKEN_URL +
                "?client_id=" + urlEncode(appId) +
                "&client_secret=" + urlEncode(appSecret) +
                "&redirect_uri=" + urlEncode(redirectUri) +
                "&code=" + urlEncode(code);

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            return null;

        } catch (Exception e) {
            log.error("Error exchanging code for tokens", e);
            return null;
        }
    }

    /**
     * Exchange short-lived token for long-lived token.
     */
    private Map<String, Object> exchangeForLongLivedToken(String shortLivedToken) {
        try {
            String url = GRAPH_API_BASE + "/oauth/access_token" +
                "?grant_type=fb_exchange_token" +
                "&client_id=" + urlEncode(appId) +
                "&client_secret=" + urlEncode(appSecret) +
                "&fb_exchange_token=" + urlEncode(shortLivedToken);

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            return null;

        } catch (Exception e) {
            log.error("Error exchanging for long-lived token", e);
            return null;
        }
    }

    /**
     * Get user info from Meta Graph API.
     */
    private Map<String, Object> getUserInfo(String accessToken) {
        try {
            String url = GRAPH_API_BASE + "/me?fields=id,name,email&access_token=" + urlEncode(accessToken);

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            return Collections.emptyMap();

        } catch (Exception e) {
            log.error("Error getting user info", e);
            return Collections.emptyMap();
        }
    }

    /**
     * Get accessible ad accounts from Meta.
     */
    private List<Map<String, Object>> getAdAccounts(String accessToken) {
        try {
            String url = GRAPH_API_BASE + "/me/adaccounts" +
                "?fields=account_id,name,account_status,currency,timezone_name" +
                "&access_token=" + urlEncode(accessToken);

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error getting Meta ad accounts: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Generate state parameter for OAuth.
     */
    private String generateState(UUID organizationId) {
        return organizationId.toString() + ":" + UUID.randomUUID().toString();
    }

    /**
     * Extract organization ID from state parameter.
     */
    private UUID extractOrganizationId(String state) {
        String[] parts = state.split(":");
        if (parts.length < 1) {
            throw new IllegalArgumentException("Invalid state parameter");
        }
        return UUID.fromString(parts[0]);
    }

    /**
     * URL encode a string.
     */
    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Check if Meta integration is configured.
     */
    public boolean isConfigured() {
        return appId != null && !appId.isEmpty() &&
               appSecret != null && !appSecret.isEmpty();
    }
}
