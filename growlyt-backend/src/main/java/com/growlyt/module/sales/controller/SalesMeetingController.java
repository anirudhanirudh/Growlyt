package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.SalesMeetingService;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Sales Meeting management.
 * Handles meeting scheduling, calendar integration, and reminders.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/meetings")
@RequiredArgsConstructor
@Tag(name = "Sales Meetings", description = "Meeting scheduling and management")
public class SalesMeetingController {

    private final SalesMeetingService meetingService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== Meeting CRUD ====================

    @PostMapping
    @Operation(summary = "Create a new meeting")
    public ResponseEntity<SalesMeetingResponse> createMeeting(
            @Valid @RequestBody CreateMeetingRequest request) {
        log.info("Creating new meeting for lead: {}", request.getLeadId());
        SalesMeetingResponse response = meetingService.createMeeting(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/from-call/{callId}")
    @Operation(summary = "Create a meeting booked during a call")
    public ResponseEntity<SalesMeetingResponse> createMeetingFromCall(
            @PathVariable UUID callId,
            @Valid @RequestBody CreateMeetingRequest request) {
        log.info("Creating meeting from call: {}", callId);
        SalesMeetingResponse response = meetingService.createMeetingFromCall(callId, request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a meeting by ID")
    public ResponseEntity<SalesMeetingResponse> getMeeting(
            @PathVariable UUID id) {
        SalesMeetingResponse response = meetingService.getMeeting(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List meetings with filtering")
    public ResponseEntity<Page<SalesMeetingResponse>> listMeetings(
            @RequestParam(required = false) UUID leadId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<SalesMeetingResponse> response = meetingService.listMeetings(
                getOrgId(), leadId, status, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a meeting")
    public ResponseEntity<SalesMeetingResponse> updateMeeting(
            @PathVariable UUID id,
            @Valid @RequestBody CreateMeetingRequest request) {
        SalesMeetingResponse response = meetingService.updateMeeting(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Meeting Status ====================

    @PostMapping("/{id}/reschedule")
    @Operation(summary = "Reschedule a meeting")
    public ResponseEntity<SalesMeetingResponse> rescheduleMeeting(
            @PathVariable UUID id,
            @Valid @RequestBody RescheduleMeetingRequest request) {
        SalesMeetingResponse response = meetingService.rescheduleMeeting(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a meeting")
    public ResponseEntity<SalesMeetingResponse> cancelMeeting(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) CancelMeetingRequest request) {
        SalesMeetingResponse response = meetingService.cancelMeeting(id,
                request != null ? request : new CancelMeetingRequest(), getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm a meeting")
    public ResponseEntity<SalesMeetingResponse> confirmMeeting(
            @PathVariable UUID id) {
        SalesMeetingResponse response = meetingService.confirmMeeting(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Mark a meeting as completed with outcome")
    public ResponseEntity<SalesMeetingResponse> completeMeeting(
            @PathVariable UUID id,
            @RequestParam(required = false) String outcome,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String nextSteps) {
        SalesMeetingResponse response = meetingService.completeMeeting(id, outcome, notes, nextSteps, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/no-show")
    @Operation(summary = "Mark a meeting as no-show")
    public ResponseEntity<SalesMeetingResponse> markNoShow(
            @PathVariable UUID id) {
        SalesMeetingResponse response = meetingService.markNoShow(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Availability ====================

    @GetMapping("/availability")
    @Operation(summary = "Get available time slots for a given date")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @RequestParam Instant date,
            @RequestParam(required = false) Integer durationMinutes,
            @RequestParam(required = false) String timezone) {
        AvailabilityResponse response = meetingService.getAvailability(
                getOrgId(), date, durationMinutes, timezone);
        return ResponseEntity.ok(response);
    }

    // ==================== Upcoming Meetings ====================

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming meetings")
    public ResponseEntity<List<SalesMeetingResponse>> getUpcomingMeetings(
            @RequestParam(defaultValue = "7") int days) {
        List<SalesMeetingResponse> response = meetingService.getUpcomingMeetings(getOrgId(), days);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's meetings")
    public ResponseEntity<List<SalesMeetingResponse>> getTodaysMeetings() {
        List<SalesMeetingResponse> response = meetingService.getTodaysMeetings(getOrgId());
        return ResponseEntity.ok(response);
    }
}
