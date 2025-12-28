package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.distribution.dto.EmailIntegrationDto;
import com.growlyt.module.distribution.entity.EmailIntegration;
import com.growlyt.module.distribution.repository.EmailIntegrationRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for Email Marketing Integration (BE-194).
 * Handles Mailchimp, ConvertKit, ActiveCampaign, and Klaviyo integrations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailIntegrationService {

    private final EmailIntegrationRepository integrationRepository;
    private final TokenEncryptionService encryptionService;
    private final AuditService auditService;

    private static final Map<String, EmailIntegrationDto.PlatformInfo> PLATFORMS = Map.of(
            "mailchimp", EmailIntegrationDto.PlatformInfo.builder()
                    .platform("mailchimp").label("Mailchimp")
                    .description("Popular email marketing platform with advanced automation")
                    .logoUrl("/integrations/mailchimp.svg")
                    .requiresApiSecret(false).requiresServerPrefix(true)
                    .features(List.of("Audience management", "Automation", "Templates", "Analytics")).build(),
            "convertkit", EmailIntegrationDto.PlatformInfo.builder()
                    .platform("convertkit").label("ConvertKit")
                    .description("Email marketing for creators")
                    .logoUrl("/integrations/convertkit.svg")
                    .requiresApiSecret(true).requiresServerPrefix(false)
                    .features(List.of("Visual automations", "Landing pages", "Creator-focused")).build(),
            "activecampaign", EmailIntegrationDto.PlatformInfo.builder()
                    .platform("activecampaign").label("ActiveCampaign")
                    .description("Customer experience automation platform")
                    .logoUrl("/integrations/activecampaign.svg")
                    .requiresApiSecret(false).requiresServerPrefix(false)
                    .features(List.of("CRM integration", "Advanced automation", "Site tracking")).build(),
            "klaviyo", EmailIntegrationDto.PlatformInfo.builder()
                    .platform("klaviyo").label("Klaviyo")
                    .description("E-commerce focused email and SMS marketing")
                    .logoUrl("/integrations/klaviyo.svg")
                    .requiresApiSecret(false).requiresServerPrefix(false)
                    .features(List.of("E-commerce integration", "Segmentation", "Predictive analytics")).build()
    );

    /**
     * Get all integrations for an organization.
     */
    @Transactional(readOnly = true)
    public List<EmailIntegrationDto.Response> getIntegrations(UUID organizationId) {
        return integrationRepository.findByOrganizationId(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get active integrations.
     */
    @Transactional(readOnly = true)
    public List<EmailIntegrationDto.Response> getActiveIntegrations(UUID organizationId) {
        return integrationRepository.findByOrganizationIdAndIsActiveTrue(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get a specific integration.
     */
    @Transactional(readOnly = true)
    public EmailIntegrationDto.Response getIntegration(UUID organizationId, UUID integrationId) {
        EmailIntegration integration = integrationRepository.findByOrganizationIdAndId(organizationId, integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));
        return mapToResponse(integration);
    }

    /**
     * Get integration summary.
     */
    @Transactional(readOnly = true)
    public EmailIntegrationDto.IntegrationSummary getSummary(UUID organizationId) {
        List<EmailIntegration> integrations = integrationRepository.findByOrganizationId(organizationId);

        int totalLists = integrations.stream()
                .mapToInt(i -> i.getListsSynced() != null ? i.getListsSynced().size() : 0)
                .sum();
        int totalSubscribers = integrations.stream()
                .mapToInt(EmailIntegration::getTotalSubscribers)
                .sum();

        // Get available platforms (not yet connected)
        Set<String> connectedPlatforms = integrations.stream()
                .map(EmailIntegration::getPlatform)
                .collect(java.util.stream.Collectors.toSet());

        List<EmailIntegrationDto.PlatformInfo> availablePlatforms = PLATFORMS.values().stream()
                .filter(p -> !connectedPlatforms.contains(p.getPlatform()))
                .toList();

        return EmailIntegrationDto.IntegrationSummary.builder()
                .connectedPlatforms(integrations.size())
                .totalLists(totalLists)
                .totalSubscribers(totalSubscribers)
                .integrations(integrations.stream().map(this::mapToResponse).toList())
                .availablePlatforms(availablePlatforms)
                .build();
    }

    /**
     * Connect to an email platform.
     */
    @Transactional
    public EmailIntegrationDto.Response connectPlatform(
            UUID organizationId,
            EmailIntegrationDto.ConnectRequest request,
            UUID userId) {

        // Validate platform
        if (!PLATFORMS.containsKey(request.getPlatform().toLowerCase())) {
            throw new BusinessException("INVALID_PLATFORM",
                    "Unsupported platform. Available: " + String.join(", ", PLATFORMS.keySet()));
        }

        // Check if already connected
        if (integrationRepository.existsByOrganizationIdAndPlatform(organizationId, request.getPlatform())) {
            throw new ConflictException("Platform already connected. Disconnect first to reconnect.");
        }

        // Validate API key by testing connection
        PlatformConnectionResult connectionResult = testPlatformConnection(request);
        if (!connectionResult.isSuccess()) {
            throw new BusinessException("CONNECTION_FAILED", connectionResult.getErrorMessage());
        }

        EmailIntegration integration = EmailIntegration.builder()
                .organizationId(organizationId)
                .platform(request.getPlatform().toLowerCase())
                .apiKey(encryptionService.encrypt(request.getApiKey()))
                .apiSecret(request.getApiSecret() != null ?
                        encryptionService.encrypt(request.getApiSecret()) : null)
                .serverPrefix(request.getServerPrefix())
                .accountId(connectionResult.getAccountId())
                .accountName(connectionResult.getAccountName())
                .isActive(true)
                .syncStatus("pending")
                .connectedBy(userId)
                .build();

        integration = integrationRepository.save(integration);

        // Async sync lists
        syncListsAsync(integration.getId());

        auditService.log("EMAIL_INTEGRATION_CONNECTED", "email_integrations", integration.getId(),
                Map.of("platform", request.getPlatform()));

        log.info("Connected email platform {} for org {}", request.getPlatform(), organizationId);

        return mapToResponse(integration);
    }

    /**
     * Update an integration.
     */
    @Transactional
    public EmailIntegrationDto.Response updateIntegration(
            UUID organizationId,
            UUID integrationId,
            EmailIntegrationDto.UpdateRequest request) {

        EmailIntegration integration = integrationRepository.findByOrganizationIdAndId(organizationId, integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));

        if (request.getDefaultListId() != null) {
            integration.setDefaultListId(request.getDefaultListId());
        }
        if (request.getIsActive() != null) {
            integration.setIsActive(request.getIsActive());
        }

        integration = integrationRepository.save(integration);

        return mapToResponse(integration);
    }

    /**
     * Disconnect a platform.
     */
    @Transactional
    public void disconnectPlatform(UUID organizationId, UUID integrationId) {
        EmailIntegration integration = integrationRepository.findByOrganizationIdAndId(organizationId, integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));

        // Clear sensitive data
        integration.setApiKey(null);
        integration.setApiSecret(null);
        integration.setIsActive(false);
        integration.setListsSynced(new ArrayList<>());
        integrationRepository.save(integration);

        auditService.log("EMAIL_INTEGRATION_DISCONNECTED", "email_integrations", integrationId,
                Map.of("platform", integration.getPlatform()));

        log.info("Disconnected email platform {} for org {}", integration.getPlatform(), organizationId);
    }

    /**
     * Sync lists from platform.
     */
    @Transactional
    public EmailIntegrationDto.Response syncLists(UUID organizationId, UUID integrationId) {
        EmailIntegration integration = integrationRepository.findByOrganizationIdAndId(organizationId, integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));

        if (!integration.getIsActive() || integration.getApiKey() == null) {
            throw new BusinessException("INTEGRATION_INACTIVE", "Integration is not active");
        }

        integration.startSync();
        integrationRepository.save(integration);

        try {
            List<Map<String, Object>> lists = fetchListsFromPlatform(integration);
            integration.completeSync(lists);

            log.info("Synced {} lists for {} integration", lists.size(), integration.getPlatform());
        } catch (Exception e) {
            integration.failSync(e.getMessage());
            log.error("Failed to sync lists for {} integration: {}", integration.getPlatform(), e.getMessage());
        }

        return mapToResponse(integrationRepository.save(integration));
    }

    /**
     * Async sync lists.
     */
    @Async
    public void syncListsAsync(UUID integrationId) {
        try {
            Thread.sleep(1000); // Small delay
            EmailIntegration integration = integrationRepository.findById(integrationId).orElse(null);
            if (integration != null && integration.getIsActive()) {
                syncLists(integration.getOrganizationId(), integrationId);
            }
        } catch (Exception e) {
            log.error("Async sync failed for integration {}: {}", integrationId, e.getMessage());
        }
    }

    /**
     * Get available platforms.
     */
    public List<EmailIntegrationDto.PlatformInfo> getAvailablePlatforms() {
        return new ArrayList<>(PLATFORMS.values());
    }

    /**
     * Get decrypted API key for making API calls.
     */
    @Transactional(readOnly = true)
    public String getApiKey(UUID integrationId) {
        EmailIntegration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));

        if (!integration.getIsActive()) {
            throw new BusinessException("INTEGRATION_INACTIVE", "Integration is not active");
        }

        return encryptionService.decrypt(integration.getApiKey());
    }

    // ==================== Private Helper Methods ====================

    private PlatformConnectionResult testPlatformConnection(EmailIntegrationDto.ConnectRequest request) {
        // In production, this would make actual API calls to verify credentials
        log.info("Testing connection to {}", request.getPlatform());

        // Simulate successful connection
        return PlatformConnectionResult.builder()
                .success(true)
                .accountId("account_" + UUID.randomUUID().toString().substring(0, 8))
                .accountName("Marketing Account")
                .build();
    }

    private List<Map<String, Object>> fetchListsFromPlatform(EmailIntegration integration) {
        // In production, this would call the platform's API
        String decryptedApiKey = encryptionService.decrypt(integration.getApiKey());
        log.info("Fetching lists from {} with API key starting with {}...",
                integration.getPlatform(), decryptedApiKey.substring(0, 4));

        // Return mock lists
        List<Map<String, Object>> lists = new ArrayList<>();

        lists.add(Map.of(
                "id", "list_1",
                "name", "Main Newsletter",
                "memberCount", 5000
        ));
        lists.add(Map.of(
                "id", "list_2",
                "name", "Product Updates",
                "memberCount", 3500
        ));
        lists.add(Map.of(
                "id", "list_3",
                "name", "VIP Customers",
                "memberCount", 500
        ));

        return lists;
    }

    private EmailIntegrationDto.Response mapToResponse(EmailIntegration integration) {
        EmailIntegrationDto.PlatformInfo platformInfo = PLATFORMS.get(integration.getPlatform());

        List<EmailIntegrationDto.MailingList> lists = new ArrayList<>();
        if (integration.getListsSynced() != null) {
            for (Map<String, Object> listData : integration.getListsSynced()) {
                lists.add(EmailIntegrationDto.MailingList.builder()
                        .id((String) listData.get("id"))
                        .name((String) listData.get("name"))
                        .memberCount(listData.get("memberCount") instanceof Number ?
                                ((Number) listData.get("memberCount")).intValue() : 0)
                        .isDefault(listData.get("id").equals(integration.getDefaultListId()))
                        .build());
            }
        }

        return EmailIntegrationDto.Response.builder()
                .id(integration.getId())
                .platform(integration.getPlatform())
                .platformLabel(platformInfo != null ? platformInfo.getLabel() : integration.getPlatform())
                .platformIcon(integration.getPlatform())
                .accountId(integration.getAccountId())
                .accountName(integration.getAccountName())
                .isActive(integration.getIsActive())
                .syncStatus(integration.getSyncStatus())
                .syncError(integration.getSyncError())
                .lastSyncAt(integration.getLastSyncAt())
                .lists(lists)
                .defaultListId(integration.getDefaultListId())
                .totalSubscribers(integration.getTotalSubscribers())
                .createdAt(integration.getCreatedAt())
                .updatedAt(integration.getUpdatedAt())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    private static class PlatformConnectionResult {
        private boolean success;
        private String accountId;
        private String accountName;
        private String errorMessage;
    }
}
