package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.ContentRoiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * REST controller for content ROI tracking and attribution.
 * BE-181: Content ROI Attribution Engine
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/roi")
@RequiredArgsConstructor
@Tag(name = "Content ROI", description = "Content ROI tracking and attribution APIs")
public class ContentRoiController {

    private final ContentRoiService contentRoiService;

    /**
     * Get ROI dashboard.
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get ROI dashboard", description = "Get content ROI dashboard with summary stats")
    public ResponseEntity<ApiResponse<ContentRoiDashboardResponse>> getDashboard(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ContentRoiDashboardResponse dashboard = contentRoiService.getDashboard(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    /**
     * Get ROI for a specific article.
     */
    @GetMapping("/articles/{articleId}")
    @Operation(summary = "Get article ROI", description = "Get ROI details for a specific article")
    public ResponseEntity<ApiResponse<ContentRoiResponse>> getArticleRoi(
            @PathVariable UUID organizationId,
            @PathVariable UUID articleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ContentRoiResponse roi = contentRoiService.getArticleRoi(organizationId, articleId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(roi));
    }

    /**
     * Get attribution events for an article.
     */
    @GetMapping("/articles/{articleId}/events")
    @Operation(summary = "Get attribution events", description = "Get attribution events for an article")
    public ResponseEntity<ApiResponse<PagedResponse<AttributionEventResponse>>> getArticleEvents(
            @PathVariable UUID organizationId,
            @PathVariable UUID articleId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AttributionEventResponse> events = contentRoiService.getArticleEvents(
                organizationId, articleId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(events)));
    }

    /**
     * Force recalculation of ROI metrics.
     */
    @PostMapping("/recalculate")
    @Operation(summary = "Recalculate ROI", description = "Force recalculation of ROI for all articles")
    public ResponseEntity<ApiResponse<Map<String, Object>>> forceRecalculate(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> result = contentRoiService.forceRecalculate(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(result, "ROI recalculation initiated"));
    }
}
