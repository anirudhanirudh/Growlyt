package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.SalesLeadService;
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

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Sales Lead management.
 * Handles lead CRUD, import, validation, enrichment, and scoring.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/leads")
@RequiredArgsConstructor
@Tag(name = "Sales Leads", description = "Lead management and intelligence APIs")
public class SalesLeadController {

    private final SalesLeadService leadService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== CRUD Operations ====================

    @PostMapping
    @Operation(summary = "Create a new sales lead")
    public ResponseEntity<SalesLeadResponse> createLead(
            @Valid @RequestBody CreateSalesLeadRequest request) {
        log.info("Creating new sales lead");
        SalesLeadResponse response = leadService.createLead(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a sales lead by ID")
    public ResponseEntity<SalesLeadResponse> getLead(
            @PathVariable UUID id) {
        SalesLeadResponse response = leadService.getLead(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List sales leads with filtering")
    public ResponseEntity<Page<SalesLeadResponse>> listLeads(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String emailValidation,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<SalesLeadResponse> response = leadService.listLeads(
                getOrgId(), status, priority, emailValidation, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a sales lead")
    public ResponseEntity<SalesLeadResponse> updateLead(
            @PathVariable UUID id,
            @Valid @RequestBody CreateSalesLeadRequest request) {
        SalesLeadResponse response = leadService.updateLead(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a sales lead")
    public ResponseEntity<Void> deleteLead(
            @PathVariable UUID id) {
        leadService.deleteLead(id, getOrgId());
        return ResponseEntity.noContent().build();
    }

    // ==================== Import Operations ====================

    @PostMapping("/import")
    @Operation(summary = "Import leads from file")
    public ResponseEntity<ImportLeadsResponse> importLeads(
            @Valid @RequestBody ImportLeadsRequest request) {
        log.info("Starting lead import from: {}", request.getSource());
        ImportLeadsResponse response = leadService.importLeads(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/import/{importId}")
    @Operation(summary = "Get import status")
    public ResponseEntity<ImportLeadsResponse> getImportStatus(
            @PathVariable UUID importId) {
        ImportLeadsResponse response = leadService.getImportStatus(importId, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Validation Operations ====================

    @PostMapping("/{id}/validate")
    @Operation(summary = "Validate lead contact information (email and phone)")
    public ResponseEntity<ValidateLeadResponse> validateLead(
            @PathVariable UUID id) {
        ValidateLeadResponse response = leadService.validateLead(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-validate")
    @Operation(summary = "Batch validate all pending leads")
    public ResponseEntity<Void> batchValidate() {
        leadService.batchValidate(getOrgId());
        return ResponseEntity.accepted().build();
    }

    // ==================== Enrichment Operations ====================

    @PostMapping("/{id}/enrich")
    @Operation(summary = "Enrich lead with additional data (company info, social profiles)")
    public ResponseEntity<EnrichLeadResponse> enrichLead(
            @PathVariable UUID id) {
        EnrichLeadResponse response = leadService.enrichLead(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-enrich")
    @Operation(summary = "Batch enrich all validated leads")
    public ResponseEntity<Void> batchEnrich() {
        leadService.batchEnrich(getOrgId());
        return ResponseEntity.accepted().build();
    }

    // ==================== Scoring Operations ====================

    @PostMapping("/{id}/score")
    @Operation(summary = "Score and prioritize a lead")
    public ResponseEntity<SalesLeadResponse> scoreLead(
            @PathVariable UUID id) {
        SalesLeadResponse response = leadService.scoreLead(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Queue & Priority ====================

    @GetMapping("/hot")
    @Operation(summary = "Get hot leads ready for outreach")
    public ResponseEntity<List<SalesLeadResponse>> getHotLeads(
            @RequestParam(defaultValue = "10") int limit) {
        List<SalesLeadResponse> response = leadService.getHotLeads(getOrgId(), limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pending-validation")
    @Operation(summary = "Get leads pending validation")
    public ResponseEntity<List<SalesLeadResponse>> getLeadsPendingValidation() {
        List<SalesLeadResponse> response = leadService.getLeadsPendingValidation(getOrgId());
        return ResponseEntity.ok(response);
    }
}
