package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.service.NurtureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for nurture sequence management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/sequences")
@RequiredArgsConstructor
@Tag(name = "Nurture Sequences", description = "Nurture sequence management APIs")
public class NurtureSequenceController {

    private final NurtureService nurtureService;

    /**
     * List sequences.
     */
    @GetMapping
    @Operation(summary = "List sequences", description = "Get all nurture sequences for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<NurtureSequenceResponse>>> listSequences(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        Pageable pageable = PageRequest.of(page, size);

        Page<NurtureSequenceResponse> sequences = nurtureService.listSequences(organizationId, pageable);
        PagedResponse<NurtureSequenceResponse> response = PagedResponse.from(sequences);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List active sequences.
     */
    @GetMapping("/active")
    @Operation(summary = "List active sequences", description = "Get all active nurture sequences")
    public ResponseEntity<ApiResponse<List<NurtureSequenceResponse>>> listActiveSequences(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<NurtureSequenceResponse> sequences = nurtureService.getActiveSequences(organizationId);
        return ResponseEntity.ok(ApiResponse.success(sequences));
    }

    /**
     * Get sequence by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get sequence", description = "Get nurture sequence by ID with steps")
    public ResponseEntity<ApiResponse<NurtureSequenceResponse>> getSequence(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureSequenceResponse sequence = nurtureService.getSequence(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(sequence));
    }

    /**
     * Create sequence.
     */
    @PostMapping
    @Operation(summary = "Create sequence", description = "Create a new nurture sequence")
    public ResponseEntity<ApiResponse<NurtureSequenceResponse>> createSequence(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateNurtureSequenceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureSequenceResponse sequence = nurtureService.createSequence(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(sequence, "Sequence created successfully"));
    }

    /**
     * Update sequence.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update sequence", description = "Update a nurture sequence")
    public ResponseEntity<ApiResponse<NurtureSequenceResponse>> updateSequence(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateNurtureSequenceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureSequenceResponse sequence = nurtureService.updateSequence(id, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(sequence, "Sequence updated successfully"));
    }

    /**
     * Delete sequence.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete sequence", description = "Delete a nurture sequence")
    public ResponseEntity<ApiResponse<Void>> deleteSequence(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        nurtureService.deleteSequence(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Sequence deleted successfully"));
    }

    /**
     * Activate sequence.
     */
    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate sequence", description = "Activate a nurture sequence")
    public ResponseEntity<ApiResponse<NurtureSequenceResponse>> activateSequence(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureSequenceResponse sequence = nurtureService.activateSequence(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(sequence, "Sequence activated"));
    }

    /**
     * Deactivate sequence.
     */
    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate sequence", description = "Deactivate a nurture sequence")
    public ResponseEntity<ApiResponse<NurtureSequenceResponse>> deactivateSequence(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureSequenceResponse sequence = nurtureService.deactivateSequence(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(sequence, "Sequence deactivated"));
    }

    /**
     * Create step.
     */
    @PostMapping("/{id}/steps")
    @Operation(summary = "Create step", description = "Add a step to the sequence")
    public ResponseEntity<ApiResponse<NurtureStepResponse>> createStep(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateNurtureStepRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureStepResponse step = nurtureService.createStep(id, request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(step, "Step added successfully"));
    }

    /**
     * Update step.
     */
    @PutMapping("/{id}/steps/{stepId}")
    @Operation(summary = "Update step", description = "Update a sequence step")
    public ResponseEntity<ApiResponse<NurtureStepResponse>> updateStep(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable UUID stepId,
            @Valid @RequestBody CreateNurtureStepRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        NurtureStepResponse step = nurtureService.updateStep(id, stepId, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(step, "Step updated successfully"));
    }

    /**
     * Delete step.
     */
    @DeleteMapping("/{id}/steps/{stepId}")
    @Operation(summary = "Delete step", description = "Remove a step from the sequence")
    public ResponseEntity<ApiResponse<Void>> deleteStep(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable UUID stepId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        nurtureService.deleteStep(id, stepId, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Step deleted successfully"));
    }

    /**
     * Enroll lead in sequence.
     */
    @PostMapping("/{id}/enroll/{leadId}")
    @Operation(summary = "Enroll lead", description = "Enroll a lead in the nurture sequence")
    public ResponseEntity<ApiResponse<Void>> enrollLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable UUID leadId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        nurtureService.enrollLead(leadId, id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Lead enrolled successfully"));
    }

    /**
     * Unenroll lead from sequence.
     */
    @PostMapping("/{id}/unenroll/{leadId}")
    @Operation(summary = "Unenroll lead", description = "Remove a lead from the nurture sequence")
    public ResponseEntity<ApiResponse<Void>> unenrollLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable UUID leadId,
            @RequestParam(defaultValue = "Manual removal") String reason,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        nurtureService.unenrollLead(leadId, id, organizationId, reason);
        return ResponseEntity.ok(ApiResponse.success(null, "Lead unenrolled successfully"));
    }

    private void verifyOrganizationAccess(UserPrincipal principal, UUID organizationId) {
        if (!principal.getOrganizationId().equals(organizationId)) {
            throw new com.growlyt.common.exception.ForbiddenException("Access denied to this organization");
        }
    }
}
