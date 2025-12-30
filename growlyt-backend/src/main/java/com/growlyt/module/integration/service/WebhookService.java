package com.growlyt.module.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.Webhook;
import com.growlyt.module.integration.entity.WebhookDelivery;
import com.growlyt.module.integration.repository.WebhookDeliveryRepository;
import com.growlyt.module.integration.repository.WebhookRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for managing webhooks and delivering events.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookRepository webhookRepository;
    private final WebhookDeliveryRepository deliveryRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int SECRET_LENGTH = 32;

    // Retry intervals in minutes
    private static final int[] RETRY_INTERVALS = {1, 5, 30};

    /**
     * List webhooks for an organization.
     */
    @Transactional(readOnly = true)
    public Page<WebhookResponse> listWebhooks(UUID organizationId, UUID userId, Pageable pageable) {
        validateAccess(organizationId, userId, "webhooks:view");

        return webhookRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable)
                .map(this::toResponse);
    }

    /**
     * Get webhook by ID.
     */
    @Transactional(readOnly = true)
    public WebhookResponse getWebhook(UUID webhookId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "webhooks:view");

        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook", "id", webhookId));

        if (!webhook.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Webhook does not belong to organization");
        }

        return toResponse(webhook);
    }

    /**
     * Create a new webhook.
     */
    @Transactional
    public WebhookResponse createWebhook(UUID organizationId, CreateWebhookRequest request, UUID userId) {
        validateAccess(organizationId, userId, "webhooks:manage");

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check for duplicate name
        if (webhookRepository.existsByOrganization_IdAndName(organizationId, request.getName())) {
            throw new BusinessException("DUPLICATE_NAME", "A webhook with this name already exists");
        }

        // Check webhook limit
        long activeWebhooks = webhookRepository.countActiveByOrganizationId(organizationId);
        if (activeWebhooks >= 20) {
            throw new BusinessException("WEBHOOK_LIMIT_REACHED", "Maximum number of webhooks reached (20)");
        }

        // Generate secret if not provided
        String secret = request.getSecret();
        if (secret == null || secret.isEmpty()) {
            secret = generateSecret();
        }

        Webhook webhook = Webhook.builder()
                .organization(org)
                .name(request.getName())
                .url(request.getUrl())
                .secret(secret)
                .events(request.getEvents())
                .headers(request.getHeaders() != null ? request.getHeaders() : new HashMap<>())
                .retryCount(request.getRetryCount() != null ? request.getRetryCount() : 3)
                .timeoutSeconds(request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : 30)
                .createdBy(user)
                .build();

        webhook = webhookRepository.save(webhook);

        auditService.logAsync("Webhook", webhook.getId(), "CREATE", null,
                Map.of("name", request.getName(), "events", request.getEvents()));

        log.info("Created webhook {} for org {}", webhook.getName(), organizationId);

        // Return response with secret (only time it's visible)
        WebhookResponse response = toResponse(webhook);
        response.setSecret(secret);
        response.setMessage("Webhook created. Save the secret - it won't be shown again.");

        return response;
    }

    /**
     * Update a webhook.
     */
    @Transactional
    public WebhookResponse updateWebhook(UUID webhookId, UpdateWebhookRequest request, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "webhooks:manage");

        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook", "id", webhookId));

        if (!webhook.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Webhook does not belong to organization");
        }

        if (request.getName() != null) {
            webhook.setName(request.getName());
        }
        if (request.getUrl() != null) {
            webhook.setUrl(request.getUrl());
        }
        if (request.getEvents() != null && !request.getEvents().isEmpty()) {
            webhook.setEvents(request.getEvents());
        }
        if (request.getHeaders() != null) {
            webhook.setHeaders(request.getHeaders());
        }
        if (request.getIsActive() != null) {
            webhook.setIsActive(request.getIsActive());
            // Reset consecutive failures when re-enabling
            if (Boolean.TRUE.equals(request.getIsActive())) {
                webhook.setConsecutiveFailures(0);
            }
        }
        if (request.getRetryCount() != null) {
            webhook.setRetryCount(request.getRetryCount());
        }
        if (request.getTimeoutSeconds() != null) {
            webhook.setTimeoutSeconds(request.getTimeoutSeconds());
        }

        webhook = webhookRepository.save(webhook);

        auditService.logAsync("Webhook", webhook.getId(), "UPDATE", null,
                Map.of("name", webhook.getName()));

        return toResponse(webhook);
    }

    /**
     * Delete a webhook.
     */
    @Transactional
    public void deleteWebhook(UUID webhookId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "webhooks:manage");

        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook", "id", webhookId));

        if (!webhook.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Webhook does not belong to organization");
        }

        String name = webhook.getName();
        webhookRepository.delete(webhook);

        auditService.logAsync("Webhook", webhookId, "DELETE", null,
                Map.of("name", name));

        log.info("Deleted webhook {} for org {}", name, organizationId);
    }

    /**
     * Get delivery logs for a webhook.
     */
    @Transactional(readOnly = true)
    public Page<WebhookDeliveryResponse> getDeliveryLogs(UUID webhookId, UUID organizationId, UUID userId, Pageable pageable) {
        validateAccess(organizationId, userId, "webhooks:view");

        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook", "id", webhookId));

        if (!webhook.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Webhook does not belong to organization");
        }

        return deliveryRepository.findByWebhook_IdOrderByCreatedAtDesc(webhookId, pageable)
                .map(this::toDeliveryResponse);
    }

    /**
     * Send a test event to a webhook.
     */
    @Transactional
    public WebhookDeliveryResponse sendTestEvent(UUID webhookId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "webhooks:manage");

        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook", "id", webhookId));

        if (!webhook.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Webhook does not belong to organization");
        }

        // Create test payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "webhook.test");
        payload.put("timestamp", Instant.now().toString());
        payload.put("data", Map.of(
                "message", "This is a test webhook event",
                "webhookId", webhookId.toString(),
                "organizationId", organizationId.toString()
        ));

        // Create delivery record
        WebhookDelivery delivery = WebhookDelivery.builder()
                .webhook(webhook)
                .eventType("webhook.test")
                .eventId("test_" + UUID.randomUUID())
                .payload(payload)
                .status("pending")
                .build();

        delivery = deliveryRepository.save(delivery);

        // Execute delivery synchronously for test
        deliverWebhook(webhook, delivery);

        return toDeliveryResponse(delivery);
    }

    /**
     * Dispatch an event to all subscribed webhooks.
     */
    @Async
    @Transactional
    public void dispatchEvent(UUID organizationId, String eventType, Map<String, Object> data) {
        String eventId = UUID.randomUUID().toString();

        // Build payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("event", eventType);
        payload.put("id", eventId);
        payload.put("timestamp", Instant.now().toString());
        payload.put("data", data);

        // Find all active webhooks subscribed to this event
        List<Webhook> webhooks = webhookRepository.findAllActiveForOrganization(organizationId);

        for (Webhook webhook : webhooks) {
            if (webhook.isSubscribedToEvent(eventType)) {
                // Create delivery record
                WebhookDelivery delivery = WebhookDelivery.builder()
                        .webhook(webhook)
                        .eventType(eventType)
                        .eventId(eventId)
                        .payload(payload)
                        .status("pending")
                        .build();

                delivery = deliveryRepository.save(delivery);

                // Deliver asynchronously
                deliverWebhookAsync(webhook, delivery);
            }
        }
    }

    /**
     * Process webhook retries.
     */
    @Transactional
    public void processRetries() {
        List<WebhookDelivery> pendingRetries = deliveryRepository.findDeliveriesPendingRetry(Instant.now());

        for (WebhookDelivery delivery : pendingRetries) {
            Webhook webhook = delivery.getWebhook();
            if (Boolean.TRUE.equals(webhook.getIsActive())) {
                deliverWebhookAsync(webhook, delivery);
            } else {
                delivery.setStatus("failed");
                delivery.setErrorMessage("Webhook is disabled");
                deliveryRepository.save(delivery);
            }
        }
    }

    /**
     * Get available event types.
     */
    public WebhookEventTypes getEventTypes() {
        return WebhookEventTypes.getDefaultEventTypes();
    }

    // --- Private Helper Methods ---

    @Async
    protected void deliverWebhookAsync(Webhook webhook, WebhookDelivery delivery) {
        deliverWebhook(webhook, delivery);
    }

    private void deliverWebhook(Webhook webhook, WebhookDelivery delivery) {
        long startTime = System.currentTimeMillis();

        try {
            // Prepare payload JSON
            String payloadJson = objectMapper.writeValueAsString(delivery.getPayload());

            // Generate signature
            String signature = generateSignature(payloadJson, webhook.getSecret());

            // Build headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Growlyt-Signature", "sha256=" + signature);
            headers.set("X-Growlyt-Event", delivery.getEventType());
            headers.set("X-Growlyt-Delivery", delivery.getId().toString());
            headers.set("X-Growlyt-Timestamp", String.valueOf(Instant.now().getEpochSecond()));

            // Add custom headers
            if (webhook.getHeaders() != null) {
                webhook.getHeaders().forEach(headers::set);
            }

            // Create request
            HttpEntity<String> request = new HttpEntity<>(payloadJson, headers);

            // Send request
            ResponseEntity<String> response = restTemplate.exchange(
                    webhook.getUrl(),
                    HttpMethod.POST,
                    request,
                    String.class
            );

            int responseTime = (int) (System.currentTimeMillis() - startTime);

            // Check response
            if (response.getStatusCode().is2xxSuccessful()) {
                delivery.markSuccess(
                        response.getStatusCode().value(),
                        response.getBody(),
                        responseTime
                );
                webhook.recordSuccess();

                log.info("Webhook delivered successfully: {} to {}", delivery.getEventType(), webhook.getUrl());
            } else {
                handleDeliveryFailure(webhook, delivery, response.getStatusCode().value(),
                        response.getBody(), responseTime);
            }

        } catch (Exception e) {
            int responseTime = (int) (System.currentTimeMillis() - startTime);
            handleDeliveryFailure(webhook, delivery, null, e.getMessage(), responseTime);

            log.error("Webhook delivery failed: {} to {} - {}", delivery.getEventType(), webhook.getUrl(), e.getMessage());
        }

        deliveryRepository.save(delivery);
        webhookRepository.save(webhook);
    }

    private void handleDeliveryFailure(Webhook webhook, WebhookDelivery delivery,
                                       Integer statusCode, String errorMessage, int responseTime) {
        webhook.recordFailure();

        int maxRetries = webhook.getRetryCount() != null ? webhook.getRetryCount() : 3;

        if (delivery.shouldRetry(maxRetries)) {
            // Schedule retry with exponential backoff
            int retryIndex = Math.min(delivery.getAttemptNumber() - 1, RETRY_INTERVALS.length - 1);
            int delayMinutes = RETRY_INTERVALS[retryIndex];
            Instant nextRetry = Instant.now().plus(delayMinutes, ChronoUnit.MINUTES);

            delivery.scheduleRetry(nextRetry);

            log.info("Scheduling webhook retry {} for delivery {} at {}",
                    delivery.getAttemptNumber(), delivery.getId(), nextRetry);
        } else {
            delivery.markFailed(errorMessage, statusCode, responseTime);

            log.warn("Webhook delivery permanently failed after {} attempts: {} to {}",
                    maxRetries, delivery.getEventType(), webhook.getUrl());
        }
    }

    private String generateSignature(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new BusinessException("SIGNATURE_ERROR", "Failed to generate signature");
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String generateSecret() {
        byte[] bytes = new byte[SECRET_LENGTH];
        secureRandom.nextBytes(bytes);
        return "whsec_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void validateAccess(UUID organizationId, UUID userId, String permission) {
        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this organization"));

        List<String> permissions = member.getRole().getPermissions();
        if (!permissions.contains("*") && !permissions.contains(permission)) {
            throw new ForbiddenException("Insufficient permissions");
        }
    }

    private WebhookResponse toResponse(Webhook webhook) {
        return WebhookResponse.builder()
                .id(webhook.getId())
                .name(webhook.getName())
                .url(webhook.getUrl())
                .events(webhook.getEvents())
                .headers(webhook.getHeaders())
                .isActive(webhook.getIsActive())
                .retryCount(webhook.getRetryCount())
                .timeoutSeconds(webhook.getTimeoutSeconds())
                .consecutiveFailures(webhook.getConsecutiveFailures())
                .lastTriggeredAt(webhook.getLastTriggeredAt())
                .lastSuccessAt(webhook.getLastSuccessAt())
                .createdAt(webhook.getCreatedAt())
                .updatedAt(webhook.getUpdatedAt())
                .createdBy(webhook.getCreatedBy() != null ? webhook.getCreatedBy().getId() : null)
                .build();
    }

    private WebhookDeliveryResponse toDeliveryResponse(WebhookDelivery delivery) {
        return WebhookDeliveryResponse.builder()
                .id(delivery.getId())
                .eventType(delivery.getEventType())
                .eventId(delivery.getEventId())
                .status(delivery.getStatus())
                .attemptNumber(delivery.getAttemptNumber())
                .responseStatusCode(delivery.getResponseStatusCode())
                .responseTimeMs(delivery.getResponseTimeMs())
                .errorMessage(delivery.getErrorMessage())
                .nextRetryAt(delivery.getNextRetryAt())
                .deliveredAt(delivery.getDeliveredAt())
                .createdAt(delivery.getCreatedAt())
                .build();
    }
}
