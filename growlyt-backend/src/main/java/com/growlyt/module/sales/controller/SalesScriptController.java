package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.SalesScriptService;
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
 * REST Controller for Sales Script management.
 * Handles script CRUD, AI generation, and templates.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/scripts")
@RequiredArgsConstructor
@Tag(name = "Sales Scripts", description = "Sales script management and AI generation")
public class SalesScriptController {

    private final SalesScriptService scriptService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== CRUD Operations ====================

    @PostMapping
    @Operation(summary = "Create a new sales script")
    public ResponseEntity<SalesScriptResponse> createScript(
            @Valid @RequestBody CreateSalesScriptRequest request) {
        log.info("Creating new sales script: {}", request.getName());
        SalesScriptResponse response = scriptService.createScript(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a sales script by ID")
    public ResponseEntity<SalesScriptResponse> getScript(
            @PathVariable UUID id) {
        SalesScriptResponse response = scriptService.getScript(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List sales scripts with filtering")
    public ResponseEntity<Page<SalesScriptResponse>> listScripts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean includeTemplates,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<SalesScriptResponse> response = scriptService.listScripts(
                getOrgId(), type, includeTemplates, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a sales script")
    public ResponseEntity<SalesScriptResponse> updateScript(
            @PathVariable UUID id,
            @Valid @RequestBody CreateSalesScriptRequest request) {
        SalesScriptResponse response = scriptService.updateScript(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (deactivate) a sales script")
    public ResponseEntity<Void> deleteScript(
            @PathVariable UUID id) {
        scriptService.deleteScript(id, getOrgId());
        return ResponseEntity.noContent().build();
    }

    // ==================== AI Generation ====================

    @PostMapping("/generate")
    @Operation(summary = "Generate a sales script using AI")
    public ResponseEntity<SalesScriptResponse> generateScript(
            @Valid @RequestBody GenerateScriptRequest request) {
        log.info("Generating AI script for type: {}", request.getType());
        SalesScriptResponse response = scriptService.generateScript(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Templates ====================

    @GetMapping("/templates")
    @Operation(summary = "List available script templates")
    public ResponseEntity<List<SalesScriptResponse>> listTemplates(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String industry) {
        List<SalesScriptResponse> response = scriptService.listTemplates(type, industry);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/templates/{templateId}/create")
    @Operation(summary = "Create a new script from a template")
    public ResponseEntity<SalesScriptResponse> createFromTemplate(
            @PathVariable UUID templateId,
            @RequestParam(required = false) String name) {
        SalesScriptResponse response = scriptService.createFromTemplate(templateId, name, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/save-as-template")
    @Operation(summary = "Save a script as a reusable template")
    public ResponseEntity<SalesScriptResponse> saveAsTemplate(
            @PathVariable UUID id) {
        SalesScriptResponse response = scriptService.saveAsTemplate(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Performance ====================

    @GetMapping("/top-performers")
    @Operation(summary = "Get top performing scripts")
    public ResponseEntity<List<SalesScriptResponse>> getTopPerformers(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "5") int limit) {
        List<SalesScriptResponse> response = scriptService.getTopPerformingScripts(getOrgId(), type, limit);
        return ResponseEntity.ok(response);
    }
}
