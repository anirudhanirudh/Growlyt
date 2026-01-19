package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.mapper.EmailOutreachMapper;
import com.growlyt.module.sales.service.EmailOutreachService;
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
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Email Outreach management.
 * Handles sequences, email sending, AI generation, and tracking.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/emails")
@RequiredArgsConstructor
@Tag(name = "Email Outreach", description = "Email sequence and outreach management")
public class EmailOutreachController {

    private final EmailOutreachService emailService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== Sequence CRUD ====================

    @PostMapping("/sequences")
    @Operation(summary = "Create a new email sequence")
    public ResponseEntity<EmailSequenceResponse> createSequence(
            @Valid @RequestBody CreateEmailSequenceRequest request) {
        log.info("Creating new email sequence: {}", request.getName());
        EmailSequenceResponse response = emailService.createSequence(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/sequences/{id}")
    @Operation(summary = "Get an email sequence by ID")
    public ResponseEntity<EmailSequenceResponse> getSequence(
            @PathVariable UUID id) {
        EmailSequenceResponse response = emailService.getSequence(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sequences")
    @Operation(summary = "List email sequences")
    public ResponseEntity<Page<EmailSequenceResponse>> listSequences(
            @RequestParam(required = false) Boolean activeOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<EmailSequenceResponse> response = emailService.listSequences(getOrgId(), activeOnly, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/sequences/{id}")
    @Operation(summary = "Update an email sequence")
    public ResponseEntity<EmailSequenceResponse> updateSequence(
            @PathVariable UUID id,
            @Valid @RequestBody CreateEmailSequenceRequest request) {
        EmailSequenceResponse response = emailService.updateSequence(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sequences/{id}")
    @Operation(summary = "Delete (deactivate) an email sequence")
    public ResponseEntity<Void> deleteSequence(
            @PathVariable UUID id) {
        emailService.deleteSequence(id, getOrgId());
        return ResponseEntity.noContent().build();
    }

    // ==================== Email Sending ====================

    @PostMapping("/send")
    @Operation(summary = "Send an email to a lead")
    public ResponseEntity<EmailOutreachMapper.EmailOutreachResponse> sendEmail(
            @Valid @RequestBody SendEmailRequest request) {
        log.info("Sending email to lead: {}", request.getSalesLeadId());
        EmailOutreachMapper.EmailOutreachResponse response = emailService.sendEmail(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== AI Email Generation ====================

    @PostMapping("/generate/{leadId}")
    @Operation(summary = "Generate a personalized email using AI")
    public ResponseEntity<EmailOutreachMapper.EmailOutreachResponse> generateEmail(
            @PathVariable UUID leadId,
            @RequestParam UUID sequenceId,
            @RequestParam Integer stepNumber) {
        log.info("Generating AI email for lead: {}", leadId);
        EmailOutreachMapper.EmailOutreachResponse response = emailService.generatePersonalizedEmail(
                leadId, sequenceId, stepNumber, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Email Tracking Webhooks ====================

    @PostMapping("/track/open/{emailId}")
    @Operation(summary = "Track email open event (called by tracking pixel)")
    public ResponseEntity<Void> trackOpen(
            @PathVariable UUID emailId) {
        emailService.recordEmailOpen(emailId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/click/{emailId}")
    @Operation(summary = "Track email click event")
    public ResponseEntity<Void> trackClick(
            @PathVariable UUID emailId,
            @RequestParam(required = false) String link) {
        emailService.recordEmailClick(emailId, link);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/reply/{emailId}")
    @Operation(summary = "Track email reply event")
    public ResponseEntity<Void> trackReply(
            @PathVariable UUID emailId) {
        emailService.recordEmailReply(emailId);
        return ResponseEntity.ok().build();
    }
}
