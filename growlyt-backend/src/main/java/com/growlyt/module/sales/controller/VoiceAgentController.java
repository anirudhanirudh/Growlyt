package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.provider.TTSProvider;
import com.growlyt.module.sales.service.VoiceAgentService;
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
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Voice Agent management.
 * Handles agent CRUD, voice configuration, and previews.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/agents")
@RequiredArgsConstructor
@Tag(name = "Voice Agents", description = "AI Voice Agent configuration and management")
public class VoiceAgentController {

    private final VoiceAgentService agentService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== CRUD Operations ====================

    @PostMapping
    @Operation(summary = "Create a new voice agent")
    public ResponseEntity<VoiceAgentResponse> createAgent(
            @Valid @RequestBody CreateVoiceAgentRequest request) {
        log.info("Creating new voice agent: {}", request.getName());
        VoiceAgentResponse response = agentService.createAgent(request, getOrgId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a voice agent by ID")
    public ResponseEntity<VoiceAgentResponse> getAgent(
            @PathVariable UUID id) {
        VoiceAgentResponse response = agentService.getAgent(id, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List voice agents")
    public ResponseEntity<Page<VoiceAgentResponse>> listAgents(
            @RequestParam(required = false) Boolean activeOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<VoiceAgentResponse> response = agentService.listAgents(getOrgId(), activeOnly, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a voice agent")
    public ResponseEntity<VoiceAgentResponse> updateAgent(
            @PathVariable UUID id,
            @Valid @RequestBody CreateVoiceAgentRequest request) {
        VoiceAgentResponse response = agentService.updateAgent(id, request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (deactivate) a voice agent")
    public ResponseEntity<Void> deleteAgent(
            @PathVariable UUID id) {
        agentService.deleteAgent(id, getOrgId());
        return ResponseEntity.noContent().build();
    }

    // ==================== Voice Preview ====================

    @PostMapping("/preview-voice")
    @Operation(summary = "Generate a voice preview for the specified settings")
    public ResponseEntity<VoicePreviewResponse> previewVoice(
            @Valid @RequestBody VoicePreviewRequest request) {
        VoicePreviewResponse response = agentService.previewVoice(request, getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/voices")
    @Operation(summary = "List available voices from TTS providers")
    public ResponseEntity<List<TTSProvider.VoiceOption>> listAvailableVoices(
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String language) {
        List<TTSProvider.VoiceOption> voices = agentService.listAvailableVoices(provider, language);
        return ResponseEntity.ok(voices);
    }

    // ==================== Voice Cloning ====================

    @PostMapping("/{id}/clone-voice")
    @Operation(summary = "Clone a voice from a 5-second audio sample")
    public ResponseEntity<VoiceAgentResponse> cloneVoice(
            @PathVariable UUID id,
            @RequestParam String audioUrl) {
        VoiceAgentResponse response = agentService.cloneVoice(id, audioUrl, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Agent Configuration ====================

    @PutMapping("/{id}/behavior")
    @Operation(summary = "Configure agent behavior settings")
    public ResponseEntity<VoiceAgentResponse> configureAgentBehavior(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> behaviorSettings) {
        VoiceAgentResponse response = agentService.configureAgentBehavior(id, behaviorSettings, getOrgId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/default-script")
    @Operation(summary = "Set the default script for an agent")
    public ResponseEntity<VoiceAgentResponse> setDefaultScript(
            @PathVariable UUID id,
            @RequestParam UUID scriptId) {
        VoiceAgentResponse response = agentService.setDefaultScript(id, scriptId, getOrgId());
        return ResponseEntity.ok(response);
    }

    // ==================== Performance ====================

    @GetMapping("/top-performers")
    @Operation(summary = "Get top performing agents")
    public ResponseEntity<List<VoiceAgentResponse>> getTopPerformers(
            @RequestParam(defaultValue = "5") int limit) {
        List<VoiceAgentResponse> response = agentService.getTopPerformingAgents(getOrgId(), limit);
        return ResponseEntity.ok(response);
    }
}
