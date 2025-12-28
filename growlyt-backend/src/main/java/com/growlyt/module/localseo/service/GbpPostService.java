package com.growlyt.module.localseo.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.localseo.dto.CreateGbpPostRequest;
import com.growlyt.module.localseo.dto.GbpPostResponse;
import com.growlyt.module.localseo.entity.GbpPost;
import com.growlyt.module.localseo.entity.GbpProfile;
import com.growlyt.module.localseo.repository.GbpPostRepository;
import com.growlyt.module.localseo.repository.GbpProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service for GBP Post operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GbpPostService {

    private final GbpPostRepository gbpPostRepository;
    private final GbpProfileRepository gbpProfileRepository;

    /**
     * Get paginated posts for a GBP profile.
     */
    @Transactional(readOnly = true)
    public Page<GbpPostResponse> getPosts(UUID organizationId, UUID profileId, Pageable pageable) {
        verifyProfileOwnership(organizationId, profileId);
        return gbpPostRepository.findByGbpProfileIdOrderByCreatedAtDesc(profileId, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Get a specific post.
     */
    @Transactional(readOnly = true)
    public GbpPostResponse getPost(UUID organizationId, UUID profileId, UUID postId) {
        verifyProfileOwnership(organizationId, profileId);
        GbpPost post = gbpPostRepository.findById(postId)
                .filter(p -> p.getGbpProfileId().equals(profileId))
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        return mapToResponse(post);
    }

    /**
     * Create a new post.
     */
    @Transactional
    public GbpPostResponse createPost(UUID organizationId, UUID profileId, CreateGbpPostRequest request, UUID userId) {
        verifyProfileOwnership(organizationId, profileId);

        String status = "draft";
        Instant publishedAt = null;

        if (Boolean.TRUE.equals(request.getPublishImmediately())) {
            status = "published";
            publishedAt = Instant.now();
        } else if (request.getScheduledAt() != null) {
            status = "scheduled";
        }

        GbpPost post = GbpPost.builder()
                .gbpProfileId(profileId)
                .postType(request.getPostType())
                .title(request.getTitle())
                .content(request.getContent())
                .ctaType(request.getCtaType())
                .ctaUrl(request.getCtaUrl())
                .mediaUrl(request.getMediaUrl())
                .mediaType(request.getMediaType())
                .eventStartDate(request.getEventStartDate())
                .eventEndDate(request.getEventEndDate())
                .offerCode(request.getOfferCode())
                .offerTerms(request.getOfferTerms())
                .status(status)
                .scheduledAt(request.getScheduledAt())
                .publishedAt(publishedAt)
                .expiresAt(request.getExpiresAt())
                .createdBy(userId)
                .build();

        post = gbpPostRepository.save(post);
        log.info("Created GBP post {} for profile {}", post.getId(), profileId);
        return mapToResponse(post);
    }

    /**
     * Update a post.
     */
    @Transactional
    public GbpPostResponse updatePost(UUID organizationId, UUID profileId, UUID postId, CreateGbpPostRequest request) {
        verifyProfileOwnership(organizationId, profileId);
        GbpPost post = gbpPostRepository.findById(postId)
                .filter(p -> p.getGbpProfileId().equals(profileId))
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        if ("published".equals(post.getStatus())) {
            throw new IllegalStateException("Cannot update a published post");
        }

        post.setPostType(request.getPostType());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCtaType(request.getCtaType());
        post.setCtaUrl(request.getCtaUrl());
        post.setMediaUrl(request.getMediaUrl());
        post.setMediaType(request.getMediaType());
        post.setEventStartDate(request.getEventStartDate());
        post.setEventEndDate(request.getEventEndDate());
        post.setOfferCode(request.getOfferCode());
        post.setOfferTerms(request.getOfferTerms());
        post.setScheduledAt(request.getScheduledAt());
        post.setExpiresAt(request.getExpiresAt());

        post = gbpPostRepository.save(post);
        log.info("Updated GBP post {}", postId);
        return mapToResponse(post);
    }

    /**
     * Publish a draft post.
     */
    @Transactional
    public GbpPostResponse publishPost(UUID organizationId, UUID profileId, UUID postId) {
        verifyProfileOwnership(organizationId, profileId);
        GbpPost post = gbpPostRepository.findById(postId)
                .filter(p -> p.getGbpProfileId().equals(profileId))
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        if (!"draft".equals(post.getStatus()) && !"scheduled".equals(post.getStatus())) {
            throw new IllegalStateException("Only draft or scheduled posts can be published");
        }

        // In production, this would call the Google Business Profile API
        post.setStatus("published");
        post.setPublishedAt(Instant.now());
        post = gbpPostRepository.save(post);

        log.info("Published GBP post {}", postId);
        return mapToResponse(post);
    }

    /**
     * Delete a post.
     */
    @Transactional
    public void deletePost(UUID organizationId, UUID profileId, UUID postId) {
        verifyProfileOwnership(organizationId, profileId);
        GbpPost post = gbpPostRepository.findById(postId)
                .filter(p -> p.getGbpProfileId().equals(profileId))
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        gbpPostRepository.delete(post);
        log.info("Deleted GBP post {}", postId);
    }

    /**
     * Get post stats for a profile.
     */
    @Transactional(readOnly = true)
    public PostStats getPostStats(UUID organizationId, UUID profileId) {
        verifyProfileOwnership(organizationId, profileId);
        long publishedCount = gbpPostRepository.countPublishedPosts(profileId);
        Long totalViews = gbpPostRepository.getTotalViews(profileId);
        Long totalClicks = gbpPostRepository.getTotalClicks(profileId);

        return PostStats.builder()
                .publishedPosts(publishedCount)
                .totalViews(totalViews != null ? totalViews : 0L)
                .totalClicks(totalClicks != null ? totalClicks : 0L)
                .build();
    }

    /**
     * Scheduled task to publish scheduled posts.
     */
    @Scheduled(fixedRate = 60000) // Every minute
    @Transactional
    public void processScheduledPosts() {
        List<GbpPost> duePosts = gbpPostRepository.findScheduledPostsDue(Instant.now());
        for (GbpPost post : duePosts) {
            try {
                // In production, this would call the Google Business Profile API
                post.setStatus("published");
                post.setPublishedAt(Instant.now());
                gbpPostRepository.save(post);
                log.info("Auto-published scheduled post {}", post.getId());
            } catch (Exception e) {
                post.setStatus("failed");
                post.setErrorMessage(e.getMessage());
                gbpPostRepository.save(post);
                log.error("Failed to publish scheduled post {}", post.getId(), e);
            }
        }
    }

    /**
     * Scheduled task to expire old posts.
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void processExpiredPosts() {
        List<GbpPost> expiredPosts = gbpPostRepository.findExpiredPosts(Instant.now());
        for (GbpPost post : expiredPosts) {
            post.setStatus("expired");
            gbpPostRepository.save(post);
            log.info("Expired post {}", post.getId());
        }
    }

    private void verifyProfileOwnership(UUID organizationId, UUID profileId) {
        gbpProfileRepository.findByOrganizationIdAndId(organizationId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("GBP Profile not found"));
    }

    private GbpPostResponse mapToResponse(GbpPost post) {
        return GbpPostResponse.builder()
                .id(post.getId())
                .gbpProfileId(post.getGbpProfileId())
                .googlePostId(post.getGooglePostId())
                .postType(post.getPostType())
                .title(post.getTitle())
                .content(post.getContent())
                .ctaType(post.getCtaType())
                .ctaUrl(post.getCtaUrl())
                .mediaUrl(post.getMediaUrl())
                .mediaType(post.getMediaType())
                .eventStartDate(post.getEventStartDate())
                .eventEndDate(post.getEventEndDate())
                .offerCode(post.getOfferCode())
                .offerTerms(post.getOfferTerms())
                .status(post.getStatus())
                .scheduledAt(post.getScheduledAt())
                .publishedAt(post.getPublishedAt())
                .expiresAt(post.getExpiresAt())
                .views(post.getViews())
                .clicks(post.getClicks())
                .errorMessage(post.getErrorMessage())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PostStats {
        private Long publishedPosts;
        private Long totalViews;
        private Long totalClicks;
    }
}
