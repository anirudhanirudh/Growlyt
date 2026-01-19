package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.SalesComplianceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Sales Compliance management.
 * Handles DNC lists, consent management, and regulatory compliance.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/compliance")
@RequiredArgsConstructor
@Tag(name = "Sales Compliance", description = "DNC, TCPA, and consent management")
public class SalesComplianceController {

    private final SalesComplianceService complianceService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== Compliance Checking ====================

    @GetMapping("/check")
    @Operation(summary = "Check compliance status for a phone number and/or email")
    public ResponseEntity<ComplianceCheckResponse> checkCompliance(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email) {
        ComplianceCheckResponse response = complianceService.checkCompliance(phone, email, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/lead/{leadId}")
    @Operation(summary = "Check compliance status for a lead")
    public ResponseEntity<ComplianceCheckResponse> checkLeadCompliance(
            @PathVariable UUID leadId) {
        ComplianceCheckResponse response = complianceService.checkLeadCompliance(leadId, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/can-call")
    @Operation(summary = "Quick check if a phone number can be called")
    public ResponseEntity<Map<String, Boolean>> canCall(
            @RequestParam String phone) {
        boolean canCall = complianceService.canCall(phone, getOrgId());
        return ResponseEntity.ok(Map.of("canCall", canCall));
    }

    @GetMapping("/can-email")
    @Operation(summary = "Quick check if an email address can be emailed")
    public ResponseEntity<Map<String, Boolean>> canEmail(
            @RequestParam String email) {
        boolean canEmail = complianceService.canEmail(email, getOrgId());
        return ResponseEntity.ok(Map.of("canEmail", canEmail));
    }

    // ==================== DNC Management ====================

    @PostMapping("/dnc")
    @Operation(summary = "Add a contact to the DNC list")
    public ResponseEntity<Void> addToDnc(
            @Valid @RequestBody AddToDncRequest request) {
        log.info("Adding to DNC: phone={}, email={}", request.getPhone(), request.getEmail());
        complianceService.addToDnc(request, getOrgId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/dnc")
    @Operation(summary = "Remove a contact from the DNC list")
    public ResponseEntity<Void> removeFromDnc(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email) {
        complianceService.removeFromDnc(phone, email, getOrgId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/dnc/phone")
    @Operation(summary = "Get the phone DNC list")
    public ResponseEntity<Page<SalesComplianceResponse>> getPhoneDncList(
            @PageableDefault(size = 50) Pageable pageable) {
        Page<SalesComplianceResponse> response = complianceService.getPhoneDncList(getOrgId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dnc/email")
    @Operation(summary = "Get the email DNC list")
    public ResponseEntity<Page<SalesComplianceResponse>> getEmailDncList(
            @PageableDefault(size = 50) Pageable pageable) {
        Page<SalesComplianceResponse> response = complianceService.getEmailDncList(getOrgId(), pageable);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/dnc/bulk")
    @Operation(summary = "Bulk add contacts to the DNC list")
    public ResponseEntity<Void> bulkAddToDnc(
            @Valid @RequestBody List<AddToDncRequest> requests) {
        log.info("Bulk adding {} entries to DNC", requests.size());
        complianceService.bulkAddToDnc(requests, getOrgId());
        return ResponseEntity.ok().build();
    }

    // ==================== Consent Management ====================

    @PostMapping("/consent/call")
    @Operation(summary = "Record call consent for a phone number")
    public ResponseEntity<Void> recordCallConsent(
            @RequestParam String phone,
            @RequestParam boolean consent) {
        complianceService.recordCallConsent(phone, consent, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/consent/sms")
    @Operation(summary = "Record SMS consent for a phone number")
    public ResponseEntity<Void> recordSmsConsent(
            @RequestParam String phone,
            @RequestParam boolean consent) {
        complianceService.recordSmsConsent(phone, consent, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/consent/email")
    @Operation(summary = "Record email consent for an email address")
    public ResponseEntity<Void> recordEmailConsent(
            @RequestParam String email,
            @RequestParam boolean consent) {
        complianceService.recordEmailConsent(email, consent, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/consent/tcpa")
    @Operation(summary = "Record TCPA consent for a phone number")
    public ResponseEntity<Void> recordTcpaConsent(
            @RequestParam String phone,
            @RequestParam boolean consent,
            @RequestParam(required = false) String consentText) {
        complianceService.recordTcpaConsent(phone, consent, consentText, getOrgId());
        return ResponseEntity.ok().build();
    }

    // ==================== Statistics ====================

    @GetMapping("/stats")
    @Operation(summary = "Get compliance statistics")
    public ResponseEntity<Map<String, Object>> getComplianceStats() {
        Map<String, Object> stats = complianceService.getComplianceStats(getOrgId());
        return ResponseEntity.ok(stats);
    }
}
