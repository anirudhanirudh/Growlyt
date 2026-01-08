package com.growlyt.module.external.service;

import com.growlyt.module.external.dto.ExternalSiteDto;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for detecting CMS type and capabilities from a website URL.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsDetectionService {

    private final RestTemplate restTemplate;

    private static final Pattern WORDPRESS_GENERATOR = Pattern.compile("WordPress[\\s]?([\\d.]+)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern WIX_PATTERN = Pattern.compile("wix\\.com|wixsite\\.com|wixstatic\\.com", Pattern.CASE_INSENSITIVE);
    private static final Pattern SHOPIFY_PATTERN = Pattern.compile("cdn\\.shopify\\.com|myshopify\\.com|\\.shopify\\.com", Pattern.CASE_INSENSITIVE);
    private static final Pattern SQUARESPACE_PATTERN = Pattern.compile("squarespace\\.com|sqsp\\.co", Pattern.CASE_INSENSITIVE);
    private static final Pattern WEBFLOW_PATTERN = Pattern.compile("webflow\\.io|assets\\.website-files\\.com", Pattern.CASE_INSENSITIVE);
    private static final Pattern GHOST_PATTERN = Pattern.compile("ghost\\.io|ghost\\.org", Pattern.CASE_INSENSITIVE);

    /**
     * Detect CMS type and capabilities from a URL.
     */
    public ExternalSiteDto.CmsDetectionResponse detectCms(String url) {
        log.info("Detecting CMS for URL: {}", url);

        String normalizedUrl = normalizeUrl(url);
        String html = fetchHtml(normalizedUrl);

        if (html == null) {
            log.warn("Could not fetch HTML from URL: {}", url);
            return ExternalSiteDto.CmsDetectionResponse.builder()
                    .detectedCms(ExternalSiteType.CUSTOM.getCode())
                    .recommendations(List.of("Could not fetch website content. Please ensure the URL is accessible."))
                    .build();
        }

        // Check for WordPress
        ExternalSiteDto.CmsDetectionResponse wordpressResult = detectWordPress(normalizedUrl, html);
        if (wordpressResult != null) {
            return wordpressResult;
        }

        // Check for Wix
        if (isWix(html, normalizedUrl)) {
            return buildWixResponse(normalizedUrl);
        }

        // Check for Shopify
        if (isShopify(html, normalizedUrl)) {
            return buildShopifyResponse(normalizedUrl);
        }

        // Check for Squarespace
        if (isSquarespace(html)) {
            return buildSquarespaceResponse(normalizedUrl);
        }

        // Check for Webflow
        if (isWebflow(html)) {
            return buildWebflowResponse(normalizedUrl);
        }

        // Check for Ghost
        ExternalSiteDto.CmsDetectionResponse ghostResult = detectGhost(normalizedUrl, html);
        if (ghostResult != null) {
            return ghostResult;
        }

        // Default to custom
        return ExternalSiteDto.CmsDetectionResponse.builder()
                .detectedCms(ExternalSiteType.CUSTOM.getCode())
                .recommendations(List.of(
                        "No standard CMS detected. You can use webhook-based publishing.",
                        "Implement a webhook endpoint to receive content from Growlyt."
                ))
                .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                        .restApi(false)
                        .xmlRpc(false)
                        .applicationPasswords(false)
                        .oauth(false)
                        .build())
                .build();
    }

    /**
     * Check if the site has SSL.
     */
    public boolean checkSsl(String url) {
        String normalizedUrl = normalizeUrl(url);
        if (!normalizedUrl.startsWith("https://")) {
            return false;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    normalizedUrl,
                    HttpMethod.HEAD,
                    entity,
                    String.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.debug("SSL check failed for {}: {}", url, e.getMessage());
            return false;
        }
    }

    /**
     * Check if the site is mobile-friendly (basic check).
     */
    public boolean checkMobileFriendly(String url, String html) {
        if (html == null) {
            html = fetchHtml(normalizeUrl(url));
        }

        if (html == null) {
            return false;
        }

        // Check for viewport meta tag
        return html.toLowerCase().contains("name=\"viewport\"") ||
               html.toLowerCase().contains("name='viewport'");
    }

    // ==================== Private Detection Methods ====================

    private ExternalSiteDto.CmsDetectionResponse detectWordPress(String url, String html) {
        // Check for WordPress indicators
        boolean hasWpContent = html.contains("wp-content") || html.contains("wp-includes");
        boolean hasWpJson = html.contains("/wp-json/");

        // Check generator meta tag
        Matcher matcher = WORDPRESS_GENERATOR.matcher(html);
        String version = null;
        if (matcher.find()) {
            version = matcher.group(1);
        }

        if (version != null || hasWpContent || hasWpJson) {
            String apiEndpoint = url + "/wp-json/wp/v2";
            boolean restApiAvailable = checkRestApiAvailable(apiEndpoint);
            boolean applicationPasswordsAvailable = checkApplicationPasswordsAvailable(apiEndpoint);

            List<String> recommendations = new ArrayList<>();
            if (restApiAvailable && applicationPasswordsAvailable) {
                recommendations.add("Use REST API with Application Passwords for secure publishing (recommended)");
            } else if (restApiAvailable) {
                recommendations.add("REST API is available. Consider enabling Application Passwords for secure authentication.");
            } else {
                recommendations.add("REST API not detected. Please ensure WP REST API is enabled.");
            }

            return ExternalSiteDto.CmsDetectionResponse.builder()
                    .detectedCms(ExternalSiteType.WORDPRESS.getCode())
                    .version(version)
                    .generator("WordPress " + (version != null ? version : "(version unknown)"))
                    .apiEndpoint(restApiAvailable ? apiEndpoint : null)
                    .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                            .restApi(restApiAvailable)
                            .xmlRpc(checkXmlRpcAvailable(url))
                            .applicationPasswords(applicationPasswordsAvailable)
                            .oauth(false)
                            .build())
                    .recommendations(recommendations)
                    .build();
        }

        return null;
    }

    private ExternalSiteDto.CmsDetectionResponse detectGhost(String url, String html) {
        // Check for Ghost indicators
        boolean hasGhostMeta = html.contains("Ghost") && html.contains("generator");
        boolean hasGhostAssets = html.contains("ghost-") || GHOST_PATTERN.matcher(html).find();

        if (hasGhostMeta || hasGhostAssets) {
            return ExternalSiteDto.CmsDetectionResponse.builder()
                    .detectedCms(ExternalSiteType.GHOST.getCode())
                    .generator("Ghost CMS")
                    .apiEndpoint(url + "/ghost/api/v4/admin")
                    .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                            .restApi(true)
                            .xmlRpc(false)
                            .applicationPasswords(false)
                            .oauth(false)
                            .build())
                    .recommendations(List.of(
                            "Use Ghost Admin API with API key for publishing",
                            "Generate an Admin API key from Ghost Admin > Settings > Integrations"
                    ))
                    .build();
        }

        return null;
    }

    private boolean isWix(String html, String url) {
        return WIX_PATTERN.matcher(html).find() || WIX_PATTERN.matcher(url).find() ||
               html.contains("wix-") || html.contains("_wixCssModule");
    }

    private ExternalSiteDto.CmsDetectionResponse buildWixResponse(String url) {
        return ExternalSiteDto.CmsDetectionResponse.builder()
                .detectedCms(ExternalSiteType.WIX.getCode())
                .generator("Wix")
                .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                        .restApi(true)
                        .xmlRpc(false)
                        .applicationPasswords(false)
                        .oauth(true)
                        .build())
                .recommendations(List.of(
                        "Connect via Wix OAuth 2.0",
                        "You'll need to authorize Growlyt in your Wix dashboard"
                ))
                .build();
    }

    private boolean isShopify(String html, String url) {
        return SHOPIFY_PATTERN.matcher(html).find() || SHOPIFY_PATTERN.matcher(url).find() ||
               html.contains("Shopify.") || html.contains("cdn.shopify.com");
    }

    private ExternalSiteDto.CmsDetectionResponse buildShopifyResponse(String url) {
        return ExternalSiteDto.CmsDetectionResponse.builder()
                .detectedCms(ExternalSiteType.SHOPIFY.getCode())
                .generator("Shopify")
                .apiEndpoint(url + "/admin/api/2024-01")
                .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                        .restApi(true)
                        .xmlRpc(false)
                        .applicationPasswords(false)
                        .oauth(true)
                        .build())
                .recommendations(List.of(
                        "Connect via Shopify OAuth 2.0 or Admin API key",
                        "Create a custom app in your Shopify admin for API access"
                ))
                .build();
    }

    private boolean isSquarespace(String html) {
        return SQUARESPACE_PATTERN.matcher(html).find() ||
               html.contains("squarespace") || html.contains("sqsp");
    }

    private ExternalSiteDto.CmsDetectionResponse buildSquarespaceResponse(String url) {
        return ExternalSiteDto.CmsDetectionResponse.builder()
                .detectedCms(ExternalSiteType.SQUARESPACE.getCode())
                .generator("Squarespace")
                .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                        .restApi(true)
                        .xmlRpc(false)
                        .applicationPasswords(false)
                        .oauth(true)
                        .build())
                .recommendations(List.of(
                        "Connect via Squarespace API",
                        "Create API keys in Squarespace Settings > Developer API Keys"
                ))
                .build();
    }

    private boolean isWebflow(String html) {
        return WEBFLOW_PATTERN.matcher(html).find() ||
               html.contains("webflow") || html.contains("wf-page");
    }

    private ExternalSiteDto.CmsDetectionResponse buildWebflowResponse(String url) {
        return ExternalSiteDto.CmsDetectionResponse.builder()
                .detectedCms(ExternalSiteType.WEBFLOW.getCode())
                .generator("Webflow")
                .capabilities(ExternalSiteDto.CmsCapabilities.builder()
                        .restApi(true)
                        .xmlRpc(false)
                        .applicationPasswords(false)
                        .oauth(true)
                        .build())
                .recommendations(List.of(
                        "Connect via Webflow OAuth 2.0 or API Token",
                        "Generate an API token in Webflow Project Settings"
                ))
                .build();
    }

    // ==================== Helper Methods ====================

    private String normalizeUrl(String url) {
        if (url == null) {
            return null;
        }
        String normalized = url.toLowerCase().trim();
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "https://" + normalized;
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String fetchHtml(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Bot/1.0 (CMS Detection)");
            headers.setAccept(List.of(MediaType.TEXT_HTML));
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.debug("Failed to fetch HTML from {}: {}", url, e.getMessage());
        }
        return null;
    }

    private boolean checkRestApiAvailable(String apiEndpoint) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiEndpoint,
                    HttpMethod.HEAD,
                    entity,
                    String.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean checkApplicationPasswordsAvailable(String apiEndpoint) {
        try {
            String url = apiEndpoint.replace("/wp/v2", "/wp/v2/users/me");
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            // If we get 401 with WWW-Authenticate: Basic, application passwords might be available
            return response.getStatusCode().value() == 401 &&
                   response.getHeaders().getFirst("WWW-Authenticate") != null;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean checkXmlRpcAvailable(String baseUrl) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl + "/xmlrpc.php",
                    HttpMethod.HEAD,
                    entity,
                    String.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }
}
