package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.MediaAssetService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for media asset management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
@Tag(name = "Media Assets", description = "Media library and file upload APIs")
public class MediaAssetController {

    private final MediaAssetService mediaAssetService;

    /**
     * List all media assets.
     */
    @GetMapping
    @Operation(summary = "List media assets", description = "Get all media assets for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<MediaAssetResponse>>> listAssets(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) String folder,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MediaAssetResponse> assets = mediaAssetService.listAssets(
                principal.getOrganizationId(), fileType, folder, search, pageable);

        PagedResponse<MediaAssetResponse> response = PagedResponse.from(assets);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List assets for a specific website.
     */
    @GetMapping("/website/{websiteId}")
    @Operation(summary = "List website media", description = "Get media assets for a specific website")
    public ResponseEntity<ApiResponse<PagedResponse<MediaAssetResponse>>> listWebsiteAssets(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MediaAssetResponse> assets = mediaAssetService.listWebsiteAssets(
                websiteId, principal.getOrganizationId(), pageable);

        PagedResponse<MediaAssetResponse> response = PagedResponse.from(assets);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get asset by ID.
     */
    @GetMapping("/{assetId}")
    @Operation(summary = "Get media asset", description = "Get media asset details by ID")
    public ResponseEntity<ApiResponse<MediaAssetResponse>> getAsset(
            @PathVariable UUID assetId,
            @AuthenticationPrincipal UserPrincipal principal) {

        MediaAssetResponse asset = mediaAssetService.getAsset(assetId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(asset));
    }

    /**
     * Upload a media asset.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload media", description = "Upload a new media file")
    public ResponseEntity<ApiResponse<MediaAssetResponse>> uploadAsset(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "websiteId", required = false) UUID websiteId,
            @RequestParam(value = "folder", required = false) String folder,
            @RequestParam(value = "altText", required = false) String altText,
            @AuthenticationPrincipal UserPrincipal principal) throws IOException {

        MediaAssetResponse asset = mediaAssetService.uploadAsset(
                file, websiteId, folder, altText, principal.getOrganizationId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(asset, "File uploaded successfully"));
    }

    /**
     * Update asset metadata.
     */
    @PutMapping("/{assetId}")
    @Operation(summary = "Update media asset", description = "Update media asset metadata")
    public ResponseEntity<ApiResponse<MediaAssetResponse>> updateAsset(
            @PathVariable UUID assetId,
            @Valid @RequestBody UpdateMediaAssetRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        MediaAssetResponse asset = mediaAssetService.updateAsset(
                assetId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(asset, "Asset updated successfully"));
    }

    /**
     * Delete an asset.
     */
    @DeleteMapping("/{assetId}")
    @Operation(summary = "Delete media asset", description = "Delete a media file")
    public ResponseEntity<ApiResponse<Void>> deleteAsset(
            @PathVariable UUID assetId,
            @AuthenticationPrincipal UserPrincipal principal) {

        mediaAssetService.deleteAsset(assetId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Asset deleted successfully"));
    }

    /**
     * Get storage statistics.
     */
    @GetMapping("/stats")
    @Operation(summary = "Get storage stats", description = "Get storage usage statistics")
    public ResponseEntity<ApiResponse<MediaAssetService.StorageStatsResponse>> getStorageStats(
            @AuthenticationPrincipal UserPrincipal principal) {

        MediaAssetService.StorageStatsResponse stats = mediaAssetService.getStorageStats(
                principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * Get all folders.
     */
    @GetMapping("/folders")
    @Operation(summary = "List folders", description = "Get all media folders")
    public ResponseEntity<ApiResponse<List<String>>> getFolders(
            @AuthenticationPrincipal UserPrincipal principal) {

        List<String> folders = mediaAssetService.getFolders(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(folders));
    }

    /**
     * Get all tags.
     */
    @GetMapping("/tags")
    @Operation(summary = "List tags", description = "Get all media tags")
    public ResponseEntity<ApiResponse<List<String>>> getTags(
            @AuthenticationPrincipal UserPrincipal principal) {

        List<String> tags = mediaAssetService.getTags(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(tags));
    }
}
