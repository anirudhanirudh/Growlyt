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
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

/**
 * Shopify Content API client (INT-162).
 * Supports both REST Admin API and GraphQL for blog articles and pages.
 * Note: Shopify is transitioning to GraphQL-only for new apps as of April 2025.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ShopifyClient implements CmsClient {

    private static final String SHOPIFY_API_VERSION = "2024-01";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.cms.shopify.client-id:}")
    private String clientId;

    @Value("${growlyt.cms.shopify.client-secret:}")
    private String clientSecret;

    @Override
    public String getCmsType() {
        return ExternalSiteType.SHOPIFY.name();
    }

    @Override
    public CmsConnectionDto.VerificationResponse verifyConnection(CmsConnection connection) {
        try {
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String apiUrl = buildApiUrl(connection, "/shop.json");
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return CmsConnectionDto.VerificationResponse.builder()
                        .valid(true)
                        .status("CONNECTED")
                        .message("Shopify connection verified successfully")
                        .capabilities(getCapabilities(connection))
                        .lastVerifiedAt(Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.error("Shopify verification failed: {}", e.getMessage());
            return CmsConnectionDto.VerificationResponse.builder()
                    .valid(false)
                    .status("ERROR")
                    .message("Verification failed: " + e.getMessage())
                    .build();
        }

        return CmsConnectionDto.VerificationResponse.builder()
                .valid(false)
                .status("ERROR")
                .message("Could not verify Shopify connection")
                .build();
    }

    @Override
    public CmsConnectionDto.Capabilities getCapabilities(CmsConnection connection) {
        return CmsConnectionDto.Capabilities.builder()
                .canPublishPosts(true) // Blog articles
                .canPublishPages(true) // Pages
                .canUploadMedia(true) // Files via GraphQL
                .canManageCategories(false) // Shopify uses blogs, not categories
                .canManageTags(true)
                .canSchedulePosts(true)
                .build();
    }

    @Override
    public PublishResult publishPost(CmsConnection connection, PublishRequest request) {
        // First, we need to find or create a blog to post to
        try {
            String blogId = getDefaultBlogId(connection);
            if (blogId == null) {
                return new PublishResult(false, null, null, "No blog found. Please create a blog in Shopify first.", null);
            }

            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String apiUrl = buildApiUrl(connection, "/blogs/" + blogId + "/articles.json");

            Map<String, Object> articleData = buildShopifyArticleBody(request);
            Map<String, Object> body = Map.of("article", articleData);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode article = json.path("article");

                String publishedUrl = getShopDomain(connection) + "/blogs/" +
                        getBlogHandle(connection, blogId) + "/" +
                        article.path("handle").asText();

                return new PublishResult(
                        true,
                        article.path("id").asText(),
                        publishedUrl,
                        null,
                        objectMapper.convertValue(json, Map.class)
                );
            }
        } catch (Exception e) {
            log.error("Shopify publish failed: {}", e.getMessage(), e);
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, null, null, "Unknown error during publish", null);
    }

    @Override
    public PublishResult updatePost(CmsConnection connection, String externalId, PublishRequest request) {
        try {
            String blogId = getDefaultBlogId(connection);
            if (blogId == null) {
                return new PublishResult(false, externalId, null, "No blog found", null);
            }

            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String apiUrl = buildApiUrl(connection, "/blogs/" + blogId + "/articles/" + externalId + ".json");

            Map<String, Object> articleData = buildShopifyArticleBody(request);
            Map<String, Object> body = Map.of("article", articleData);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.PUT,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode article = json.path("article");

                String publishedUrl = getShopDomain(connection) + "/blogs/" +
                        getBlogHandle(connection, blogId) + "/" +
                        article.path("handle").asText();

                return new PublishResult(
                        true,
                        article.path("id").asText(),
                        publishedUrl,
                        null,
                        objectMapper.convertValue(json, Map.class)
                );
            }
        } catch (Exception e) {
            log.error("Shopify update failed: {}", e.getMessage(), e);
            return new PublishResult(false, externalId, null, "Update failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, externalId, null, "Unknown error during update", null);
    }

    @Override
    public boolean deletePost(CmsConnection connection, String externalId) {
        try {
            String blogId = getDefaultBlogId(connection);
            if (blogId == null) {
                return false;
            }

            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String apiUrl = buildApiUrl(connection, "/blogs/" + blogId + "/articles/" + externalId + ".json");

            ResponseEntity<Void> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Shopify delete failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public MediaUploadResult uploadMedia(CmsConnection connection, MediaUploadRequest request) {
        // Shopify file upload via GraphQL
        try {
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String graphqlUrl = buildGraphQLUrl(connection);

            // First, create staged upload
            String stagedUploadMutation = """
                mutation stagedUploadsCreate($input: [StagedUploadInput!]!) {
                    stagedUploadsCreate(input: $input) {
                        stagedTargets {
                            url
                            resourceUrl
                            parameters {
                                name
                                value
                            }
                        }
                        userErrors {
                            field
                            message
                        }
                    }
                }
                """;

            Map<String, Object> stagedInput = Map.of(
                    "filename", request.fileName(),
                    "mimeType", request.contentType(),
                    "resource", "FILE",
                    "fileSize", String.valueOf(request.data().length)
            );

            Map<String, Object> stagedVariables = Map.of("input", List.of(stagedInput));
            Map<String, Object> stagedBody = Map.of(
                    "query", stagedUploadMutation,
                    "variables", stagedVariables
            );

            HttpEntity<Map<String, Object>> stagedEntity = new HttpEntity<>(stagedBody, headers);

            ResponseEntity<String> stagedResponse = restTemplate.exchange(
                    graphqlUrl,
                    HttpMethod.POST,
                    stagedEntity,
                    String.class
            );

            if (stagedResponse.getStatusCode().is2xxSuccessful() && stagedResponse.getBody() != null) {
                JsonNode stagedJson = objectMapper.readTree(stagedResponse.getBody());
                JsonNode target = stagedJson.path("data").path("stagedUploadsCreate").path("stagedTargets").get(0);

                if (target != null) {
                    String uploadUrl = target.path("url").asText();
                    String resourceUrl = target.path("resourceUrl").asText();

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
                        return new MediaUploadResult(
                                true,
                                resourceUrl,
                                resourceUrl,
                                null
                        );
                    }
                }
            }
        } catch (Exception e) {
            log.error("Shopify media upload failed: {}", e.getMessage(), e);
            return new MediaUploadResult(false, null, null, "Upload failed: " + e.getMessage());
        }

        return new MediaUploadResult(false, null, null, "Unknown error during upload");
    }

    @Override
    public List<CmsCategory> getCategories(CmsConnection connection) {
        // Shopify doesn't have categories - it uses blogs as containers
        // Return blogs as pseudo-categories
        try {
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String apiUrl = buildApiUrl(connection, "/blogs.json");

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                List<CmsCategory> categories = new ArrayList<>();
                JsonNode blogs = json.path("blogs");

                if (blogs.isArray()) {
                    for (JsonNode blog : blogs) {
                        categories.add(new CmsCategory(
                                blog.path("id").asText(),
                                blog.path("title").asText(),
                                blog.path("handle").asText(),
                                null
                        ));
                    }
                }
                return categories;
            }
        } catch (Exception e) {
            log.error("Shopify get blogs failed: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public List<CmsTag> getTags(CmsConnection connection) {
        // Shopify articles have comma-separated tags, not separate tag objects
        // Return empty list as tags are inline
        return List.of();
    }

    @Override
    public TokenRefreshResult refreshToken(CmsConnection connection) {
        // Shopify access tokens for custom/private apps don't expire
        // For public apps, implement offline token refresh
        Map<String, Object> credentials = connection.getCredentials();
        if (credentials != null && credentials.containsKey("refresh_token")) {
            try {
                String shopDomain = getShopDomain(connection);
                String tokenUrl = "https://" + shopDomain + "/admin/oauth/access_token";

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                Map<String, String> body = Map.of(
                        "client_id", clientId,
                        "client_secret", clientSecret,
                        "grant_type", "refresh_token",
                        "refresh_token", String.valueOf(credentials.get("refresh_token"))
                );

                HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

                ResponseEntity<String> response = restTemplate.exchange(
                        tokenUrl,
                        HttpMethod.POST,
                        entity,
                        String.class
                );

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode json = objectMapper.readTree(response.getBody());
                    return new TokenRefreshResult(
                            true,
                            json.path("access_token").asText(),
                            json.path("refresh_token").asText(null),
                            null, // Offline tokens don't expire
                            null
                    );
                }
            } catch (Exception e) {
                log.error("Shopify token refresh failed: {}", e.getMessage());
            }
        }

        // For API key auth, no refresh needed
        return new TokenRefreshResult(true, connection.getAccessToken(), null, null, null);
    }

    /**
     * Generate Shopify OAuth authorization URL.
     */
    public String getAuthorizationUrl(String shopDomain, String redirectUrl, String state, String[] scopes) {
        String scopeString = scopes != null && scopes.length > 0 ?
                String.join(",", scopes) :
                "read_content,write_content,read_files,write_files";

        return "https://" + shopDomain + "/admin/oauth/authorize" +
                "?client_id=" + clientId +
                "&scope=" + scopeString +
                "&redirect_uri=" + redirectUrl +
                "&state=" + state;
    }

    /**
     * Exchange authorization code for access token.
     */
    public TokenRefreshResult exchangeCode(String shopDomain, String code) {
        try {
            String tokenUrl = "https://" + shopDomain + "/admin/oauth/access_token";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = Map.of(
                    "client_id", clientId,
                    "client_secret", clientSecret,
                    "code", code
            );

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                return new TokenRefreshResult(
                        true,
                        json.path("access_token").asText(),
                        null, // Shopify doesn't return refresh tokens for offline access
                        null, // Offline tokens don't expire
                        null
                );
            }
        } catch (Exception e) {
            log.error("Shopify code exchange failed: {}", e.getMessage());
            return new TokenRefreshResult(false, null, null, null, "Code exchange failed: " + e.getMessage());
        }

        return new TokenRefreshResult(false, null, null, null, "Unknown error during code exchange");
    }

    /**
     * Publish content using GraphQL (recommended for new apps).
     */
    public PublishResult publishPostGraphQL(CmsConnection connection, PublishRequest request) {
        try {
            HttpHeaders headers = buildHeaders(connection);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String graphqlUrl = buildGraphQLUrl(connection);

            String mutation = """
                mutation blogArticleCreate($article: BlogArticleInput!, $blogId: ID!) {
                    blogArticleCreate(article: $article, blogId: $blogId) {
                        article {
                            id
                            handle
                            title
                            onlineStoreUrl
                        }
                        userErrors {
                            field
                            message
                        }
                    }
                }
                """;

            Map<String, Object> article = new HashMap<>();
            article.put("title", request.title());
            article.put("body", request.content());
            if (request.excerpt() != null) {
                article.put("summary", request.excerpt());
            }
            if (request.tags() != null && !request.tags().isEmpty()) {
                article.put("tags", request.tags());
            }

            // Handle publish status
            if ("publish".equalsIgnoreCase(request.status())) {
                article.put("isPublished", true);
            } else {
                article.put("isPublished", false);
            }

            String blogId = getDefaultBlogGid(connection);
            if (blogId == null) {
                return new PublishResult(false, null, null, "No blog found", null);
            }

            Map<String, Object> variables = Map.of(
                    "article", article,
                    "blogId", blogId
            );

            Map<String, Object> body = Map.of(
                    "query", mutation,
                    "variables", variables
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    graphqlUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode articleNode = json.path("data").path("blogArticleCreate").path("article");

                if (!articleNode.isMissingNode()) {
                    return new PublishResult(
                            true,
                            articleNode.path("id").asText(),
                            articleNode.path("onlineStoreUrl").asText(),
                            null,
                            objectMapper.convertValue(json.path("data"), Map.class)
                    );
                }

                JsonNode errors = json.path("data").path("blogArticleCreate").path("userErrors");
                if (errors.isArray() && !errors.isEmpty()) {
                    return new PublishResult(false, null, null,
                            errors.get(0).path("message").asText(), null);
                }
            }
        } catch (Exception e) {
            log.error("Shopify GraphQL publish failed: {}", e.getMessage(), e);
            return new PublishResult(false, null, null, "Publish failed: " + e.getMessage(), null);
        }

        return new PublishResult(false, null, null, "Unknown error during publish", null);
    }

    // ==================== Private Methods ====================

    private HttpHeaders buildHeaders(CmsConnection connection) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Shopify-Access-Token", getAccessToken(connection));
        headers.set("Content-Type", "application/json");
        return headers;
    }

    private String getAccessToken(CmsConnection connection) {
        // Access token can be from OAuth or API key
        if (connection.getAccessToken() != null) {
            return connection.getAccessToken();
        }
        Map<String, Object> credentials = connection.getCredentials();
        if (credentials != null) {
            if (credentials.containsKey("api_key")) {
                return String.valueOf(credentials.get("api_key"));
            }
            if (credentials.containsKey("access_token")) {
                return String.valueOf(credentials.get("access_token"));
            }
        }
        return null;
    }

    private String getShopDomain(CmsConnection connection) {
        // Shop domain from connection or API base URL
        if (connection.getApiBaseUrl() != null) {
            String url = connection.getApiBaseUrl();
            return url.replaceAll("https?://", "").replaceAll("/.*", "");
        }
        Map<String, Object> credentials = connection.getCredentials();
        if (credentials != null && credentials.containsKey("shop_domain")) {
            return String.valueOf(credentials.get("shop_domain"));
        }
        return null;
    }

    private String buildApiUrl(CmsConnection connection, String path) {
        String shopDomain = getShopDomain(connection);
        return "https://" + shopDomain + "/admin/api/" + SHOPIFY_API_VERSION + path;
    }

    private String buildGraphQLUrl(CmsConnection connection) {
        String shopDomain = getShopDomain(connection);
        return "https://" + shopDomain + "/admin/api/" + SHOPIFY_API_VERSION + "/graphql.json";
    }

    private String getDefaultBlogId(CmsConnection connection) {
        try {
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String apiUrl = buildApiUrl(connection, "/blogs.json?limit=1");

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                JsonNode blogs = json.path("blogs");
                if (blogs.isArray() && !blogs.isEmpty()) {
                    return blogs.get(0).path("id").asText();
                }
            }
        } catch (Exception e) {
            log.error("Failed to get default blog: {}", e.getMessage());
        }
        return null;
    }

    private String getDefaultBlogGid(CmsConnection connection) {
        String blogId = getDefaultBlogId(connection);
        if (blogId != null) {
            return "gid://shopify/Blog/" + blogId;
        }
        return null;
    }

    private String getBlogHandle(CmsConnection connection, String blogId) {
        try {
            HttpHeaders headers = buildHeaders(connection);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String apiUrl = buildApiUrl(connection, "/blogs/" + blogId + ".json");

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                return json.path("blog").path("handle").asText("news");
            }
        } catch (Exception e) {
            log.debug("Failed to get blog handle: {}", e.getMessage());
        }
        return "news";
    }

    private Map<String, Object> buildShopifyArticleBody(PublishRequest request) {
        Map<String, Object> article = new HashMap<>();
        article.put("title", request.title());
        article.put("body_html", request.content());

        if (request.excerpt() != null) {
            article.put("summary_html", request.excerpt());
        }
        if (request.slug() != null) {
            article.put("handle", request.slug());
        }
        if (request.tags() != null && !request.tags().isEmpty()) {
            article.put("tags", String.join(",", request.tags()));
        }

        // Handle status
        if ("draft".equalsIgnoreCase(request.status())) {
            article.put("published", false);
        } else {
            article.put("published", true);
            if (request.scheduledAt() != null) {
                article.put("published_at", request.scheduledAt().toString());
            }
        }

        return article;
    }
}
