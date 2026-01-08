package com.growlyt.module.external.service.cms;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.entity.CmsConnection;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * WordPress REST API client.
 * Supports Application Passwords and Basic Auth.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WordPressClient implements CmsClient {

    private final RestTemplate restTemplate;

    @Override
    public String getCmsType() {
        return ExternalSiteType.WORDPRESS.name();
    }

    @Override
    public CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/users/me";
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
                        .message("WordPress connection verified successfully")
                        .capabilities(getCapabilities(connection))
                        .lastVerifiedAt(java.time.Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.error("WordPress verification failed: {}", e.getMessage());
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Verification failed: " + e.getMessage())
                    .build();
        }

        return CmsConnectionDto.VerificationResponse.builder()
                .valid(false)
                .status("ERROR")
                .message("Could not verify WordPress connection")
                .build();
    }

    @Override
    public CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection) {
        // WordPress REST API typically supports all these capabilities
        return CmsConnectionDto.Capabilities.builder()
                .canPublishPosts(true)
                .canPublishPages(Boolean.TRUE.equals(connection.getSyncPages()))
                .canUploadMedia(Boolean.TRUE.equals(connection.getSyncMedia()))
                .canManageCategories(Boolean.TRUE.equals(connection.getSyncCategories()))
                .canManageTags(true)
                .canSchedulePosts(true)
                .build();
    }

    @Override
    public PublishResult publishPost(CmsConnection connection, PublishRequest request) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/posts";
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = buildPostBody(request);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                return new PublishResult(
                        true,
                        String.valueOf(responseBody.get("id")),
                        String.valueOf(responseBody.get("link")),
                        null,
                        responseBody
                );
            }
        } catch (Exception e) {
            log.error("WordPress publish failed: {}", e.getMessage());
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, null, null, "Unknown error during publish", null);
    }

    @Override
    public PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/posts/" + externalId;
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = buildPostBody(request);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.PUT,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                return new PublishResult(
                        true,
                        String.valueOf(responseBody.get("id")),
                        String.valueOf(responseBody.get("link")),
                        null,
                        responseBody
                );
            }
        } catch (Exception e) {
            log.error("WordPress update failed: {}", e.getMessage());
            return new PublishResult(false, externalId, null, "Update failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, externalId, null, "Unknown error during update", null);
    }

    @Override
    public boolean deletePost(CmsConnection connection, String externalId) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/posts/" + externalId + "?force=true";
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.DELETE,
                    entity,
                    Map.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("WordPress delete failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/media";
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.parseMediaType(request.contentType()));
            headers.set("Content-Disposition", "attachment; filename=\"" + request.fileName() + "\"");

            HttpEntity<byte[]> entity = new HttpEntity<>(request.data(), headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                return new MediaUploadResult(
                        true,
                        String.valueOf(responseBody.get("id")),
                        String.valueOf(responseBody.get("source_url")),
                        null
                );
            }
        } catch (Exception e) {
            log.error("WordPress media upload failed: {}", e.getMessage());
            return new MediaUploadResult(false, null, null, "Upload failed: " + e.getMessage());
        }

        return new MediaUploadResult(false, null, null, "Unknown error during upload");
    }

    @Override
    public List<CmsCategory> getCategories(CmsConnection connection) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/categories?per_page=100";
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<List> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> categories = response.getBody();
                return categories.stream()
                        .map(cat -> new CmsCategory(
                                String.valueOf(cat.get("id")),
                                String.valueOf(cat.get("name")),
                                String.valueOf(cat.get("slug")),
                                cat.get("parent") != null ? String.valueOf(cat.get("parent")) : null
                        ))
                        .toList();
            }
        } catch (Exception e) {
            log.error("WordPress get categories failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public List<CmsTag> getTags(CmsConnection connection) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/tags?per_page=100";
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<List> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> tags = response.getBody();
                return tags.stream()
                        .map(tag -> new CmsTag(
                                String.valueOf(tag.get("id")),
                                String.valueOf(tag.get("name")),
                                String.valueOf(tag.get("slug"))
                        ))
                        .toList();
            }
        } catch (Exception e) {
            log.error("WordPress get tags failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public TokenRefreshResult refreshToken(CmsConnection connection) {
        // WordPress Application Passwords don't expire, so no refresh needed
        return new TokenRefreshResult(true, null, null, null, null);
    }

    // ==================== Private Methods ====================

    private HttpHeaders buildHeaders(CmsConnection connection) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Growlyt-CMS-Client/1.0");

        // Build Basic Auth header from credentials
        Map<String, Object> credentials = connection.getCredentials();
        if (credentials != null && credentials.containsKey("username") && credentials.containsKey("password")) {
            String username = String.valueOf(credentials.get("username"));
            String password = String.valueOf(credentials.get("password"));
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
            headers.set("Authorization", "Basic " + encodedAuth);
        }

        return headers;
    }

    private Map<String, Object> buildPostBody(PublishRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", request.title());
        body.put("content", request.content());
        body.put("status", mapStatus(request.status()));

        if (request.excerpt() != null) {
            body.put("excerpt", request.excerpt());
        }
        if (request.slug() != null) {
            body.put("slug", request.slug());
        }
        if (request.scheduledAt() != null && "scheduled".equals(request.status())) {
            body.put("date", request.scheduledAt().toString());
        }

        return body;
    }

    private String mapStatus(String status) {
        if (status == null) {
            return "publish";
        }
        return switch (status.toLowerCase()) {
            case "draft" -> "draft";
            case "scheduled" -> "future";
            case "private" -> "private";
            default -> "publish";
        };
    }
}
