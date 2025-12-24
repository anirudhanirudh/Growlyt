package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.DomainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for domain configuration management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/websites/{websiteId}/domains")
@RequiredArgsConstructor
@Tag(name = "Domain Configuration", description = "Custom domain management APIs")
public class DomainController {

    private final DomainService domainService;

    /**
     * List all domains for a website.
     */
    @GetMapping
    @Operation(summary = "List domains", description = "Get all domains configured for a website")
    public ResponseEntity<ApiResponse<List<DomainConfigResponse>>> listDomains(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<DomainConfigResponse> domains = domainService.listDomains(
                websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(domains));
    }

    /**
     * Get domain by ID.
     */
    @GetMapping("/{domainId}")
    @Operation(summary = "Get domain", description = "Get domain configuration details")
    public ResponseEntity<ApiResponse<DomainConfigResponse>> getDomain(
            @PathVariable UUID websiteId,
            @PathVariable UUID domainId,
            @AuthenticationPrincipal UserPrincipal principal) {

        DomainConfigResponse domain = domainService.getDomain(
                websiteId, domainId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(domain));
    }

    /**
     * Add a custom domain.
     */
    @PostMapping
    @Operation(summary = "Add domain", description = "Add a custom domain to the website")
    public ResponseEntity<ApiResponse<DomainConfigResponse>> addDomain(
            @PathVariable UUID websiteId,
            @Valid @RequestBody AddDomainRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        DomainConfigResponse domain = domainService.addDomain(
                websiteId, request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(domain, "Domain added successfully. Please configure the DNS records."));
    }

    /**
     * Remove a domain.
     */
    @DeleteMapping("/{domainId}")
    @Operation(summary = "Remove domain", description = "Remove a custom domain from the website")
    public ResponseEntity<ApiResponse<Void>> removeDomain(
            @PathVariable UUID websiteId,
            @PathVariable UUID domainId,
            @AuthenticationPrincipal UserPrincipal principal) {

        domainService.removeDomain(websiteId, domainId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Domain removed successfully"));
    }

    /**
     * Verify DNS configuration.
     */
    @PostMapping("/{domainId}/verify-dns")
    @Operation(summary = "Verify DNS", description = "Check if DNS records are correctly configured")
    public ResponseEntity<ApiResponse<DomainConfigResponse>> verifyDns(
            @PathVariable UUID websiteId,
            @PathVariable UUID domainId,
            @Valid @RequestBody(required = false) VerifyDnsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        if (request == null) {
            request = VerifyDnsRequest.builder().build();
        }

        DomainConfigResponse domain = domainService.verifyDns(
                websiteId, domainId, request, principal.getOrganizationId());

        String message = domain.getDns().getConfigured()
                ? "DNS verified successfully. SSL provisioning will begin shortly."
                : "DNS verification failed. Please ensure the DNS records are correctly configured.";

        return ResponseEntity.ok(ApiResponse.success(domain, message));
    }

    /**
     * Set a domain as primary.
     */
    @PostMapping("/{domainId}/set-primary")
    @Operation(summary = "Set primary", description = "Set a domain as the primary domain for the website")
    public ResponseEntity<ApiResponse<DomainConfigResponse>> setPrimary(
            @PathVariable UUID websiteId,
            @PathVariable UUID domainId,
            @AuthenticationPrincipal UserPrincipal principal) {

        DomainConfigResponse domain = domainService.setPrimaryDomain(
                websiteId, domainId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(domain, "Domain set as primary"));
    }

    /**
     * Check domain availability.
     */
    @GetMapping("/check-availability")
    @Operation(summary = "Check availability", description = "Check if a domain is available to add")
    public ResponseEntity<ApiResponse<DomainService.DomainAvailabilityResponse>> checkAvailability(
            @PathVariable UUID websiteId,
            @RequestParam String domain,
            @AuthenticationPrincipal UserPrincipal principal) {

        DomainService.DomainAvailabilityResponse response = domainService.checkDomainAvailability(domain);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
