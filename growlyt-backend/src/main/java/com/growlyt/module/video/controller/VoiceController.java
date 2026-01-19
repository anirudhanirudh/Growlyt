package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.VoiceProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/voices")
@RequiredArgsConstructor
@Tag(name = "Video Voices", description = "Voice profile management APIs for AI video generation")
public class VoiceController {

    private final VoiceProfileService voiceService;

    @GetMapping
    @Operation(summary = "List all voice profiles", description = "Get all voices including stock and custom")
    public ResponseEntity<ApiResponse<List<VoiceProfileResponse>>> getVoices(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.getVoices(organizationId)));
    }

    @GetMapping("/paged")
    @Operation(summary = "List voices with pagination and filters")
    public ResponseEntity<ApiResponse<Page<VoiceProfileResponse>>> getVoicesPaged(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String providerCode,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                voiceService.getVoicesPaged(organizationId, language, gender, providerCode, pageable)));
    }

    @GetMapping("/stock")
    @Operation(summary = "List stock voices", description = "Get all pre-made stock voice profiles")
    public ResponseEntity<ApiResponse<List<VoiceProfileResponse>>> getStockVoices(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.getStockVoices()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get voice profile details")
    public ResponseEntity<ApiResponse<VoiceProfileResponse>> getVoice(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.getVoice(id, organizationId)));
    }

    @PostMapping
    @Operation(summary = "Create a new voice profile")
    public ResponseEntity<ApiResponse<VoiceProfileResponse>> createVoice(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateVoiceProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.createVoice(organizationId, request)));
    }

    @PostMapping("/clone")
    @Operation(summary = "Clone a voice from audio sample",
            description = "Create a cloned voice profile from a reference audio sample")
    public ResponseEntity<ApiResponse<VoiceProfileResponse>> cloneVoice(
            @PathVariable UUID organizationId,
            @Valid @RequestBody VoiceCloneRequest request) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.cloneVoice(organizationId, request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a voice profile")
    public ResponseEntity<ApiResponse<VoiceProfileResponse>> updateVoice(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateVoiceProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.updateVoice(id, organizationId, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a voice profile")
    public ResponseEntity<ApiResponse<Void>> deleteVoice(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        voiceService.deleteVoice(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/{id}/synthesize")
    @Operation(summary = "Synthesize voice from text",
            description = "Generate audio from text using the specified voice profile")
    public ResponseEntity<ApiResponse<VoiceProfileService.SynthesizeResponse>> synthesize(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody SynthesizeVoiceRequest request) {
        return ResponseEntity.ok(ApiResponse.success(voiceService.synthesize(id, organizationId, request)));
    }
}
