package com.growlyt.common.util;

import com.github.slugify.Slugify;

import java.util.UUID;

/**
 * Utility class for generating URL-friendly slugs.
 */
public final class SlugUtil {

    private static final Slugify SLUGIFY = Slugify.builder()
            .lowerCase(true)
            .build();

    private SlugUtil() {
        // Utility class
    }

    /**
     * Generate a URL-friendly slug from the given text.
     */
    public static String slugify(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return SLUGIFY.slugify(text);
    }

    /**
     * Generate a unique slug by appending a short UUID suffix.
     */
    public static String uniqueSlugify(String text) {
        String baseSlug = slugify(text);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return baseSlug.isEmpty() ? suffix : baseSlug + "-" + suffix;
    }

    /**
     * Generate a slug with a numeric suffix.
     */
    public static String slugifyWithSuffix(String text, int suffix) {
        String baseSlug = slugify(text);
        return baseSlug + "-" + suffix;
    }

    /**
     * Check if a string is a valid slug (lowercase, alphanumeric, hyphens only).
     */
    public static boolean isValidSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return false;
        }
        return slug.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    }

    /**
     * Normalize a potential slug (remove invalid characters, lowercase).
     */
    public static String normalize(String potentialSlug) {
        if (potentialSlug == null || potentialSlug.isBlank()) {
            return "";
        }
        return potentialSlug.toLowerCase()
                .replaceAll("[^a-z0-9-]", "")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
