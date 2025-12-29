package com.growlyt.module.integration.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.service.WebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for webhook management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks", description = "Webhook management APIs")
public class WebhookController {

    private final WebhookService webhookService;

    /**
     * List webhooks.
     */
    @GetMapping
    @Operation(summary = "List webhooks", description = "Get all webhooks for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<WebhookResponse>>> listWebhooks(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<WebhookResponse> page = webhookService.listWebhooks(organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Get webhook by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get webhook", description = "Get webhook details by ID")
    public ResponseEntity<ApiResponse<WebhookResponse>> getWebhook(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        WebhookResponse response = webhookService.getWebhook(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create webhook.
     */
    @PostMapping
    @Operation(summary = "Create webhook", description = "Create a new webhook subscription")
    public ResponseEntity<ApiResponse<WebhookResponse>> createWebhook(
            @RequestParam UUID organizationId,
            @Valid @RequestBody CreateWebhookRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        WebhookResponse response = webhookService.createWebhook(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Webhook created successfully"));
    }

    /**
     * Update webhook.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update webhook", description = "Update webhook configuration")
    public ResponseEntity<ApiResponse<WebhookResponse>> updateWebhook(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @Valid @RequestBody UpdateWebhookRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        WebhookResponse response = webhookService.updateWebhook(id, request, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Webhook updated successfully"));
    }

    /**
     * Delete webhook.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete webhook", description = "Delete a webhook subscription")
    public ResponseEntity<ApiResponse<Void>> deleteWebhook(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        webhookService.deleteWebhook(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Webhook deleted successfully"));
    }

    /**
     * Send test event.
     */
    @PostMapping("/{id}/test")
    @Operation(summary = "Send test event", description = "Send a test event to the webhook")
    public ResponseEntity<ApiResponse<WebhookDeliveryResponse>> sendTestEvent(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        WebhookDeliveryResponse response = webhookService.sendTestEvent(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Test event sent"));
    }

    /**
     * Get delivery logs.
     */
    @GetMapping("/{id}/logs")
    @Operation(summary = "Get delivery logs", description = "Get webhook delivery history")
    public ResponseEntity<ApiResponse<PagedResponse<WebhookDeliveryResponse>>> getDeliveryLogs(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<WebhookDeliveryResponse> page = webhookService.getDeliveryLogs(
                id, organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Get available event types.
     */
    @GetMapping("/event-types")
    @Operation(summary = "Get event types", description = "Get list of available webhook event types")
    public ResponseEntity<ApiResponse<WebhookEventTypes>> getEventTypes() {
        WebhookEventTypes response = webhookService.getEventTypes();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
