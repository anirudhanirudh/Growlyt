package com.growlyt.module.competitor.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Optional;

/**
 * Client for Clearbit Logo API.
 * Uses the free logo API endpoint.
 */
@Slf4j
@Component
public class ClearbitClient {

    private static final String CLEARBIT_LOGO_URL = "https://logo.clearbit.com/";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public ClearbitClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(CLEARBIT_LOGO_URL)
                .build();
    }

    /**
     * Get logo URL for a domain.
     * Uses Clearbit's free logo API.
     *
     * @param domain The domain to fetch logo for
     * @return Optional containing the logo URL if available
     */
    @Cacheable(value = "clearbit-logos", key = "#domain", unless = "#result == null")
    public Optional<String> getLogoUrl(String domain) {
        if (domain == null || domain.isBlank()) {
            return Optional.empty();
        }

        // Normalize domain
        String normalizedDomain = domain.toLowerCase()
                .replaceAll("^https?://", "")
                .replaceAll("^www\\.", "")
                .split("/")[0];

        String logoUrl = CLEARBIT_LOGO_URL + normalizedDomain;

        try {
            // Check if logo exists by making a HEAD request
            Boolean exists = webClient.head()
                    .uri(normalizedDomain)
                    .exchangeToMono(response -> Mono.just(response.statusCode().is2xxSuccessful()))
                    .timeout(TIMEOUT)
                    .onErrorReturn(false)
                    .block();

            if (Boolean.TRUE.equals(exists)) {
                log.debug("Found logo for domain: {}", normalizedDomain);
                return Optional.of(logoUrl);
            } else {
                log.debug("No logo found for domain: {}", normalizedDomain);
                return Optional.empty();
            }
        } catch (Exception e) {
            log.warn("Error checking logo for domain {}: {}", normalizedDomain, e.getMessage());
            // Return the URL anyway - it might work even if our check failed
            return Optional.of(logoUrl);
        }
    }

    /**
     * Get logo URL without verification (faster, but may return broken URL).
     *
     * @param domain The domain
     * @return The logo URL
     */
    public String getLogoUrlDirect(String domain) {
        if (domain == null || domain.isBlank()) {
            return null;
        }

        String normalizedDomain = domain.toLowerCase()
                .replaceAll("^https?://", "")
                .replaceAll("^www\\.", "")
                .split("/")[0];

        return CLEARBIT_LOGO_URL + normalizedDomain;
    }
}
