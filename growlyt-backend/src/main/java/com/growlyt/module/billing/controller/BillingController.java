package com.growlyt.module.billing.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.billing.dto.*;
import com.growlyt.module.billing.service.BillingService;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for billing and subscription management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
@Tag(name = "Billing", description = "Subscription and billing management APIs")
public class BillingController {

    private final BillingService billingService;

    /**
     * Get current subscription.
     */
    @GetMapping("/subscription")
    @Operation(summary = "Get subscription", description = "Get current subscription details for the organization")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscription(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        SubscriptionResponse response = billingService.getSubscription(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create subscription.
     */
    @PostMapping("/subscription")
    @Operation(summary = "Create subscription", description = "Create a new subscription for the organization")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> createSubscription(
            @RequestParam UUID organizationId,
            @Valid @RequestBody CreateSubscriptionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        SubscriptionResponse response = billingService.createSubscription(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Subscription created successfully"));
    }

    /**
     * Update subscription.
     */
    @PutMapping("/subscription")
    @Operation(summary = "Update subscription", description = "Update subscription tier or billing cycle")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> updateSubscription(
            @RequestParam UUID organizationId,
            @Valid @RequestBody UpdateSubscriptionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        SubscriptionResponse response = billingService.updateSubscription(organizationId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription updated successfully"));
    }

    /**
     * Cancel subscription.
     */
    @PostMapping("/subscription/cancel")
    @Operation(summary = "Cancel subscription", description = "Cancel subscription at end of billing period")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cancelSubscription(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = billingService.cancelSubscription(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get invoices.
     */
    @GetMapping("/invoices")
    @Operation(summary = "List invoices", description = "Get invoice history for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<InvoiceResponse>>> getInvoices(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<InvoiceResponse> page = billingService.getInvoices(organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Get payment methods.
     */
    @GetMapping("/payment-methods")
    @Operation(summary = "List payment methods", description = "Get payment methods for the organization")
    public ResponseEntity<ApiResponse<List<PaymentMethodResponse>>> getPaymentMethods(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<PaymentMethodResponse> response = billingService.getPaymentMethods(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Add payment method.
     */
    @PostMapping("/payment-methods")
    @Operation(summary = "Add payment method", description = "Add a new payment method")
    public ResponseEntity<ApiResponse<PaymentMethodResponse>> addPaymentMethod(
            @RequestParam UUID organizationId,
            @Valid @RequestBody AddPaymentMethodRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        PaymentMethodResponse response = billingService.addPaymentMethod(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Payment method added successfully"));
    }

    /**
     * Get billing portal URL.
     */
    @PostMapping("/portal")
    @Operation(summary = "Get billing portal", description = "Get Stripe billing portal URL")
    public ResponseEntity<ApiResponse<BillingPortalResponse>> getBillingPortal(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        BillingPortalResponse response = billingService.getBillingPortalUrl(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
