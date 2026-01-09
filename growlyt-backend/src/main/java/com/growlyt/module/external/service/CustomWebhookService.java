package com.growlyt.module.external.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.external.dto.WebhookDto;
import com.growlyt.module.external.entity.CustomSiteWebhook;
import com.growlyt.module.external.entity.ExternalSite;
import com.growlyt.module.external.entity.WebhookDeliveryLog;
import com.growlyt.module.external.repository.CustomSiteWebhookRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.external.repository.WebhookDeliveryLogRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing custom website webhooks.
 * Handles webhook configuration, payload delivery, and retry logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomWebhookService {

    private final CustomSiteWebhookRepository webhookRepository;
    private final WebhookDeliveryLogRepository deliveryLogRepository;
    private final ExternalSiteRepository siteRepository;
    private final AuditService auditService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // ==================== Webhook Configuration ====================

    /**
     * Configure webhook for an external site.
     */
    @Transactional
    public WebhookDto.Response configureWebhook(
            UUID organizationId,
            UUID siteId,
            WebhookDto.ConfigureRequest request) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Check if webhook already exists
        if (webhookRepository.existsByExternalSiteId(siteId)) {
            throw new ConflictException("Webhook already configured for this site. Update or delete existing webhook.");
        }

        // Generate webhook secret
        String webhookSecret = UUID.randomUUID().toString().replace("-", "");

        // Create webhook
        CustomSiteWebhook webhook = CustomSiteWebhook.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .webhookUrl(request.getWebhookUrl())
                .webhookSecret(webhookSecret)
                .events(request.getEvents() != null ?
                        request.getEvents().toArray(new String[0]) :
                        new String[]{"content.publish", "content.update", "content.delete"})
                .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 5)
                .retryIntervalSeconds(request.getRetryIntervalSeconds() != null ? request.getRetryIntervalSeconds() : 60)
                .headers(request.getHeaders() != null ? request.getHeaders() : new HashMap<>())
                .isActive(true)
                .build();

        webhook = webhookRepository.save(webhook);

        auditService.log("WEBHOOK_CONFIGURED", "custom_site_webhooks", webhook.getId(),
                Map.of("siteId", siteId.toString(), "webhookUrl", request.getWebhookUrl()));

        log.info("Configured webhook for site {} at {}", siteId, request.getWebhookUrl());

        return mapToResponse(webhook);
    }

    /**
     * Get webhook configuration for a site.
     */
    @Transactional(readOnly = true)
    public WebhookDto.Response getWebhook(UUID organizationId, UUID siteId) {
        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);
        return mapToResponse(webhook);
    }

    /**
     * Get all webhooks for an organization.
     */
    @Transactional(readOnly = true)
    public List<WebhookDto.Response> getWebhooks(UUID organizationId) {
        return webhookRepository.findByOrganizationId(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Update webhook configuration.
     */
    @Transactional
    public WebhookDto.Response updateWebhook(
            UUID organizationId,
            UUID siteId,
            WebhookDto.UpdateRequest request) {

        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);

        if (request.getWebhookUrl() != null) {
            webhook.setWebhookUrl(request.getWebhookUrl());
        }
        if (request.getIsActive() != null) {
            webhook.setIsActive(request.getIsActive());
        }
        if (request.getEvents() != null) {
            webhook.setEvents(request.getEvents().toArray(new String[0]));
        }
        if (request.getMaxRetries() != null) {
            webhook.setMaxRetries(request.getMaxRetries());
        }
        if (request.getRetryIntervalSeconds() != null) {
            webhook.setRetryIntervalSeconds(request.getRetryIntervalSeconds());
        }
        if (request.getHeaders() != null) {
            webhook.setHeaders(request.getHeaders());
        }

        webhook = webhookRepository.save(webhook);

        log.info("Updated webhook for site {}", siteId);

        return mapToResponse(webhook);
    }

    /**
     * Regenerate webhook secret.
     */
    @Transactional
    public WebhookDto.Response regenerateSecret(UUID organizationId, UUID siteId) {
        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);

        webhook.regenerateSecret();
        webhook = webhookRepository.save(webhook);

        auditService.log("WEBHOOK_SECRET_REGENERATED", "custom_site_webhooks", webhook.getId(),
                Map.of("siteId", siteId.toString()));

        log.info("Regenerated webhook secret for site {}", siteId);

        return mapToResponse(webhook);
    }

    /**
     * Delete webhook configuration.
     */
    @Transactional
    public void deleteWebhook(UUID organizationId, UUID siteId) {
        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);

        webhookRepository.delete(webhook);

        auditService.log("WEBHOOK_DELETED", "custom_site_webhooks", webhook.getId(),
                Map.of("siteId", siteId.toString()));

        log.info("Deleted webhook for site {}", siteId);
    }

    /**
     * Test webhook by sending a test payload.
     */
    public WebhookDto.TestResponse testWebhook(
            UUID organizationId,
            UUID siteId,
            WebhookDto.TestRequest request) {

        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);

        // Build test payload
        Map<String, Object> payload = buildPayload(
                request.getEventType() != null ? request.getEventType() : "test",
                webhook.getId(),
                request.getTestData() != null ? request.getTestData() : Map.of("test", true, "timestamp", Instant.now().toString())
        );

        // Deliver
        DeliveryResult result = deliverPayload(webhook, payload);

        return WebhookDto.TestResponse.builder()
                .success(result.success)
                .statusCode(result.statusCode)
                .responseBody(result.responseBody)
                .responseTimeMs(result.responseTimeMs)
                .errorMessage(result.errorMessage)
                .build();
    }

    // ==================== Content Publishing via Webhook ====================

    /**
     * Publish content to custom website via webhook.
     */
    @Transactional
    public void publishContent(
            UUID organizationId,
            UUID siteId,
            Article article,
            String action) {

        Optional<CustomSiteWebhook> webhookOpt = webhookRepository
                .findByExternalSiteIdAndOrganizationId(siteId, organizationId);

        if (webhookOpt.isEmpty()) {
            throw new ResourceNotFoundException("Webhook not configured for this site");
        }

        CustomSiteWebhook webhook = webhookOpt.get();

        if (!webhook.getIsActive()) {
            throw new BusinessException("WEBHOOK_INACTIVE", "Webhook is not active");
        }

        String eventType = switch (action.toUpperCase()) {
            case "CREATE" -> "content.publish";
            case "UPDATE" -> "content.update";
            case "DELETE" -> "content.delete";
            default -> "content.publish";
        };

        if (!webhook.isEventEnabled(eventType)) {
            log.info("Event {} not enabled for webhook {}", eventType, webhook.getId());
            return;
        }

        // Build content payload
        Map<String, Object> contentData = buildContentPayload(article, action);
        Map<String, Object> payload = buildPayload(eventType, webhook.getId(), contentData);

        // Create delivery log
        WebhookDeliveryLog deliveryLog = WebhookDeliveryLog.builder()
                .organization(webhook.getOrganization())
                .webhook(webhook)
                .eventType(eventType)
                .payload(payload)
                .status("PENDING")
                .build();

        deliveryLog = deliveryLogRepository.save(deliveryLog);

        // Deliver asynchronously
        deliverAsync(deliveryLog);
    }

    // ==================== Delivery & Retry Logic ====================

    @Async
    protected void deliverAsync(WebhookDeliveryLog deliveryLog) {
        try {
            CustomSiteWebhook webhook = deliveryLog.getWebhook();
            DeliveryResult result = deliverPayload(webhook, deliveryLog.getPayload());

            if (result.success) {
                deliveryLog.markDelivered(result.statusCode, result.responseBody, result.responseTimeMs);
                webhook.recordSuccess();
            } else {
                handleFailedDelivery(deliveryLog, webhook, result.errorMessage);
            }

            webhookRepository.save(webhook);
            deliveryLogRepository.save(deliveryLog);

        } catch (Exception e) {
            log.error("Async delivery failed for {}: {}", deliveryLog.getId(), e.getMessage());
            handleFailedDelivery(deliveryLog, deliveryLog.getWebhook(), e.getMessage());
            deliveryLogRepository.save(deliveryLog);
        }
    }

    private void handleFailedDelivery(WebhookDeliveryLog deliveryLog, CustomSiteWebhook webhook, String error) {
        webhook.recordFailure();

        if (deliveryLog.shouldRetry(webhook.getMaxRetries())) {
            // Calculate next retry time with exponential backoff
            int attemptCount = deliveryLog.getAttemptCount() != null ? deliveryLog.getAttemptCount() : 0;
            long delaySeconds = webhook.getRetryIntervalSeconds() * (long) Math.pow(2, attemptCount);
            Instant nextRetry = Instant.now().plus(delaySeconds, ChronoUnit.SECONDS);
            deliveryLog.markRetrying(nextRetry);
            log.info("Scheduled retry for delivery {} at {}", deliveryLog.getId(), nextRetry);
        } else {
            deliveryLog.markFailed(error);
            log.warn("Delivery {} failed after max retries", deliveryLog.getId());
        }
    }

    /**
     * Process pending deliveries.
     */
    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Transactional
    public void processPendingDeliveries() {
        List<WebhookDeliveryLog> pendingDeliveries = deliveryLogRepository.findPendingDeliveries(Instant.now());
        List<WebhookDeliveryLog> retriesNeeded = deliveryLogRepository.findDeliveriesNeedingRetry(Instant.now());

        List<WebhookDeliveryLog> toProcess = new ArrayList<>();
        toProcess.addAll(pendingDeliveries);
        toProcess.addAll(retriesNeeded);

        for (WebhookDeliveryLog delivery : toProcess) {
            try {
                deliverAsync(delivery);
            } catch (Exception e) {
                log.error("Failed to process delivery {}: {}", delivery.getId(), e.getMessage());
            }
        }

        if (!toProcess.isEmpty()) {
            log.info("Processed {} webhook deliveries", toProcess.size());
        }
    }

    // ==================== Delivery History ====================

    /**
     * Get delivery history for a webhook.
     */
    @Transactional(readOnly = true)
    public Page<WebhookDto.DeliveryLogResponse> getDeliveryHistory(
            UUID organizationId,
            UUID siteId,
            Pageable pageable) {

        CustomSiteWebhook webhook = findWebhookOrThrow(organizationId, siteId);
        Page<WebhookDeliveryLog> logs = deliveryLogRepository.findByWebhookId(webhook.getId(), pageable);
        return logs.map(this::mapToDeliveryResponse);
    }

    /**
     * Get webhook summary for an organization.
     */
    @Transactional(readOnly = true)
    public WebhookDto.Summary getWebhookSummary(UUID organizationId) {
        List<CustomSiteWebhook> webhooks = webhookRepository.findByOrganizationId(organizationId);

        int total = webhooks.size();
        int active = (int) webhooks.stream().filter(w -> Boolean.TRUE.equals(w.getIsActive())).count();
        int healthy = (int) webhooks.stream().filter(CustomSiteWebhook::isHealthy).count();

        long totalDeliveries = deliveryLogRepository.countByOrganizationIdAndStatus(organizationId, "DELIVERED");
        long failedDeliveries = deliveryLogRepository.countByOrganizationIdAndStatus(organizationId, "FAILED");

        return WebhookDto.Summary.builder()
                .totalWebhooks(total)
                .activeWebhooks(active)
                .healthyWebhooks(healthy)
                .totalDeliveries((int) totalDeliveries)
                .failedDeliveries((int) failedDeliveries)
                .webhooks(webhooks.stream().map(this::mapToResponse).toList())
                .build();
    }

    // ==================== Internal Helpers ====================

    private DeliveryResult deliverPayload(CustomSiteWebhook webhook, Map<String, Object> payload) {
        long startTime = System.currentTimeMillis();

        try {
            // Serialize payload
            String payloadJson = objectMapper.writeValueAsString(payload);

            // Generate signature
            String signature = generateSignature(payloadJson, webhook.getWebhookSecret());

            // Build headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("User-Agent", "Growlyt-Webhook/1.0");
            headers.set("X-Growlyt-Signature", "sha256=" + signature);
            headers.set("X-Growlyt-Event", String.valueOf(payload.get("event")));
            headers.set("X-Growlyt-Delivery", UUID.randomUUID().toString());

            // Add custom headers
            if (webhook.getHeaders() != null) {
                webhook.getHeaders().forEach(headers::set);
            }

            HttpEntity<String> entity = new HttpEntity<>(payloadJson, headers);

            // Send request
            ResponseEntity<String> response = restTemplate.exchange(
                    webhook.getWebhookUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            int responseTimeMs = (int) (System.currentTimeMillis() - startTime);
            boolean success = response.getStatusCode().is2xxSuccessful();

            return new DeliveryResult(
                    success,
                    response.getStatusCode().value(),
                    response.getBody(),
                    responseTimeMs,
                    success ? null : "Non-2xx response: " + response.getStatusCode()
            );

        } catch (Exception e) {
            int responseTimeMs = (int) (System.currentTimeMillis() - startTime);
            log.error("Webhook delivery failed: {}", e.getMessage());
            return new DeliveryResult(false, null, null, responseTimeMs, e.getMessage());
        }
    }

    private Map<String, Object> buildPayload(String eventType, UUID webhookId, Map<String, Object> data) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("event", eventType);
        payload.put("timestamp", Instant.now().toString());
        payload.put("webhookId", webhookId.toString());
        payload.put("data", data);
        return payload;
    }

    private Map<String, Object> buildContentPayload(Article article, String action) {
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("id", article.getId().toString());
        content.put("action", action);

        Map<String, Object> articleData = new LinkedHashMap<>();
        articleData.put("title", article.getTitle());
        articleData.put("slug", article.getSlug());
        articleData.put("body", article.getContent());
        articleData.put("excerpt", article.getExcerpt() != null ? article.getExcerpt() : article.getMetaDescription());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("title", article.getMetaTitle() != null ? article.getMetaTitle() : article.getTitle());
        meta.put("description", article.getMetaDescription());
        meta.put("keywords", article.getTags() != null ? article.getTags() : List.of());
        articleData.put("meta", meta);

        if (article.getFeaturedImage() != null) {
            Map<String, Object> featuredImage = new LinkedHashMap<>();
            featuredImage.put("url", article.getFeaturedImage().getUrl());
            featuredImage.put("alt", article.getFeaturedImageAlt());
            articleData.put("featuredImage", featuredImage);
        }

        articleData.put("status", action.equals("DELETE") ? "DELETED" : "PUBLISH");
        articleData.put("publishAt", Instant.now().toString());

        content.put("content", articleData);
        return content;
    }

    private String generateSignature(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private ExternalSite findSiteOrThrow(UUID organizationId, UUID siteId) {
        return siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private CustomSiteWebhook findWebhookOrThrow(UUID organizationId, UUID siteId) {
        return webhookRepository.findByExternalSiteIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook not configured for this site"));
    }

    private WebhookDto.Response mapToResponse(CustomSiteWebhook webhook) {
        return WebhookDto.Response.builder()
                .id(webhook.getId())
                .externalSiteId(webhook.getExternalSiteId())
                .siteName(webhook.getExternalSite().getName())
                .webhookUrl(webhook.getWebhookUrl())
                .webhookSecret(webhook.getWebhookSecret())
                .events(webhook.getEvents() != null ? List.of(webhook.getEvents()) : List.of())
                .maxRetries(webhook.getMaxRetries())
                .retryIntervalSeconds(webhook.getRetryIntervalSeconds())
                .isActive(webhook.getIsActive())
                .isHealthy(webhook.isHealthy())
                .failureCount(webhook.getFailureCount())
                .lastSuccessAt(webhook.getLastSuccessAt())
                .lastFailureAt(webhook.getLastFailureAt())
                .headers(webhook.getHeaders())
                .createdAt(webhook.getCreatedAt())
                .build();
    }

    private WebhookDto.DeliveryLogResponse mapToDeliveryResponse(WebhookDeliveryLog log) {
        return WebhookDto.DeliveryLogResponse.builder()
                .id(log.getId())
                .eventType(log.getEventType())
                .status(log.getStatus())
                .attemptCount(log.getAttemptCount())
                .responseStatusCode(log.getResponseStatusCode())
                .responseTimeMs(log.getResponseTimeMs())
                .errorMessage(log.getErrorMessage())
                .scheduledAt(log.getScheduledAt())
                .deliveredAt(log.getDeliveredAt())
                .nextRetryAt(log.getNextRetryAt())
                .createdAt(log.getCreatedAt())
                .build();
    }

    private record DeliveryResult(
            boolean success,
            Integer statusCode,
            String responseBody,
            int responseTimeMs,
            String errorMessage
    ) {}
}
