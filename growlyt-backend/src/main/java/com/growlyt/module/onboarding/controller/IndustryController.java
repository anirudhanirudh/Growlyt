package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.dto.IndustryResponse;
import com.growlyt.module.onboarding.service.IndustryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for industry data during onboarding.
 */
@Slf4j
@RestController("onboardingIndustryController")
@RequestMapping("/api/v1/onboarding/industries")
@Tag(name = "Onboarding Industries", description = "Industry reference data APIs for onboarding")
public class IndustryController {

    private final IndustryService industryService;

    public IndustryController(@Qualifier("onboardingIndustryService") IndustryService industryService) {
        this.industryService = industryService;
    }

    /**
     * Get all industries with hierarchy.
     */
    @GetMapping
    @Operation(summary = "List industries", description = "Get all industries with their sub-industries")
    public ResponseEntity<ApiResponse<List<IndustryResponse>>> getAllIndustries() {
        List<IndustryResponse> industries = industryService.getAllIndustries();
        return ResponseEntity.ok(ApiResponse.success(industries));
    }

    /**
     * Get top-level industries only.
     */
    @GetMapping("/top-level")
    @Operation(summary = "List top-level industries", description = "Get only top-level industries")
    public ResponseEntity<ApiResponse<List<IndustryResponse>>> getTopLevelIndustries() {
        List<IndustryResponse> industries = industryService.getTopLevelIndustries();
        return ResponseEntity.ok(ApiResponse.success(industries));
    }

    /**
     * Get industry by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get industry", description = "Get industry by ID")
    public ResponseEntity<ApiResponse<IndustryResponse>> getIndustry(@PathVariable UUID id) {
        IndustryResponse industry = industryService.getIndustryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Industry not found"));
        return ResponseEntity.ok(ApiResponse.success(industry));
    }

    /**
     * Get sub-industries for a parent.
     */
    @GetMapping("/{id}/sub-industries")
    @Operation(summary = "List sub-industries", description = "Get sub-industries for a parent industry")
    public ResponseEntity<ApiResponse<List<IndustryResponse>>> getSubIndustries(@PathVariable UUID id) {
        List<IndustryResponse> industries = industryService.getSubIndustries(id);
        return ResponseEntity.ok(ApiResponse.success(industries));
    }

    /**
     * Search industries by name.
     */
    @GetMapping("/search")
    @Operation(summary = "Search industries", description = "Search industries by name")
    public ResponseEntity<ApiResponse<List<IndustryResponse>>> searchIndustries(
            @RequestParam(required = false, defaultValue = "") String query) {
        List<IndustryResponse> industries = industryService.searchIndustries(query);
        return ResponseEntity.ok(ApiResponse.success(industries));
    }
}
