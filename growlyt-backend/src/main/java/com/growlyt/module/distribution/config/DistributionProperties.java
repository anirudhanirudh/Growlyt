package com.growlyt.module.distribution.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for Distribution module.
 */
@Data
@Component
@ConfigurationProperties(prefix = "growlyt.distribution")
public class DistributionProperties {

    /**
     * Encryption settings for OAuth tokens.
     */
    private Encryption encryption = new Encryption();

    /**
     * OAuth settings for social platforms.
     */
    private OAuth oauth = new OAuth();

    /**
     * Scheduling settings.
     */
    private Scheduling scheduling = new Scheduling();

    /**
     * AI repurposing settings.
     */
    private Repurposing repurposing = new Repurposing();

    @Data
    public static class Encryption {
        /**
         * AES-256 encryption key (32 bytes, hex encoded).
         */
        private String key = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

        /**
         * Initialization vector for AES (16 bytes, hex encoded).
         */
        private String iv = "0123456789abcdef0123456789abcdef";
    }

    @Data
    public static class OAuth {
        private Platform linkedin = new Platform();
        private Platform twitter = new Platform();
        private Platform facebook = new Platform();
        private Platform instagram = new Platform();
        private Platform medium = new Platform();

        @Data
        public static class Platform {
            private String clientId;
            private String clientSecret;
            private String redirectUri;
            private String scopes;
        }
    }

    @Data
    public static class Scheduling {
        /**
         * How often to check for posts due for publishing (in seconds).
         */
        private int checkIntervalSeconds = 60;

        /**
         * Maximum retry attempts for failed posts.
         */
        private int maxRetryAttempts = 3;

        /**
         * Delay between retries (in minutes).
         */
        private int retryDelayMinutes = 5;
    }

    @Data
    public static class Repurposing {
        /**
         * Maximum suggestions per article.
         */
        private int maxSuggestionsPerArticle = 6;

        /**
         * Whether to auto-generate suggestions for new articles.
         */
        private boolean autoGenerateOnPublish = true;

        /**
         * Content types to generate.
         */
        private String[] contentTypes = {
            "twitter_thread", "linkedin_post", "instagram_caption",
            "quote_graphic", "newsletter_section"
        };
    }
}
