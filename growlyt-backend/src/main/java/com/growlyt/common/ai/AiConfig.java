package com.growlyt.common.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * AI configuration for OpenAI/Anthropic integration.
 */
@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class AiConfig {

    private String provider = "openai";
    private OpenAiConfig openai = new OpenAiConfig();
    private AnthropicConfig anthropic = new AnthropicConfig();

    @Data
    public static class OpenAiConfig {
        private String apiKey;
        private String model = "gpt-4-turbo-preview";
        private String baseUrl = "https://api.openai.com/v1";
        // Increased timeout for long-form content generation (3000+ words)
        private int timeoutSeconds = 180;
        private int maxRetries = 3;
    }

    @Data
    public static class AnthropicConfig {
        private String apiKey;
        private String model = "claude-3-sonnet-20240229";
        private String baseUrl = "https://api.anthropic.com/v1";
    }

    @Bean
    public WebClient aiWebClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
    }

    /**
     * Check if AI is configured and available.
     */
    public boolean isConfigured() {
        if ("openai".equalsIgnoreCase(provider)) {
            return openai != null && openai.getApiKey() != null && !openai.getApiKey().isBlank();
        } else if ("anthropic".equalsIgnoreCase(provider)) {
            return anthropic != null && anthropic.getApiKey() != null && !anthropic.getApiKey().isBlank();
        }
        return false;
    }

    /**
     * Get timeout duration.
     */
    public Duration getTimeout() {
        return Duration.ofSeconds(openai.getTimeoutSeconds());
    }
}
