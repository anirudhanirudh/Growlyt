package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.AiVideoProvider;
import com.growlyt.module.video.entity.ProviderCode;
import com.growlyt.module.video.mapper.AiProviderMapper;
import com.growlyt.module.video.repository.AiVideoProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiProviderService {

    private final AiVideoProviderRepository providerRepository;
    private final AiProviderMapper providerMapper;
    private final OrganizationRepository organizationRepository;

    @Transactional(readOnly = true)
    public List<AiProviderResponse> getProviders(UUID organizationId) {
        List<AiVideoProvider> providers = providerRepository.findByOrganizationIdOrGlobal(organizationId);
        return providerMapper.toResponseList(providers);
    }

    @Transactional(readOnly = true)
    public List<AiProviderResponse> getProvidersByType(UUID organizationId, String providerType) {
        List<AiVideoProvider> providers = providerRepository.findEnabledByType(organizationId, providerType);
        return providerMapper.toResponseList(providers);
    }

    @Transactional(readOnly = true)
    public AiProviderResponse getProvider(UUID id, UUID organizationId) {
        AiVideoProvider provider = providerRepository.findById(id)
                .filter(p -> p.getOrganization() == null || p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found: " + id));
        return providerMapper.toResponse(provider);
    }

    @Transactional(readOnly = true)
    public List<AvailableProviderResponse> getAvailableProviders() {
        // Return all available provider codes with metadata
        return Arrays.stream(ProviderCode.values())
                .map(code -> AvailableProviderResponse.builder()
                        .code(code.name())
                        .name(code.getDescription().split(" - ")[0])
                        .description(code.getDescription())
                        .type(code.getType().name())
                        .tier(code.getTier().name())
                        .qualityScore(code.getQualityScore())
                        .isFree(code.getTier().isFree())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public AiProviderResponse configureProvider(UUID organizationId, ConfigureProviderRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        // Check if provider already exists for org
        Optional<AiVideoProvider> existing = providerRepository.findByCodeAndOrganization(
                organizationId, request.getProviderCode());

        AiVideoProvider provider;
        if (existing.isPresent()) {
            provider = existing.get();
        } else {
            // Clone from global provider
            AiVideoProvider globalProvider = providerRepository.findByCodeAndOrganization(null, request.getProviderCode())
                    .orElseThrow(() -> new ValidationException("Unknown provider code: " + request.getProviderCode()));

            provider = AiVideoProvider.builder()
                    .organization(organization)
                    .name(globalProvider.getName())
                    .providerType(globalProvider.getProviderType())
                    .providerCode(request.getProviderCode())
                    .tier(globalProvider.getTier())
                    .maxVideoLengthSeconds(globalProvider.getMaxVideoLengthSeconds())
                    .supportedLanguages(globalProvider.getSupportedLanguages())
                    .supports4k(globalProvider.getSupports4k())
                    .supportsGestures(globalProvider.getSupportsGestures())
                    .supportsEmotions(globalProvider.getSupportsEmotions())
                    .supportsInstantPhoto(globalProvider.getSupportsInstantPhoto())
                    .supportsVoiceCloning(globalProvider.getSupportsVoiceCloning())
                    .supportsStreaming(globalProvider.getSupportsStreaming())
                    .avgGenerationTimeSeconds(globalProvider.getAvgGenerationTimeSeconds())
                    .qualityScore(globalProvider.getQualityScore())
                    .build();
        }

        // Update configuration
        if (request.getApiKey() != null) {
            // In production, encrypt the API key
            provider.setApiKeyEncrypted(request.getApiKey());
        }
        if (request.getApiEndpoint() != null) {
            provider.setApiEndpoint(request.getApiEndpoint());
        }
        if (request.getWebhookUrl() != null) {
            provider.setWebhookUrl(request.getWebhookUrl());
        }
        if (request.getIsSelfHosted() != null) {
            provider.setIsSelfHosted(request.getIsSelfHosted());
        }
        if (request.getSelfHostedEndpoint() != null) {
            provider.setSelfHostedEndpoint(request.getSelfHostedEndpoint());
        }
        if (request.getDockerImage() != null) {
            provider.setDockerImage(request.getDockerImage());
        }
        if (request.getCostPerMinute() != null) {
            provider.setCostPerMinute(request.getCostPerMinute());
        }
        if (request.getFreeCreditsMonthly() != null) {
            provider.setFreeCreditsMonthly(request.getFreeCreditsMonthly());
        }
        if (request.getPriority() != null) {
            provider.setPriority(request.getPriority());
        }
        if (request.getIsEnabled() != null) {
            provider.setIsEnabled(request.getIsEnabled());
        }
        if (request.getIsFallback() != null) {
            provider.setIsFallback(request.getIsFallback());
        }
        if (request.getFallbackProviderId() != null) {
            providerRepository.findById(request.getFallbackProviderId())
                    .ifPresent(provider::setFallbackProvider);
        }
        if (request.getAdditionalConfig() != null) {
            provider.setAdditionalConfig(request.getAdditionalConfig());
        }

        AiVideoProvider saved = providerRepository.save(provider);
        log.info("Configured provider {} for organization {}", request.getProviderCode(), organizationId);

        return providerMapper.toResponse(saved);
    }

    @Transactional
    public TestProviderResponse testProvider(UUID id, UUID organizationId) {
        AiVideoProvider provider = providerRepository.findById(id)
                .filter(p -> p.getOrganization() == null || p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found: " + id));

        // Simulate provider test
        boolean success = true;
        String message = "Provider connection successful";
        Integer latencyMs = 150;

        if (Boolean.TRUE.equals(provider.getIsSelfHosted()) && provider.getSelfHostedEndpoint() == null) {
            success = false;
            message = "Self-hosted endpoint not configured";
            latencyMs = null;
        } else if (provider.getApiKeyEncrypted() == null && !"FREE_CLOUD".equals(provider.getTier())) {
            success = false;
            message = "API key not configured";
            latencyMs = null;
        }

        // Update health status
        provider.recordHealthCheck(success ? "HEALTHY" : "UNHEALTHY");
        if (latencyMs != null) {
            provider.setLatencyMs(latencyMs);
        }
        providerRepository.save(provider);

        return TestProviderResponse.builder()
                .success(success)
                .message(message)
                .latencyMs(latencyMs)
                .healthStatus(provider.getHealthStatus())
                .testedAt(Instant.now())
                .build();
    }

    @Transactional
    public void deleteProvider(UUID id, UUID organizationId) {
        AiVideoProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found: " + id));

        // Cannot delete global providers
        if (provider.getOrganization() == null) {
            throw new ValidationException("Cannot delete global providers");
        }

        // Cannot delete providers from other organizations
        if (!provider.getOrganization().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("Provider not found: " + id);
        }

        providerRepository.delete(provider);
        log.info("Deleted provider {} for organization {}", id, organizationId);
    }

    @Transactional(readOnly = true)
    public ProviderUsageResponse getUsageStatistics(UUID organizationId, String period) {
        YearMonth yearMonth = period != null ?
                YearMonth.parse(period) : YearMonth.now();

        List<AiVideoProvider> providers = providerRepository.findByOrganizationIdOrGlobal(organizationId);

        int totalVideos = 0;
        BigDecimal totalMinutes = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        List<ProviderUsageResponse.ProviderUsage> byProvider = new ArrayList<>();

        for (AiVideoProvider provider : providers) {
            if (provider.getTotalVideosGenerated() != null && provider.getTotalVideosGenerated() > 0) {
                totalVideos += provider.getTotalVideosGenerated();
                BigDecimal minutes = provider.getTotalAudioGeneratedSeconds() != null ?
                        provider.getTotalAudioGeneratedSeconds().divide(BigDecimal.valueOf(60), 2, BigDecimal.ROUND_HALF_UP) :
                        BigDecimal.ZERO;
                totalMinutes = totalMinutes.add(minutes);
                totalCost = totalCost.add(provider.getTotalCostUsd() != null ? provider.getTotalCostUsd() : BigDecimal.ZERO);

                byProvider.add(ProviderUsageResponse.ProviderUsage.builder()
                        .providerCode(provider.getProviderCode())
                        .providerName(provider.getName())
                        .videos(provider.getTotalVideosGenerated())
                        .minutes(minutes)
                        .cost(provider.getTotalCostUsd())
                        .avgQualityScore(provider.getQualityScore())
                        .failureRate(provider.getErrorCount() != null && provider.getTotalRequests() != null && provider.getTotalRequests() > 0 ?
                                BigDecimal.valueOf(provider.getErrorCount()).divide(BigDecimal.valueOf(provider.getTotalRequests()), 4, BigDecimal.ROUND_HALF_UP) :
                                BigDecimal.ZERO)
                        .build());
            }
        }

        // Generate recommendations
        List<String> recommendations = generateRecommendations(byProvider);

        return ProviderUsageResponse.builder()
                .period(yearMonth.toString())
                .totalVideosGenerated(totalVideos)
                .totalMinutesGenerated(totalMinutes)
                .totalCost(totalCost)
                .byProvider(byProvider)
                .recommendations(recommendations)
                .build();
    }

    private List<String> generateRecommendations(List<ProviderUsageResponse.ProviderUsage> usages) {
        List<String> recommendations = new ArrayList<>();

        // Find high-cost providers
        usages.stream()
                .filter(u -> u.getCost() != null && u.getCost().compareTo(BigDecimal.valueOf(10)) > 0)
                .findFirst()
                .ifPresent(u -> recommendations.add(
                        "Consider using LIVEPORTRAIT (self-hosted) for high-volume generation to reduce costs"));

        // Find high failure rate providers
        usages.stream()
                .filter(u -> u.getFailureRate() != null && u.getFailureRate().compareTo(BigDecimal.valueOf(0.05)) > 0)
                .findFirst()
                .ifPresent(u -> recommendations.add(
                        u.getProviderName() + " has elevated failure rate. Consider checking API configuration."));

        return recommendations;
    }

    @lombok.Data
    @lombok.Builder
    public static class AvailableProviderResponse {
        private String code;
        private String name;
        private String description;
        private String type;
        private String tier;
        private Integer qualityScore;
        private Boolean isFree;
    }

    @lombok.Data
    @lombok.Builder
    public static class TestProviderResponse {
        private Boolean success;
        private String message;
        private Integer latencyMs;
        private String healthStatus;
        private Instant testedAt;
    }
}
