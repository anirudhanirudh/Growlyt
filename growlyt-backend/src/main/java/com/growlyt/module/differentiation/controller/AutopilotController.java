package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.AutopilotService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for autopilot mode management.
 * BE-182: Autopilot Engine
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/autopilot")
@RequiredArgsConstructor
@Tag(name = "Autopilot", description = "Autopilot content generation APIs")
public class AutopilotController {

    private final AutopilotService autopilotService;

    /**
     * Get autopilot configuration.
     */
    @GetMapping("/config")
    @Operation(summary = "Get config", description = "Get autopilot configuration")
    public ResponseEntity<ApiResponse<AutopilotConfigResponse>> getConfig(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AutopilotConfigResponse config = autopilotService.getConfig(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(config));
    }

    /**
     * Update autopilot configuration.
     */
    @PutMapping("/config")
    @Operation(summary = "Update config", description = "Update autopilot configuration")
    public ResponseEntity<ApiResponse<AutopilotConfigResponse>> updateConfig(
            @PathVariable UUID organizationId,
            @Valid @RequestBody UpdateAutopilotConfigRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AutopilotConfigResponse config = autopilotService.updateConfig(organizationId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(config, "Autopilot configuration updated"));
    }

    /**
     * Get autopilot rules.
     */
    @GetMapping("/rules")
    @Operation(summary = "Get rules", description = "Get autopilot rules")
    public ResponseEntity<ApiResponse<List<AutopilotRuleResponse>>> getRules(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<AutopilotRuleResponse> rules = autopilotService.getRules(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Create autopilot rule.
     */
    @PostMapping("/rules")
    @Operation(summary = "Create rule", description = "Create a new autopilot rule")
    public ResponseEntity<ApiResponse<AutopilotRuleResponse>> createRule(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateAutopilotRuleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AutopilotRuleResponse rule = autopilotService.createRule(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(rule, "Autopilot rule created"));
    }

    /**
     * Delete autopilot rule.
     */
    @DeleteMapping("/rules/{ruleId}")
    @Operation(summary = "Delete rule", description = "Delete an autopilot rule")
    public ResponseEntity<ApiResponse<Void>> deleteRule(
            @PathVariable UUID organizationId,
            @PathVariable UUID ruleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        autopilotService.deleteRule(organizationId, ruleId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Rule deleted"));
    }

    /**
     * Get execution history.
     */
    @GetMapping("/executions")
    @Operation(summary = "Get executions", description = "Get autopilot execution history")
    public ResponseEntity<ApiResponse<PagedResponse<AutopilotExecutionResponse>>> getExecutions(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AutopilotExecutionResponse> executions = autopilotService.getExecutions(
                organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(executions)));
    }

    /**
     * Trigger manual execution.
     */
    @PostMapping("/trigger")
    @Operation(summary = "Trigger execution", description = "Manually trigger autopilot execution")
    public ResponseEntity<ApiResponse<AutopilotExecutionResponse>> triggerExecution(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AutopilotExecutionResponse execution = autopilotService.triggerExecution(organizationId, principal.getUserId());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(execution, "Autopilot execution triggered"));
    }
}
