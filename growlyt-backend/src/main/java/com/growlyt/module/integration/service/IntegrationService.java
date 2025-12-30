package com.growlyt.module.integration.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.*;
import com.growlyt.module.integration.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

/**
 * Service for managing integrations - connection, disconnection, sync.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IntegrationService {

    private final IntegrationRepository integrationRepository;
    private final IntegrationSyncLogRepository syncLogRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Value("${growlyt.integration.encryption-key:0123456789abcdef0123456789abcdef}")
    private String encryptionKey;

    // Integration catalog - available integrations
    private static final Map<String, IntegrationCatalogResponse.IntegrationInfo> INTEGRATION_CATALOG = new LinkedHashMap<>();

    static {
        // CRM Integrations
        INTEGRATION_CATALOG.put("hubspot", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("hubspot")
                .name("HubSpot")
                .description("Sync leads, contacts, and deals with HubSpot CRM")
                .logo("/integrations/hubspot.svg")
                .features(List.of("Bidirectional sync", "Lead scoring", "Deal pipeline", "Activity tracking"))
                .authType("oauth2")
                .isPremium(false)
                .build());

        INTEGRATION_CATALOG.put("salesforce", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("salesforce")
                .name("Salesforce")
                .description("Enterprise CRM integration with Salesforce")
                .logo("/integrations/salesforce.svg")
                .features(List.of("Full CRM sync", "Custom objects", "Reports", "Automation"))
                .authType("oauth2")
                .isPremium(true)
                .build());

        INTEGRATION_CATALOG.put("pipedrive", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("pipedrive")
                .name("Pipedrive")
                .description("Sales-focused CRM integration")
                .logo("/integrations/pipedrive.svg")
                .features(List.of("Deal sync", "Person sync", "Activities", "Notes"))
                .authType("oauth2")
                .isPremium(false)
                .build());

        INTEGRATION_CATALOG.put("zoho", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("zoho")
                .name("Zoho CRM")
                .description("Comprehensive CRM integration with Zoho")
                .logo("/integrations/zoho.svg")
                .features(List.of("Lead sync", "Contact sync", "Deal tracking", "Reports"))
                .authType("oauth2")
                .isPremium(false)
                .build());

        INTEGRATION_CATALOG.put("close", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("close")
                .name("Close.io")
                .description("Sales communication CRM")
                .logo("/integrations/close.svg")
                .features(List.of("Lead sync", "Email tracking", "Call logging", "Activities"))
                .authType("api_key")
                .isPremium(false)
                .build());

        // Email Marketing Integrations
        INTEGRATION_CATALOG.put("mailchimp", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("mailchimp")
                .name("Mailchimp")
                .description("Email marketing automation")
                .logo("/integrations/mailchimp.svg")
                .features(List.of("List sync", "Campaign tracking", "Audience segments", "Tags"))
                .authType("oauth2")
                .isPremium(false)
                .build());

        // Payment Integrations
        INTEGRATION_CATALOG.put("stripe", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("stripe")
                .name("Stripe")
                .description("Payment processing and subscriptions")
                .logo("/integrations/stripe.svg")
                .features(List.of("Subscription management", "Invoice sync", "Payment tracking", "Webhooks"))
                .authType("api_key")
                .isPremium(false)
                .build());

        // Scheduling Integrations
        INTEGRATION_CATALOG.put("calendly", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("calendly")
                .name("Calendly")
                .description("Meeting scheduling automation")
                .logo("/integrations/calendly.svg")
                .features(List.of("Event sync", "Lead capture", "Calendar integration"))
                .authType("oauth2")
                .isPremium(false)
                .build());

        // Communication Integrations
        INTEGRATION_CATALOG.put("slack", IntegrationCatalogResponse.IntegrationInfo.builder()
                .provider("slack")
                .name("Slack")
                .description("Team communication notifications")
                .logo("/integrations/slack.svg")
                .features(List.of("Real-time alerts", "Lead notifications", "Report delivery"))
                .authType("oauth2")
                .isPremium(false)
                .build());
    }

    /**
     * Get the integration catalog with connected status.
     */
    @Transactional(readOnly = true)
    public IntegrationCatalogResponse getCatalog(UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:view");

        // Get connected integrations
        Set<String> connectedProviders = new HashSet<>();
        integrationRepository.findByOrganization_Id(organizationId)
                .forEach(i -> connectedProviders.add(i.getProvider()));

        // Group by category
        Map<String, List<IntegrationCatalogResponse.IntegrationInfo>> byCategory = new LinkedHashMap<>();
        byCategory.put("CRM", new ArrayList<>());
        byCategory.put("Email Marketing", new ArrayList<>());
        byCategory.put("Payment", new ArrayList<>());
        byCategory.put("Scheduling", new ArrayList<>());
        byCategory.put("Communication", new ArrayList<>());

        INTEGRATION_CATALOG.forEach((key, info) -> {
            IntegrationCatalogResponse.IntegrationInfo enriched = IntegrationCatalogResponse.IntegrationInfo.builder()
                    .provider(info.getProvider())
                    .name(info.getName())
                    .description(info.getDescription())
                    .logo(info.getLogo())
                    .features(info.getFeatures())
                    .authType(info.getAuthType())
                    .isPremium(info.isPremium())
                    .isConnected(connectedProviders.contains(key))
                    .build();

            String category = getCategoryForProvider(key);
            byCategory.computeIfAbsent(category, k -> new ArrayList<>()).add(enriched);
        });

        List<IntegrationCatalogResponse.IntegrationCategory> categories = new ArrayList<>();
        byCategory.forEach((name, integrations) -> {
            if (!integrations.isEmpty()) {
                categories.add(IntegrationCatalogResponse.IntegrationCategory.builder()
                        .name(name)
                        .key(name.toLowerCase().replace(" ", "_"))
                        .integrations(integrations)
                        .build());
            }
        });

        return IntegrationCatalogResponse.builder().categories(categories).build();
    }

    /**
     * Get connected integrations for an organization.
     */
    @Transactional(readOnly = true)
    public List<IntegrationResponse> getConnectedIntegrations(UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:view");

        return integrationRepository.findByOrganization_Id(organizationId).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Get integration by ID.
     */
    @Transactional(readOnly = true)
    public IntegrationResponse getIntegration(UUID integrationId, UUID organizationId, UUID userId) {
        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "id", integrationId));

        if (!integration.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Integration does not belong to organization");
        }

        validateAccess(organizationId, userId, "integrations:view");
        return toResponse(integration);
    }

    /**
     * Initiate OAuth connection for an integration.
     */
    @Transactional
    public OAuthConnectResponse initiateOAuthConnect(UUID organizationId, ConnectIntegrationRequest request, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        String provider = request.getProvider().toLowerCase();

        // Check if already connected
        if (integrationRepository.existsByOrganization_IdAndProvider(organizationId, provider)) {
            throw new BusinessException("INTEGRATION_EXISTS", "Integration is already connected");
        }

        // Check provider exists
        if (!INTEGRATION_CATALOG.containsKey(provider)) {
            throw new BusinessException("UNKNOWN_PROVIDER", "Unknown integration provider: " + provider);
        }

        // Generate state for CSRF protection
        String state = UUID.randomUUID().toString();

        // Build authorization URL based on provider
        String authUrl = buildAuthorizationUrl(provider, state, request.getRedirectUrl());

        log.info("Initiating OAuth connect for provider {} for org {}", provider, organizationId);

        return OAuthConnectResponse.builder()
                .authorizationUrl(authUrl)
                .state(state)
                .build();
    }

    /**
     * Complete OAuth connection with authorization code.
     */
    @Transactional
    public IntegrationResponse completeOAuthConnect(UUID organizationId, String provider, String code, String state, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Exchange code for tokens (provider-specific)
        Map<String, Object> tokens = exchangeCodeForTokens(provider, code);

        // Encrypt credentials
        Map<String, Object> encryptedCreds = encryptCredentials(tokens);

        // Create integration record
        Integration integration = Integration.builder()
                .organization(org)
                .integrationType(getTypeForProvider(provider))
                .provider(provider)
                .name(INTEGRATION_CATALOG.get(provider).getName())
                .credentials(encryptedCreds)
                .status("active")
                .connectedBy(user)
                .syncConfig(getDefaultSyncConfig(provider))
                .build();

        integration = integrationRepository.save(integration);

        // Audit log
        auditService.logAsync("Integration", integration.getId(), "CREATE", null,
                Map.of("provider", provider, "type", integration.getIntegrationType()));

        log.info("Connected integration {} for org {}", provider, organizationId);

        return toResponse(integration);
    }

    /**
     * Connect an API key-based integration.
     */
    @Transactional
    public IntegrationResponse connectWithApiKey(UUID organizationId, ConnectIntegrationRequest request, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        String provider = request.getProvider().toLowerCase();

        // Check if already connected
        if (integrationRepository.existsByOrganization_IdAndProvider(organizationId, provider)) {
            throw new BusinessException("INTEGRATION_EXISTS", "Integration is already connected");
        }

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate credentials provided
        if (request.getCredentials() == null || request.getCredentials().isEmpty()) {
            throw new BusinessException("CREDENTIALS_REQUIRED", "API credentials are required");
        }

        // Encrypt credentials
        Map<String, Object> encryptedCreds = encryptCredentials(new HashMap<>(request.getCredentials()));

        // Create integration
        Integration integration = Integration.builder()
                .organization(org)
                .integrationType(getTypeForProvider(provider))
                .provider(provider)
                .name(request.getName() != null ? request.getName() : INTEGRATION_CATALOG.get(provider).getName())
                .credentials(encryptedCreds)
                .status("active")
                .connectedBy(user)
                .syncConfig(getDefaultSyncConfig(provider))
                .build();

        integration = integrationRepository.save(integration);

        // Audit log
        auditService.logAsync("Integration", integration.getId(), "CREATE", null,
                Map.of("provider", provider, "type", integration.getIntegrationType()));

        log.info("Connected API key integration {} for org {}", provider, organizationId);

        return toResponse(integration);
    }

    /**
     * Update integration configuration.
     */
    @Transactional
    public IntegrationResponse updateConfig(UUID integrationId, UpdateIntegrationConfigRequest request, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "id", integrationId));

        if (!integration.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Integration does not belong to organization");
        }

        // Update sync config
        if (request.getSyncConfig() != null) {
            Map<String, Object> syncConfig = new HashMap<>();
            UpdateIntegrationConfigRequest.SyncConfig sc = request.getSyncConfig();
            if (sc.getSyncLeads() != null) syncConfig.put("syncLeads", sc.getSyncLeads());
            if (sc.getSyncCompanies() != null) syncConfig.put("syncCompanies", sc.getSyncCompanies());
            if (sc.getSyncDeals() != null) syncConfig.put("syncDeals", sc.getSyncDeals());
            if (sc.getSyncActivities() != null) syncConfig.put("syncActivities", sc.getSyncActivities());
            if (sc.getSyncDirection() != null) syncConfig.put("direction", sc.getSyncDirection());
            if (sc.getSyncFrequency() != null) syncConfig.put("frequency", sc.getSyncFrequency());
            if (sc.getFieldMapping() != null) syncConfig.put("fieldMapping", sc.getFieldMapping());
            integration.setSyncConfig(syncConfig);
        }

        // Update general config
        if (request.getConfig() != null) {
            integration.getConfig().putAll(request.getConfig());
        }

        integration = integrationRepository.save(integration);

        auditService.logAsync("Integration", integration.getId(), "UPDATE", null,
                Map.of("action", "config_updated"));

        return toResponse(integration);
    }

    /**
     * Disconnect an integration.
     */
    @Transactional
    public void disconnect(UUID integrationId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "id", integrationId));

        if (!integration.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Integration does not belong to organization");
        }

        String provider = integration.getProvider();

        integrationRepository.delete(integration);

        auditService.logAsync("Integration", integrationId, "DELETE", null,
                Map.of("provider", provider));

        log.info("Disconnected integration {} for org {}", provider, organizationId);
    }

    /**
     * Trigger a sync for an integration.
     */
    @Transactional
    public SyncStatusResponse triggerSync(UUID integrationId, TriggerSyncRequest request, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:manage");

        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "id", integrationId));

        if (!integration.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Integration does not belong to organization");
        }

        if (!"active".equals(integration.getStatus())) {
            throw new BusinessException("INTEGRATION_INACTIVE", "Integration is not active");
        }

        // Create sync log
        IntegrationSyncLog syncLog = IntegrationSyncLog.builder()
                .integration(integration)
                .syncType(request.getSyncType())
                .direction(request.getDirection())
                .status("started")
                .build();

        syncLog = syncLogRepository.save(syncLog);

        // Trigger async sync
        executeSyncAsync(integration, syncLog);

        return SyncStatusResponse.builder()
                .syncLogId(syncLog.getId())
                .status("started")
                .syncType(request.getSyncType())
                .direction(request.getDirection())
                .startedAt(syncLog.getStartedAt())
                .message("Sync started successfully")
                .build();
    }

    /**
     * Get sync status.
     */
    @Transactional(readOnly = true)
    public SyncStatusResponse getSyncStatus(UUID integrationId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "integrations:view");

        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "id", integrationId));

        if (!integration.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Integration does not belong to organization");
        }

        IntegrationSyncLog lastSync = syncLogRepository.findTopByIntegration_IdOrderByStartedAtDesc(integrationId)
                .orElse(null);

        if (lastSync == null) {
            return SyncStatusResponse.builder()
                    .status("never_synced")
                    .message("This integration has never been synced")
                    .build();
        }

        return SyncStatusResponse.builder()
                .syncLogId(lastSync.getId())
                .status(lastSync.getStatus())
                .syncType(lastSync.getSyncType())
                .direction(lastSync.getDirection())
                .startedAt(lastSync.getStartedAt())
                .completedAt(lastSync.getCompletedAt())
                .recordsProcessed(lastSync.getRecordsProcessed())
                .recordsCreated(lastSync.getRecordsCreated())
                .recordsUpdated(lastSync.getRecordsUpdated())
                .recordsFailed(lastSync.getRecordsFailed())
                .errorDetails(lastSync.getErrorDetails())
                .durationMs(lastSync.getDurationMs())
                .build();
    }

    // --- Private Helper Methods ---

    @Async
    protected void executeSyncAsync(Integration integration, IntegrationSyncLog syncLog) {
        try {
            log.info("Starting sync for integration {}", integration.getId());

            // Simulated sync logic - in real implementation, call provider-specific sync
            Thread.sleep(2000); // Simulate work

            int processed = 50;
            int created = 10;
            int updated = 35;
            int failed = 5;

            syncLog.setRecordsProcessed(processed);
            syncLog.setRecordsCreated(created);
            syncLog.setRecordsUpdated(updated);
            syncLog.setRecordsFailed(failed);
            syncLog.complete();

            integration.setLastSyncAt(Instant.now());
            integration.setLastSyncStatus("completed");
            integration.setLastSyncError(null);

            syncLogRepository.save(syncLog);
            integrationRepository.save(integration);

            log.info("Sync completed for integration {}: processed={}, created={}, updated={}, failed={}",
                    integration.getId(), processed, created, updated, failed);

        } catch (Exception e) {
            log.error("Sync failed for integration {}: {}", integration.getId(), e.getMessage(), e);

            syncLog.fail(e.getMessage());
            integration.setLastSyncAt(Instant.now());
            integration.setLastSyncStatus("failed");
            integration.setLastSyncError(e.getMessage());

            syncLogRepository.save(syncLog);
            integrationRepository.save(integration);
        }
    }

    private void validateAccess(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this organization"));

        List<String> permissions = member.getRole().getPermissions();
        if (!permissions.contains("*") && !permissions.contains(permission)) {
            throw new ForbiddenException("Insufficient permissions");
        }
    }

    private IntegrationResponse toResponse(Integration integration) {
        return IntegrationResponse.builder()
                .id(integration.getId())
                .integrationType(integration.getIntegrationType())
                .provider(integration.getProvider())
                .name(integration.getName())
                .status(integration.getStatus())
                .syncConfig(integration.getSyncConfig())
                .config(integration.getConfig())
                .lastSyncAt(integration.getLastSyncAt())
                .lastSyncStatus(integration.getLastSyncStatus())
                .lastSyncError(integration.getLastSyncError())
                .metadata(integration.getMetadata())
                .createdAt(integration.getCreatedAt())
                .updatedAt(integration.getUpdatedAt())
                .connectedBy(integration.getConnectedBy() != null ? integration.getConnectedBy().getId() : null)
                .build();
    }

    private String getCategoryForProvider(String provider) {
        return switch (provider) {
            case "hubspot", "salesforce", "pipedrive", "zoho", "close" -> "CRM";
            case "mailchimp", "convertkit", "activecampaign" -> "Email Marketing";
            case "stripe", "paypal" -> "Payment";
            case "calendly", "acuity" -> "Scheduling";
            case "slack", "intercom" -> "Communication";
            default -> "Other";
        };
    }

    private String getTypeForProvider(String provider) {
        return switch (provider) {
            case "hubspot", "salesforce", "pipedrive", "zoho", "close" -> "crm";
            case "mailchimp", "convertkit", "activecampaign" -> "email";
            case "stripe", "paypal" -> "payment";
            case "calendly", "acuity" -> "scheduling";
            case "slack", "intercom" -> "communication";
            default -> "other";
        };
    }

    private Map<String, Object> getDefaultSyncConfig(String provider) {
        Map<String, Object> config = new HashMap<>();
        config.put("syncLeads", true);
        config.put("syncCompanies", true);
        config.put("syncDeals", false);
        config.put("syncActivities", false);
        config.put("direction", "bidirectional");
        config.put("frequency", "hourly");
        return config;
    }

    private String buildAuthorizationUrl(String provider, String state, String redirectUrl) {
        // Provider-specific OAuth URL construction
        // In real implementation, use provider-specific OAuth settings
        return String.format("https://%s.com/oauth/authorize?client_id=xxx&state=%s&redirect_uri=%s",
                provider, state, redirectUrl);
    }

    private Map<String, Object> exchangeCodeForTokens(String provider, String code) {
        // Provider-specific token exchange
        // In real implementation, call provider OAuth endpoint
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("access_token", "mock_access_token_" + UUID.randomUUID());
        tokens.put("refresh_token", "mock_refresh_token_" + UUID.randomUUID());
        tokens.put("expires_in", 3600);
        return tokens;
    }

    private Map<String, Object> encryptCredentials(Map<String, Object> credentials) {
        try {
            // AES-256-GCM encryption
            byte[] key = encryptionKey.getBytes(StandardCharsets.UTF_8);
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);

            SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
            GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);

            // Convert credentials to JSON string for encryption
            String json = credentials.toString(); // Simplified - use Jackson in real impl
            byte[] encrypted = cipher.doFinal(json.getBytes(StandardCharsets.UTF_8));

            // Store IV and encrypted data
            Map<String, Object> result = new HashMap<>();
            result.put("iv", Base64.getEncoder().encodeToString(iv));
            result.put("data", Base64.getEncoder().encodeToString(encrypted));
            result.put("encrypted", true);

            return result;
        } catch (Exception e) {
            log.error("Failed to encrypt credentials: {}", e.getMessage());
            throw new BusinessException("ENCRYPTION_FAILED", "Failed to encrypt credentials");
        }
    }
}
