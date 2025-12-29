package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.GoalRequest;
import com.growlyt.module.reporting.dto.GoalResponse;
import com.growlyt.module.reporting.entity.GoalStatus;
import com.growlyt.module.reporting.service.GoalTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Controller for business goal tracking endpoints.
 * Supports goal CRUD, progress updates, and status management.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/goals")
@RequiredArgsConstructor
@Tag(name = "Goals", description = "Business goal tracking and progress APIs")
public class GoalController {

    private final GoalTrackingService goalService;

    // ============================================
    // CRUD Endpoints
    // ============================================

    @PostMapping
    @Operation(summary = "Create a new goal")
    public ResponseEntity<ApiResponse<GoalResponse>> createGoal(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GoalRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(goalService.createGoal(organizationId, request, userId)));
    }

    @GetMapping
    @Operation(summary = "Get all goals for organization")
    public ResponseEntity<ApiResponse<Page<GoalResponse>>> getGoals(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getGoals(organizationId, pageable)));
    }

    @GetMapping("/{goalId}")
    @Operation(summary = "Get a specific goal",
            description = "Optionally includes progress history")
    public ResponseEntity<ApiResponse<GoalResponse>> getGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId,
            @RequestParam(defaultValue = "false") boolean includeHistory) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getGoal(goalId, includeHistory)));
    }

    @PutMapping("/{goalId}")
    @Operation(summary = "Update a goal")
    public ResponseEntity<ApiResponse<GoalResponse>> updateGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId,
            @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.ok(ApiResponse.success(goalService.updateGoal(goalId, request)));
    }

    @DeleteMapping("/{goalId}")
    @Operation(summary = "Delete a goal")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId) {
        goalService.deleteGoal(goalId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Filtering Endpoints
    // ============================================

    @GetMapping("/active")
    @Operation(summary = "Get active goals")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getActiveGoals(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getActiveGoals(organizationId)));
    }

    @GetMapping("/at-risk")
    @Operation(summary = "Get at-risk goals",
            description = "Returns goals that are behind schedule")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getAtRiskGoals(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getAtRiskGoals(organizationId)));
    }

    @GetMapping("/by-status")
    @Operation(summary = "Get goals by status")
    public ResponseEntity<ApiResponse<Page<GoalResponse>>> getGoalsByStatus(
            @PathVariable UUID organizationId,
            @RequestParam List<GoalStatus> statuses,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.getGoalsByStatus(organizationId, statuses, pageable)));
    }

    // ============================================
    // Progress Endpoints
    // ============================================

    @PostMapping("/{goalId}/progress")
    @Operation(summary = "Update goal progress",
            description = "Records a new progress value with optional notes")
    public ResponseEntity<ApiResponse<GoalResponse>> updateProgress(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId,
            @RequestParam BigDecimal value,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.updateProgress(goalId, value, notes)));
    }

    @GetMapping("/{goalId}/progress")
    @Operation(summary = "Get goal progress history")
    public ResponseEntity<ApiResponse<List<GoalResponse.GoalProgressPoint>>> getProgressHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getProgressHistory(goalId)));
    }

    // ============================================
    // Status Management Endpoints
    // ============================================

    @PostMapping("/{goalId}/pause")
    @Operation(summary = "Pause a goal")
    public ResponseEntity<ApiResponse<GoalResponse>> pauseGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId) {
        return ResponseEntity.ok(ApiResponse.success(goalService.pauseGoal(goalId)));
    }

    @PostMapping("/{goalId}/resume")
    @Operation(summary = "Resume a paused goal")
    public ResponseEntity<ApiResponse<GoalResponse>> resumeGoal(
            @PathVariable UUID organizationId,
            @PathVariable UUID goalId) {
        return ResponseEntity.ok(ApiResponse.success(goalService.resumeGoal(goalId)));
    }
}
