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

    private Long getOrgId() {
        return 1L;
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
            @PathVariable Long id) {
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
            @PathVariable Long id,
            @Valid @RequestBody CreateEmailSequenceRequest request) {
        EmailSequenceResponse response = emailService.updateSequence(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sequences/{id}")
    @Operation(summary = "Delete (deactivate) an email sequence")
    public ResponseEntity<Void> deleteSequence(
            @PathVariable Long id) {
        emailService.deleteSequence(id, getOrgId());
        return ResponseEntity.noContent().build();
    }

    // ==================== Email Sending ====================

    @PostMapping("/send")
    @Operation(summary = "Send an email to a lead")
    public ResponseEntity<EmailOutreachMapper.EmailOutreachResponse> sendEmail(
            @Valid @RequestBody SendEmailRequest request) {
        log.info("Sending email to lead: {}", request.getLeadId());
        EmailOutreachMapper.EmailOutreachResponse response = emailService.sendEmail(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== AI Email Generation ====================

    @PostMapping("/generate")
    @Operation(summary = "Generate a personalized email using AI")
    public ResponseEntity<GenerateEmailResponse> generateEmail(
            @Valid @RequestBody GenerateEmailRequest request) {
        log.info("Generating AI email for purpose: {}", request.getPurpose());
        GenerateEmailResponse response = emailService.generateEmail(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Sequence Enrollment ====================

    @PostMapping("/sequences/{sequenceId}/enroll/{leadId}")
    @Operation(summary = "Enroll a lead in an email sequence")
    public ResponseEntity<Void> enrollInSequence(
            @PathVariable Long sequenceId,
            @PathVariable Long leadId) {
        emailService.enrollInSequence(leadId, sequenceId, getOrgId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sequences/{sequenceId}/unenroll/{leadId}")
    @Operation(summary = "Unenroll a lead from an email sequence")
    public ResponseEntity<Void> unenrollFromSequence(
            @PathVariable Long sequenceId,
            @PathVariable Long leadId) {
        emailService.unenrollFromSequence(leadId, sequenceId, getOrgId());
        return ResponseEntity.ok().build();
    }

    // ==================== Email Tracking Webhooks ====================

    @PostMapping("/track/open/{emailId}")
    @Operation(summary = "Track email open event (called by tracking pixel)")
    public ResponseEntity<Void> trackOpen(
            @PathVariable Long emailId) {
        emailService.trackOpen(emailId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/click/{emailId}")
    @Operation(summary = "Track email click event")
    public ResponseEntity<Void> trackClick(
            @PathVariable Long emailId,
            @RequestParam(required = false) String link) {
        emailService.trackClick(emailId, link);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/reply/{emailId}")
    @Operation(summary = "Track email reply event")
    public ResponseEntity<Void> trackReply(
            @PathVariable Long emailId) {
        emailService.trackReply(emailId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/bounce/{emailId}")
    @Operation(summary = "Track email bounce event")
    public ResponseEntity<Void> trackBounce(
            @PathVariable Long emailId,
            @RequestParam String bounceType) {
        emailService.trackBounce(emailId, bounceType);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/track/unsubscribe/{emailId}")
    @Operation(summary = "Track email unsubscribe event")
    public ResponseEntity<Void> trackUnsubscribe(
            @PathVariable Long emailId) {
        emailService.trackUnsubscribe(emailId);
        return ResponseEntity.ok().build();
    }
}
