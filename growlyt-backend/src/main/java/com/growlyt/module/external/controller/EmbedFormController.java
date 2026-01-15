package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.EmbedFormDto;
import com.growlyt.module.external.service.EmbedFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Embeddable Forms (BE-347).
 * Handles form management, lead capture, and analytics.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Embed Forms", description = "Embeddable lead capture forms for external websites")
public class EmbedFormController {

    private final EmbedFormService embedFormService;

    // ===== FORM MANAGEMENT ENDPOINTS =====

    @GetMapping("/api/v1/organizations/{organizationId}/embed-forms")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "List embed forms", description = "Get all embed forms for the organization")
    public ResponseEntity<Page<EmbedFormDto.FormResponse>> getForms(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(embedFormService.getForms(organizationId, pageRequest));
    }

    @GetMapping("/api/v1/organizations/{organizationId}/embed-forms/{formId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get form details", description = "Get details of a specific embed form")
    public ResponseEntity<EmbedFormDto.FormResponse> getForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID formId) {
        return ResponseEntity.ok(embedFormService.getForm(organizationId, formId));
    }

    @PostMapping("/api/v1/organizations/{organizationId}/embed-forms")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_WRITE')")
    @Operation(summary = "Create embed form", description = "Create a new embeddable form")
    public ResponseEntity<EmbedFormDto.FormResponse> createForm(
            @PathVariable UUID organizationId,
            @Valid @RequestBody EmbedFormDto.CreateFormRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(embedFormService.createForm(organizationId, request, userId));
    }

    @PutMapping("/api/v1/organizations/{organizationId}/embed-forms/{formId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_WRITE')")
    @Operation(summary = "Update embed form", description = "Update an existing embed form")
    public ResponseEntity<EmbedFormDto.FormResponse> updateForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID formId,
            @Valid @RequestBody EmbedFormDto.UpdateFormRequest request) {
        return ResponseEntity.ok(embedFormService.updateForm(organizationId, formId, request));
    }

    @DeleteMapping("/api/v1/organizations/{organizationId}/embed-forms/{formId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_WRITE')")
    @Operation(summary = "Delete embed form", description = "Delete an embed form")
    public ResponseEntity<Void> deleteForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID formId) {
        embedFormService.deleteForm(organizationId, formId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/organizations/{organizationId}/embed-forms/{formId}/embed-code")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get embed code", description = "Get embed code snippets for a form")
    public ResponseEntity<EmbedFormDto.EmbedCodeResponse> getEmbedCode(
            @PathVariable UUID organizationId,
            @PathVariable UUID formId) {
        return ResponseEntity.ok(embedFormService.getEmbedCode(organizationId, formId));
    }

    @GetMapping("/api/v1/organizations/{organizationId}/embed-forms/{formId}/submissions")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get form submissions", description = "Get submissions/leads for a specific form")
    public ResponseEntity<Page<EmbedFormDto.LeadResponse>> getFormSubmissions(
            @PathVariable UUID organizationId,
            @PathVariable UUID formId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(embedFormService.getLeads(organizationId, formId, null, pageRequest));
    }

    // ===== LEAD MANAGEMENT ENDPOINTS =====

    @GetMapping("/api/v1/organizations/{organizationId}/embed/leads")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "List leads", description = "Get leads captured from embed forms")
    public ResponseEntity<Page<EmbedFormDto.LeadResponse>> getLeads(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) UUID formId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(embedFormService.getLeads(organizationId, formId, status, pageRequest));
    }

    @GetMapping("/api/v1/organizations/{organizationId}/embed/leads/{leadId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get lead details", description = "Get details of a specific lead")
    public ResponseEntity<EmbedFormDto.LeadResponse> getLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID leadId) {
        return ResponseEntity.ok(embedFormService.getLead(organizationId, leadId));
    }

    @PutMapping("/api/v1/organizations/{organizationId}/embed/leads/{leadId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_WRITE')")
    @Operation(summary = "Update lead", description = "Update lead status and information")
    public ResponseEntity<EmbedFormDto.LeadResponse> updateLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID leadId,
            @Valid @RequestBody EmbedFormDto.UpdateLeadRequest request) {
        return ResponseEntity.ok(embedFormService.updateLead(organizationId, leadId, request));
    }

    // ===== ANALYTICS ENDPOINTS =====

    @GetMapping("/api/v1/organizations/{organizationId}/embed/forms/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get forms summary", description = "Get summary statistics for all forms")
    public ResponseEntity<EmbedFormDto.FormsSummary> getFormsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(embedFormService.getFormsSummary(organizationId));
    }

    @GetMapping("/api/v1/organizations/{organizationId}/embed/leads/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'LEAD_READ')")
    @Operation(summary = "Get leads summary", description = "Get summary statistics for all leads")
    public ResponseEntity<EmbedFormDto.LeadsSummary> getLeadsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(embedFormService.getLeadsSummary(organizationId));
    }

    // ===== PUBLIC ENDPOINTS (for embed script) =====

    @PostMapping("/api/public/forms/{formId}/submit")
    @Operation(summary = "Submit lead (public)", description = "Public endpoint for form submissions from embedded forms")
    public ResponseEntity<EmbedFormDto.SubmitLeadResponse> submitLead(
            @PathVariable UUID formId,
            @Valid @RequestBody EmbedFormDto.SubmitLeadRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        return ResponseEntity.ok(embedFormService.submitLead(formId, request, ipAddress, userAgent));
    }

    @PostMapping("/api/public/forms/{formId}/view")
    @Operation(summary = "Track form view (public)", description = "Track when a form is viewed")
    public ResponseEntity<Void> trackFormView(@PathVariable UUID formId) {
        embedFormService.trackFormView(formId);
        return ResponseEntity.ok().build();
    }

    // ===== PRIVATE HELPERS =====

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
