package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.mapper.SalesComplianceMapper;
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

/**
 * REST Controller for Sales Compliance management.
 * Handles DNC lists, consent management, and regulatory compliance.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/compliance")
@RequiredArgsConstructor
@Tag(name = "Sales Compliance", description = "DNC, TCPA, GDPR, and CAN-SPAM compliance management")
public class SalesComplianceController {

    private final SalesComplianceService complianceService;

    private Long getOrgId() {
        return 1L;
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
            @PathVariable Long leadId) {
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
        log.info("Adding to DNC: {} = {}", request.getType(), request.getValue());
        complianceService.addToDnc(request, getOrgId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/dnc")
    @Operation(summary = "Remove a contact from the DNC list")
    public ResponseEntity<Void> removeFromDnc(
            @RequestParam String type,
            @RequestParam String value) {
        complianceService.removeFromDnc(type, value, getOrgId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/dnc")
    @Operation(summary = "Get the DNC list")
    public ResponseEntity<Page<SalesComplianceMapper.SalesComplianceResponse>> getDncList(
            @RequestParam(required = false) String type,
            @PageableDefault(size = 50) Pageable pageable) {
        Page<SalesComplianceMapper.SalesComplianceResponse> response =
                complianceService.getDncList(getOrgId(), type, pageable);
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

    @PostMapping("/consent")
    @Operation(summary = "Record consent for a contact")
    public ResponseEntity<Void> recordConsent(
            @Valid @RequestBody RecordConsentRequest request) {
        log.info("Recording consent for: {} = {}", request.getContactType(), request.getContactValue());
        complianceService.recordConsent(request, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/consent/revoke")
    @Operation(summary = "Revoke consent for a contact")
    public ResponseEntity<Void> revokeConsent(
            @RequestParam String contactType,
            @RequestParam String contactValue,
            @RequestParam(required = false) String channel) {
        complianceService.revokeConsent(contactType, contactValue, channel, getOrgId());
        return ResponseEntity.ok().build();
    }

    // ==================== Regulatory Compliance ====================

    @PostMapping("/tcpa/{phone}")
    @Operation(summary = "Mark a phone number as TCPA compliant or non-compliant")
    public ResponseEntity<Void> markTcpaCompliant(
            @PathVariable String phone,
            @RequestParam boolean compliant) {
        complianceService.markTcpaCompliant(phone, compliant, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/gdpr/{email}")
    @Operation(summary = "Mark an email as GDPR compliant or non-compliant")
    public ResponseEntity<Void> markGdprCompliant(
            @PathVariable String email,
            @RequestParam boolean compliant) {
        complianceService.markGdprCompliant(email, compliant, getOrgId());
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
