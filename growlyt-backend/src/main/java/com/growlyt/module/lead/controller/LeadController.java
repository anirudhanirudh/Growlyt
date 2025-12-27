package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.entity.LeadStatus;
import com.growlyt.module.lead.entity.LeadTemperature;
import com.growlyt.module.lead.service.LeadService;
import com.growlyt.module.lead.service.LeadScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for lead management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/leads")
@RequiredArgsConstructor
@Tag(name = "Leads", description = "Lead management APIs")
public class LeadController {

    private final LeadService leadService;
    private final LeadScoringService scoringService;

    /**
     * List leads with filtering.
     */
    @GetMapping
    @Operation(summary = "List leads", description = "Get all leads for the organization with optional filtering")
    public ResponseEntity<ApiResponse<PagedResponse<LeadListResponse>>> listLeads(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) LeadTemperature temperature,
            @RequestParam(required = false) LeadStatus status,
            @RequestParam(required = false) UUID assignedTo,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal) {

        // Verify organization access
        verifyOrganizationAccess(principal, organizationId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<LeadListResponse> leads = leadService.listLeads(organizationId, search, temperature,
                status, assignedTo, tag, pageable);

        PagedResponse<LeadListResponse> response = PagedResponse.from(leads);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get lead statistics.
     */
    @GetMapping("/stats")
    @Operation(summary = "Get lead stats", description = "Get lead statistics for the organization")
    public ResponseEntity<ApiResponse<LeadStatsResponse>> getLeadStats(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadStatsResponse stats = leadService.getLeadStats(organizationId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * Get lead by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get lead", description = "Get lead details by ID")
    public ResponseEntity<ApiResponse<LeadResponse>> getLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.getLead(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(lead));
    }

    /**
     * Create a new lead.
     */
    @PostMapping
    @Operation(summary = "Create lead", description = "Create a new lead")
    public ResponseEntity<ApiResponse<LeadResponse>> createLead(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateLeadRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.createLead(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(lead, "Lead created successfully"));
    }

    /**
     * Update lead.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update lead", description = "Update lead details")
    public ResponseEntity<ApiResponse<LeadResponse>> updateLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateLeadRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.updateLead(id, request, organizationId);
        return ResponseEntity.ok(ApiResponse.success(lead, "Lead updated successfully"));
    }

    /**
     * Delete lead.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete lead", description = "Delete a lead")
    public ResponseEntity<ApiResponse<Void>> deleteLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        leadService.deleteLead(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Lead deleted successfully"));
    }

    /**
     * Get lead activities.
     */
    @GetMapping("/{id}/activities")
    @Operation(summary = "Get lead activities", description = "Get activity history for a lead")
    public ResponseEntity<ApiResponse<PagedResponse<LeadActivityResponse>>> getLeadActivities(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        Pageable pageable = PageRequest.of(page, size);

        Page<LeadActivityResponse> activities = leadService.getLeadActivities(id, organizationId, pageable);
        PagedResponse<LeadActivityResponse> response = PagedResponse.from(activities);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get lead notes.
     */
    @GetMapping("/{id}/notes")
    @Operation(summary = "Get lead notes", description = "Get notes for a lead")
    public ResponseEntity<ApiResponse<List<LeadNoteResponse>>> getLeadNotes(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        List<LeadNoteResponse> notes = leadService.getLeadNotes(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(notes));
    }

    /**
     * Create lead note.
     */
    @PostMapping("/{id}/notes")
    @Operation(summary = "Create note", description = "Add a note to a lead")
    public ResponseEntity<ApiResponse<LeadNoteResponse>> createNote(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateLeadNoteRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadNoteResponse note = leadService.createNote(id, organizationId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(note, "Note added successfully"));
    }

    /**
     * Add tag to lead.
     */
    @PostMapping("/{id}/tags/{tag}")
    @Operation(summary = "Add tag", description = "Add a tag to a lead")
    public ResponseEntity<ApiResponse<LeadResponse>> addTag(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable String tag,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.addTag(id, organizationId, tag);
        return ResponseEntity.ok(ApiResponse.success(lead, "Tag added successfully"));
    }

    /**
     * Remove tag from lead.
     */
    @DeleteMapping("/{id}/tags/{tag}")
    @Operation(summary = "Remove tag", description = "Remove a tag from a lead")
    public ResponseEntity<ApiResponse<LeadResponse>> removeTag(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @PathVariable String tag,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.removeTag(id, organizationId, tag);
        return ResponseEntity.ok(ApiResponse.success(lead, "Tag removed successfully"));
    }

    /**
     * Update lead status.
     */
    @PostMapping("/{id}/status")
    @Operation(summary = "Update status", description = "Update lead status")
    public ResponseEntity<ApiResponse<LeadResponse>> updateStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @RequestParam LeadStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.updateStatus(id, organizationId, status);
        return ResponseEntity.ok(ApiResponse.success(lead, "Status updated successfully"));
    }

    /**
     * Assign lead to user.
     */
    @PostMapping("/{id}/assign")
    @Operation(summary = "Assign lead", description = "Assign lead to a user")
    public ResponseEntity<ApiResponse<LeadResponse>> assignLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = leadService.assignLead(id, organizationId, userId);
        return ResponseEntity.ok(ApiResponse.success(lead, "Lead assigned successfully"));
    }

    /**
     * Get score breakdown.
     */
    @GetMapping("/{id}/score")
    @Operation(summary = "Get score breakdown", description = "Get detailed score breakdown for a lead")
    public ResponseEntity<ApiResponse<ScoreBreakdownResponse>> getScoreBreakdown(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        ScoreBreakdownResponse breakdown = scoringService.getScoreBreakdown(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(breakdown));
    }

    /**
     * Recalculate lead score.
     */
    @PostMapping("/{id}/score/recalculate")
    @Operation(summary = "Recalculate score", description = "Recalculate lead score based on all activities")
    public ResponseEntity<ApiResponse<LeadResponse>> recalculateScore(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        verifyOrganizationAccess(principal, organizationId);
        LeadResponse lead = scoringService.recalculateScore(id, organizationId);
        return ResponseEntity.ok(ApiResponse.success(lead, "Score recalculated successfully"));
    }

    private void verifyOrganizationAccess(UserPrincipal principal, UUID organizationId) {
        if (!principal.getOrganizationId().equals(organizationId)) {
            throw new com.growlyt.common.exception.ForbiddenException("Access denied to this organization");
        }
    }
}
