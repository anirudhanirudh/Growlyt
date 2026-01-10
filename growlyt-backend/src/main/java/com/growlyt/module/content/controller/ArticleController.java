package com.growlyt.module.content.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.ContentStatus;
import com.growlyt.module.content.entity.ContentType;
import com.growlyt.module.content.service.ArticleService;
import com.growlyt.module.content.service.ContentGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/articles")
@RequiredArgsConstructor
@Tag(name = "Articles", description = "Article management APIs")
public class ArticleController {

    private final ArticleService articleService;
    private final ContentGenerationService generationService;

    @GetMapping
    @Operation(summary = "Get all articles for an organization")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getArticles(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) ContentStatus status,
            @RequestParam(required = false) ContentType contentType,
            @RequestParam(required = false) UUID clusterId,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticles(organizationId, status, contentType, clusterId, search, pageable)));
    }

    @GetMapping("/{articleId}")
    @Operation(summary = "Get a specific article")
    public ResponseEntity<ApiResponse<ArticleResponse>> getArticle(@PathVariable UUID articleId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticle(articleId)));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent articles")
    public ResponseEntity<ApiResponse<List<ArticleResponse>>> getRecentArticles(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getRecentArticles(organizationId, limit)));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get article statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getArticleStats(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticleStats(organizationId)));
    }

    @GetMapping("/top-performing")
    @Operation(summary = "Get top performing articles")
    public ResponseEntity<ApiResponse<List<ArticleResponse>>> getTopPerformingArticles(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getTopPerformingArticles(organizationId, limit)));
    }

    @GetMapping("/needing-refresh")
    @Operation(summary = "Get articles needing refresh")
    public ResponseEntity<ApiResponse<List<ArticleResponse>>> getArticlesNeedingRefresh(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticlesNeedingRefresh(organizationId, limit)));
    }

    @PostMapping
    @Operation(summary = "Create a new article")
    public ResponseEntity<ApiResponse<ArticleResponse>> createArticle(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateArticleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.createArticle(organizationId, request)));
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate an article from a content brief")
    public ResponseEntity<ApiResponse<GenerationStatusResponse>> generateArticle(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GenerateArticleRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(generationService.startGeneration(organizationId, request)));
    }

    @PostMapping("/generate-from-topic")
    @Operation(summary = "Generate an article from a topic using AI",
            description = "Generates a complete SEO-optimized article (3000+ words) from a topic. " +
                    "AI fills all fields: title, excerpt, content, focus keyphrase, meta title, meta description, " +
                    "and generates image prompts for each section.")
    public ResponseEntity<ApiResponse<GenerationStatusResponse>> generateFromTopic(
            @PathVariable UUID organizationId,
            @Valid @RequestBody TopicGenerateArticleRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(generationService.startTopicGeneration(organizationId, request)));
    }

    @GetMapping("/generate/{taskId}/status")
    @Operation(summary = "Get article generation status")
    public ResponseEntity<ApiResponse<GenerationStatusResponse>> getGenerationStatus(@PathVariable UUID taskId) {
        return ResponseEntity.ok(ApiResponse.success(generationService.getGenerationStatus(taskId)));
    }

    @DeleteMapping("/generate/{taskId}")
    @Operation(summary = "Cancel article generation")
    public ResponseEntity<ApiResponse<Void>> cancelGeneration(@PathVariable UUID taskId) {
        generationService.cancelGeneration(taskId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{articleId}")
    @Operation(summary = "Update an article")
    public ResponseEntity<ApiResponse<ArticleResponse>> updateArticle(
            @PathVariable UUID articleId,
            @Valid @RequestBody UpdateArticleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.updateArticle(articleId, request)));
    }

    @PostMapping("/{articleId}/publish")
    @Operation(summary = "Publish an article")
    public ResponseEntity<ApiResponse<ArticleResponse>> publishArticle(@PathVariable UUID articleId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.publishArticle(articleId)));
    }

    @PostMapping("/{articleId}/unpublish")
    @Operation(summary = "Unpublish an article")
    public ResponseEntity<ApiResponse<ArticleResponse>> unpublishArticle(@PathVariable UUID articleId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.unpublishArticle(articleId)));
    }

    @PostMapping("/{articleId}/schedule")
    @Operation(summary = "Schedule an article for publishing")
    public ResponseEntity<ApiResponse<ArticleResponse>> scheduleArticle(
            @PathVariable UUID articleId,
            @RequestParam Instant scheduledAt) {
        return ResponseEntity.ok(ApiResponse.success(articleService.scheduleArticle(articleId, scheduledAt)));
    }

    @DeleteMapping("/{articleId}")
    @Operation(summary = "Delete an article")
    public ResponseEntity<ApiResponse<Void>> deleteArticle(@PathVariable UUID articleId) {
        articleService.deleteArticle(articleId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/{articleId}/analyze-seo")
    @Operation(summary = "Run SEO analysis for an article")
    public ResponseEntity<ApiResponse<SEOAnalysisResponse>> analyzeSEO(@PathVariable UUID articleId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.analyzeSEO(articleId)));
    }

    @GetMapping("/{articleId}/versions")
    @Operation(summary = "Get article version history")
    public ResponseEntity<ApiResponse<List<ArticleVersionResponse>>> getVersions(@PathVariable UUID articleId) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticleVersions(articleId)));
    }

    @PostMapping("/{articleId}/versions/{versionNumber}/restore")
    @Operation(summary = "Restore a previous version")
    public ResponseEntity<ApiResponse<ArticleResponse>> restoreVersion(
            @PathVariable UUID articleId,
            @PathVariable Integer versionNumber) {
        return ResponseEntity.ok(ApiResponse.success(articleService.restoreVersion(articleId, versionNumber)));
    }
}
