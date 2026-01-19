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
 * Google Ads OAuth 2.0 integration service.
 * Handles authentication flow for connecting Google Ads accounts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleAdsOAuthService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final OrganizationRepository organizationRepository;
    private final RestTemplate restTemplate;

    @Value("${growlyt.ads.google.client-id:}")
    private String clientId;

    @Value("${growlyt.ads.google.client-secret:}")
    private String clientSecret;

    @Value("${growlyt.ads.google.redirect-uri:${GOOGLE_ADS_REDIRECT_URI:http://localhost:3000/api/ads/oauth/google/callback}}")
    private String redirectUri;

    @Value("${growlyt.ads.google.developer-token:}")
    private String developerToken;

    private static final String AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v2/userinfo";
    private static final String ADS_API_BASE = "https://googleads.googleapis.com/v17";

    // Google Ads API scopes
    private static final String SCOPE = "https://www.googleapis.com/auth/adwords " +
                                        "https://www.googleapis.com/auth/userinfo.email";

    /**
     * Generate OAuth authorization URL for Google Ads.
     */
    public OAuthUrlResponse getAuthorizationUrl(UUID organizationId) {
        String state = generateState(organizationId);

        String authUrl = AUTH_URL +
            "?client_id=" + urlEncode(clientId) +
            "&redirect_uri=" + urlEncode(redirectUri) +
            "&response_type=code" +
            "&scope=" + urlEncode(SCOPE) +
            "&access_type=offline" +
            "&prompt=consent" +
            "&state=" + urlEncode(state);

        return OAuthUrlResponse.builder()
            .platform(AdPlatform.GOOGLE_ADS.name())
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

            // Exchange code for tokens
            Map<String, Object> tokenResponse = exchangeCodeForTokens(code);

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                return OAuthCallbackResult.builder()
                    .success(false)
                    .error("Failed to obtain access token from Google")
                    .platform(AdPlatform.GOOGLE_ADS.name())
                    .build();
            }

            String accessToken = (String) tokenResponse.get("access_token");
            String refreshToken = (String) tokenResponse.get("refresh_token");
            Integer expiresIn = (Integer) tokenResponse.get("expires_in");

            // Get user info to identify the account
            Map<String, Object> userInfo = getUserInfo(accessToken);
            String email = userInfo != null ? (String) userInfo.get("email") : "unknown";

            // Get accessible Google Ads accounts
            List<Map<String, Object>> adAccounts = getAccessibleAccounts(accessToken);
            String accountId = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("customerId") : email;
            String accountName = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("descriptiveName") : email;

            // Create or update connection
            AdPlatformConnection connection = connectionRepository
                .findByOrganizationIdAndPlatform(organizationId, AdPlatform.GOOGLE_ADS.name())
                .orElse(AdPlatformConnection.builder()
                    .organization(org)
                    .platform(AdPlatform.GOOGLE_ADS.name())
                    .build());

            connection.setAccountId(accountId);
            connection.setAccountName(accountName);
            connection.setAccessToken(accessToken);
            connection.setRefreshToken(refreshToken);
            connection.setTokenExpiresAt(Instant.now().plus(expiresIn, ChronoUnit.SECONDS));
            connection.setIsConnected(true);
            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);

            connectionRepository.save(connection);

            log.info("Successfully connected Google Ads account {} for organization {}",
                accountId, organizationId);

            return OAuthCallbackResult.builder()
                .success(true)
                .platform(AdPlatform.GOOGLE_ADS.name())
                .accountId(accountId)
                .accountName(accountName)
                .connectionId(connection.getId().toString())
                .build();

        } catch (Exception e) {
            log.error("Error handling Google Ads OAuth callback", e);
            return OAuthCallbackResult.builder()
                .success(false)
                .error("Failed to connect Google Ads: " + e.getMessage())
                .platform(AdPlatform.GOOGLE_ADS.name())
                .build();
        }
    }

    /**
     * Refresh access token using refresh token.
     */
    @Transactional
    public boolean refreshAccessToken(UUID connectionId) {
        try {
            AdPlatformConnection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

            if (connection.getRefreshToken() == null) {
                log.warn("No refresh token available for connection {}", connectionId);
                return false;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("refresh_token", connection.getRefreshToken());
            body.add("grant_type", "refresh_token");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(TOKEN_URL, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> tokenData = response.getBody();
                String newAccessToken = (String) tokenData.get("access_token");
                Integer expiresIn = (Integer) tokenData.get("expires_in");

                connection.setAccessToken(newAccessToken);
                connection.setTokenExpiresAt(Instant.now().plus(expiresIn, ChronoUnit.SECONDS));
                connectionRepository.save(connection);

                log.info("Successfully refreshed access token for connection {}", connectionId);
                return true;
            }

            return false;

        } catch (Exception e) {
            log.error("Error refreshing Google Ads access token for connection {}", connectionId, e);
            return false;
        }
    }

    /**
     * Exchange authorization code for tokens.
     */
    private Map<String, Object> exchangeCodeForTokens(String code) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("code", code);
            body.add("redirect_uri", redirectUri);
            body.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(TOKEN_URL, request, Map.class);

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
     * Get user info from Google.
     */
    private Map<String, Object> getUserInfo(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                USERINFO_URL,
                HttpMethod.GET,
                request,
                Map.class
            );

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
     * Get accessible Google Ads accounts.
     * In a real implementation, this would call the Google Ads API.
     */
    private List<Map<String, Object>> getAccessibleAccounts(String accessToken) {
        try {
            // Note: In production, this would call:
            // GET https://googleads.googleapis.com/v17/customers:listAccessibleCustomers
            // with proper headers including developer-token

            if (developerToken == null || developerToken.isEmpty()) {
                log.warn("Google Ads developer token not configured - returning empty account list");
                return Collections.emptyList();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.set("developer-token", developerToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);

            // This is a simplified implementation - real API has different response structure
            ResponseEntity<Map> response = restTemplate.exchange(
                ADS_API_BASE + "/customers:listAccessibleCustomers",
                HttpMethod.GET,
                request,
                Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<String> customerIds = (List<String>) response.getBody().get("resourceNames");
                if (customerIds != null) {
                    return customerIds.stream()
                        .map(id -> {
                            Map<String, Object> account = new HashMap<>();
                            account.put("customerId", id.replace("customers/", ""));
                            account.put("descriptiveName", "Google Ads Account");
                            return account;
                        })
                        .toList();
                }
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error getting accessible Google Ads accounts: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Generate state parameter for OAuth (includes organization ID for callback).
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
     * Check if Google Ads integration is configured.
     */
    public boolean isConfigured() {
        return clientId != null && !clientId.isEmpty() &&
               clientSecret != null && !clientSecret.isEmpty();
    }
}
