package com.growlyt.module.content.controller;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.service.KeywordClusterService;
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
@RequestMapping("/api/v1/organizations/{organizationId}/clusters")
@RequiredArgsConstructor
@Tag(name = "Keyword Clusters", description = "Topic cluster management APIs")
public class KeywordClusterController {

    private final KeywordClusterService clusterService;

    @GetMapping
    @Operation(summary = "Get all keyword clusters for an organization")
    public ResponseEntity<Page<KeywordClusterResponse>> getClusters(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(clusterService.getClusters(organizationId, pageable));
    }

    @GetMapping("/{clusterId}")
    @Operation(summary = "Get a specific cluster with keywords")
    public ResponseEntity<KeywordClusterResponse> getCluster(@PathVariable UUID clusterId) {
        return ResponseEntity.ok(clusterService.getCluster(clusterId));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top clusters by volume")
    public ResponseEntity<List<KeywordClusterResponse>> getTopClusters(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(clusterService.getTopClusters(organizationId, limit));
    }

    @PostMapping
    @Operation(summary = "Create a new keyword cluster")
    public ResponseEntity<KeywordClusterResponse> createCluster(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateKeywordClusterRequest request) {
        return ResponseEntity.ok(clusterService.createCluster(organizationId, request));
    }

    @PutMapping("/{clusterId}")
    @Operation(summary = "Update a keyword cluster")
    public ResponseEntity<KeywordClusterResponse> updateCluster(
            @PathVariable UUID clusterId,
            @Valid @RequestBody CreateKeywordClusterRequest request) {
        return ResponseEntity.ok(clusterService.updateCluster(clusterId, request));
    }

    @DeleteMapping("/{clusterId}")
    @Operation(summary = "Delete a keyword cluster")
    public ResponseEntity<Void> deleteCluster(@PathVariable UUID clusterId) {
        clusterService.deleteCluster(clusterId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{clusterId}/keywords")
    @Operation(summary = "Add keywords to a cluster")
    public ResponseEntity<KeywordClusterResponse> addKeywords(
            @PathVariable UUID clusterId,
            @RequestBody List<UUID> keywordIds) {
        return ResponseEntity.ok(clusterService.addKeywordsToCluster(clusterId, keywordIds));
    }

    @DeleteMapping("/{clusterId}/keywords")
    @Operation(summary = "Remove keywords from a cluster")
    public ResponseEntity<KeywordClusterResponse> removeKeywords(
            @PathVariable UUID clusterId,
            @RequestBody List<UUID> keywordIds) {
        return ResponseEntity.ok(clusterService.removeKeywordsFromCluster(clusterId, keywordIds));
    }

    @PostMapping("/auto-cluster")
    @Operation(summary = "Automatically cluster unclustered keywords")
    public ResponseEntity<List<KeywordClusterResponse>> autoCluster(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(clusterService.autoClusterKeywords(organizationId));
    }
}
