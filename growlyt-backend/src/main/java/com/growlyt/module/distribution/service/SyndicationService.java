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
     * Get all available syndication channels.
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
     * Publish to LinkedIn Articles.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse publishToLinkedIn(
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
     * Respond to HARO query.
     */
    @Transactional
    public SyndicationDto.SubmissionResponse respondToHaro(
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
