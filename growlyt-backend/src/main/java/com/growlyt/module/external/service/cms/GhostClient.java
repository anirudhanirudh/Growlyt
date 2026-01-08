package com.growlyt.module.external.service.cms;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.CmsConnection;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

/**
 * Ghost CMS Admin API client.
 * Uses Admin API Key (id:secret format) for authentication.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GhostClient implements CmsClient {

    private final RestTemplate restTemplate;

    private static final String API_VERSION = "v5.0";

    @Override
    public String getCmsType() {
        return ExternalSiteType.GHOST.name();
    }

    @Override
    public CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection) {
        try {
            String apiUrl = buildApiUrl(connection, "/posts/?limit=1");
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return CmsConnectionDto.VerificationResponse.builder()
                        .valid(true)
                        .status("CONNECTED")
                        .message("Ghost connection verified successfully")
                        .capabilities(getCapabilities(connection))
                        .lastVerifiedAt(Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.error("Ghost verification failed: {}", e.getMessage());
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Verification failed: " + e.getMessage())
                    .build();
        }

        return CmsConnectionDto.VerificationResponse.builder()
                .valid(false)
                .status("ERROR")
                .message("Could not verify Ghost connection")
                .build();
    }

    @Override
    public CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection) {
        return CmsConnectionDto.Capabilities.builder()
                .canPublishPosts(true)
                .canPublishPages(true)
                .canUploadMedia(true)
                .canManageCategories(false) // Ghost uses tags
                .canManageTags(true)
                .canSchedulePosts(true)
                .build();
    }

    @Override
    public PublishResult publishPost(CmsConnection connection, PublishRequest request) {
        try {
            String apiUrl = buildApiUrl(connection, "/posts/");
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = Map.of("posts", List.of(buildPostBody(request)));
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> posts = (List<Map<String, Object>>) responseBody.get("posts");
                if (posts != null && !posts.isEmpty()) {
                    Map<String, Object> post = posts.get(0);
                    return new PublishResult(
                            true,
                            String.valueOf(post.get("id")),
                            String.valueOf(post.get("url")),
                            null,
                            post
                    );
                }
            }
        } catch (Exception e) {
            log.error("Ghost publish failed: {}", e.getMessage());
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, null, null, "Unknown error during publish", null);
    }

    @Override
    public PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request) {
        try {
            // First get the current post to get the updated_at timestamp
            String getUrl = buildApiUrl(connection, "/posts/" + externalId + "/");
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> getEntity = new HttpEntity<>(headers);

            ResponseEntity<Map> getResponse = restTemplate.exchange(
                    getUrl,
                    HttpMethod.GET,
                    getEntity,
                    Map.class
            );

            String updatedAt = null;
            if (getResponse.getBody() != null) {
                List<Map<String, Object>> posts = (List<Map<String, Object>>) getResponse.getBody().get("posts");
                if (posts != null && !posts.isEmpty()) {
                    updatedAt = String.valueOf(posts.get(0).get("updated_at"));
                }
            }

            String apiUrl = buildApiUrl(connection, "/posts/" + externalId + "/");
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> postBody = buildPostBody(request);
            if (updatedAt != null) {
                postBody.put("updated_at", updatedAt);
            }

            Map<String, Object> body = Map.of("posts", List.of(postBody));
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.PUT,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> posts = (List<Map<String, Object>>) responseBody.get("posts");
                if (posts != null && !posts.isEmpty()) {
                    Map<String, Object> post = posts.get(0);
                    return new PublishResult(
                            true,
                            String.valueOf(post.get("id")),
                            String.valueOf(post.get("url")),
                            null,
                            post
                    );
                }
            }
        } catch (Exception e) {
            log.error("Ghost update failed: {}", e.getMessage());
            return new PublishResult(false, externalId, null, "Update failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, externalId, null, "Unknown error during update", null);
    }

    @Override
    public boolean deletePost(CmsConnection connection, String externalId) {
        try {
            String apiUrl = buildApiUrl(connection, "/posts/" + externalId + "/");
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Ghost delete failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request) {
        try {
            String apiUrl = buildApiUrl(connection, "/images/upload/");
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // Ghost requires multipart file upload
            // This is a simplified implementation
            return new MediaUploadResult(false, null, null, "Direct media upload not yet implemented");
        } catch (Exception e) {
            log.error("Ghost media upload failed: {}", e.getMessage());
            return new MediaUploadResult(false, null, null, "Upload failed: " + e.getMessage());
        }
    }

    @Override
    public List<CmsCategory> getCategories(CmsConnection connection) {
        // Ghost doesn't have categories, only tags
        return List.of();
    }

    @Override
    public List<CmsTag> getTags(CmsConnection connection) {
        try {
            String apiUrl = buildApiUrl(connection, "/tags/?limit=all");
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> tags = (List<Map<String, Object>>) response.getBody().get("tags");
                if (tags != null) {
                    return tags.stream()
                            .map(tag -> new CmsTag(
                                    String.valueOf(tag.get("id")),
                                    String.valueOf(tag.get("name")),
                                    String.valueOf(tag.get("slug"))
                            ))
                            .toList();
                }
            }
        } catch (Exception e) {
            log.error("Ghost get tags failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public TokenRefreshResult refreshToken(CmsConnection connection) {
        // Ghost Admin API keys don't expire
        return new TokenRefreshResult(true, null, null, null, null);
    }

    // ==================== Private Methods ====================

    private String buildApiUrl(CmsConnection connection, String endpoint) {
        String baseUrl = connection.getApiBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = connection.getExternalSite().getSiteUrl() + "/ghost/api/admin";
        }
        return baseUrl + endpoint;
    }

    private HttpHeaders buildHeaders(CmsConnection connection) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Growlyt-CMS-Client/1.0");

        // Ghost Admin API uses JWT for authentication
        String jwt = generateGhostJwt(connection);
        if (jwt != null) {
            headers.set("Authorization", "Ghost " + jwt);
        }

        return headers;
    }

    private String generateGhostJwt(CmsConnection connection) {
        try {
            Map<String, Object> credentials = connection.getCredentials();
            if (credentials == null || !credentials.containsKey("apiKey")) {
                return null;
            }

            String apiKey = String.valueOf(credentials.get("apiKey"));
            String[] parts = apiKey.split(":");
            if (parts.length != 2) {
                return null;
            }

            String keyId = parts[0];
            String secret = parts[1];
            Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

            // Create JWT header
            String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\",\"kid\":\"" + keyId + "\"}";
            byte[] headerBytes = headerJson.getBytes(StandardCharsets.UTF_8);
            String header = encoder.encodeToString(headerBytes);

            // Create JWT payload (5 minute expiry)
            long now = Instant.now().getEpochSecond();
            String payloadJson = "{\"iat\":" + now + ",\"exp\":" + (now + 300) + ",\"aud\":\"/admin/\"}";
            byte[] payloadBytes = payloadJson.getBytes(StandardCharsets.UTF_8);
            String payload = encoder.encodeToString(payloadBytes);

            // Create signature
            String dataToSign = header + "." + payload;
            byte[] secretBytes = hexStringToBytes(secret);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
            byte[] signatureBytes = mac.doFinal(dataToSign.getBytes(StandardCharsets.UTF_8));
            String signature = encoder.encodeToString(signatureBytes);

            return dataToSign + "." + signature;
        } catch (Exception e) {
            log.error("Failed to generate Ghost JWT: {}", e.getMessage());
            return null;
        }
    }

    private byte[] hexStringToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    private Map<String, Object> buildPostBody(PublishRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", request.title());
        body.put("html", request.content());
        body.put("status", mapStatus(request.status()));

        if (request.excerpt() != null) {
            body.put("custom_excerpt", request.excerpt());
        }
        if (request.slug() != null) {
            body.put("slug", request.slug());
        }
        if (request.featuredImageUrl() != null) {
            body.put("feature_image", request.featuredImageUrl());
        }
        if (request.scheduledAt() != null && "scheduled".equals(request.status())) {
            body.put("published_at", request.scheduledAt().toString());
        }

        return body;
    }

    private String mapStatus(String status) {
        if (status == null) {
            return "published";
        }
        return switch (status.toLowerCase()) {
            case "draft" -> "draft";
            case "scheduled" -> "scheduled";
            default -> "published";
        };
    }
}
