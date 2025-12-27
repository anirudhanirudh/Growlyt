package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.service.CaptureFormService;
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
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for capture form management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/forms")
@RequiredArgsConstructor
@Tag(name = "Capture Forms", description = "Lead capture form management APIs")
public class CaptureFormController {

    private final CaptureFormService formService;

    /**
     * List forms.
     */
    @GetMapping
    @Operation(summary = "List forms", description = "Get all capture forms for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<CaptureFormResponse>>> listForms(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        Pageable pageable = PageRequest.of(page, size);

        Page<CaptureFormResponse> forms = formService.listForms(organizationId, pageable);
        PagedResponse<CaptureFormResponse> response = PagedResponse.from(forms);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List active forms.
     */
    @GetMapping("/active")
    @Operation(summary = "List active forms", description = "Get all active capture forms")
    public ResponseEntity<ApiResponse<List<CaptureFormResponse>>> listActiveForms(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<CaptureFormResponse> forms = formService.getActiveForms(organizationId);
        return ResponseEntity.ok(ApiResponse.success(forms));
    }

    /**
     * Get form by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get form", description = "Get capture form by ID")
    public ResponseEntity<ApiResponse<CaptureFormResponse>> getForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        CaptureFormResponse form = formService.getForm(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(form));
    }

    /**
     * Create form.
     */
    @PostMapping
    @Operation(summary = "Create form", description = "Create a new capture form")
    public ResponseEntity<ApiResponse<CaptureFormResponse>> createForm(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateCaptureFormRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        CaptureFormResponse form = formService.createForm(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(form, "Form created successfully"));
    }

    /**
     * Update form.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update form", description = "Update a capture form")
    public ResponseEntity<ApiResponse<CaptureFormResponse>> updateForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateCaptureFormRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        CaptureFormResponse form = formService.updateForm(id, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(form, "Form updated successfully"));
    }

    /**
     * Delete form.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete form", description = "Delete a capture form")
    public ResponseEntity<ApiResponse<Void>> deleteForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        formService.deleteForm(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Form deleted successfully"));
    }

    /**
     * Toggle form active status.
     */
    @PostMapping("/{id}/toggle")
    @Operation(summary = "Toggle form status", description = "Toggle form active/inactive status")
    public ResponseEntity<ApiResponse<CaptureFormResponse>> toggleForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        CaptureFormResponse form = formService.toggleFormActive(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(form, "Form status toggled"));
    }

    /**
     * Get embed code for form.
     */
    @GetMapping("/{id}/embed")
    @Operation(summary = "Get embed code", description = "Get embed code snippets for the form")
    public ResponseEntity<ApiResponse<Map<String, String>>> getEmbedCode(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        Map<String, String> embedCode = formService.getEmbedCode(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(embedCode));
    }

    private void verifyOrganizationAccess(UserPrincipal principal, UUID organizationId) {
        if (!principal.getOrganizationId().equals(organizationId)) {
            throw new com.growlyt.common.exception.ForbiddenException("Access denied to this organization");
        }
    }
}
