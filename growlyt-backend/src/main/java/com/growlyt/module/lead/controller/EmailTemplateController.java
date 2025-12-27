package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.service.EmailTemplateService;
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
 * REST controller for email template management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/email-templates")
@RequiredArgsConstructor
@Tag(name = "Email Templates", description = "Email template management APIs")
public class EmailTemplateController {

    private final EmailTemplateService templateService;

    /**
     * List templates.
     */
    @GetMapping
    @Operation(summary = "List templates", description = "Get all email templates for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<EmailTemplateResponse>>> listTemplates(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        Pageable pageable = PageRequest.of(page, size);

        Page<EmailTemplateResponse> templates = templateService.listTemplates(organizationId, pageable);
        PagedResponse<EmailTemplateResponse> response = PagedResponse.from(templates);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List active templates.
     */
    @GetMapping("/active")
    @Operation(summary = "List active templates", description = "Get all active email templates")
    public ResponseEntity<ApiResponse<List<EmailTemplateResponse>>> listActiveTemplates(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<EmailTemplateResponse> templates = templateService.getActiveTemplates(organizationId);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * Get template by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get template", description = "Get email template by ID")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> getTemplate(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        EmailTemplateResponse template = templateService.getTemplate(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * Create template.
     */
    @PostMapping
    @Operation(summary = "Create template", description = "Create a new email template")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> createTemplate(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateEmailTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        EmailTemplateResponse template = templateService.createTemplate(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(template, "Template created successfully"));
    }

    /**
     * Update template.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update template", description = "Update an email template")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> updateTemplate(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateEmailTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        EmailTemplateResponse template = templateService.updateTemplate(id, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(template, "Template updated successfully"));
    }

    /**
     * Delete template.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete template", description = "Delete an email template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        templateService.deleteTemplate(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Template deleted successfully"));
    }

    /**
     * Preview template.
     */
    @PostMapping("/{id}/preview")
    @Operation(summary = "Preview template", description = "Preview template with sample data")
    public ResponseEntity<ApiResponse<EmailPreviewResponse>> previewTemplate(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @RequestBody(required = false) EmailPreviewRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);

        if (request == null) {
            request = new EmailPreviewRequest();
        }

        EmailPreviewResponse preview = templateService.previewTemplate(id, organizationId, request);
        return ResponseEntity.ok(ApiResponse.success(preview));
    }

    /**
     * Send test email.
     */
    @PostMapping("/{id}/test")
    @Operation(summary = "Send test email", description = "Send a test email using the template")
    public ResponseEntity<ApiResponse<Void>> sendTestEmail(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody SendTestEmailRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        templateService.sendTestEmail(id, organizationId, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Test email sent to " + request.getEmail()));
    }

    private void verifyOrganizationAccess(UserPrincipal principal, UUID organizationId) {
        if (!principal.getOrganizationId().equals(organizationId)) {
            throw new com.growlyt.common.exception.ForbiddenException("Access denied to this organization");
        }
    }
}
