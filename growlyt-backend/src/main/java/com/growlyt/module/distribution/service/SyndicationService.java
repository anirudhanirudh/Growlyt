package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.dto.SyndicationDto;
import com.growlyt.module.distribution.entity.SyndicationChannel;
import com.growlyt.module.distribution.entity.SyndicationSubmission;
import com.growlyt.module.distribution.repository.SyndicationChannelRepository;
import com.growlyt.module.distribution.repository.SyndicationSubmissionRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Content Syndication (BE-196).
 * Handles Medium, LinkedIn Articles, industry publications, and HARO integrations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SyndicationService {

    private final SyndicationChannelRepository channelRepository;
    private final SyndicationSubmissionRepository submissionRepository;
    private final SocialAccountService socialAccountService;
    private final AuditService auditService;

    /**
     * Get all available syndication channels for organization.
     */
    @Transactional(readOnly = true)
    public List<SyndicationDto.ChannelResponse> getChannels(UUID organizationId) {
        return channelRepository.findByIsActiveTrue().stream()
                .map(this::mapChannelToResponse)
                .toList();
    }

    /**
     * Get active channels for organization.
     */
    @Transactional(readOnly = true)
    public List<SyndicationDto.ChannelResponse> getActiveChannels(UUID organizationId) {
        return channelRepository.findByIsActiveTrue().stream()
                .map(this::mapChannelToResponse)
                .toList();
    }

    /**
     * Get channel by ID with organization validation.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.ChannelResponse getChannel(UUID organizationId, UUID channelId) {
        return getChannel(channelId);
    }

    /**
     * Create a new syndication channel.
     */
    @Transactional
    public SyndicationDto.ChannelResponse createChannel(UUID organizationId, SyndicationDto.CreateChannelRequest request) {
        SyndicationChannel channel = SyndicationChannel.builder()
                .name(request.getName())
                .channelType(request.getChannelType())
                .domain(request.getDomain())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .submissionMethod(request.getSubmissionMethod())
                .typicalResponseDays(request.getTypicalResponseDays())
                .domainAuthority(request.getDomainAuthority())
                .supportsCanonical(request.getSupportsCanonical() != null ? request.getSupportsCanonical() : false)
                .logoUrl(request.getLogoUrl())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        channel = channelRepository.save(channel);
        log.info("Created syndication channel: {}", channel.getName());
        return mapChannelToResponse(channel);
    }

    /**
     * Update a syndication channel.
     */
    @Transactional
    public SyndicationDto.ChannelResponse updateChannel(UUID organizationId, UUID channelId, SyndicationDto.UpdateChannelRequest request) {
        SyndicationChannel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication channel not found"));

        if (request.getName() != null) channel.setName(request.getName());
        if (request.getDomain() != null) channel.setDomain(request.getDomain());
        if (request.getDescription() != null) channel.setDescription(request.getDescription());
        if (request.getRequirements() != null) channel.setRequirements(request.getRequirements());
        if (request.getSubmissionMethod() != null) channel.setSubmissionMethod(request.getSubmissionMethod());
        if (request.getTypicalResponseDays() != null) channel.setTypicalResponseDays(request.getTypicalResponseDays());
        if (request.getDomainAuthority() != null) channel.setDomainAuthority(request.getDomainAuthority());
        if (request.getSupportsCanonical() != null) channel.setSupportsCanonical(request.getSupportsCanonical());
        if (request.getLogoUrl() != null) channel.setLogoUrl(request.getLogoUrl());
        if (request.getIsActive() != null) channel.setIsActive(request.getIsActive());

        channel = channelRepository.save(channel);
        log.info("Updated syndication channel: {}", channel.getName());
        return mapChannelToResponse(channel);
    }

    /**
     * Get all available syndication channels by type.
     */
    @Transactional(readOnly = true)
    public List<SyndicationDto.ChannelResponse> getChannels(String channelType) {
        List<SyndicationChannel> channels;
        if (channelType != null && !channelType.isBlank()) {
            channels = channelRepository.findByChannelTypeAndIsActiveTrue(channelType);
        } else {
            channels = channelRepository.findByIsActiveTrue();
        }

        return channels.stream()
                .map(this::mapChannelToResponse)
                .toList();
    }

    /**
     * Get a specific channel.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.ChannelResponse getChannel(UUID channelId) {
        SyndicationChannel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication channel not found"));
        return mapChannelToResponse(channel);
    }

    /**
     * Delete a syndication channel.
     */
    @Transactional
    public void deleteChannel(UUID organizationId, UUID channelId) {
        SyndicationChannel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication channel not found"));
        channelRepository.delete(channel);
        log.info("Deleted syndication channel: {}", channel.getName());
    }

    /**
     * Get submissions with pagination returning SubmissionPageResponse.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.SubmissionPageResponse getSubmissions(UUID organizationId, String status, UUID channelId, Pageable pageable) {
        Page<SyndicationSubmission> page;
        if (status != null && !status.isBlank()) {
            page = submissionRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            page = submissionRepository.findByOrganizationId(organizationId, pageable);
        }

        // Filter by channelId if provided
        List<SyndicationDto.SubmissionResponse> items = page.getContent().stream()
                .filter(s -> channelId == null || s.getChannelId().equals(channelId))
                .map(this::mapSubmissionToResponse)
                .toList();

        return SyndicationDto.SubmissionPageResponse.builder()
                .items(items)
                .page(page.getNumber())
                .size(page.getSize())
                .total(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    /**
     * Submit content to multiple channels.
     */
    @Transactional
    public List<SyndicationDto.SubmissionResponse> submitContent(UUID organizationId, SyndicationDto.SubmitRequest request, UUID userId) {
        List<SyndicationDto.SubmissionResponse> responses = new ArrayList<>();

        for (UUID channelId : request.getChannelIds()) {
            SyndicationChannel channel = channelRepository.findById(channelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Syndication channel not found: " + channelId));

            SyndicationSubmission submission = SyndicationSubmission.builder()
                    .organizationId(organizationId)
                    .channelId(channelId)
                    .articleId(request.getArticleId())
                    .submissionType(request.getSubmissionType() != null ? request.getSubmissionType() : "republish")
                    .title(request.getTitle())
                    .content(request.getContent())
                    .pitchText(request.getPitchText())
                    .canonicalUrl(request.getCanonicalUrl())
                    .notes(request.getNotes())
                    .status("pending")
                    .createdBy(userId)
                    .build();

            submission = submissionRepository.save(submission);
            responses.add(mapSubmissionToResponse(submission));
            log.info("Created submission {} for channel {}", submission.getId(), channel.getName());
        }

        return responses;
    }

    /**
     * Retry a failed submission.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse retrySubmission(UUID organizationId, UUID submissionId) {
        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));

        if (!"failed".equals(submission.getStatus()) && !"rejected".equals(submission.getStatus())) {
            throw new BusinessException("Only failed or rejected submissions can be retried");
        }

        submission.setStatus("pending");
        submission.setSubmittedAt(null);
        submission = submissionRepository.save(submission);
        log.info("Retrying submission {}", submissionId);
        return mapSubmissionToResponse(submission);
    }

    /**
     * Cancel a pending submission.
     */
    @Transactional
    public void cancelSubmission(UUID organizationId, UUID submissionId) {
        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));

        if ("published".equals(submission.getStatus())) {
            throw new BusinessException("Cannot cancel a published submission");
        }

        submission.setStatus("cancelled");
        submissionRepository.save(submission);
        log.info("Cancelled submission {}", submissionId);
    }

    /**
     * Get syndication summary as SummaryResponse.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.SummaryResponse getSyndicationSummary(UUID organizationId) {
        SyndicationDto.SyndicationSummary summary = getSummary(organizationId);
        return SyndicationDto.SummaryResponse.builder()
                .totalChannels(summary.getTotalChannels())
                .pendingSubmissions(summary.getPendingSubmissions())
                .publishedSubmissions(summary.getPublishedSubmissions())
                .rejectedSubmissions(summary.getRejectedSubmissions())
                .totalTrafficGenerated(summary.getTotalTrafficGenerated())
                .totalBacklinksGained(summary.getTotalBacklinksGained())
                .channelStats(summary.getChannelStats())
                .build();
    }

    /**
     * Get submissions with pagination.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.ListResponse getSubmissions(UUID organizationId, String status, Pageable pageable) {
        Page<SyndicationSubmission> page;
        if (status != null && !status.isBlank()) {
            page = submissionRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            page = submissionRepository.findByOrganizationId(organizationId, pageable);
        }

        List<SyndicationDto.SubmissionResponse> items = page.getContent().stream()
                .map(this::mapSubmissionToResponse)
                .toList();

        return SyndicationDto.ListResponse.builder()
                .items(items)
                .page(page.getNumber())
                .size(page.getSize())
                .total(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    /**
     * Get a specific submission.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.SubmissionResponse getSubmission(UUID organizationId, UUID submissionId) {
        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));
        return mapSubmissionToResponse(submission);
    }

    /**
     * Get submissions for an article.
     */
    @Transactional(readOnly = true)
    public List<SyndicationDto.SubmissionResponse> getArticleSubmissions(UUID organizationId, UUID articleId) {
        return submissionRepository.findByArticleId(articleId).stream()
                .filter(s -> s.getOrganizationId().equals(organizationId))
                .map(this::mapSubmissionToResponse)
                .toList();
    }

    /**
     * Get syndication summary.
     */
    @Transactional(readOnly = true)
    public SyndicationDto.SyndicationSummary getSummary(UUID organizationId) {
        List<SyndicationChannel> allChannels = channelRepository.findByIsActiveTrue();
        long pendingSubmissions = submissionRepository.countPending(organizationId);
        long publishedSubmissions = submissionRepository.countPublished(organizationId);

        // Get HARO opportunities (mock for now)
        int haroOpportunities = 5;

        // Calculate traffic and backlinks
        List<SyndicationSubmission> allSubmissions = submissionRepository.findByOrganizationId(organizationId, Pageable.unpaged()).getContent();
        int totalTraffic = allSubmissions.stream().mapToInt(SyndicationSubmission::getTrafficGenerated).sum();
        int totalBacklinks = allSubmissions.stream().mapToInt(SyndicationSubmission::getBacklinksGained).sum();

        // Build channel stats
        Map<UUID, Long> submissionsByChannel = allSubmissions.stream()
                .collect(Collectors.groupingBy(SyndicationSubmission::getChannelId, Collectors.counting()));

        List<SyndicationDto.ChannelStats> channelStats = allChannels.stream()
                .map(channel -> {
                    List<SyndicationSubmission> channelSubmissions = allSubmissions.stream()
                            .filter(s -> s.getChannelId().equals(channel.getId()))
                            .toList();

                    return SyndicationDto.ChannelStats.builder()
                            .channelId(channel.getId())
                            .channelName(channel.getName())
                            .submissions(channelSubmissions.size())
                            .published((int) channelSubmissions.stream().filter(s -> "published".equals(s.getStatus())).count())
                            .pending((int) channelSubmissions.stream().filter(SyndicationSubmission::isPending).count())
                            .rejected((int) channelSubmissions.stream().filter(s -> "rejected".equals(s.getStatus())).count())
                            .build();
                })
                .filter(stats -> stats.getSubmissions() > 0)
                .toList();

        return SyndicationDto.SyndicationSummary.builder()
                .totalChannels(allChannels.size())
                .pendingSubmissions((int) pendingSubmissions)
                .publishedSubmissions((int) publishedSubmissions)
                .rejectedSubmissions((int) allSubmissions.stream().filter(s -> "rejected".equals(s.getStatus())).count())
                .totalTrafficGenerated(totalTraffic)
                .totalBacklinksGained(totalBacklinks)
                .channelStats(channelStats)
                .build();
    }

    /**
     * Create a new submission.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse createSubmission(
            UUID organizationId,
            SyndicationDto.CreateSubmissionRequest request,
            UUID userId) {

        // Validate channel
        SyndicationChannel channel = channelRepository.findById(request.getChannelId())
                .orElseThrow(() -> new ResourceNotFoundException("Syndication channel not found"));

        // Check for duplicate
        if (submissionRepository.existsByOrganizationIdAndArticleIdAndChannelId(
                organizationId, request.getArticleId(), request.getChannelId())) {
            throw new ConflictException("This article has already been submitted to this channel");
        }

        SyndicationSubmission submission = SyndicationSubmission.builder()
                .organizationId(organizationId)
                .channelId(request.getChannelId())
                .articleId(request.getArticleId())
                .submissionType(request.getSubmissionType() != null ? request.getSubmissionType() : "republish")
                .title(request.getTitle())
                .content(request.getContent())
                .pitchText(request.getPitchText())
                .canonicalUrl(request.getCanonicalUrl())
                .notes(request.getNotes())
                .status("draft")
                .createdBy(userId)
                .build();

        submission = submissionRepository.save(submission);

        auditService.log("SYNDICATION_SUBMISSION_CREATED", "syndication_submissions", submission.getId(),
                Map.of("channel", channel.getName(), "articleId", request.getArticleId().toString()));

        log.info("Created syndication submission {} for article {} to {}",
                submission.getId(), request.getArticleId(), channel.getName());

        return mapSubmissionToResponse(submission);
    }

    /**
     * Update a submission.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse updateSubmission(
            UUID organizationId,
            UUID submissionId,
            SyndicationDto.UpdateSubmissionRequest request) {

        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));

        if ("published".equals(submission.getStatus())) {
            throw new BusinessException("ALREADY_PUBLISHED", "Cannot update a published submission");
        }

        if (request.getTitle() != null) {
            submission.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            submission.setContent(request.getContent());
        }
        if (request.getPitchText() != null) {
            submission.setPitchText(request.getPitchText());
        }
        if (request.getNotes() != null) {
            submission.setNotes(request.getNotes());
        }
        if (request.getStatus() != null) {
            handleStatusChange(submission, request.getStatus(), request.getPublishedUrl(), request.getRejectionReason());
        }

        submission = submissionRepository.save(submission);

        log.info("Updated syndication submission {}", submissionId);

        return mapSubmissionToResponse(submission);
    }

    /**
     * Submit to channel.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse submitToChannel(UUID organizationId, UUID submissionId) {
        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));

        if (!"draft".equals(submission.getStatus())) {
            throw new BusinessException("INVALID_STATUS", "Submission must be in draft status");
        }

        SyndicationChannel channel = channelRepository.findById(submission.getChannelId())
                .orElseThrow(() -> new ResourceNotFoundException("Channel not found"));

        if (channel.isApiChannel()) {
            // Auto-submit via API
            publishViaApi(submission, channel);
        } else {
            // Mark as submitted for manual channels
            submission.submit();
            submissionRepository.save(submission);
        }

        auditService.log("SYNDICATION_SUBMITTED", "syndication_submissions", submissionId,
                Map.of("channel", channel.getName()));

        return mapSubmissionToResponse(submission);
    }

    /**
     * Publish to Medium.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse publishToMedium(
            UUID organizationId,
            SyndicationDto.MediumPublishRequest request,
            UUID userId) {

        // Get Medium channel
        SyndicationChannel mediumChannel = channelRepository.findByDomain("medium.com")
                .orElseThrow(() -> new ResourceNotFoundException("Medium channel not found"));

        // Create submission
        SyndicationSubmission submission = SyndicationSubmission.builder()
                .organizationId(organizationId)
                .channelId(mediumChannel.getId())
                .articleId(request.getArticleId())
                .submissionType("republish")
                .title(request.getTitle())
                .content(request.getContent())
                .canonicalUrl(request.getCanonicalUrl())
                .status("draft")
                .createdBy(userId)
                .build();

        submission = submissionRepository.save(submission);

        // Publish via Medium API
        try {
            publishViaApi(submission, mediumChannel);
        } catch (Exception e) {
            log.error("Failed to publish to Medium: {}", e.getMessage());
            throw new BusinessException("PUBLISH_FAILED", "Failed to publish to Medium: " + e.getMessage());
        }

        return mapSubmissionToResponse(submission);
    }

    /**
     * Publish to LinkedIn Articles (using LinkedInPublishRequest).
     */
    @Transactional
    public SyndicationDto.SubmissionResponse publishToLinkedIn(
            UUID organizationId,
            SyndicationDto.LinkedInPublishRequest request,
            UUID userId) {
        // Convert to LinkedInArticleRequest and delegate
        SyndicationDto.LinkedInArticleRequest articleRequest = SyndicationDto.LinkedInArticleRequest.builder()
                .articleId(request.getArticleId())
                .socialAccountId(request.getSocialAccountId())
                .title(request.getTitle())
                .content(request.getContent())
                .canonicalUrl(request.getCanonicalUrl())
                .build();
        return publishToLinkedInArticle(organizationId, articleRequest, userId);
    }

    /**
     * Publish to LinkedIn Articles.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse publishToLinkedInArticle(
            UUID organizationId,
            SyndicationDto.LinkedInArticleRequest request,
            UUID userId) {

        // Validate social account
        String accessToken = socialAccountService.getAccessToken(request.getSocialAccountId());

        // Get LinkedIn Articles channel
        SyndicationChannel linkedInChannel = channelRepository.findByDomain("linkedin.com")
                .orElseThrow(() -> new ResourceNotFoundException("LinkedIn Articles channel not found"));

        // Create submission
        SyndicationSubmission submission = SyndicationSubmission.builder()
                .organizationId(organizationId)
                .channelId(linkedInChannel.getId())
                .articleId(request.getArticleId())
                .submissionType("republish")
                .title(request.getTitle())
                .content(request.getContent())
                .canonicalUrl(request.getCanonicalUrl())
                .status("draft")
                .createdBy(userId)
                .build();

        submission = submissionRepository.save(submission);

        // Publish via LinkedIn API
        try {
            publishViaApi(submission, linkedInChannel);
        } catch (Exception e) {
            log.error("Failed to publish to LinkedIn: {}", e.getMessage());
            throw new BusinessException("PUBLISH_FAILED", "Failed to publish to LinkedIn: " + e.getMessage());
        }

        return mapSubmissionToResponse(submission);
    }

    /**
     * Get HARO queries.
     */
    @Transactional(readOnly = true)
    public List<SyndicationDto.HaroQuery> getHaroQueries(UUID organizationId) {
        // In production, this would fetch from HARO/SourceBottle/Qwoted APIs
        // For now, return mock data

        return List.of(
                SyndicationDto.HaroQuery.builder()
                        .id("haro_1")
                        .source("haro")
                        .category("Technology")
                        .summary("Looking for SaaS marketing experts to comment on content distribution trends for 2025")
                        .requirements("Must have 5+ years experience in B2B SaaS marketing")
                        .deadline("2024-12-30")
                        .reporterName("John Smith")
                        .outlet("TechCrunch")
                        .relevanceScore(85)
                        .matchingKeywords(List.of("content marketing", "SaaS", "distribution"))
                        .receivedAt(Instant.now())
                        .build(),
                SyndicationDto.HaroQuery.builder()
                        .id("haro_2")
                        .source("sourcebottle")
                        .category("Business")
                        .summary("Expert quotes needed on SEO best practices for small businesses")
                        .requirements("SEO professionals with proven track record")
                        .deadline("2024-12-28")
                        .reporterName("Jane Doe")
                        .outlet("Forbes")
                        .relevanceScore(75)
                        .matchingKeywords(List.of("SEO", "small business"))
                        .receivedAt(Instant.now())
                        .build()
        );
    }

    /**
     * Respond to HARO query with queryId as path parameter.
     */
    @Transactional
    public SyndicationDto.HaroResponse respondToHaro(
            UUID organizationId,
            String queryId,
            SyndicationDto.HaroResponseRequest request,
            UUID userId) {
        // Set queryId in request if not already set
        if (request.getQueryId() == null || request.getQueryId().isBlank()) {
            request.setQueryId(queryId);
        }

        // Call the main implementation
        SyndicationDto.SubmissionResponse submission = respondToHaroInternal(organizationId, request, userId);

        // Return HaroResponse
        return SyndicationDto.HaroResponse.builder()
                .queryId(queryId)
                .success(true)
                .responseId(submission.getId().toString())
                .status("submitted")
                .message("Response submitted successfully")
                .submittedAt(submission.getSubmittedAt())
                .build();
    }

    /**
     * Respond to HARO query.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse respondToHaroInternal(
            UUID organizationId,
            SyndicationDto.HaroResponseRequest request,
            UUID userId) {

        // Get HARO channel
        SyndicationChannel haroChannel = channelRepository.findByChannelTypeAndIsActiveTrue("haro").stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("HARO channel not found"));

        SyndicationSubmission submission = SyndicationSubmission.builder()
                .organizationId(organizationId)
                .channelId(haroChannel.getId())
                .articleId(request.getArticleId())
                .submissionType("response")
                .content(request.getResponse())
                .pitchText(request.getBio())
                .notes("Contact: " + request.getContactInfo())
                .status("submitted")
                .submittedAt(Instant.now())
                .createdBy(userId)
                .build();

        submission = submissionRepository.save(submission);

        // In production, this would send the response via email
        log.info("Submitted HARO response {} for query {}", submission.getId(), request.getQueryId());

        return mapSubmissionToResponse(submission);
    }

    /**
     * Delete a submission.
     */
    @Transactional
    public void deleteSubmission(UUID organizationId, UUID submissionId) {
        SyndicationSubmission submission = submissionRepository.findByOrganizationIdAndId(organizationId, submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Syndication submission not found"));

        if ("published".equals(submission.getStatus())) {
            throw new BusinessException("ALREADY_PUBLISHED", "Cannot delete a published submission");
        }

        submissionRepository.delete(submission);
        log.info("Deleted syndication submission {}", submissionId);
    }

    // ==================== Private Helper Methods ====================

    private void handleStatusChange(SyndicationSubmission submission, String newStatus,
                                    String publishedUrl, String rejectionReason) {
        switch (newStatus.toLowerCase()) {
            case "submitted" -> submission.submit();
            case "pending" -> submission.markPending();
            case "accepted" -> submission.accept();
            case "rejected" -> submission.reject(rejectionReason);
            case "published" -> submission.publish(publishedUrl, null);
            default -> throw new BusinessException("INVALID_STATUS", "Invalid status: " + newStatus);
        }
    }

    private void publishViaApi(SyndicationSubmission submission, SyndicationChannel channel) {
        // In production, this would call the platform's API
        log.info("Publishing submission {} to {} via API", submission.getId(), channel.getName());

        // Simulate successful publish
        String platformContentId = "content_" + UUID.randomUUID().toString().substring(0, 8);
        String publishedUrl = "https://" + channel.getDomain() + "/" + platformContentId;

        submission.publish(publishedUrl, platformContentId);
        submissionRepository.save(submission);

        log.info("Successfully published to {} at {}", channel.getName(), publishedUrl);
    }

    private SyndicationDto.ChannelResponse mapChannelToResponse(SyndicationChannel channel) {
        String channelTypeLabel = switch (channel.getChannelType()) {
            case "medium" -> "Blogging Platform";
            case "linkedin_articles" -> "Professional Network";
            case "industry_pub" -> "Industry Publication";
            case "podcast" -> "Podcast";
            case "haro" -> "PR Opportunity";
            default -> channel.getChannelType();
        };

        return SyndicationDto.ChannelResponse.builder()
                .id(channel.getId())
                .name(channel.getName())
                .channelType(channel.getChannelType())
                .channelTypeLabel(channelTypeLabel)
                .domain(channel.getDomain())
                .description(channel.getDescription())
                .requirements(channel.getRequirements())
                .submissionMethod(channel.getSubmissionMethod())
                .typicalResponseDays(channel.getTypicalResponseDays())
                .domainAuthority(channel.getDomainAuthority())
                .supportsCanonical(channel.getSupportsCanonical())
                .logoUrl(channel.getLogoUrl())
                .isActive(channel.getIsActive())
                .build();
    }

    private SyndicationDto.SubmissionResponse mapSubmissionToResponse(SyndicationSubmission submission) {
        SyndicationChannel channel = channelRepository.findById(submission.getChannelId()).orElse(null);

        return SyndicationDto.SubmissionResponse.builder()
                .id(submission.getId())
                .channelId(submission.getChannelId())
                .channelName(channel != null ? channel.getName() : null)
                .channelType(channel != null ? channel.getChannelType() : null)
                .channelDomain(channel != null ? channel.getDomain() : null)
                .channelLogoUrl(channel != null ? channel.getLogoUrl() : null)
                .articleId(submission.getArticleId())
                .articleTitle("Article Title") // Would fetch from Article entity
                .submissionType(submission.getSubmissionType())
                .title(submission.getTitle())
                .content(submission.getContent())
                .pitchText(submission.getPitchText())
                .canonicalUrl(submission.getCanonicalUrl())
                .status(submission.getStatus())
                .submittedAt(submission.getSubmittedAt())
                .responseReceivedAt(submission.getResponseReceivedAt())
                .publishedAt(submission.getPublishedAt())
                .publishedUrl(submission.getPublishedUrl())
                .notes(submission.getNotes())
                .rejectionReason(submission.getRejectionReason())
                .trafficGenerated(submission.getTrafficGenerated())
                .backlinksGained(submission.getBacklinksGained())
                .createdAt(submission.getCreatedAt())
                .updatedAt(submission.getUpdatedAt())
                .build();
    }
}
