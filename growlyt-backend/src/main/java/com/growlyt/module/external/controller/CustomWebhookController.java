package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.WebhookDto;
import com.growlyt.module.external.service.CustomWebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Custom Website Webhook API (BE-357).
 * Handles webhook configuration for custom-built websites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external/webhooks")
@RequiredArgsConstructor
@Tag(name = "Custom Webhooks", description = "Configure webhooks for custom-built websites")
public class CustomWebhookController {

    private final CustomWebhookService webhookService;

    // ==================== Webhook Configuration ====================

    @PostMapping("/site/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Configure webhook", description = "Configure webhook for an external site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Webhook configured"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Site not found"),
            @ApiResponse(responseCode = "409", description = "Webhook already exists")
    })
    public ResponseEntity<WebhookDto.Response> configureWebhook(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody WebhookDto.ConfigureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(webhookService.configureWebhook(organizationId, siteId, request));
    }

    @GetMapping("/site/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get webhook", description = "Get webhook configuration for an external site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Webhook retrieved"),
            @ApiResponse(responseCode = "404", description = "Webhook not found")
    })
    public ResponseEntity<WebhookDto.Response> getWebhook(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(webhookService.getWebhook(organizationId, siteId));
    }

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get all webhooks", description = "Get all webhooks for the organization")
    public ResponseEntity<List<WebhookDto.Response>> getWebhooks(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(webhookService.getWebhooks(organizationId));
    }

    @PutMapping("/site/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Update webhook", description = "Update webhook configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Webhook updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Webhook not found")
    })
    public ResponseEntity<WebhookDto.Response> updateWebhook(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody WebhookDto.UpdateRequest request) {
        return ResponseEntity.ok(webhookService.updateWebhook(organizationId, siteId, request));
    }

    @DeleteMapping("/site/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Delete webhook", description = "Delete webhook configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Webhook deleted"),
            @ApiResponse(responseCode = "404", description = "Webhook not found")
    })
    public ResponseEntity<Void> deleteWebhook(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        webhookService.deleteWebhook(organizationId, siteId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Secret & Testing ====================

    @PostMapping("/site/{siteId}/regenerate-secret")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Regenerate secret", description = "Regenerate webhook secret for security rotation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Secret regenerated"),
            @ApiResponse(responseCode = "404", description = "Webhook not found")
    })
    public ResponseEntity<WebhookDto.Response> regenerateSecret(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(webhookService.regenerateSecret(organizationId, siteId));
    }

    @PostMapping("/site/{siteId}/test")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Test webhook", description = "Send a test payload to the webhook endpoint")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Test executed"),
            @ApiResponse(responseCode = "404", description = "Webhook not found")
    })
    public ResponseEntity<WebhookDto.TestResponse> testWebhook(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestBody(required = false) WebhookDto.TestRequest request) {
        WebhookDto.TestRequest testRequest = request != null ? request : new WebhookDto.TestRequest();
        return ResponseEntity.ok(webhookService.testWebhook(organizationId, siteId, testRequest));
    }

    // ==================== Delivery History ====================

    @GetMapping("/site/{siteId}/history")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get delivery history", description = "Get webhook delivery history for a site")
    public ResponseEntity<Page<WebhookDto.DeliveryLogResponse>> getDeliveryHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(webhookService.getDeliveryHistory(organizationId, siteId, pageable));
    }

    // ==================== Summary ====================

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get webhook summary", description = "Get summary of all webhooks for the organization")
    public ResponseEntity<WebhookDto.Summary> getWebhookSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(webhookService.getWebhookSummary(organizationId));
    }
}
