package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.DeviceType;
import com.growlyt.module.seo.service.CoreWebVitalsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/seo/core-web-vitals")
@RequiredArgsConstructor
@Tag(name = "Core Web Vitals", description = "Core Web Vitals monitoring APIs")
public class CoreWebVitalsController {

    private final CoreWebVitalsService vitalsService;

    @PostMapping("/measure")
    @Operation(summary = "Measure Core Web Vitals for a website")
    public ResponseEntity<ApiResponse<CoreWebVitalsResponse>> measureVitals(
            @PathVariable UUID organizationId,
            @Valid @RequestBody MeasureVitalsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(vitalsService.measureVitals(organizationId, request)));
    }

    @GetMapping("/website/{websiteId}/latest")
    @Operation(summary = "Get latest vitals for a website")
    public ResponseEntity<ApiResponse<CoreWebVitalsResponse>> getLatestVitals(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) DeviceType deviceType) {
        CoreWebVitalsResponse response = vitalsService.getLatestVitals(websiteId, deviceType);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/website/{websiteId}/url")
    @Operation(summary = "Get vitals for a specific URL")
    public ResponseEntity<ApiResponse<CoreWebVitalsResponse>> getVitalsForUrl(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam String url,
            @RequestParam(required = false) DeviceType deviceType) {
        CoreWebVitalsResponse response = vitalsService.getVitalsForUrl(websiteId, url, deviceType);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/website/{websiteId}/history")
    @Operation(summary = "Get vitals history")
    public ResponseEntity<ApiResponse<List<CoreWebVitalsResponse>>> getHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(vitalsService.getVitalsHistory(websiteId, deviceType, days)));
    }

    @GetMapping("/website/{websiteId}/page-history")
    @Operation(summary = "Get page-specific vitals history")
    public ResponseEntity<ApiResponse<List<CoreWebVitalsResponse>>> getPageHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam String url,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(vitalsService.getPageVitalsHistory(websiteId, url, days)));
    }

    @GetMapping("/website/{websiteId}")
    @Operation(summary = "Get all vitals measurements")
    public ResponseEntity<ApiResponse<Page<CoreWebVitalsResponse>>> getAllVitals(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(vitalsService.getAllVitals(websiteId, pageable)));
    }

    @GetMapping("/website/{websiteId}/average")
    @Operation(summary = "Get average vitals for a period")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAverageVitals(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(vitalsService.getAverageVitals(websiteId, deviceType, days)));
    }

    @PostMapping("/website/{websiteId}/measure-all")
    @Operation(summary = "Measure vitals for all pages")
    public ResponseEntity<ApiResponse<Void>> measureAllPages(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        vitalsService.measureAllPages(organizationId, websiteId);
        return ResponseEntity.accepted().body(ApiResponse.ok());
    }
}
