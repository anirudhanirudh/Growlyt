package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.VoiceCallService;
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
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Voice Call management.
 * Handles call initiation, status updates, recording, transcription, and analysis.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/calls")
@RequiredArgsConstructor
@Tag(name = "Voice Calls", description = "AI voice call management and analysis")
public class VoiceCallController {

    private final VoiceCallService callService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== Call Initiation ====================

    @PostMapping
    @Operation(summary = "Initiate a new voice call")
    public ResponseEntity<VoiceCallResponse> initiateCall(
            @Valid @RequestBody InitiateCallRequest request) {
        log.info("Initiating call to lead: {}", request.getLeadId());
        VoiceCallResponse response = callService.initiateCall(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a call by ID")
    public ResponseEntity<VoiceCallResponse> getCall(
            @PathVariable UUID id) {
        VoiceCallResponse response = callService.getCall(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List calls with filtering")
    public ResponseEntity<Page<VoiceCallResponse>> listCalls(
            @RequestParam(required = false) UUID leadId,
            @RequestParam(required = false) UUID agentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<VoiceCallResponse> response = callService.listCalls(
                getOrgId(), leadId, agentId, status, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    // ==================== Call Status ====================

    @PutMapping("/{id}/status")
    @Operation(summary = "Update call status (used by telephony webhooks)")
    public ResponseEntity<VoiceCallResponse> updateCallStatus(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestBody(required = false) Map<String, Object> metadata) {
        VoiceCallResponse response = callService.updateCallStatus(id, status, metadata, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/end")
    @Operation(summary = "End an active call")
    public ResponseEntity<Void> endCall(
            @PathVariable UUID id,
            @RequestParam(required = false) String outcome,
            @RequestParam(required = false) String outcomeDetails) {
        callService.endCall(id, outcome, outcomeDetails, getOrgId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active calls")
    public ResponseEntity<List<VoiceCallResponse>> getActiveCalls() {
        List<VoiceCallResponse> response = callService.getActiveCalls(getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Recording & Transcription ====================

    @GetMapping("/{id}/recording")
    @Operation(summary = "Get the recording URL for a call")
    public ResponseEntity<Map<String, String>> getRecording(
            @PathVariable UUID id) {
        String url = callService.getRecordingUrl(id, getOrgId());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/{id}/transcribe")
    @Operation(summary = "Transcribe a call recording (async)")
    public ResponseEntity<Void> transcribeCall(
            @PathVariable UUID id) {
        callService.transcribeCall(id, getOrgId());
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}/transcript")
    @Operation(summary = "Get the transcript for a call")
    public ResponseEntity<CallTranscriptResponse> getTranscript(
            @PathVariable UUID id) {
        CallTranscriptResponse response = callService.getTranscript(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Call Analysis ====================

    @PostMapping("/{id}/analyze")
    @Operation(summary = "Analyze a call for sentiment, key moments, etc. (async)")
    public ResponseEntity<Void> analyzeCall(
            @PathVariable UUID id) {
        callService.analyzeCall(id, getOrgId());
        return ResponseEntity.accepted().build();
    }

    // ==================== Call Queue ====================

    @PostMapping("/queue")
    @Operation(summary = "Add leads to the call queue")
    public ResponseEntity<List<CallQueueResponse>> addToQueue(
            @Valid @RequestBody AddToQueueRequest request) {
        List<CallQueueResponse> response = callService.addToQueue(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/queue")
    @Operation(summary = "Get the call queue")
    public ResponseEntity<Page<CallQueueResponse>> getQueue(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<CallQueueResponse> response = callService.getQueue(getOrgId(), status, pageable);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/queue/{queueId}")
    @Operation(summary = "Remove a lead from the call queue")
    public ResponseEntity<Void> removeFromQueue(
            @PathVariable UUID queueId) {
        callService.removeFromQueue(queueId, getOrgId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/queue/process-next")
    @Operation(summary = "Process the next item in the queue")
    public ResponseEntity<CallQueueResponse> processNextInQueue(
            @RequestParam(required = false) UUID agentId) {
        CallQueueResponse response = callService.processNextInQueue(getOrgId(), agentId);
        if (response == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }
}
