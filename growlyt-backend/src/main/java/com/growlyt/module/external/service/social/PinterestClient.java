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
 * Pinterest API client for OAuth and data retrieval.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PinterestClient implements ExtendedSocialClient {

    private static final String PLATFORM = "pinterest";
    private static final String AUTH_URL = "https://www.pinterest.com/oauth/";
    private static final String TOKEN_URL = "https://api.pinterest.com/v5/oauth/token";
    private static final String API_BASE = "https://api.pinterest.com/v5";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.social.pinterest.client-id:}")
    private String clientId;

    @Value("${growlyt.social.pinterest.client-secret:}")
    private String clientSecret;

    @Override
    public String getPlatform() {
        return PLATFORM;
    }

    @Override
    public ExtendedSocialAccountDto.AuthorizationUrl getAuthorizationUrl(String redirectUrl, String state, String... scopes) {
        String defaultScopes = "boards:read,boards:write,pins:read,pins:write,user_accounts:read";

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
            headers.setBasicAuth(clientId, clientSecret);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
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
            log.error("Failed to exchange Pinterest code for tokens", e);
            throw new RuntimeException("Failed to authenticate with Pinterest", e);
        }
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setBasicAuth(clientId, clientSecret);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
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
            log.error("Failed to refresh Pinterest token", e);
            throw new RuntimeException("Failed to refresh Pinterest token", e);
        }
    }

    @Override
    public ProfileInfo getProfile(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/user_account";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());

            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("accountType", json.path("account_type").asText());
            additionalData.put("websiteUrl", json.path("website_url").asText());
            additionalData.put("profileImage", json.path("profile_image").asText());

            return new ProfileInfo(
                    json.path("id").asText(),
                    json.path("business_name").asText(json.path("username").asText()),
                    "@" + json.path("username").asText(),
                    json.path("profile_image").asText(),
                    additionalData
            );
        } catch (Exception e) {
            log.error("Failed to get Pinterest profile", e);
            throw new RuntimeException("Failed to get Pinterest profile", e);
        }
    }

    @Override
    public AccountStats getStats(String accessToken, String userId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            // Get user account stats
            String url = API_BASE + "/user_account";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());

            // Get pins count from boards
            String boardsUrl = API_BASE + "/boards";
            ResponseEntity<String> boardsResponse = restTemplate.exchange(boardsUrl, HttpMethod.GET, request, String.class);
            JsonNode boardsJson = objectMapper.readTree(boardsResponse.getBody());

            int totalPins = 0;
            int boardCount = 0;
            if (boardsJson.has("items")) {
                for (JsonNode board : boardsJson.path("items")) {
                    totalPins += board.path("pin_count").asInt();
                    boardCount++;
                }
            }

            Map<String, Object> additionalStats = new HashMap<>();
            additionalStats.put("monthlyViews", json.path("monthly_views").asLong());
            additionalStats.put("boardCount", boardCount);

            return new AccountStats(
                    json.path("follower_count").asInt(),
                    json.path("following_count").asInt(),
                    totalPins,
                    additionalStats
            );
        } catch (Exception e) {
            log.error("Failed to get Pinterest stats", e);
            throw new RuntimeException("Failed to get Pinterest stats", e);
        }
    }

    @Override
    public boolean verifyConnection(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            String url = API_BASE + "/user_account";
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("Pinterest connection verification failed", e);
            return false;
        }
    }
}
