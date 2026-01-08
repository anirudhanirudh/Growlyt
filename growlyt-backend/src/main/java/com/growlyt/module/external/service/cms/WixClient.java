package com.growlyt.module.external.service.cms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.CmsConnection;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

/**
 * Wix Headless CMS API client (INT-161).
 * Implements OAuth 2.0 flow and content management via Wix REST APIs.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WixClient implements CmsClient {

    private static final String WIX_AUTH_URL = "https://www.wix.com/oauth/authorize";
    private static final String WIX_TOKEN_URL = "https://www.wixapis.com/oauth/access";
    private static final String WIX_API_BASE = "https://www.wixapis.com";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.cms.wix.client-id:}")
    private String clientId;

    @Value("${growlyt.cms.wix.client-secret:}")
    private String clientSecret;

    @Override
    public String getCmsType() {
        return ExternalSiteType.WIX.name();
    }

    @Override
    public CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Verify by calling the site info endpoint
            String url = WIX_API_BASE + "/site-properties/v4/properties";
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return CmsConnectionDto.VerificationResponse.builder()
                        .valid(true)
                        .status("CONNECTED")
                        .message("Wix connection verified successfully")
                        .capabilities(getCapabilities(connection))
                        .lastVerifiedAt(Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.error("Wix verification failed: {}", e.getMessage());
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Verification failed: " + e.getMessage())
                    .build();
        }

        return CmsConnectionDto.VerificationResponse.builder()
                .valid(false)
                .status("ERROR")
                .message("Could not verify Wix connection")
                .build();
    }

    @Override
    public CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection) {
        return CmsConnectionDto.Capabilities.builder()
                .canPublishPosts(true)
                .canPublishPages(false) // Wix pages are managed differently
                .canUploadMedia(true)
                .canManageCategories(true)
                .canManageTags(true)
                .canSchedulePosts(true)
                .build();
    }

    @Override
    public PublishResult publishPost(CmsConnection connection, PublishRequest request) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Wix Blog uses the blog-posts API
            String url = WIX_API_BASE + "/blog/v3/posts";

            Map<String, Object> postData = buildWixPostBody(request);
            Map<String, Object> body = Map.of("post", postData);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode post = json.path("post");
                return new PublishResult(
                        true,
                        post.path("id").asText(),
                        post.path("url").asText(),
                        null,
                        objectMapper.convertValue(json, Map.class)
                );
            }
        } catch (Exception e) {
            log.error("Wix publish failed: {}", e.getMessage(), e);
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, null, null, "Unknown error during publish", null);
    }

    @Override
    public PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = WIX_API_BASE + "/blog/v3/posts/" + externalId;

            Map<String, Object> postData = buildWixPostBody(request);
            Map<String, Object> body = Map.of("post", postData);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.PATCH,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode post = json.path("post");
                return new PublishResult(
                        true,
                        post.path("id").asText(),
                        post.path("url").asText(),
                        null,
                        objectMapper.convertValue(json, Map.class)
                );
            }
        } catch (Exception e) {
            log.error("Wix update failed: {}", e.getMessage(), e);
            return new PublishResult(false, externalId, null, "Update failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, externalId, null, "Unknown error during update", null);
    }

    @Override
    public boolean deletePost(CmsConnection connection, String externalId) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);

            String url = WIX_API_BASE + "/blog/v3/posts/" + externalId;
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Wix delete failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);

            // Get upload URL first
            String generateUrl = WIX_API_BASE + "/site-media/v1/files/generate-upload-url";
            Map<String, Object> generateBody = Map.of(
                    "mimeType", request.contentType(),
                    "fileName", request.fileName()
            );

            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> generateEntity = new HttpEntity<>(generateBody, headers);

            ResponseEntity<String> generateResponse = restTemplate.exchange(
                    generateUrl,
                    HttpMethod.POST,
                    generateEntity,
                    String.class
            );

            if (generateResponse.getStatusCode().is2xxSuccessful() && generateResponse.getBody() != null) {
                JsonNode generateJson = objectMapper.readTree(generateResponse.getBody());
                String uploadUrl = generateJson.path("uploadUrl").asText();

                // Upload the actual file
                HttpHeaders uploadHeaders = new HttpHeaders();
                uploadHeaders.setContentType(MediaType.parseMediaType(request.contentType()));

                HttpEntity<byte[]> uploadEntity = new HttpEntity<>(request.data(), uploadHeaders);
                ResponseEntity<String> uploadResponse = restTemplate.exchange(
                        uploadUrl,
                        HttpMethod.PUT,
                        uploadEntity,
                        String.class
                );

                if (uploadResponse.getStatusCode().is2xxSuccessful()) {
                    JsonNode uploadJson = objectMapper.readTree(uploadResponse.getBody());
                    return new MediaUploadResult(
                            true,
                            uploadJson.path("file").path("id").asText(),
                            uploadJson.path("file").path("url").asText(),
                            null
                    );
                }
            }
        } catch (Exception e) {
            log.error("Wix media upload failed: {}", e.getMessage(), e);
            return new MediaUploadResult(false, null, null, "Upload failed: " + e.getMessage());
        }

        return new MediaUploadResult(false, null, null, "Unknown error during upload");
    }

    @Override
    public List<CmsCategory> getCategories(CmsConnection connection) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String url = WIX_API_BASE + "/blog/v3/categories";

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                List<CmsCategory> categories = new ArrayList<>();
                JsonNode categoriesNode = json.path("categories");

                if (categoriesNode.isArray()) {
                    for (JsonNode cat : categoriesNode) {
                        categories.add(new CmsCategory(
                                cat.path("id").asText(),
                                cat.path("label").asText(),
                                cat.path("slug").asText(),
                                null
                        ));
                    }
                }
                return categories;
            }
        } catch (Exception e) {
            log.error("Wix get categories failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public List<CmsTag> getTags(CmsConnection connection) {
        try {
            String accessToken = getAccessToken(connection);
            HttpHeaders headers = buildHeaders(accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String url = WIX_API_BASE + "/blog/v3/tags";

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                List<CmsTag> tags = new ArrayList<>();
                JsonNode tagsNode = json.path("tags");

                if (tagsNode.isArray()) {
                    for (JsonNode tag : tagsNode) {
                        tags.add(new CmsTag(
                                tag.path("id").asText(),
                                tag.path("label").asText(),
                                tag.path("slug").asText()
                        ));
                    }
                }
                return tags;
            }
        } catch (Exception e) {
            log.error("Wix get tags failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public TokenRefreshResult refreshToken(CmsConnection connection) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = Map.of(
                    "grant_type", "refresh_token",
                    "client_id", clientId,
                    "client_secret", clientSecret,
                    "refresh_token", connection.getRefreshToken()
            );

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    WIX_TOKEN_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                return new TokenRefreshResult(
                        true,
                        json.path("access_token").asText(),
                        json.path("refresh_token").asText(connection.getRefreshToken()),
                        Instant.now().plusSeconds(json.path("expires_in").asLong(3600)),
                        null
                );
            }
        } catch (Exception e) {
            log.error("Wix token refresh failed: {}", e.getMessage());
            return new TokenRefreshResult(false, null, null, null, "Token refresh failed: " + e.getMessage());
        }

        return new TokenRefreshResult(false, null, null, null, "Unknown error during token refresh");
    }

    /**
     * Generate Wix OAuth authorization URL.
     */
    public String getAuthorizationUrl(String redirectUrl, String state) {
        return WIX_AUTH_URL +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUrl +
                "&scope=BLOG.READ_POSTS,BLOG.WRITE_POSTS,BLOG.READ_CATEGORIES,BLOG.WRITE_CATEGORIES,MEDIA.UPLOAD_MEDIA" +
                "&state=" + state;
    }

    /**
     * Exchange authorization code for tokens.
     */
    public TokenRefreshResult exchangeCode(String code, String redirectUrl) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = Map.of(
                    "grant_type", "authorization_code",
                    "client_id", clientId,
                    "client_secret", clientSecret,
                    "code", code,
                    "redirect_uri", redirectUrl
            );

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    WIX_TOKEN_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                return new TokenRefreshResult(
                        true,
                        json.path("access_token").asText(),
                        json.path("refresh_token").asText(),
                        Instant.now().plusSeconds(json.path("expires_in").asLong(3600)),
                        null
                );
            }
        } catch (Exception e) {
            log.error("Wix code exchange failed: {}", e.getMessage());
            return new TokenRefreshResult(false, null, null, null, "Code exchange failed: " + e.getMessage());
        }

        return new TokenRefreshResult(false, null, null, null, "Unknown error during code exchange");
    }

    // ==================== Private Methods ====================

    private String getAccessToken(CmsConnection connection) {
        // If token is expired or near expiry, refresh it
        if (connection.getTokenExpiresAt() != null &&
                connection.getTokenExpiresAt().isBefore(Instant.now().plusSeconds(300))) {
            TokenRefreshResult refreshResult = refreshToken(connection);
            if (refreshResult.success()) {
                return refreshResult.newAccessToken();
            }
        }
        return connection.getAccessToken();
    }

    private HttpHeaders buildHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", accessToken);
        headers.set("wix-site-id", ""); // Will be set from connection metadata
        return headers;
    }

    private Map<String, Object> buildWixPostBody(PublishRequest request) {
        Map<String, Object> post = new HashMap<>();
        post.put("title", request.title());

        // Wix uses rich content format
        Map<String, Object> richContent = new HashMap<>();
        richContent.put("nodes", List.of(
                Map.of(
                        "type", "PARAGRAPH",
                        "nodes", List.of(
                                Map.of(
                                        "type", "TEXT",
                                        "textData", Map.of("text", request.content())
                                )
                        )
                )
        ));
        post.put("richContent", richContent);

        if (request.excerpt() != null) {
            post.put("excerpt", request.excerpt());
        }
        if (request.slug() != null) {
            post.put("slug", request.slug());
        }

        // Set status
        String status = request.status() != null ? request.status().toUpperCase() : "PUBLISHED";
        post.put("status", mapWixStatus(status));

        return post;
    }

    private String mapWixStatus(String status) {
        return switch (status.toLowerCase()) {
            case "draft" -> "DRAFT";
            case "scheduled" -> "SCHEDULED";
            case "private" -> "UNPUBLISHED";
            default -> "PUBLISHED";
        };
    }
}
