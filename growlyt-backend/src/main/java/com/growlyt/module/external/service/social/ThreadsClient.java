package com.growlyt.module.external.service.social;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.external.dto.ExtendedSocialAccountDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Threads API client for OAuth and data retrieval.
 * Note: Threads uses Instagram's API infrastructure through Meta.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ThreadsClient implements ExtendedSocialClient {

    private static final String PLATFORM = "threads";
    private static final String AUTH_URL = "https://threads.net/oauth/authorize";
    private static final String TOKEN_URL = "https://graph.threads.net/oauth/access_token";
    private static final String API_BASE = "https://graph.threads.net/v1.0";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.social.threads.client-id:}")
    private String clientId;

    @Value("${growlyt.social.threads.client-secret:}")
    private String clientSecret;

    @Override
    public String getPlatform() {
        return PLATFORM;
    }

    @Override
    public ExtendedSocialAccountDto.AuthorizationUrl getAuthorizationUrl(String redirectUrl, String state, String... scopes) {
        String defaultScopes = "threads_basic,threads_content_publish,threads_manage_insights,threads_manage_replies,threads_read_replies";

        String scopeString = scopes.length > 0 ? String.join(",", scopes) : defaultScopes;

        String authUrl = UriComponentsBuilder.fromUriString(AUTH_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUrl)
                .queryParam("response_type", "code")
                .queryParam("scope", scopeString)
                .queryParam("state", state)
                .build()
                .toUriString();

        return ExtendedSocialAccountDto.AuthorizationUrl.builder()
                .authUrl(authUrl)
                .state(state)
                .platform(PLATFORM)
                .expiresAt(Instant.now().plusSeconds(600))
                .build();
    }

    @Override
    public TokenResponse exchangeCodeForTokens(String code, String redirectUrl) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("code", code);
            body.add("redirect_uri", redirectUrl);
            body.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(TOKEN_URL, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());

            // Exchange short-lived token for long-lived token
            String shortLivedToken = json.path("access_token").asText();
            return exchangeForLongLivedToken(shortLivedToken);
        } catch (Exception e) {
            log.error("Failed to exchange Threads code for tokens", e);
            throw new RuntimeException("Failed to authenticate with Threads", e);
        }
    }

    private TokenResponse exchangeForLongLivedToken(String shortLivedToken) {
        try {
            String url = UriComponentsBuilder.fromUriString(API_BASE + "/access_token")
                    .queryParam("grant_type", "th_exchange_token")
                    .queryParam("client_secret", clientSecret)
                    .queryParam("access_token", shortLivedToken)
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            return new TokenResponse(
                    json.path("access_token").asText(),
                    null, // Threads doesn't use refresh tokens, uses long-lived tokens
                    json.path("expires_in").asLong(),
                    "Bearer",
                    null
            );
        } catch (Exception e) {
            log.error("Failed to exchange for long-lived Threads token", e);
            throw new RuntimeException("Failed to get long-lived Threads token", e);
        }
    }

    @Override
    public TokenResponse refreshToken(String accessToken) {
        try {
            // Threads uses token refresh through access_token endpoint
            String url = UriComponentsBuilder.fromUriString(API_BASE + "/refresh_access_token")
                    .queryParam("grant_type", "th_refresh_token")
                    .queryParam("access_token", accessToken)
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            return new TokenResponse(
                    json.path("access_token").asText(),
                    null,
                    json.path("expires_in").asLong(),
                    "Bearer",
                    null
            );
        } catch (Exception e) {
            log.error("Failed to refresh Threads token", e);
            throw new RuntimeException("Failed to refresh Threads token", e);
        }
    }

    @Override
    public ProfileInfo getProfile(String accessToken) {
        try {
            String url = UriComponentsBuilder.fromUriString(API_BASE + "/me")
                    .queryParam("fields", "id,username,name,threads_profile_picture_url,threads_biography")
                    .queryParam("access_token", accessToken)
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("biography", json.path("threads_biography").asText());

            return new ProfileInfo(
                    json.path("id").asText(),
                    json.path("name").asText(json.path("username").asText()),
                    "@" + json.path("username").asText(),
                    json.path("threads_profile_picture_url").asText(),
                    additionalData
            );
        } catch (Exception e) {
            log.error("Failed to get Threads profile", e);
            throw new RuntimeException("Failed to get Threads profile", e);
        }
    }

    @Override
    public AccountStats getStats(String accessToken, String userId) {
        try {
            // Get insights for the user
            String url = UriComponentsBuilder.fromUriString(API_BASE + "/" + userId + "/threads_insights")
                    .queryParam("metric", "followers_count,views,likes,replies,reposts,quotes")
                    .queryParam("access_token", accessToken)
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            Map<String, Object> additionalStats = new HashMap<>();
            int followerCount = 0;

            if (json.has("data")) {
                for (JsonNode metric : json.path("data")) {
                    String name = metric.path("name").asText();
                    int value = metric.path("values").get(0).path("value").asInt();

                    if ("followers_count".equals(name)) {
                        followerCount = value;
                    } else {
                        additionalStats.put(name, value);
                    }
                }
            }

            // Get posts count
            String threadsUrl = UriComponentsBuilder.fromUriString(API_BASE + "/" + userId + "/threads")
                    .queryParam("access_token", accessToken)
                    .queryParam("limit", "1")
                    .build()
                    .toUriString();

            // Note: Would need pagination to get actual count

            return new AccountStats(
                    followerCount,
                    0, // Threads doesn't expose following count
                    0, // Would need to paginate through threads
                    additionalStats
            );
        } catch (Exception e) {
            log.error("Failed to get Threads stats", e);
            throw new RuntimeException("Failed to get Threads stats", e);
        }
    }

    @Override
    public boolean verifyConnection(String accessToken) {
        try {
            String url = UriComponentsBuilder.fromUriString(API_BASE + "/me")
                    .queryParam("fields", "id")
                    .queryParam("access_token", accessToken)
                    .build()
                    .toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("Threads connection verification failed", e);
            return false;
        }
    }
}
