package com.growlyt.module.billing.controller;

import com.growlyt.module.billing.service.BillingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Stripe webhook events.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks", description = "External webhook handlers")
public class StripeWebhookController {

    private final BillingService billingService;

    /**
     * Handle Stripe webhook events.
     */
    @PostMapping("/stripe")
    @Operation(summary = "Stripe webhook", description = "Handle Stripe webhook events")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        log.info("Received Stripe webhook event");
        billingService.handleStripeWebhook(payload, sigHeader);
        return ResponseEntity.ok("Webhook received");
    }
}
