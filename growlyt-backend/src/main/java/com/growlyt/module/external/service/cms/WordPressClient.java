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
            log.info("Verifying WordPress connection to: {}", apiUrl);

            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            log.debug("Request headers: {}", headers.keySet());

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> user = response.getBody();
                log.info("WordPress verification successful - user: {}", user != null ? user.get("name") : "unknown");
                return CmsConnectionDto.VerificationResponse.builder()
                        .valid(true)
                        .status("CONNECTED")
                        .message("WordPress connection verified successfully")
                        .capabilities(getCapabilities(connection))
                        .lastVerifiedAt(java.time.Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.error("WordPress verification failed for {}: {}", connection.getApiBaseUrl(), e.getMessage());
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
            // Explicitly set charset to ensure WordPress receives UTF-8 encoded JSON
            headers.setContentType(new MediaType("application", "json", StandardCharsets.UTF_8));

            Map<String, Object> body = buildPostBody(connection, request);

            // Explicitly serialize to JSON string for better control
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String jsonBody = mapper.writeValueAsString(body);

            log.info("=== WORDPRESS POST REQUEST ===");
            log.info("API URL: {}", apiUrl);
            log.info("JSON body length: {} bytes", jsonBody.length());
            log.info("JSON body (first 1000 chars): {}", jsonBody.substring(0, Math.min(1000, jsonBody.length())));
            log.info("Content-Type header: {}", headers.getContentType());

            // Use String body instead of Map to ensure exact JSON is sent
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                log.info("WordPress publish success! Post ID: {}", responseBody.get("id"));
                return new PublishResult(
                        true,
                        String.valueOf(responseBody.get("id")),
                        String.valueOf(responseBody.get("link")),
                        null,
                        responseBody
                );
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // Log full error response for 4xx errors
            log.error("WordPress publish HTTP error: {} - Response body: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        } catch (Exception e) {
            log.error("WordPress publish failed: {}", e.getMessage(), e);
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

            Map<String, Object> body = buildPostBody(connection, request);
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
        log.debug("Building headers with credentials keys: {}", credentials != null ? credentials.keySet() : "null");

        if (credentials != null && credentials.containsKey("username") && credentials.containsKey("password")) {
            String username = String.valueOf(credentials.get("username"));
            String password = String.valueOf(credentials.get("password"));

            // Remove spaces from application password (WordPress generates them with spaces)
            password = password.replace(" ", "");

            log.debug("Auth - username: '{}', password length: {}", username, password.length());

            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
            headers.set("Authorization", "Basic " + encodedAuth);
        } else {
            log.warn("Missing credentials for WordPress auth - username present: {}, password present: {}",
                    credentials != null && credentials.containsKey("username"),
                    credentials != null && credentials.containsKey("password"));
        }

        return headers;
    }

    private Map<String, Object> buildPostBody(CmsConnection connection, PublishRequest request) {
        log.info("=== WORDPRESS BUILD POST BODY ===");
        log.info("Request title: '{}'", request.title());
        log.info("Request content null: {}, length: {}", request.content() == null,
                request.content() != null ? request.content().length() : 0);
        log.info("Request excerpt: '{}'", request.excerpt() != null ?
                request.excerpt().substring(0, Math.min(50, request.excerpt().length())) : "null");
        log.info("Request status: '{}'", request.status());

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

        // Handle categories - resolve names to IDs
        if (request.categories() != null && !request.categories().isEmpty()) {
            List<Integer> categoryIds = resolveCategoryIds(connection, request.categories());
            if (!categoryIds.isEmpty()) {
                body.put("categories", categoryIds);
                log.info("Resolved {} categories to IDs: {}", request.categories().size(), categoryIds);
            }
        }

        // Handle tags - resolve names to IDs
        if (request.tags() != null && !request.tags().isEmpty()) {
            List<Integer> tagIds = resolveTagIds(connection, request.tags());
            if (!tagIds.isEmpty()) {
                body.put("tags", tagIds);
                log.info("Resolved {} tags to IDs: {}", request.tags().size(), tagIds);
            }
        }

        // Handle featured image - upload from URL and get media ID
        if (request.featuredImageUrl() != null && !request.featuredImageUrl().isEmpty()) {
            try {
                Integer mediaId = uploadFeaturedImageFromUrl(connection, request.featuredImageUrl());
                if (mediaId != null) {
                    body.put("featured_media", mediaId);
                    log.info("Set featured_media to: {}", mediaId);
                }
            } catch (Exception e) {
                log.warn("Failed to upload featured image: {}", e.getMessage());
            }
        }

        // Handle comment status from meta if provided
        if (request.meta() != null) {
            if (request.meta().containsKey("comment_status")) {
                body.put("comment_status", request.meta().get("comment_status"));
            }
            if (request.meta().containsKey("ping_status")) {
                body.put("ping_status", request.meta().get("ping_status"));
            }
        }

        return body;
    }

    /**
     * Resolve category names to WordPress category IDs.
     * Creates categories if they don't exist.
     */
    private List<Integer> resolveCategoryIds(CmsConnection connection, List<String> categoryNames) {
        List<Integer> ids = new ArrayList<>();
        List<CmsCategory> existingCategories = getCategories(connection);

        // Build a map of name/slug -> id for quick lookup
        Map<String, Integer> categoryMap = new HashMap<>();
        for (CmsCategory cat : existingCategories) {
            categoryMap.put(cat.name().toLowerCase(), Integer.parseInt(cat.id()));
            categoryMap.put(cat.slug().toLowerCase(), Integer.parseInt(cat.id()));
        }

        for (String name : categoryNames) {
            String normalizedName = name.trim().toLowerCase();
            if (categoryMap.containsKey(normalizedName)) {
                ids.add(categoryMap.get(normalizedName));
            } else {
                // Create new category
                Integer newId = createCategory(connection, name.trim());
                if (newId != null) {
                    ids.add(newId);
                    categoryMap.put(normalizedName, newId);
                }
            }
        }
        return ids;
    }

    /**
     * Resolve tag names to WordPress tag IDs.
     * Creates tags if they don't exist.
     */
    private List<Integer> resolveTagIds(CmsConnection connection, List<String> tagNames) {
        List<Integer> ids = new ArrayList<>();
        List<CmsTag> existingTags = getTags(connection);

        // Build a map of name/slug -> id for quick lookup
        Map<String, Integer> tagMap = new HashMap<>();
        for (CmsTag tag : existingTags) {
            tagMap.put(tag.name().toLowerCase(), Integer.parseInt(tag.id()));
            tagMap.put(tag.slug().toLowerCase(), Integer.parseInt(tag.id()));
        }

        for (String name : tagNames) {
            String normalizedName = name.trim().toLowerCase();
            if (tagMap.containsKey(normalizedName)) {
                ids.add(tagMap.get(normalizedName));
            } else {
                // Create new tag
                Integer newId = createTag(connection, name.trim());
                if (newId != null) {
                    ids.add(newId);
                    tagMap.put(normalizedName, newId);
                }
            }
        }
        return ids;
    }

    /**
     * Create a new category in WordPress.
     */
    private Integer createCategory(CmsConnection connection, String name) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/categories";
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("name", name);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object id = response.getBody().get("id");
                log.info("Created WordPress category '{}' with ID: {}", name, id);
                return id instanceof Integer ? (Integer) id : Integer.parseInt(String.valueOf(id));
            }
        } catch (Exception e) {
            log.error("Failed to create category '{}': {}", name, e.getMessage());
        }
        return null;
    }

    /**
     * Create a new tag in WordPress.
     */
    private Integer createTag(CmsConnection connection, String name) {
        try {
            String apiUrl = connection.getApiBaseUrl() + "/tags";
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("name", name);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object id = response.getBody().get("id");
                log.info("Created WordPress tag '{}' with ID: {}", name, id);
                return id instanceof Integer ? (Integer) id : Integer.parseInt(String.valueOf(id));
            }
        } catch (Exception e) {
            log.error("Failed to create tag '{}': {}", name, e.getMessage());
        }
        return null;
    }

    /**
     * Upload featured image from URL to WordPress media library.
     */
    private Integer uploadFeaturedImageFromUrl(CmsConnection connection, String imageUrl) {
        try {
            log.info("Downloading featured image from: {}", imageUrl);

            // Download image
            ResponseEntity<byte[]> imageResponse = restTemplate.exchange(
                    imageUrl,
                    HttpMethod.GET,
                    null,
                    byte[].class
            );

            if (!imageResponse.getStatusCode().is2xxSuccessful() || imageResponse.getBody() == null) {
                log.error("Failed to download image from URL: {}", imageUrl);
                return null;
            }

            byte[] imageData = imageResponse.getBody();
            String contentType = imageResponse.getHeaders().getContentType() != null
                    ? imageResponse.getHeaders().getContentType().toString()
                    : "image/jpeg";

            // Extract filename from URL
            String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
            if (fileName.contains("?")) {
                fileName = fileName.substring(0, fileName.indexOf('?'));
            }
            if (!fileName.contains(".")) {
                fileName = fileName + ".jpg";
            }

            // Upload to WordPress
            MediaUploadResult result = uploadMedia(connection, new MediaUploadRequest(
                    fileName,
                    contentType,
                    imageData,
                    null,  // altText
                    null   // caption
            ));

            if (result.success() && result.mediaId() != null) {
                log.info("Uploaded featured image, media ID: {}", result.mediaId());
                return Integer.parseInt(result.mediaId());
            }
        } catch (Exception e) {
            log.error("Failed to upload featured image from URL: {}", e.getMessage());
        }
        return null;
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
