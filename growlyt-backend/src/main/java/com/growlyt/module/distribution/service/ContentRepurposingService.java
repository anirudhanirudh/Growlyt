package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.dto.RepurposedContentDto;
import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.entity.RepurposedContent;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.entity.SocialPost;
import com.growlyt.module.distribution.repository.RepurposedContentRepository;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.distribution.repository.SocialPostRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Content Repurposing (BE-192).
 * AI-powered content generation for different platforms from blog posts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentRepurposingService {

    private final RepurposedContentRepository repurposedContentRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final SocialPostRepository socialPostRepository;
    private final DistributionProperties properties;
    private final AuditService auditService;

    private static final Map<String, RepurposedContentDto.ContentTypeInfo> CONTENT_TYPES = Map.of(
            "twitter_thread", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("twitter_thread").label("Twitter Thread").description("Multi-tweet thread")
                    .platform("twitter").characterLimit(280).supportsMedia(true).supportsThread(true).build(),
            "linkedin_post", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("linkedin_post").label("LinkedIn Post").description("Professional thought leadership post")
                    .platform("linkedin").characterLimit(3000).supportsMedia(true).supportsThread(false).build(),
            "instagram_caption", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("instagram_caption").label("Instagram Caption").description("Engaging visual caption")
                    .platform("instagram").characterLimit(2200).supportsMedia(true).supportsThread(false).build(),
            "quote_graphic", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("quote_graphic").label("Quote Graphic").description("Key quote for visual")
                    .platform(null).characterLimit(150).supportsMedia(true).supportsThread(false).build(),
            "newsletter_section", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("newsletter_section").label("Newsletter Section").description("Summary for newsletter")
                    .platform(null).characterLimit(500).supportsMedia(false).supportsThread(false).build(),
            "video_script", RepurposedContentDto.ContentTypeInfo.builder()
                    .type("video_script").label("Video Script").description("Short video script outline")
                    .platform(null).characterLimit(1000).supportsMedia(false).supportsThread(false).build()
    );

    /**
     * Get repurposed content suggestions.
     */
    @Transactional(readOnly = true)
    public List<RepurposedContentDto.Response> getSuggestions(
            UUID organizationId, String status, Pageable pageable) {
        Page<RepurposedContent> page;
        if (status != null && !status.isBlank()) {
            page = repurposedContentRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            page = repurposedContentRepository.findByOrganizationId(organizationId, pageable);
        }

        return page.getContent().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get suggestions for a specific article.
     */
    @Transactional(readOnly = true)
    public List<RepurposedContentDto.Response> getArticleSuggestions(UUID organizationId, UUID articleId) {
        return repurposedContentRepository.findBySourceArticleId(articleId).stream()
                .filter(rc -> rc.getOrganizationId().equals(organizationId))
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get a specific suggestion.
     */
    @Transactional(readOnly = true)
    public RepurposedContentDto.Response getSuggestion(UUID organizationId, UUID suggestionId) {
        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));
        return mapToResponse(content);
    }

    /**
     * Get suggestions summary.
     */
    @Transactional(readOnly = true)
    public RepurposedContentDto.SuggestionsSummary getSuggestionsSummary(UUID organizationId) {
        long pendingSuggestions = repurposedContentRepository.countPendingSuggestions(organizationId);

        // Get counts by content type
        Map<String, Integer> byContentType = new HashMap<>();
        List<Object[]> typeCounts = repurposedContentRepository.countByContentType(organizationId);
        for (Object[] row : typeCounts) {
            byContentType.put((String) row[0], ((Long) row[1]).intValue());
        }

        // Get recent articles with suggestions
        List<Object[]> articleSuggestions = repurposedContentRepository.countSuggestionsByArticle(organizationId);
        List<RepurposedContentDto.ArticleWithSuggestions> recentArticles = articleSuggestions.stream()
                .limit(5)
                .map(row -> {
                    UUID articleId = (UUID) row[0];
                    int count = ((Long) row[1]).intValue();

                    List<RepurposedContent> suggestions = repurposedContentRepository
                            .findByOrganizationIdAndSourceArticleIdAndStatus(organizationId, articleId, "suggested");

                    return RepurposedContentDto.ArticleWithSuggestions.builder()
                            .articleId(articleId)
                            .articleTitle("Article") // Would fetch from Article entity
                            .suggestionCount(count)
                            .suggestions(suggestions.stream().map(this::mapToResponse).toList())
                            .build();
                })
                .toList();

        return RepurposedContentDto.SuggestionsSummary.builder()
                .pendingSuggestions((int) pendingSuggestions)
                .approvedThisWeek(0) // Would calculate from data
                .publishedThisWeek(0) // Would calculate from data
                .byContentType(byContentType)
                .byPlatform(new HashMap<>())
                .recentArticles(recentArticles)
                .build();
    }

    /**
     * Generate repurposed content for an article.
     */
    @Transactional
    public List<RepurposedContentDto.Response> generateSuggestions(
            UUID organizationId,
            RepurposedContentDto.GenerateRequest request) {

        // In production, this would fetch the article and use AI to generate content
        log.info("Generating repurposed content for article {}", request.getArticleId());

        List<String> contentTypes = request.getContentTypes() != null && !request.getContentTypes().isEmpty()
                ? request.getContentTypes()
                : Arrays.asList(properties.getRepurposing().getContentTypes());

        List<RepurposedContent> generated = new ArrayList<>();

        for (String contentType : contentTypes) {
            RepurposedContentDto.ContentTypeInfo typeInfo = CONTENT_TYPES.get(contentType);
            if (typeInfo == null) continue;

            String platform = typeInfo.getPlatform();
            if (request.getPlatforms() != null && !request.getPlatforms().isEmpty() &&
                platform != null && !request.getPlatforms().contains(platform)) {
                continue;
            }

            RepurposedContent content = generateContentForType(
                    organizationId, request.getArticleId(), contentType, typeInfo);
            generated.add(repurposedContentRepository.save(content));
        }

        log.info("Generated {} repurposed content suggestions for article {}",
                generated.size(), request.getArticleId());

        return generated.stream().map(this::mapToResponse).toList();
    }

    /**
     * Approve and optionally schedule a suggestion.
     */
    @Transactional
    public RepurposedContentDto.Response approveSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.ApproveRequest request) {

        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        if (!"suggested".equals(content.getStatus())) {
            throw new BusinessException("INVALID_STATUS", "Content is not in suggested status");
        }

        // Validate social account
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, request.getSocialAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        // Update content if edited
        if (request.getEditedContent() != null) {
            content.setContent(request.getEditedContent());
        }
        if (request.getEditedThreadParts() != null && content.isTwitterThread()) {
            content.setThreadParts(request.getEditedThreadParts());
        }
        if (request.getHashtags() != null) {
            content.setHashtagSuggestions(request.getHashtags());
        }

        content.approve();

        // Create social post if scheduling/publishing
        if (request.getScheduledAt() != null || Boolean.TRUE.equals(request.getPublishNow())) {
            SocialPost post = createSocialPostFromContent(content, account, request);
            content.markScheduled(post.getId());
        }

        content = repurposedContentRepository.save(content);

        auditService.log("REPURPOSED_CONTENT_APPROVED", "repurposed_content", suggestionId,
                Map.of("contentType", content.getContentType()));

        return mapToResponse(content);
    }

    /**
     * Dismiss a suggestion.
     */
    @Transactional
    public RepurposedContentDto.Response dismissSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.DismissRequest request) {

        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        content.dismiss(request != null ? request.getReason() : null);
        content = repurposedContentRepository.save(content);

        return mapToResponse(content);
    }

    /**
     * Get available content types.
     */
    public List<RepurposedContentDto.ContentTypeInfo> getContentTypes() {
        return new ArrayList<>(CONTENT_TYPES.values());
    }

    /**
     * Generate content - alias for generateSuggestions with userId.
     */
    @Transactional
    public List<RepurposedContentDto.Response> generateContent(
            UUID organizationId,
            RepurposedContentDto.GenerateRequest request,
            UUID userId) {
        return generateSuggestions(organizationId, request);
    }

    /**
     * Generate content from a website page.
     */
    @Transactional
    public List<RepurposedContentDto.Response> generateFromPage(
            UUID organizationId,
            RepurposedContentDto.GenerateFromPageRequest request,
            UUID userId) {
        // Convert to GenerateRequest and delegate
        RepurposedContentDto.GenerateRequest generateRequest = RepurposedContentDto.GenerateRequest.builder()
                .articleId(request.getPageId()) // Use pageId as articleId
                .contentTypes(request.getContentTypes())
                .platforms(request.getPlatforms())
                .instructions(request.getInstructions())
                .build();
        return generateSuggestions(organizationId, generateRequest);
    }

    /**
     * Approve suggestion with userId parameter.
     */
    @Transactional
    public RepurposedContentDto.Response approveSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.ApproveRequest request,
            UUID userId) {
        // Delegate to existing method
        return approveSuggestion(organizationId, suggestionId, request);
    }

    /**
     * Reject a suggestion.
     */
    @Transactional
    public RepurposedContentDto.Response rejectSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.RejectRequest request,
            UUID userId) {
        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        content.dismiss(request != null ? request.getReason() : null);
        content = repurposedContentRepository.save(content);

        return mapToResponse(content);
    }

    /**
     * Update a suggestion.
     */
    @Transactional
    public RepurposedContentDto.Response updateSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.UpdateRequest request) {
        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        if (request.getContent() != null) {
            content.setContent(request.getContent());
        }
        if (request.getThreadParts() != null) {
            content.setThreadParts(request.getThreadParts());
        }
        if (request.getHashtags() != null) {
            content.setHashtagSuggestions(request.getHashtags());
        }

        content = repurposedContentRepository.save(content);
        return mapToResponse(content);
    }

    /**
     * Delete a suggestion.
     */
    @Transactional
    public void deleteSuggestion(UUID organizationId, UUID suggestionId) {
        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        repurposedContentRepository.delete(content);
        log.info("Deleted repurposed content {}", suggestionId);
    }

    /**
     * Regenerate suggestion content using AI.
     */
    @Transactional
    public RepurposedContentDto.Response regenerateSuggestion(
            UUID organizationId,
            UUID suggestionId,
            RepurposedContentDto.RegenerateRequest request) {
        RepurposedContent content = repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Repurposed content not found"));

        // Get content type info
        RepurposedContentDto.ContentTypeInfo typeInfo = CONTENT_TYPES.get(content.getContentType());
        if (typeInfo == null) {
            throw new BusinessException("Unknown content type: " + content.getContentType());
        }

        // In production, would use AI to regenerate based on instructions
        // For now, regenerate with the existing method
        RepurposedContent regenerated = generateContentForType(
                organizationId,
                content.getSourceArticleId(),
                content.getContentType(),
                typeInfo);

        // Update existing content
        content.setContent(regenerated.getContent());
        content.setThreadParts(regenerated.getThreadParts());
        content.setHashtagSuggestions(regenerated.getHashtagSuggestions());
        content.setGeneratedAt(Instant.now());
        content.setStatus("suggested"); // Reset status

        content = repurposedContentRepository.save(content);
        log.info("Regenerated content for suggestion {}", suggestionId);

        return mapToResponse(content);
    }

    // ==================== Private Helper Methods ====================

    private RepurposedContent generateContentForType(
            UUID organizationId,
            UUID articleId,
            String contentType,
            RepurposedContentDto.ContentTypeInfo typeInfo) {

        // In production, this would use Claude API to generate content
        // For now, generate placeholder content

        String content;
        List<String> threadParts = new ArrayList<>();
        List<String> hashtags = new ArrayList<>();

        switch (contentType) {
            case "twitter_thread" -> {
                threadParts = List.of(
                        "1/ Key insight from our latest article: Understanding the importance of content distribution in modern marketing. Here's what you need to know...",
                        "2/ First, consider your audience. Different platforms require different approaches. What works on LinkedIn may not resonate on Twitter.",
                        "3/ Second, timing matters. Use analytics to find when your audience is most active and schedule your posts accordingly.",
                        "4/ Third, repurpose don't just repost. Transform your blog content into platform-native formats.",
                        "5/ Finally, measure and iterate. Track engagement and refine your strategy based on what works. That's a wrap!"
                );
                content = String.join("\n\n", threadParts);
                hashtags = List.of("#ContentMarketing", "#SocialMedia", "#Marketing");
            }
            case "linkedin_post" -> {
                content = """
                        I've been thinking a lot about content distribution lately.

                        Here's what I've learned:

                        The best content in the world means nothing if no one sees it.

                        That's why multi-channel distribution is so important:

                        - It extends your reach
                        - It reinforces your message
                        - It meets your audience where they are

                        What's your content distribution strategy?

                        #ContentStrategy #DigitalMarketing #B2BMarketing
                        """;
                hashtags = List.of("#ContentStrategy", "#DigitalMarketing", "#B2BMarketing");
            }
            case "instagram_caption" -> {
                content = """
                        Content is king, but distribution is queen. And she runs the house.

                        Swipe to learn our top 5 content distribution strategies that actually work.

                        Save this post for later!

                        #ContentMarketing #DigitalMarketing #MarketingTips #ContentStrategy #SocialMediaMarketing
                        """;
                hashtags = List.of("#ContentMarketing", "#DigitalMarketing", "#MarketingTips");
            }
            case "quote_graphic" -> {
                content = "\"Great content finds its audience when you meet them where they are.\"";
                hashtags = List.of("#Quote", "#Marketing");
            }
            case "newsletter_section" -> {
                content = """
                        **This Week's Featured Article**

                        We've published a comprehensive guide on content distribution strategies.
                        Learn how to maximize the reach of your content across multiple channels
                        and drive more traffic to your site.

                        Key takeaways:
                        - Platform-specific content adaptation
                        - Optimal posting schedules
                        - Cross-promotion techniques

                        [Read the full article]
                        """;
            }
            case "video_script" -> {
                content = """
                        **Video Title:** Content Distribution 101

                        **Hook (0-5s):**
                        "Your content deserves to be seen. Here's how to make it happen."

                        **Problem (5-15s):**
                        You're creating great content, but it's not getting the traction it deserves.

                        **Solution (15-45s):**
                        Multi-channel distribution. Take your blog content and adapt it for each platform.

                        **CTA (45-60s):**
                        Follow for more content marketing tips!
                        """;
            }
            default -> {
                content = "Generated content for " + contentType;
            }
        }

        return RepurposedContent.builder()
                .organizationId(organizationId)
                .sourceArticleId(articleId)
                .contentType(contentType)
                .platform(typeInfo.getPlatform())
                .title("Generated " + typeInfo.getLabel())
                .content(content)
                .threadParts(threadParts)
                .hashtagSuggestions(hashtags)
                .mediaSuggestions(generateMediaSuggestions(contentType))
                .status("suggested")
                .generatedAt(Instant.now())
                .build();
    }

    private List<Map<String, String>> generateMediaSuggestions(String contentType) {
        if ("quote_graphic".equals(contentType) || "instagram_caption".equals(contentType)) {
            return List.of(
                    Map.of("type", "image", "suggestion", "Create a branded quote graphic with the key message"),
                    Map.of("type", "carousel", "suggestion", "Create a swipeable carousel with key points")
            );
        }
        return new ArrayList<>();
    }

    private SocialPost createSocialPostFromContent(
            RepurposedContent content,
            SocialAccount account,
            RepurposedContentDto.ApproveRequest request) {

        String postContent = content.isTwitterThread()
                ? content.getThreadParts().get(0) // For threads, use first part
                : content.getContent();

        String status = Boolean.TRUE.equals(request.getPublishNow()) ? "publishing" : "scheduled";

        SocialPost post = SocialPost.builder()
                .organizationId(content.getOrganizationId())
                .socialAccountId(account.getId())
                .platform(account.getPlatform())
                .postType(content.isTwitterThread() ? "thread" : "text")
                .content(postContent)
                .hashtags(content.getHashtagSuggestions())
                .status(status)
                .scheduledAt(request.getScheduledAt())
                .sourceArticleId(content.getSourceArticleId())
                .isAiGenerated(true)
                .build();

        return socialPostRepository.save(post);
    }

    private RepurposedContentDto.Response mapToResponse(RepurposedContent content) {
        RepurposedContentDto.ContentTypeInfo typeInfo = CONTENT_TYPES.get(content.getContentType());

        String platformIcon = content.getPlatform() != null ? switch (content.getPlatform().toLowerCase()) {
            case "twitter" -> "twitter";
            case "linkedin" -> "linkedin";
            case "instagram" -> "instagram";
            default -> "share";
        } : "share";

        return RepurposedContentDto.Response.builder()
                .id(content.getId())
                .sourceArticleId(content.getSourceArticleId())
                .articleTitle("Article Title") // Would fetch from Article entity
                .contentType(content.getContentType())
                .contentTypeLabel(typeInfo != null ? typeInfo.getLabel() : content.getContentType())
                .platform(content.getPlatform())
                .platformIcon(platformIcon)
                .title(content.getTitle())
                .content(content.getContent())
                .threadParts(content.getThreadParts())
                .threadPartCount(content.getThreadPartCount())
                .mediaSuggestions(content.getMediaSuggestions())
                .hashtagSuggestions(content.getHashtagSuggestions())
                .status(content.getStatus())
                .socialPostId(content.getSocialPostId())
                .generatedAt(content.getGeneratedAt())
                .approvedAt(content.getApprovedAt())
                .dismissedAt(content.getDismissedAt())
                .dismissedReason(content.getDismissedReason())
                .build();
    }
}
