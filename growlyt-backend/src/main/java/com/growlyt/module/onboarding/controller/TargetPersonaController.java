package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.onboarding.dto.*;
import com.growlyt.module.onboarding.service.TargetPersonaService;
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
 * REST controller for target persona management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/personas")
@RequiredArgsConstructor
@Tag(name = "Target Personas", description = "Target persona management APIs")
public class TargetPersonaController {

    private final TargetPersonaService personaService;

    /**
     * Get all personas for the current organization's profile.
     */
    @GetMapping
    @Operation(summary = "List personas", description = "Get all personas for the business profile")
    public ResponseEntity<ApiResponse<List<TargetPersonaResponse>>> getPersonas(
            @RequestParam(defaultValue = "false") boolean includeInactive,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TargetPersonaResponse> personas = personaService.getPersonas(
                principal.getOrganizationId(), includeInactive);
        return ResponseEntity.ok(ApiResponse.success(personas));
    }

    /**
     * Get a specific persona.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get persona", description = "Get a specific persona by ID")
    public ResponseEntity<ApiResponse<TargetPersonaResponse>> getPersona(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        TargetPersonaResponse persona = personaService.getPersona(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(persona));
    }

    /**
     * Get the primary persona.
     */
    @GetMapping("/primary")
    @Operation(summary = "Get primary persona", description = "Get the primary (first priority) persona")
    public ResponseEntity<ApiResponse<TargetPersonaResponse>> getPrimaryPersona(
            @AuthenticationPrincipal UserPrincipal principal) {
        TargetPersonaResponse persona = personaService.getPrimaryPersona(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(persona));
    }

    /**
     * Create a new persona.
     */
    @PostMapping
    @Operation(summary = "Create persona", description = "Create a new target persona")
    public ResponseEntity<ApiResponse<TargetPersonaResponse>> createPersona(
            @Valid @RequestBody CreatePersonaRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TargetPersonaResponse persona = personaService.createPersona(request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(persona, "Persona created successfully"));
    }

    /**
     * Update a persona.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update persona", description = "Update an existing persona")
    public ResponseEntity<ApiResponse<TargetPersonaResponse>> updatePersona(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePersonaRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TargetPersonaResponse persona = personaService.updatePersona(id, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(persona, "Persona updated successfully"));
    }

    /**
     * Delete a persona.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete persona", description = "Delete a persona")
    public ResponseEntity<ApiResponse<Void>> deletePersona(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        personaService.deletePersona(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Persona deleted successfully"));
    }

    /**
     * Deactivate a persona (soft delete).
     */
    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate persona", description = "Soft delete a persona")
    public ResponseEntity<ApiResponse<Void>> deactivatePersona(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        personaService.deactivatePersona(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Persona deactivated"));
    }

    /**
     * Activate a persona.
     */
    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate persona", description = "Reactivate a deactivated persona")
    public ResponseEntity<ApiResponse<Void>> activatePersona(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        personaService.activatePersona(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Persona activated"));
    }

    /**
     * Reorder personas.
     */
    @PostMapping("/reorder")
    @Operation(summary = "Reorder personas", description = "Update the priority order of all personas")
    public ResponseEntity<ApiResponse<List<TargetPersonaResponse>>> reorderPersonas(
            @RequestBody List<UUID> personaIds,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TargetPersonaResponse> personas = personaService.reorderPersonas(personaIds, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(personas, "Personas reordered successfully"));
    }
}
