package com.growlyt.module.external.service.social;

import com.fasterxml.jackson.core.type.TypeReference;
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
 * YouTube API client for OAuth and data retrieval.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class YouTubeClient implements ExtendedSocialClient {

    private static final String PLATFORM = "youtube";
    private static final String AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String API_BASE = "https://www.googleapis.com/youtube/v3";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.social.youtube.client-id:}")
    private String clientId;

    @Value("${growlyt.social.youtube.client-secret:}")
    private String clientSecret;

    @Override
    public String getPlatform() {
        return PLATFORM;
    }

    @Override
    public ExtendedSocialAccountDto.AuthorizationUrl getAuthorizationUrl(String redirectUrl, String state, String... scopes) {
        String defaultScopes = "https://www.googleapis.com/auth/youtube.readonly " +
                "https://www.googleapis.com/auth/youtube.upload " +
                "https://www.googleapis.com/auth/yt-analytics.readonly";

        String scopeString = scopes.length > 0 ? String.join(" ", scopes) : defaultScopes;

        String authUrl = UriComponentsBuilder.fromUriString(AUTH_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUrl)
                .queryParam("response_type", "code")
                .queryParam("scope", scopeString)
                .queryParam("access_type", "offline")
                .queryParam("prompt", "consent")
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
            return new TokenResponse(
                    json.path("access_token").asText(),
                    json.path("refresh_token").asText(null),
                    json.path("expires_in").asLong(),
                    json.path("token_type").asText(),
                    json.path("scope").asText()
            );
        } catch (Exception e) {
            log.error("Failed to exchange YouTube code for tokens", e);
            throw new RuntimeException("Failed to authenticate with YouTube", e);
        }
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("refresh_token", refreshToken);
            body.add("grant_type", "refresh_token");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(TOKEN_URL, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            return new TokenResponse(
                    json.path("access_token").asText(),
                    refreshToken, // YouTube doesn't return new refresh token
                    json.path("expires_in").asLong(),
                    json.path("token_type").asText(),
                    json.path("scope").asText()
            );
        } catch (Exception e) {
            log.error("Failed to refresh YouTube token", e);
            throw new RuntimeException("Failed to refresh YouTube token", e);
        }
    }

    @Override
    public ProfileInfo getProfile(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/channels?part=snippet,statistics,contentDetails&mine=true";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode channel = json.path("items").get(0);
            JsonNode snippet = channel.path("snippet");
            JsonNode contentDetails = channel.path("contentDetails");

            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("channelId", channel.path("id").asText());
            additionalData.put("uploadPlaylistId", contentDetails.path("relatedPlaylists").path("uploads").asText());
            additionalData.put("customUrl", snippet.path("customUrl").asText());
            additionalData.put("description", snippet.path("description").asText());

            return new ProfileInfo(
                    channel.path("id").asText(),
                    snippet.path("title").asText(),
                    snippet.path("customUrl").asText(),
                    snippet.path("thumbnails").path("default").path("url").asText(),
                    additionalData
            );
        } catch (Exception e) {
            log.error("Failed to get YouTube profile", e);
            throw new RuntimeException("Failed to get YouTube profile", e);
        }
    }

    @Override
    public AccountStats getStats(String accessToken, String channelId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/channels?part=statistics&id=" + channelId;
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode stats = json.path("items").get(0).path("statistics");

            Map<String, Object> additionalStats = new HashMap<>();
            additionalStats.put("viewCount", stats.path("viewCount").asLong());
            additionalStats.put("hiddenSubscriberCount", stats.path("hiddenSubscriberCount").asBoolean());

            return new AccountStats(
                    stats.path("subscriberCount").asInt(),
                    0, // YouTube doesn't have following count
                    stats.path("videoCount").asInt(),
                    additionalStats
            );
        } catch (Exception e) {
            log.error("Failed to get YouTube stats", e);
            throw new RuntimeException("Failed to get YouTube stats", e);
        }
    }

    @Override
    public boolean verifyConnection(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/channels?part=id&mine=true";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("YouTube connection verification failed", e);
            return false;
        }
    }
}
