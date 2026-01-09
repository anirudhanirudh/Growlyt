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
 * TikTok API client for OAuth and data retrieval.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TikTokClient implements ExtendedSocialClient {

    private static final String PLATFORM = "tiktok";
    private static final String AUTH_URL = "https://www.tiktok.com/v2/auth/authorize/";
    private static final String TOKEN_URL = "https://open.tiktokapis.com/v2/oauth/token/";
    private static final String API_BASE = "https://open.tiktokapis.com/v2";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.social.tiktok.client-key:}")
    private String clientKey;

    @Value("${growlyt.social.tiktok.client-secret:}")
    private String clientSecret;

    @Override
    public String getPlatform() {
        return PLATFORM;
    }

    @Override
    public ExtendedSocialAccountDto.AuthorizationUrl getAuthorizationUrl(String redirectUrl, String state, String... scopes) {
        String defaultScopes = "user.info.basic,user.info.profile,user.info.stats,video.list,video.upload";

        String scopeString = scopes.length > 0 ? String.join(",", scopes) : defaultScopes;

        String authUrl = UriComponentsBuilder.fromUriString(AUTH_URL)
                .queryParam("client_key", clientKey)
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
            body.add("client_key", clientKey);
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
            log.error("Failed to exchange TikTok code for tokens", e);
            throw new RuntimeException("Failed to authenticate with TikTok", e);
        }
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("client_key", clientKey);
            body.add("client_secret", clientSecret);
            body.add("refresh_token", refreshToken);
            body.add("grant_type", "refresh_token");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(TOKEN_URL, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            return new TokenResponse(
                    json.path("access_token").asText(),
                    json.path("refresh_token").asText(refreshToken),
                    json.path("expires_in").asLong(),
                    json.path("token_type").asText(),
                    json.path("scope").asText()
            );
        } catch (Exception e) {
            log.error("Failed to refresh TikTok token", e);
            throw new RuntimeException("Failed to refresh TikTok token", e);
        }
    }

    @Override
    public ProfileInfo getProfile(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/user/info/?fields=open_id,union_id,avatar_url,display_name,username,follower_count,following_count,likes_count,video_count";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode data = json.path("data").path("user");

            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("openId", data.path("open_id").asText());
            additionalData.put("unionId", data.path("union_id").asText());
            additionalData.put("followerCount", data.path("follower_count").asInt());
            additionalData.put("followingCount", data.path("following_count").asInt());
            additionalData.put("likesCount", data.path("likes_count").asInt());
            additionalData.put("videoCount", data.path("video_count").asInt());

            return new ProfileInfo(
                    data.path("open_id").asText(),
                    data.path("display_name").asText(),
                    "@" + data.path("username").asText(),
                    data.path("avatar_url").asText(),
                    additionalData
            );
        } catch (Exception e) {
            log.error("Failed to get TikTok profile", e);
            throw new RuntimeException("Failed to get TikTok profile", e);
        }
    }

    @Override
    public AccountStats getStats(String accessToken, String openId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/user/info/?fields=follower_count,following_count,likes_count,video_count";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode data = json.path("data").path("user");

            Map<String, Object> additionalStats = new HashMap<>();
            additionalStats.put("likesCount", data.path("likes_count").asLong());

            return new AccountStats(
                    data.path("follower_count").asInt(),
                    data.path("following_count").asInt(),
                    data.path("video_count").asInt(),
                    additionalStats
            );
        } catch (Exception e) {
            log.error("Failed to get TikTok stats", e);
            throw new RuntimeException("Failed to get TikTok stats", e);
        }
    }

    @Override
    public boolean verifyConnection(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/user/info/?fields=open_id";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("TikTok connection verification failed", e);
            return false;
        }
    }
}
