package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.entity.PostingTimeInsight;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.entity.SocialPost;
import com.growlyt.module.distribution.repository.PostingTimeInsightRepository;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.distribution.repository.SocialPostRepository;
import com.growlyt.module.system.service.AuditService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Social Post Management (BE-191).
 * Handles post creation, scheduling, publishing queue, and retry logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SocialPostService {

    private final SocialPostRepository socialPostRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final PostingTimeInsightRepository postingTimeInsightRepository;
    private final SocialAccountService socialAccountService;
    private final DistributionProperties properties;
    private final AuditService auditService;

    private static final Map<String, Integer> PLATFORM_CHAR_LIMITS = Map.of(
            "twitter", 280,
            "linkedin", 3000,
            "facebook", 63206,
            "instagram", 2200
    );

    /**
     * Get posts with filtering and pagination.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.ListResponse getPosts(
            UUID organizationId,
            String platform,
            String status,
            Pageable pageable) {

        Specification<SocialPost> spec = buildPostSpecification(organizationId, platform, status);
        Page<SocialPost> page = socialPostRepository.findAll(spec, pageable);

        List<SocialPostDto.Response> items = page.getContent().stream()
                .map(post -> mapToResponse(post, organizationId))
                .toList();

        // Get summary counts
        long scheduled = socialPostRepository.findByOrganizationIdAndStatus(organizationId, "scheduled", Pageable.unpaged()).getTotalElements();
        long published = socialPostRepository.findByOrganizationIdAndStatus(organizationId, "published", Pageable.unpaged()).getTotalElements();
        long drafts = socialPostRepository.findByOrganizationIdAndStatus(organizationId, "draft", Pageable.unpaged()).getTotalElements();
        long failed = socialPostRepository.findByOrganizationIdAndStatus(organizationId, "failed", Pageable.unpaged()).getTotalElements();

        return SocialPostDto.ListResponse.builder()
                .items(items)
                .pagination(SocialPostDto.Pagination.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .total(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .summary(SocialPostDto.Summary.builder()
                        .scheduled((int) scheduled)
                        .published((int) published)
                        .drafts((int) drafts)
                        .failed((int) failed)
                        .build())
                .build();
    }

    /**
     * Get a specific post.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.Response getPost(UUID organizationId, UUID postId) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Social post not found"));
        return mapToResponse(post, organizationId);
    }

    /**
     * Create a new post.
     */
    @Transactional
    public SocialPostDto.Response createPost(UUID organizationId, SocialPostDto.CreateRequest request, UUID userId) {
        // Validate social account
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, request.getSocialAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (!account.getIsActive()) {
            throw new BusinessException("ACCOUNT_INACTIVE", "Social account is not active");
        }

        // Validate content
        validateContent(request.getContent(), account.getPlatform());

        // Determine status
        String status = "draft";
        if (Boolean.TRUE.equals(request.getPublishNow())) {
            status = "publishing";
        } else if (request.getScheduledAt() != null) {
            if (request.getScheduledAt().isBefore(Instant.now())) {
                throw new ValidationException("Scheduled time must be in the future");
            }
            status = "scheduled";
        }

        SocialPost post = SocialPost.builder()
                .organizationId(organizationId)
                .socialAccountId(request.getSocialAccountId())
                .platform(account.getPlatform())
                .postType(request.getPostType() != null ? request.getPostType() : "text")
                .content(request.getContent())
                .mediaUrls(request.getMediaUrls() != null ? request.getMediaUrls() : new ArrayList<>())
                .linkUrl(request.getLinkUrl())
                .hashtags(request.getHashtags() != null ? request.getHashtags() : new ArrayList<>())
                .mentions(request.getMentions() != null ? request.getMentions() : new ArrayList<>())
                .status(status)
                .scheduledAt(request.getScheduledAt())
                .sourceArticleId(request.getSourceArticleId())
                .isAiGenerated(false)
                .createdBy(userId)
                .build();

        // Generate link preview if link is provided
        if (request.getLinkUrl() != null && !request.getLinkUrl().isBlank()) {
            post.setLinkPreview(generateLinkPreviewMap(request.getLinkUrl()));
        }

        post = socialPostRepository.save(post);

        // If publish now, attempt to publish immediately
        if ("publishing".equals(status)) {
            publishPost(post);
        }

        auditService.log("SOCIAL_POST_CREATED", "social_posts", post.getId(),
                Map.of("platform", account.getPlatform(), "status", status));

        log.info("Created social post {} for org {}", post.getId(), organizationId);

        return mapToResponse(post, organizationId);
    }

    /**
     * Create posts for multiple accounts.
     */
    @Transactional
    public List<SocialPostDto.Response> createBulkPosts(
            UUID organizationId,
            SocialPostDto.BulkCreateRequest request,
            UUID userId) {

        List<SocialPostDto.Response> results = new ArrayList<>();

        for (UUID accountId : request.getSocialAccountIds()) {
            SocialPostDto.CreateRequest createRequest = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content(request.getContent())
                    .mediaUrls(request.getMediaUrls())
                    .linkUrl(request.getLinkUrl())
                    .hashtags(request.getHashtags())
                    .scheduledAt(request.getScheduledAt())
                    .publishNow(request.getPublishNow())
                    .sourceArticleId(request.getSourceArticleId())
                    .build();

            try {
                results.add(createPost(organizationId, createRequest, userId));
            } catch (Exception e) {
                log.error("Failed to create post for account {}: {}", accountId, e.getMessage());
            }
        }

        return results;
    }

    /**
     * Update a post.
     */
    @Transactional
    public SocialPostDto.Response updatePost(UUID organizationId, UUID postId, SocialPostDto.UpdateRequest request) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Social post not found"));

        if ("published".equals(post.getStatus())) {
            throw new BusinessException("POST_PUBLISHED", "Cannot update a published post");
        }

        if (request.getContent() != null) {
            validateContent(request.getContent(), post.getPlatform());
            post.setContent(request.getContent());
        }
        if (request.getMediaUrls() != null) {
            post.setMediaUrls(request.getMediaUrls());
        }
        if (request.getLinkUrl() != null) {
            post.setLinkUrl(request.getLinkUrl());
            post.setLinkPreview(generateLinkPreviewMap(request.getLinkUrl()));
        }
        if (request.getHashtags() != null) {
            post.setHashtags(request.getHashtags());
        }
        if (request.getMentions() != null) {
            post.setMentions(request.getMentions());
        }
        if (request.getScheduledAt() != null) {
            if (request.getScheduledAt().isBefore(Instant.now())) {
                throw new ValidationException("Scheduled time must be in the future");
            }
            post.setScheduledAt(request.getScheduledAt());
            post.setStatus("scheduled");
        }

        post = socialPostRepository.save(post);

        log.info("Updated social post {}", postId);
        return mapToResponse(post, organizationId);
    }

    /**
     * Delete a post.
     */
    @Transactional
    public void deletePost(UUID organizationId, UUID postId) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Social post not found"));

        if ("published".equals(post.getStatus())) {
            throw new BusinessException("POST_PUBLISHED", "Cannot delete a published post");
        }

        socialPostRepository.delete(post);
        log.info("Deleted social post {}", postId);
    }

    /**
     * Reschedule a post.
     */
    @Transactional
    public SocialPostDto.Response reschedulePost(UUID organizationId, UUID postId, Instant newTime) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Social post not found"));

        if ("published".equals(post.getStatus())) {
            throw new BusinessException("POST_PUBLISHED", "Cannot reschedule a published post");
        }

        if (newTime.isBefore(Instant.now())) {
            throw new ValidationException("Scheduled time must be in the future");
        }

        post.setScheduledAt(newTime);
        post.setStatus("scheduled");
        post = socialPostRepository.save(post);

        log.info("Rescheduled post {} to {}", postId, newTime);
        return mapToResponse(post, organizationId);
    }

    /**
     * Get calendar view of posts.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.CalendarResponse getCalendarView(UUID organizationId, YearMonth month) {
        Instant start = month.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = month.atEndOfMonth().atTime(23, 59, 59).toInstant(ZoneOffset.UTC);

        List<SocialPost> posts = socialPostRepository.findScheduledPostsInRange(organizationId, start, end);

        // Group by day
        Map<LocalDate, List<SocialPost>> postsByDay = posts.stream()
                .collect(Collectors.groupingBy(post ->
                        LocalDate.ofInstant(post.getScheduledAt(), ZoneOffset.UTC)));

        List<SocialPostDto.CalendarDay> days = new ArrayList<>();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            List<SocialPost> dayPosts = postsByDay.getOrDefault(date, List.of());

            days.add(SocialPostDto.CalendarDay.builder()
                    .date(date.toString())
                    .dayOfMonth(day)
                    .postCount(dayPosts.size())
                    .posts(dayPosts.stream().map(p -> mapToResponse(p, organizationId)).toList())
                    .build());
        }

        return SocialPostDto.CalendarResponse.builder()
                .month(month.toString())
                .days(days)
                .build();
    }

    /**
     * Get calendar view with date range and platform filter.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.CalendarResponse getCalendarView(UUID organizationId, LocalDate startDate, LocalDate endDate, String platform) {
        Instant start = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = endDate.atTime(23, 59, 59).toInstant(ZoneOffset.UTC);

        List<SocialPost> posts = socialPostRepository.findScheduledPostsInRange(organizationId, start, end);

        // Filter by platform if specified
        if (platform != null && !platform.isBlank()) {
            posts = posts.stream().filter(p -> platform.equalsIgnoreCase(p.getPlatform())).toList();
        }

        // Group by day
        Map<LocalDate, List<SocialPost>> postsByDay = posts.stream()
                .collect(Collectors.groupingBy(post ->
                        LocalDate.ofInstant(post.getScheduledAt(), ZoneOffset.UTC)));

        List<SocialPostDto.CalendarDay> days = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            List<SocialPost> dayPosts = postsByDay.getOrDefault(current, List.of());
            days.add(SocialPostDto.CalendarDay.builder()
                    .date(current.toString())
                    .dayOfMonth(current.getDayOfMonth())
                    .postCount(dayPosts.size())
                    .posts(dayPosts.stream()
                            .map(post -> mapToResponse(post, organizationId))
                            .toList())
                    .build());
            current = current.plusDays(1);
        }

        return SocialPostDto.CalendarResponse.builder()
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .days(days)
                .build();
    }

    /**
     * Get paginated posts as PageResponse.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.PageResponse getPosts(UUID organizationId, String status, String platform, PageRequest pageRequest) {
        SocialPostDto.ListResponse listResponse = getPosts(organizationId, status, platform, (Pageable) pageRequest);
        return SocialPostDto.PageResponse.builder()
                .items(listResponse.getItems())
                .pagination(listResponse.getPagination())
                .summary(listResponse.getSummary())
                .build();
    }

    /**
     * Publish a post immediately.
     */
    @Transactional
    public SocialPostDto.Response publishNow(UUID organizationId, UUID postId) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        if ("published".equals(post.getStatus())) {
            throw new BusinessException("Post is already published");
        }

        post.setStatus("publishing");
        post = socialPostRepository.save(post);
        publishPost(post);
        post = socialPostRepository.findById(postId).orElse(post);

        log.info("Published post {} immediately", postId);
        return mapToResponse(post, organizationId);
    }

    /**
     * Retry a failed post.
     */
    @Transactional
    public SocialPostDto.Response retryPost(UUID organizationId, UUID postId) {
        SocialPost post = socialPostRepository.findByOrganizationIdAndId(organizationId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        if (!"failed".equals(post.getStatus())) {
            throw new BusinessException("Only failed posts can be retried");
        }

        post.setStatus("publishing");
        post.setFailureReason(null);
        post = socialPostRepository.save(post);
        publishPost(post);
        post = socialPostRepository.findById(postId).orElse(post);

        log.info("Retried failed post {}", postId);
        return mapToResponse(post, organizationId);
    }

    /**
     * Preview post on a platform.
     */
    @Transactional(readOnly = true)
    public SocialPostDto.PreviewResponse previewPost(SocialPostDto.PreviewRequest request) {
        SocialAccount account = socialAccountRepository.findById(request.getSocialAccountId())
                .orElse(null);

        int charLimit = getCharacterLimit(account != null ? account.getPlatform() : "twitter");
        int charCount = request.getContent() != null ? request.getContent().length() : 0;
        List<String> errors = new ArrayList<>();
        if (charCount > charLimit) {
            errors.add("Content exceeds character limit of " + charLimit);
        }

        SocialPostDto.LinkPreviewResponse linkPreview = null;
        if (request.getLinkUrl() != null && !request.getLinkUrl().isBlank()) {
            linkPreview = generateLinkPreview(request.getLinkUrl());
        }

        return SocialPostDto.PreviewResponse.builder()
                .platform(account != null ? account.getPlatform() : "unknown")
                .platformIcon(account != null ? account.getPlatform().toLowerCase() : "unknown")
                .accountName(account != null ? account.getAccountName() : "Account")
                .accountHandle(account != null ? account.getAccountHandle() : "@unknown")
                .profileImageUrl(account != null ? account.getProfileImageUrl() : null)
                .previewHtml("<div class='preview'>" + (request.getContent() != null ? request.getContent() : "") + "</div>")
                .characterCount(charCount)
                .characterLimit(charLimit)
                .isValid(errors.isEmpty())
                .validationErrors(errors)
                .linkPreview(linkPreview)
                .build();
    }

    private int getCharacterLimit(String platform) {
        return switch (platform.toLowerCase()) {
            case "twitter" -> 280;
            case "linkedin" -> 3000;
            case "facebook" -> 63206;
            case "instagram" -> 2200;
            default -> 500;
        };
    }

    /**
     * Get upcoming posts.
     */
    @Transactional(readOnly = true)
    public List<SocialPostDto.Response> getUpcomingPosts(UUID organizationId, int limit) {
        return socialPostRepository.findUpcomingPosts(organizationId, PageRequest.of(0, limit))
                .stream()
                .map(post -> mapToResponse(post, organizationId))
                .toList();
    }

    /**
     * Get optimal time suggestions.
     */
    @Transactional(readOnly = true)
    public List<SocialPostDto.OptimalTimeSuggestion> getOptimalTimes(UUID organizationId, String platform) {
        List<SocialAccount> accounts;
        if (platform != null && !platform.isBlank()) {
            accounts = socialAccountRepository.findByOrganizationIdAndPlatformAndIsActiveTrue(organizationId, platform);
        } else {
            accounts = socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId);
        }

        if (accounts.isEmpty()) {
            return getDefaultOptimalTimes(platform);
        }

        List<UUID> accountIds = accounts.stream().map(SocialAccount::getId).toList();
        List<PostingTimeInsight> insights = postingTimeInsightRepository.findTopTimesByAccountIds(
                accountIds, PageRequest.of(0, 10));

        if (insights.isEmpty()) {
            return getDefaultOptimalTimes(platform);
        }

        return insights.stream()
                .map(insight -> {
                    SocialAccount account = accounts.stream()
                            .filter(a -> a.getId().equals(insight.getSocialAccountId()))
                            .findFirst()
                            .orElse(null);

                    return SocialPostDto.OptimalTimeSuggestion.builder()
                            .dayOfWeek(insight.getDayOfWeek())
                            .dayName(insight.getDayName())
                            .hourOfDay(insight.getHourOfDay())
                            .formattedTime(insight.getFormattedTime())
                            .engagementScore(insight.getEngagementScore().doubleValue())
                            .sampleSize(insight.getSampleSize())
                            .platform(account != null ? account.getPlatform() : platform)
                            .build();
                })
                .toList();
    }

    /**
     * Generate hashtag suggestions.
     */
    public List<SocialPostDto.HashtagSuggestion> suggestHashtags(String content, String platform) {
        // In production, this would use AI or an API to suggest relevant hashtags
        List<SocialPostDto.HashtagSuggestion> suggestions = new ArrayList<>();

        // Simple keyword extraction (placeholder logic)
        String[] words = content.toLowerCase().split("\\s+");
        Set<String> seen = new HashSet<>();

        for (String word : words) {
            if (word.length() > 4 && !seen.contains(word)) {
                suggestions.add(SocialPostDto.HashtagSuggestion.builder()
                        .hashtag("#" + word.replaceAll("[^a-z0-9]", ""))
                        .popularity((int) (Math.random() * 1000))
                        .category("general")
                        .build());
                seen.add(word);
            }
            if (suggestions.size() >= 10) break;
        }

        return suggestions;
    }

    /**
     * Generate link preview as DTO.
     */
    public SocialPostDto.LinkPreviewResponse generateLinkPreview(String url) {
        // In production, this would fetch actual metadata from the URL
        return SocialPostDto.LinkPreviewResponse.builder()
                .url(url)
                .title("Link Preview")
                .description("Preview description for the linked content")
                .image("https://via.placeholder.com/1200x630")
                .siteName(extractDomain(url))
                .build();
    }

    /**
     * Generate link preview as Map for entity storage.
     */
    private Map<String, String> generateLinkPreviewMap(String url) {
        SocialPostDto.LinkPreviewResponse preview = generateLinkPreview(url);
        Map<String, String> map = new HashMap<>();
        if (preview.getUrl() != null) map.put("url", preview.getUrl());
        if (preview.getTitle() != null) map.put("title", preview.getTitle());
        if (preview.getDescription() != null) map.put("description", preview.getDescription());
        if (preview.getImage() != null) map.put("image", preview.getImage());
        if (preview.getSiteName() != null) map.put("siteName", preview.getSiteName());
        return map;
    }

    /**
     * Scheduled task to process publishing queue.
     * Runs every minute.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processPublishingQueue() {
        List<SocialPost> dueForPublishing = socialPostRepository.findPostsDueForPublishing(Instant.now());

        for (SocialPost post : dueForPublishing) {
            try {
                post.setStatus("publishing");
                socialPostRepository.save(post);
                publishPost(post);
            } catch (Exception e) {
                log.error("Failed to publish post {}: {}", post.getId(), e.getMessage());
                handlePublishingFailure(post, e.getMessage());
            }
        }

        if (!dueForPublishing.isEmpty()) {
            log.info("Processed {} posts from publishing queue", dueForPublishing.size());
        }
    }

    /**
     * Scheduled task to retry failed posts.
     * Runs every 5 minutes.
     */
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void retryFailedPosts() {
        List<SocialPost> failedPosts = socialPostRepository.findPostsForRetry();

        for (SocialPost post : failedPosts) {
            try {
                log.info("Retrying post {} (attempt {})", post.getId(), post.getRetryCount() + 1);
                post.setStatus("publishing");
                post.setRetryCount(post.getRetryCount() + 1);
                socialPostRepository.save(post);
                publishPost(post);
            } catch (Exception e) {
                log.error("Retry failed for post {}: {}", post.getId(), e.getMessage());
                handlePublishingFailure(post, e.getMessage());
            }
        }
    }

    // ==================== Private Helper Methods ====================

    private void validateContent(String content, String platform) {
        if (content == null || content.isBlank()) {
            throw new ValidationException("Content is required");
        }

        int limit = PLATFORM_CHAR_LIMITS.getOrDefault(platform.toLowerCase(), Integer.MAX_VALUE);
        if (content.length() > limit) {
            throw new ValidationException(String.format(
                    "Content exceeds %s character limit of %d (current: %d)",
                    platform, limit, content.length()));
        }
    }

    private void publishPost(SocialPost post) {
        try {
            // Get access token
            String accessToken = socialAccountService.getAccessToken(post.getSocialAccountId());

            // In production, this would call the platform's API
            log.info("Publishing post {} to {}", post.getId(), post.getPlatform());

            // Simulate successful publishing
            post.setStatus("published");
            post.setPublishedAt(Instant.now());
            post.setPlatformPostId("platform_post_" + UUID.randomUUID().toString().substring(0, 8));
            post.setPlatformUrl(buildPlatformUrl(post));
            post.setFailureReason(null);
            socialPostRepository.save(post);

            log.info("Successfully published post {}", post.getId());
        } catch (Exception e) {
            handlePublishingFailure(post, e.getMessage());
            throw e;
        }
    }

    private void handlePublishingFailure(SocialPost post, String reason) {
        post.setFailureReason(reason);

        if (post.getRetryCount() >= properties.getScheduling().getMaxRetryAttempts()) {
            post.setStatus("failed");
            log.error("Post {} permanently failed after {} retries", post.getId(), post.getRetryCount());
        } else {
            post.setStatus("failed");
        }

        socialPostRepository.save(post);
    }

    private String buildPlatformUrl(SocialPost post) {
        return switch (post.getPlatform().toLowerCase()) {
            case "twitter" -> "https://twitter.com/i/status/" + post.getPlatformPostId();
            case "linkedin" -> "https://www.linkedin.com/posts/" + post.getPlatformPostId();
            case "facebook" -> "https://www.facebook.com/posts/" + post.getPlatformPostId();
            case "instagram" -> "https://www.instagram.com/p/" + post.getPlatformPostId();
            default -> null;
        };
    }

    private String extractDomain(String url) {
        try {
            java.net.URL parsed = new java.net.URL(url);
            return parsed.getHost().replace("www.", "");
        } catch (Exception e) {
            return url;
        }
    }

    private List<SocialPostDto.OptimalTimeSuggestion> getDefaultOptimalTimes(String platform) {
        // Default optimal times based on general social media best practices
        List<SocialPostDto.OptimalTimeSuggestion> defaults = new ArrayList<>();

        // Tuesday 10 AM
        defaults.add(SocialPostDto.OptimalTimeSuggestion.builder()
                .dayOfWeek(2).dayName("Tuesday").hourOfDay(10).formattedTime("10:00 AM")
                .engagementScore(85.0).sampleSize(0).platform(platform).build());
        // Wednesday 11 AM
        defaults.add(SocialPostDto.OptimalTimeSuggestion.builder()
                .dayOfWeek(3).dayName("Wednesday").hourOfDay(11).formattedTime("11:00 AM")
                .engagementScore(82.0).sampleSize(0).platform(platform).build());
        // Thursday 2 PM
        defaults.add(SocialPostDto.OptimalTimeSuggestion.builder()
                .dayOfWeek(4).dayName("Thursday").hourOfDay(14).formattedTime("2:00 PM")
                .engagementScore(80.0).sampleSize(0).platform(platform).build());

        return defaults;
    }

    private Specification<SocialPost> buildPostSpecification(UUID organizationId, String platform, String status) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("organizationId"), organizationId));

            if (platform != null && !platform.isBlank()) {
                predicates.add(cb.equal(root.get("platform"), platform.toLowerCase()));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status.toLowerCase()));
            }

            query.orderBy(cb.desc(root.get("createdAt")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private SocialPostDto.Response mapToResponse(SocialPost post, UUID organizationId) {
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, post.getSocialAccountId())
                .orElse(null);

        String platformIcon = switch (post.getPlatform().toLowerCase()) {
            case "twitter" -> "twitter";
            case "linkedin" -> "linkedin";
            case "facebook" -> "facebook";
            case "instagram" -> "instagram";
            default -> "share";
        };

        return SocialPostDto.Response.builder()
                .id(post.getId())
                .socialAccountId(post.getSocialAccountId())
                .platform(post.getPlatform())
                .platformIcon(platformIcon)
                .accountName(account != null ? account.getAccountName() : null)
                .accountHandle(account != null ? account.getAccountHandle() : null)
                .postType(post.getPostType())
                .content(post.getContent())
                .contentLength(post.getContentLength())
                .characterLimit(PLATFORM_CHAR_LIMITS.getOrDefault(post.getPlatform().toLowerCase(), 0))
                .mediaUrls(post.getMediaUrls())
                .linkUrl(post.getLinkUrl())
                .linkPreview(post.getLinkPreview())
                .hashtags(post.getHashtags())
                .mentions(post.getMentions())
                .status(post.getStatus())
                .scheduledAt(post.getScheduledAt())
                .publishedAt(post.getPublishedAt())
                .platformPostId(post.getPlatformPostId())
                .platformUrl(post.getPlatformUrl())
                .failureReason(post.getFailureReason())
                .retryCount(post.getRetryCount())
                .isAiGenerated(post.getIsAiGenerated())
                .sourceArticleId(post.getSourceArticleId())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

}
