package com.growlyt.module.billing.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.billing.dto.*;
import com.growlyt.module.billing.entity.Invoice;
import com.growlyt.module.billing.entity.StripeEvent;
import com.growlyt.module.billing.repository.InvoiceRepository;
import com.growlyt.module.billing.repository.StripeEventRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.SubscriptionStatus;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.billingportal.Session;
import com.stripe.net.Webhook;
import com.stripe.param.*;
import com.stripe.param.billingportal.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for billing and subscription management with Stripe integration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillingService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final InvoiceRepository invoiceRepository;
    private final StripeEventRepository stripeEventRepository;
    private final AuditService auditService;

    @Value("${stripe.api-key:}")
    private String stripeApiKey;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Value("${growlyt.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    // Price IDs for each tier (would be configured in Stripe Dashboard)
    private static final Map<String, Map<String, String>> TIER_PRICES = Map.of(
            "STARTER", Map.of("monthly", "price_starter_monthly", "yearly", "price_starter_yearly"),
            "GROWTH", Map.of("monthly", "price_growth_monthly", "yearly", "price_growth_yearly"),
            "SCALE", Map.of("monthly", "price_scale_monthly", "yearly", "price_scale_yearly"),
            "ENTERPRISE", Map.of("monthly", "price_enterprise_monthly", "yearly", "price_enterprise_yearly")
    );

    // Usage limits per tier
    private static final Map<String, Map<String, Long>> TIER_LIMITS = Map.of(
            "STARTER", Map.of("pageViews", 10000L, "articles", 5L, "leads", 100L),
            "GROWTH", Map.of("pageViews", 50000L, "articles", 30L, "leads", 1000L),
            "SCALE", Map.of("pageViews", 200000L, "articles", 100L, "leads", 5000L),
            "ENTERPRISE", Map.of("pageViews", -1L, "articles", -1L, "leads", -1L) // Unlimited
    );

    // Monthly prices in cents
    private static final Map<String, Integer> TIER_MONTHLY_PRICES = Map.of(
            "STARTER", 0,
            "GROWTH", 29700,
            "SCALE", 99700,
            "ENTERPRISE", 49900
    );

    @PostConstruct
    public void init() {
        if (stripeApiKey != null && !stripeApiKey.isEmpty()) {
            Stripe.apiKey = stripeApiKey;
            log.info("Stripe API initialized");
        } else {
            log.warn("Stripe API key not configured - billing features disabled");
        }
    }

    /**
     * Get subscription for organization.
     */
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(UUID organizationId, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:view");

        SubscriptionResponse.SubscriptionResponseBuilder builder = SubscriptionResponse.builder()
                .tier(org.getSubscriptionTier().name())
                .status(org.getSubscriptionStatus().name())
                .cancelAtPeriodEnd(false)
                .priceMonthly(TIER_MONTHLY_PRICES.getOrDefault(org.getSubscriptionTier().name(), 0))
                .currency("usd");

        // Get Stripe subscription details if available
        if (org.getStripeSubscriptionId() != null && isStripeConfigured()) {
            try {
                Subscription subscription = Subscription.retrieve(org.getStripeSubscriptionId());
                builder.id(subscription.getId())
                        .currentPeriodStart(Instant.ofEpochSecond(subscription.getCurrentPeriodStart()))
                        .currentPeriodEnd(Instant.ofEpochSecond(subscription.getCurrentPeriodEnd()))
                        .cancelAtPeriodEnd(subscription.getCancelAtPeriodEnd());

                // Get default payment method
                if (subscription.getDefaultPaymentMethod() != null) {
                    PaymentMethod pm = PaymentMethod.retrieve(subscription.getDefaultPaymentMethod());
                    if (pm.getCard() != null) {
                        builder.paymentMethod(SubscriptionResponse.PaymentMethodInfo.builder()
                                .type("card")
                                .last4(pm.getCard().getLast4())
                                .brand(pm.getCard().getBrand())
                                .expMonth(pm.getCard().getExpMonth().intValue())
                                .expYear(pm.getCard().getExpYear().intValue())
                                .build());
                    }
                }
            } catch (StripeException e) {
                log.error("Failed to retrieve Stripe subscription: {}", e.getMessage());
            }
        } else {
            // Use trial end date or default
            if (org.getTrialEndsAt() != null) {
                builder.currentPeriodEnd(org.getTrialEndsAt());
            }
        }

        // Add usage info (would come from actual usage tracking)
        Map<String, Long> limits = TIER_LIMITS.getOrDefault(org.getSubscriptionTier().name(),
                TIER_LIMITS.get("STARTER"));
        builder.usage(SubscriptionResponse.UsageInfo.builder()
                .pageViews(SubscriptionResponse.UsageMetric.builder()
                        .used(0L)
                        .limit(limits.get("pageViews"))
                        .build())
                .articles(SubscriptionResponse.UsageMetric.builder()
                        .used(0L)
                        .limit(limits.get("articles"))
                        .build())
                .leads(SubscriptionResponse.UsageMetric.builder()
                        .used(0L)
                        .limit(limits.get("leads"))
                        .build())
                .build());

        return builder.build();
    }

    /**
     * Create subscription for organization.
     */
    @Transactional
    public SubscriptionResponse createSubscription(UUID organizationId, CreateSubscriptionRequest request, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:manage");

        if (!isStripeConfigured()) {
            throw new BusinessException("BILLING_DISABLED", "Billing is not configured");
        }

        try {
            // Create or get Stripe customer
            String customerId = ensureStripeCustomer(org, userId);

            // Attach payment method to customer
            PaymentMethod paymentMethod = PaymentMethod.retrieve(request.getPaymentMethodId());
            paymentMethod.attach(PaymentMethodAttachParams.builder()
                    .setCustomer(customerId)
                    .build());

            // Set as default payment method
            Customer.retrieve(customerId).update(CustomerUpdateParams.builder()
                    .setInvoiceSettings(CustomerUpdateParams.InvoiceSettings.builder()
                            .setDefaultPaymentMethod(request.getPaymentMethodId())
                            .build())
                    .build());

            // Get price ID for tier
            String priceId = TIER_PRICES.get(request.getTier()).get(request.getBillingCycle());

            // Create subscription
            Subscription subscription = Subscription.create(SubscriptionCreateParams.builder()
                    .setCustomer(customerId)
                    .addItem(SubscriptionCreateParams.Item.builder()
                            .setPrice(priceId)
                            .build())
                    .setDefaultPaymentMethod(request.getPaymentMethodId())
                    .setPaymentBehavior(SubscriptionCreateParams.PaymentBehavior.DEFAULT_INCOMPLETE)
                    .addExpand("latest_invoice.payment_intent")
                    .build());

            // Update organization
            org.setStripeSubscriptionId(subscription.getId());
            org.setSubscriptionTier(SubscriptionTier.valueOf(request.getTier()));
            org.setSubscriptionStatus(mapStripeStatus(subscription.getStatus()));
            organizationRepository.save(org);

            // Audit log
            auditService.logAsync("Organization", organizationId, "UPDATE", null,
                    Map.of("field", "subscription", "tier", request.getTier()));

            log.info("Subscription created for organization: {} tier: {}", organizationId, request.getTier());

            return getSubscription(organizationId, userId);

        } catch (StripeException e) {
            log.error("Failed to create subscription: {}", e.getMessage(), e);
            throw new BusinessException("SUBSCRIPTION_CREATE_FAILED", "Failed to create subscription: " + e.getMessage());
        }
    }

    /**
     * Update subscription (change tier).
     */
    @Transactional
    public SubscriptionResponse updateSubscription(UUID organizationId, UpdateSubscriptionRequest request, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:manage");

        if (org.getStripeSubscriptionId() == null) {
            throw new BusinessException("NO_SUBSCRIPTION", "No active subscription found");
        }

        if (!isStripeConfigured()) {
            throw new BusinessException("BILLING_DISABLED", "Billing is not configured");
        }

        try {
            Subscription subscription = Subscription.retrieve(org.getStripeSubscriptionId());

            // Get the subscription item ID
            String itemId = subscription.getItems().getData().get(0).getId();

            // Get new price ID
            String billingCycle = request.getBillingCycle() != null ? request.getBillingCycle() : "monthly";
            String newPriceId = TIER_PRICES.get(request.getTier()).get(billingCycle);

            // Update subscription
            subscription.update(SubscriptionUpdateParams.builder()
                    .addItem(SubscriptionUpdateParams.Item.builder()
                            .setId(itemId)
                            .setPrice(newPriceId)
                            .build())
                    .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.CREATE_PRORATIONS)
                    .build());

            // Update organization
            org.setSubscriptionTier(SubscriptionTier.valueOf(request.getTier()));
            organizationRepository.save(org);

            // Audit log
            auditService.logAsync("Organization", organizationId, "UPDATE", null,
                    Map.of("field", "subscription_tier", "tier", request.getTier()));

            log.info("Subscription updated for organization: {} to tier: {}", organizationId, request.getTier());

            return getSubscription(organizationId, userId);

        } catch (StripeException e) {
            log.error("Failed to update subscription: {}", e.getMessage(), e);
            throw new BusinessException("SUBSCRIPTION_UPDATE_FAILED", "Failed to update subscription: " + e.getMessage());
        }
    }

    /**
     * Cancel subscription.
     */
    @Transactional
    public Map<String, Object> cancelSubscription(UUID organizationId, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:manage");

        if (org.getStripeSubscriptionId() == null) {
            throw new BusinessException("NO_SUBSCRIPTION", "No active subscription found");
        }

        if (!isStripeConfigured()) {
            throw new BusinessException("BILLING_DISABLED", "Billing is not configured");
        }

        try {
            Subscription subscription = Subscription.retrieve(org.getStripeSubscriptionId());

            // Cancel at end of period
            subscription.update(SubscriptionUpdateParams.builder()
                    .setCancelAtPeriodEnd(true)
                    .build());

            // Update organization
            org.setSubscriptionStatus(SubscriptionStatus.CANCELING);
            organizationRepository.save(org);

            // Audit log
            auditService.logAsync("Organization", organizationId, "UPDATE", null,
                    Map.of("field", "subscription", "action", "cancel"));

            log.info("Subscription canceled for organization: {}", organizationId);

            return Map.of(
                    "message", "Subscription will be canceled at end of billing period",
                    "cancelAt", Instant.ofEpochSecond(subscription.getCurrentPeriodEnd()).toString()
            );

        } catch (StripeException e) {
            log.error("Failed to cancel subscription: {}", e.getMessage(), e);
            throw new BusinessException("SUBSCRIPTION_CANCEL_FAILED", "Failed to cancel subscription: " + e.getMessage());
        }
    }

    /**
     * Get invoices for organization.
     */
    @Transactional(readOnly = true)
    public Page<InvoiceResponse> getInvoices(UUID organizationId, UUID userId, Pageable pageable) {
        getOrganizationWithAccess(organizationId, userId, "billing:view");

        return invoiceRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable)
                .map(this::mapInvoiceToResponse);
    }

    /**
     * Get payment methods for organization.
     */
    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getPaymentMethods(UUID organizationId, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:view");

        if (org.getStripeCustomerId() == null || !isStripeConfigured()) {
            return Collections.emptyList();
        }

        try {
            PaymentMethodCollection paymentMethods = PaymentMethod.list(
                    PaymentMethodListParams.builder()
                            .setCustomer(org.getStripeCustomerId())
                            .setType(PaymentMethodListParams.Type.CARD)
                            .build()
            );

            // Get default payment method
            Customer customer = Customer.retrieve(org.getStripeCustomerId());
            String defaultPmId = customer.getInvoiceSettings() != null ?
                    customer.getInvoiceSettings().getDefaultPaymentMethod() : null;

            return paymentMethods.getData().stream()
                    .map(pm -> PaymentMethodResponse.builder()
                            .id(pm.getId())
                            .type(pm.getType())
                            .isDefault(pm.getId().equals(defaultPmId))
                            .card(pm.getCard() != null ? PaymentMethodResponse.CardInfo.builder()
                                    .brand(pm.getCard().getBrand())
                                    .last4(pm.getCard().getLast4())
                                    .expMonth(pm.getCard().getExpMonth().intValue())
                                    .expYear(pm.getCard().getExpYear().intValue())
                                    .funding(pm.getCard().getFunding())
                                    .build() : null)
                            .build())
                    .collect(Collectors.toList());

        } catch (StripeException e) {
            log.error("Failed to retrieve payment methods: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Add payment method to organization.
     */
    @Transactional
    public PaymentMethodResponse addPaymentMethod(UUID organizationId, AddPaymentMethodRequest request, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:manage");

        if (!isStripeConfigured()) {
            throw new BusinessException("BILLING_DISABLED", "Billing is not configured");
        }

        try {
            String customerId = ensureStripeCustomer(org, userId);

            // Attach payment method
            PaymentMethod paymentMethod = PaymentMethod.retrieve(request.getPaymentMethodId());
            paymentMethod.attach(PaymentMethodAttachParams.builder()
                    .setCustomer(customerId)
                    .build());

            // Set as default if requested
            if (request.isSetAsDefault()) {
                Customer.retrieve(customerId).update(CustomerUpdateParams.builder()
                        .setInvoiceSettings(CustomerUpdateParams.InvoiceSettings.builder()
                                .setDefaultPaymentMethod(request.getPaymentMethodId())
                                .build())
                        .build());
            }

            log.info("Payment method added for organization: {}", organizationId);

            return PaymentMethodResponse.builder()
                    .id(paymentMethod.getId())
                    .type(paymentMethod.getType())
                    .isDefault(request.isSetAsDefault())
                    .card(paymentMethod.getCard() != null ? PaymentMethodResponse.CardInfo.builder()
                            .brand(paymentMethod.getCard().getBrand())
                            .last4(paymentMethod.getCard().getLast4())
                            .expMonth(paymentMethod.getCard().getExpMonth().intValue())
                            .expYear(paymentMethod.getCard().getExpYear().intValue())
                            .funding(paymentMethod.getCard().getFunding())
                            .build() : null)
                    .build();

        } catch (StripeException e) {
            log.error("Failed to add payment method: {}", e.getMessage(), e);
            throw new BusinessException("PAYMENT_METHOD_FAILED", "Failed to add payment method: " + e.getMessage());
        }
    }

    /**
     * Get Stripe billing portal URL.
     */
    @Transactional
    public BillingPortalResponse getBillingPortalUrl(UUID organizationId, UUID userId) {
        Organization org = getOrganizationWithAccess(organizationId, userId, "billing:manage");

        if (!isStripeConfigured()) {
            throw new BusinessException("BILLING_DISABLED", "Billing is not configured");
        }

        String customerId = org.getStripeCustomerId();
        if (customerId == null) {
            throw new BusinessException("NO_CUSTOMER", "No billing account found");
        }

        try {
            Session session = Session.create(SessionCreateParams.builder()
                    .setCustomer(customerId)
                    .setReturnUrl(frontendUrl + "/settings/billing")
                    .build());

            return BillingPortalResponse.builder()
                    .url(session.getUrl())
                    .build();

        } catch (StripeException e) {
            log.error("Failed to create billing portal session: {}", e.getMessage(), e);
            throw new BusinessException("PORTAL_FAILED", "Failed to create billing portal: " + e.getMessage());
        }
    }

    /**
     * Handle Stripe webhook events.
     */
    @Transactional
    public void handleStripeWebhook(String payload, String sigHeader) {
        if (!isStripeConfigured()) {
            log.warn("Stripe webhook received but Stripe is not configured");
            return;
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);
        } catch (SignatureVerificationException e) {
            log.error("Stripe webhook signature verification failed: {}", e.getMessage());
            throw new BusinessException("INVALID_SIGNATURE", "Invalid webhook signature");
        }

        // Check for duplicate events
        if (stripeEventRepository.existsByStripeEventId(event.getId())) {
            log.info("Duplicate Stripe event received: {}", event.getId());
            return;
        }

        // Store event
        StripeEvent stripeEvent = StripeEvent.builder()
                .stripeEventId(event.getId())
                .eventType(event.getType())
                .payload(Map.of("raw", payload))
                .processedAt(Instant.now())
                .build();
        stripeEventRepository.save(stripeEvent);

        // Handle specific events
        switch (event.getType()) {
            case "customer.subscription.created":
            case "customer.subscription.updated":
                handleSubscriptionUpdated(event);
                break;
            case "customer.subscription.deleted":
                handleSubscriptionDeleted(event);
                break;
            case "invoice.paid":
                handleInvoicePaid(event);
                break;
            case "invoice.payment_failed":
                handleInvoicePaymentFailed(event);
                break;
            default:
                log.info("Unhandled Stripe event type: {}", event.getType());
        }

        log.info("Processed Stripe webhook event: {} - {}", event.getId(), event.getType());
    }

    // --- Private Helper Methods ---

    private Organization getOrganizationWithAccess(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this organization"));

        // Check permission (simplified - would use proper RBAC)
        List<String> permissions = member.getRole().getPermissions();
        if (!permissions.contains("*") && !permissions.contains(permission)) {
            throw new ForbiddenException("Insufficient permissions");
        }

        return org;
    }

    private String ensureStripeCustomer(Organization org, UUID userId) throws StripeException {
        if (org.getStripeCustomerId() != null) {
            return org.getStripeCustomerId();
        }

        // Create new customer
        Customer customer = Customer.create(CustomerCreateParams.builder()
                .setEmail(org.getName() + "@example.com") // Would use org admin email
                .setName(org.getName())
                .putMetadata("organizationId", org.getId().toString())
                .build());

        org.setStripeCustomerId(customer.getId());
        organizationRepository.save(org);

        return customer.getId();
    }

    private boolean isStripeConfigured() {
        return stripeApiKey != null && !stripeApiKey.isEmpty();
    }

    private SubscriptionStatus mapStripeStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "active" -> SubscriptionStatus.ACTIVE;
            case "trialing" -> SubscriptionStatus.TRIALING;
            case "past_due" -> SubscriptionStatus.PAST_DUE;
            case "canceled" -> SubscriptionStatus.CANCELED;
            case "unpaid" -> SubscriptionStatus.PAST_DUE;
            default -> SubscriptionStatus.ACTIVE;
        };
    }

    private void handleSubscriptionUpdated(Event event) {
        Subscription subscription = (Subscription) event.getDataObjectDeserializer()
                .getObject().orElse(null);
        if (subscription == null) return;

        String customerId = subscription.getCustomer();
        organizationRepository.findByStripeCustomerId(customerId).ifPresent(org -> {
            org.setSubscriptionStatus(mapStripeStatus(subscription.getStatus()));
            organizationRepository.save(org);
            log.info("Updated subscription status for org: {} to {}", org.getId(), subscription.getStatus());
        });
    }

    private void handleSubscriptionDeleted(Event event) {
        Subscription subscription = (Subscription) event.getDataObjectDeserializer()
                .getObject().orElse(null);
        if (subscription == null) return;

        String customerId = subscription.getCustomer();
        organizationRepository.findByStripeCustomerId(customerId).ifPresent(org -> {
            org.setSubscriptionStatus(SubscriptionStatus.CANCELED);
            org.setSubscriptionTier(SubscriptionTier.STARTER);
            org.setStripeSubscriptionId(null);
            organizationRepository.save(org);
            log.info("Subscription canceled for org: {}", org.getId());
        });
    }

    private void handleInvoicePaid(Event event) {
        com.stripe.model.Invoice stripeInvoice = (com.stripe.model.Invoice) event.getDataObjectDeserializer()
                .getObject().orElse(null);
        if (stripeInvoice == null) return;

        String customerId = stripeInvoice.getCustomer();
        organizationRepository.findByStripeCustomerId(customerId).ifPresent(org -> {
            Invoice invoice = Invoice.builder()
                    .organization(org)
                    .stripeInvoiceId(stripeInvoice.getId())
                    .amountDue(stripeInvoice.getAmountDue().intValue())
                    .amountPaid(stripeInvoice.getAmountPaid().intValue())
                    .currency(stripeInvoice.getCurrency())
                    .status(stripeInvoice.getStatus())
                    .hostedInvoiceUrl(stripeInvoice.getHostedInvoiceUrl())
                    .invoicePdfUrl(stripeInvoice.getInvoicePdf())
                    .periodStart(Instant.ofEpochSecond(stripeInvoice.getPeriodStart()))
                    .periodEnd(Instant.ofEpochSecond(stripeInvoice.getPeriodEnd()))
                    .paidAt(stripeInvoice.getStatusTransitions() != null &&
                            stripeInvoice.getStatusTransitions().getPaidAt() != null ?
                            Instant.ofEpochSecond(stripeInvoice.getStatusTransitions().getPaidAt()) : null)
                    .build();
            invoiceRepository.save(invoice);
            log.info("Invoice paid recorded for org: {}", org.getId());
        });
    }

    private void handleInvoicePaymentFailed(Event event) {
        com.stripe.model.Invoice stripeInvoice = (com.stripe.model.Invoice) event.getDataObjectDeserializer()
                .getObject().orElse(null);
        if (stripeInvoice == null) return;

        String customerId = stripeInvoice.getCustomer();
        organizationRepository.findByStripeCustomerId(customerId).ifPresent(org -> {
            org.setSubscriptionStatus(SubscriptionStatus.PAST_DUE);
            organizationRepository.save(org);
            log.warn("Invoice payment failed for org: {}", org.getId());
            // Would send notification email here
        });
    }

    private InvoiceResponse mapInvoiceToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .stripeInvoiceId(invoice.getStripeInvoiceId())
                .status(invoice.getStatus())
                .amountDue(invoice.getAmountDue())
                .amountPaid(invoice.getAmountPaid())
                .currency(invoice.getCurrency())
                .hostedInvoiceUrl(invoice.getHostedInvoiceUrl())
                .pdfUrl(invoice.getInvoicePdfUrl())
                .periodStart(invoice.getPeriodStart())
                .periodEnd(invoice.getPeriodEnd())
                .createdAt(invoice.getCreatedAt())
                .paidAt(invoice.getPaidAt())
                .build();
    }
}
