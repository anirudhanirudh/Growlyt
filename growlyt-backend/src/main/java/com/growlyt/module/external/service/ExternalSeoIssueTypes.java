package com.growlyt.module.external.service;

import com.growlyt.module.external.dto.ExternalSeoIssueDto;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * Defines all SEO issue types that can be detected during external website audits.
 */
@Getter
public enum ExternalSeoIssueTypes {

    // Technical Issues
    MISSING_SITEMAP("Technical", "HIGH", "Missing Sitemap",
            "No XML sitemap found at /sitemap.xml",
            "Create and submit an XML sitemap to help search engines discover your pages"),

    BROKEN_LINKS("Technical", "MEDIUM", "Broken Links",
            "Page contains links that return 4xx or 5xx errors",
            "Fix or remove broken links to improve user experience and crawlability"),

    REDIRECT_CHAINS("Technical", "MEDIUM", "Redirect Chains",
            "Multiple redirects before reaching final destination",
            "Reduce redirect chains to improve page load speed and crawl efficiency"),

    DUPLICATE_CONTENT("Technical", "HIGH", "Duplicate Content",
            "Similar or identical content found on multiple URLs",
            "Use canonical tags or 301 redirects to consolidate duplicate content"),

    MISSING_CANONICAL("Technical", "MEDIUM", "Missing Canonical Tag",
            "Page lacks a canonical URL specification",
            "Add rel='canonical' to specify the preferred version of this page"),

    ORPHAN_PAGES("Technical", "MEDIUM", "Orphan Pages",
            "Pages not linked from any other page on the site",
            "Add internal links to orphan pages to help search engines discover them"),

    LONG_URL("Technical", "LOW", "Long URL",
            "URL exceeds recommended length of 75 characters",
            "Shorten URLs for better readability and sharing"),

    // Content Issues
    MISSING_TITLE("Content", "CRITICAL", "Missing Page Title",
            "Page is missing the <title> tag",
            "Add a unique, descriptive title tag to every page"),

    SHORT_TITLE("Content", "MEDIUM", "Short Page Title",
            "Title tag is too short (less than 30 characters)",
            "Expand title to include target keyword and be 50-60 characters"),

    LONG_TITLE("Content", "LOW", "Long Page Title",
            "Title tag exceeds 60 characters and may be truncated",
            "Shorten title to 50-60 characters for optimal display"),

    MISSING_META_DESCRIPTION("Content", "HIGH", "Missing Meta Description",
            "Page is missing the meta description",
            "Add a unique, compelling meta description (120-160 characters)"),

    SHORT_META_DESCRIPTION("Content", "MEDIUM", "Short Meta Description",
            "Meta description is too short (less than 70 characters)",
            "Expand meta description to 120-160 characters"),

    LONG_META_DESCRIPTION("Content", "LOW", "Long Meta Description",
            "Meta description exceeds 160 characters and may be truncated",
            "Shorten meta description to 120-160 characters"),

    MISSING_H1("Content", "HIGH", "Missing H1 Tag",
            "Page is missing the H1 heading",
            "Add a single, descriptive H1 tag that includes target keyword"),

    MULTIPLE_H1("Content", "MEDIUM", "Multiple H1 Tags",
            "Page has more than one H1 heading",
            "Use only one H1 tag per page; use H2-H6 for subheadings"),

    THIN_CONTENT("Content", "HIGH", "Thin Content",
            "Page has less than 300 words of content",
            "Add more valuable content to improve search rankings"),

    DUPLICATE_TITLE("Content", "HIGH", "Duplicate Title",
            "Multiple pages share the same title tag",
            "Create unique titles for each page"),

    DUPLICATE_META_DESCRIPTION("Content", "MEDIUM", "Duplicate Meta Description",
            "Multiple pages share the same meta description",
            "Write unique meta descriptions for each page"),

    // Performance Issues
    SLOW_PAGE_LOAD("Performance", "HIGH", "Slow Page Load",
            "Page takes more than 3 seconds to load",
            "Optimize images, enable caching, and minimize JavaScript"),

    LARGE_PAGE_SIZE("Performance", "MEDIUM", "Large Page Size",
            "Page size exceeds 3MB",
            "Compress images and minify CSS/JavaScript to reduce page size"),

    LARGE_IMAGES("Performance", "MEDIUM", "Large Images",
            "Images not optimized or too large",
            "Compress images and use appropriate formats (WebP, AVIF)"),

    RENDER_BLOCKING_RESOURCES("Performance", "MEDIUM", "Render-Blocking Resources",
            "CSS/JS blocking page rendering",
            "Defer non-critical CSS/JS and inline critical styles"),

    NO_BROWSER_CACHING("Performance", "MEDIUM", "No Browser Caching",
            "Resources not leveraging browser caching",
            "Set appropriate Cache-Control headers for static resources"),

    NO_COMPRESSION("Performance", "MEDIUM", "No Compression",
            "Text resources not compressed with gzip/brotli",
            "Enable gzip or Brotli compression on your server"),

    // Mobile Issues
    NOT_MOBILE_FRIENDLY("Mobile", "CRITICAL", "Not Mobile-Friendly",
            "Page fails mobile-friendly test",
            "Implement responsive design or mobile-specific layout"),

    SMALL_TAP_TARGETS("Mobile", "MEDIUM", "Small Tap Targets",
            "Interactive elements too small for touch devices",
            "Increase button/link size to at least 48x48 pixels"),

    VIEWPORT_NOT_SET("Mobile", "HIGH", "Viewport Not Configured",
            "Missing or incorrect viewport meta tag",
            "Add <meta name='viewport' content='width=device-width, initial-scale=1'>"),

    CONTENT_WIDER_THAN_SCREEN("Mobile", "MEDIUM", "Content Wider Than Screen",
            "Page content extends beyond mobile viewport",
            "Ensure all elements fit within the viewport width"),

    TEXT_TOO_SMALL("Mobile", "MEDIUM", "Text Too Small",
            "Font size is below 16px on mobile",
            "Use a base font size of at least 16px for body text"),

    // Security Issues
    MIXED_CONTENT("Security", "HIGH", "Mixed Content",
            "HTTPS page loads HTTP resources",
            "Update all resource URLs to use HTTPS"),

    EXPIRED_SSL("Security", "CRITICAL", "Expired SSL Certificate",
            "SSL certificate has expired or is invalid",
            "Renew SSL certificate immediately"),

    MISSING_HSTS("Security", "MEDIUM", "Missing HSTS Header",
            "HTTP Strict Transport Security not configured",
            "Add Strict-Transport-Security header"),

    MISSING_X_FRAME_OPTIONS("Security", "MEDIUM", "Missing X-Frame-Options",
            "Page can be embedded in iframes (clickjacking risk)",
            "Add X-Frame-Options header"),

    MISSING_CSP("Security", "LOW", "Missing Content Security Policy",
            "No Content-Security-Policy header set",
            "Implement CSP to prevent XSS attacks"),

    // Accessibility Issues
    MISSING_ALT_TEXT("Accessibility", "HIGH", "Missing Image Alt Text",
            "Images lacking alternative text descriptions",
            "Add descriptive alt text to all meaningful images"),

    LOW_CONTRAST("Accessibility", "MEDIUM", "Low Color Contrast",
            "Text has insufficient contrast with background",
            "Ensure color contrast ratio of at least 4.5:1"),

    MISSING_FORM_LABELS("Accessibility", "HIGH", "Missing Form Labels",
            "Form inputs without associated labels",
            "Add <label> elements linked to form controls"),

    MISSING_LANG_ATTRIBUTE("Accessibility", "MEDIUM", "Missing Language Attribute",
            "HTML element missing lang attribute",
            "Add lang attribute to <html> element"),

    MISSING_SKIP_LINK("Accessibility", "LOW", "Missing Skip Link",
            "No skip navigation link for keyboard users",
            "Add a 'Skip to main content' link at the top of the page"),

    EMPTY_LINKS("Accessibility", "MEDIUM", "Empty Links",
            "Links with no text or accessible name",
            "Add descriptive text or aria-label to all links");

    private final String category;
    private final String defaultSeverity;
    private final String title;
    private final String description;
    private final String recommendation;

    ExternalSeoIssueTypes(String category, String defaultSeverity, String title,
                          String description, String recommendation) {
        this.category = category;
        this.defaultSeverity = defaultSeverity;
        this.title = title;
        this.description = description;
        this.recommendation = recommendation;
    }

    /**
     * Get all issue types as DTOs.
     */
    public static List<ExternalSeoIssueDto.IssueTypeDefinition> getAllIssueTypes() {
        return Arrays.stream(values())
                .map(type -> ExternalSeoIssueDto.IssueTypeDefinition.builder()
                        .code(type.name())
                        .name(type.title)
                        .category(type.category)
                        .defaultSeverity(type.defaultSeverity)
                        .description(type.description)
                        .recommendation(type.recommendation)
                        .build())
                .toList();
    }

    /**
     * Get issue types by category.
     */
    public static List<ExternalSeoIssueDto.IssueTypeDefinition> getIssueTypesByCategory(String category) {
        return Arrays.stream(values())
                .filter(type -> type.category.equalsIgnoreCase(category))
                .map(type -> ExternalSeoIssueDto.IssueTypeDefinition.builder()
                        .code(type.name())
                        .name(type.title)
                        .category(type.category)
                        .defaultSeverity(type.defaultSeverity)
                        .description(type.description)
                        .recommendation(type.recommendation)
                        .build())
                .toList();
    }

    /**
     * Find issue type by code.
     */
    public static ExternalSeoIssueTypes fromCode(String code) {
        try {
            return valueOf(code);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
