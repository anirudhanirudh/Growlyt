package com.growlyt.module.external.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.InfluencerDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Influencer Toolkit (BE-346).
 * Handles influencer profiles, hashtag research, trending topics, and content ideas.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InfluencerToolkitService {

    private final InfluencerProfileRepository profileRepository;
    private final HashtagResearchRepository hashtagRepository;
    private final TrendingTopicRepository trendingRepository;
    private final ContentIdeaRepository ideaRepository;
    private final ExtendedSocialAccountRepository socialAccountRepository;
    private final AuditService auditService;

    // ===== PROFILE MANAGEMENT =====

    /**
     * Get or create influencer profile for user.
     */
    @Transactional
    public InfluencerDto.ProfileResponse getOrCreateProfile(UUID organizationId, UUID userId) {
        InfluencerProfile profile = profileRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseGet(() -> createDefaultProfile(organizationId, userId));

        // Update connected platforms
        updateConnectedPlatforms(profile);

        return mapToProfileResponse(profile);
    }

    /**
     * Update influencer profile.
     */
    @Transactional
    public InfluencerDto.ProfileResponse updateProfile(
            UUID organizationId,
            UUID userId,
            InfluencerDto.UpdateProfileRequest request) {

        InfluencerProfile profile = profileRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Influencer profile not found"));

        if (request.getDisplayName() != null) profile.setDisplayName(request.getDisplayName());
        if (request.getBio() != null) profile.setBio(request.getBio());
        if (request.getNiche() != null) profile.setNiche(request.getNiche());
        if (request.getSubNiches() != null) profile.setSubNiches(request.getSubNiches());
        if (request.getContentPillars() != null) profile.setContentPillars(request.getContentPillars());
        if (request.getPostingFrequency() != null) profile.setPostingFrequency(request.getPostingFrequency());
        if (request.getBestPostingTimes() != null) profile.setBestPostingTimes(request.getBestPostingTimes());
        if (request.getFollowerGoal() != null) profile.setFollowerGoal(request.getFollowerGoal());
        if (request.getEngagementGoal() != null) profile.setEngagementGoal(request.getEngagementGoal());
        if (request.getContentGoalWeekly() != null) profile.setContentGoalWeekly(request.getContentGoalWeekly());

        InfluencerProfile saved = profileRepository.save(profile);

        log.info("Updated influencer profile for user: {} in org: {}", userId, organizationId);
        auditService.logAction("INFLUENCER_PROFILE_UPDATED", organizationId,
                Map.of("userId", userId.toString()));

        return mapToProfileResponse(saved);
    }

    // ===== HASHTAG RESEARCH =====

    /**
     * Search hashtags.
     */
    @Transactional(readOnly = true)
    public List<InfluencerDto.HashtagResponse> searchHashtags(
            UUID organizationId,
            InfluencerDto.HashtagSearchRequest request) {

        List<HashtagResearch> hashtags;

        if (request.getQuery() != null && !request.getQuery().isBlank()) {
            hashtags = hashtagRepository.searchByHashtag(organizationId, request.getQuery());
        } else if (request.getTrendingOnly() != null && request.getTrendingOnly()) {
            if (request.getPlatform() != null) {
                hashtags = hashtagRepository.findTrendingByOrganizationIdAndPlatform(
                        organizationId, request.getPlatform());
            } else {
                hashtags = hashtagRepository.findTrendingByOrganizationId(organizationId);
            }
        } else if (request.getPlatform() != null) {
            hashtags = hashtagRepository.findByOrganizationIdAndPlatform(organizationId, request.getPlatform());
        } else if (request.getCategory() != null) {
            hashtags = hashtagRepository.findByOrganizationIdAndCategory(organizationId, request.getCategory());
        } else {
            hashtags = hashtagRepository.findByOrganizationId(organizationId);
        }

        int limit = request.getLimit() != null ? request.getLimit() : 50;
        return hashtags.stream()
                .limit(limit)
                .map(this::mapToHashtagResponse)
                .toList();
    }

    /**
     * Get hashtag suggestions for content.
     */
    @Transactional(readOnly = true)
    public InfluencerDto.HashtagSuggestionResponse suggestHashtags(
            UUID organizationId,
            InfluencerDto.HashtagSuggestionRequest request) {

        int maxSuggestions = request.getMaxSuggestions() != null ? request.getMaxSuggestions() : 30;

        // Get hashtags for each platform
        List<HashtagResearch> allHashtags = new ArrayList<>();
        for (String platform : request.getPlatforms()) {
            allHashtags.addAll(hashtagRepository.findByOrganizationIdAndPlatform(organizationId, platform));
        }

        // Analyze content and categorize hashtags
        String contentLower = request.getContent().toLowerCase();

        // Primary hashtags (high relevance to content)
        List<InfluencerDto.HashtagResponse> primaryHashtags = allHashtags.stream()
                .filter(h -> contentLower.contains(h.getHashtag().toLowerCase().replace("#", "")))
                .map(this::mapToHashtagResponse)
                .limit(maxSuggestions / 3)
                .toList();

        // Niche hashtags (based on niche if provided)
        List<InfluencerDto.HashtagResponse> nicheHashtags = new ArrayList<>();
        if (request.getNiche() != null) {
            nicheHashtags = allHashtags.stream()
                    .filter(h -> request.getNiche().equalsIgnoreCase(h.getCategory()))
                    .map(this::mapToHashtagResponse)
                    .limit(maxSuggestions / 3)
                    .toList();
        }

        // Trending hashtags
        List<InfluencerDto.HashtagResponse> trendingHashtags = allHashtags.stream()
                .filter(h -> h.getTrending() != null && h.getTrending())
                .sorted((a, b) -> Integer.compare(
                        b.getTrendingScore() != null ? b.getTrendingScore() : 0,
                        a.getTrendingScore() != null ? a.getTrendingScore() : 0))
                .map(this::mapToHashtagResponse)
                .limit(maxSuggestions / 3)
                .toList();

        // Suggested combinations
        List<String> suggestedCombinations = generateHashtagCombinations(primaryHashtags, nicheHashtags, trendingHashtags);

        // Platform recommendations (number of hashtags per platform)
        Map<String, Integer> platformRecommendations = Map.of(
                "instagram", 15,
                "tiktok", 5,
                "youtube", 3,
                "twitter", 3,
                "linkedin", 5,
                "pinterest", 10,
                "threads", 5
        );

        return InfluencerDto.HashtagSuggestionResponse.builder()
                .primaryHashtags(primaryHashtags)
                .nicheHashtags(nicheHashtags)
                .trendingHashtags(trendingHashtags)
                .suggestedCombinations(suggestedCombinations)
                .platformRecommendations(platformRecommendations)
                .build();
    }

    // ===== TRENDING TOPICS =====

    /**
     * Get trending topics.
     */
    @Transactional(readOnly = true)
    public List<InfluencerDto.TrendingTopicResponse> getTrendingTopics(InfluencerDto.TrendingFilters filters) {
        List<TrendingTopic> topics;

        if (filters.getPlatform() != null && filters.getRegion() != null) {
            topics = trendingRepository.findActiveTrendsByPlatformAndRegion(
                    filters.getPlatform(), filters.getRegion());
        } else if (filters.getPlatform() != null) {
            topics = trendingRepository.findActiveTrendsByPlatform(filters.getPlatform());
        } else {
            topics = trendingRepository.findActiveTrends();
        }

        // Apply min score filter
        if (filters.getMinScore() != null) {
            topics = topics.stream()
                    .filter(t -> t.getTrendScore() != null && t.getTrendScore() >= filters.getMinScore())
                    .toList();
        }

        int limit = filters.getLimit() != null ? filters.getLimit() : 50;
        return topics.stream()
                .limit(limit)
                .map(this::mapToTrendingResponse)
                .toList();
    }

    // ===== CONTENT IDEAS =====

    /**
     * Get content ideas.
     */
    @Transactional(readOnly = true)
    public Page<InfluencerDto.ContentIdeaResponse> getContentIdeas(UUID organizationId, Pageable pageable) {
        return ideaRepository.findByOrganizationId(organizationId, pageable)
                .map(this::mapToIdeaResponse);
    }

    /**
     * Get content ideas for influencer profile.
     */
    @Transactional(readOnly = true)
    public Page<InfluencerDto.ContentIdeaResponse> getContentIdeasForProfile(
            UUID organizationId,
            UUID profileId,
            Pageable pageable) {
        return ideaRepository.findByOrganizationIdAndInfluencerProfileId(organizationId, profileId, pageable)
                .map(this::mapToIdeaResponse);
    }

    /**
     * Generate content ideas using AI.
     */
    @Transactional
    public List<InfluencerDto.ContentIdeaResponse> generateContentIdeas(
            UUID organizationId,
            UUID userId,
            InfluencerDto.GenerateIdeasRequest request) {

        // Get influencer profile
        InfluencerProfile profile = profileRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElse(null);

        List<ContentIdea> generatedIdeas = new ArrayList<>();
        int numberOfIdeas = request.getNumberOfIdeas() != null ? request.getNumberOfIdeas() : 5;

        // Get trending topics if requested
        List<TrendingTopic> trends = new ArrayList<>();
        if (request.getIncludeTrending() != null && request.getIncludeTrending()) {
            for (String platform : request.getTargetPlatforms()) {
                trends.addAll(trendingRepository.findActiveTrendsByPlatform(platform.toLowerCase()));
            }
        }

        // Generate ideas based on content pillars
        List<String> pillars = request.getContentPillars() != null ? request.getContentPillars() :
                (profile != null && profile.getContentPillars() != null ? profile.getContentPillars() : List.of("general"));

        for (int i = 0; i < numberOfIdeas; i++) {
            String pillar = pillars.get(i % pillars.size());
            String contentType = request.getContentType() != null ? request.getContentType() : "POST";

            ContentIdea.ContentIdeaBuilder ideaBuilder = ContentIdea.builder()
                    .organizationId(organizationId)
                    .influencerProfileId(profile != null ? profile.getId() : null)
                    .title(generateIdeaTitle(pillar, contentType, request.getNiche()))
                    .description(generateIdeaDescription(pillar, contentType))
                    .contentType(contentType)
                    .targetPlatforms(request.getTargetPlatforms())
                    .pillar(pillar)
                    .category(request.getNiche())
                    .status("SUGGESTED")
                    .source("AI_GENERATED")
                    .relevanceScore(80 + (int)(Math.random() * 20));

            // Add trending context if available
            if (!trends.isEmpty() && i < trends.size()) {
                TrendingTopic trend = trends.get(i);
                ideaBuilder
                        .isTrending(true)
                        .trendScore(trend.getTrendScore())
                        .tags(trend.getRelatedHashtags())
                        .suggestedHashtags(trend.getRelatedHashtags());
            }

            generatedIdeas.add(ideaBuilder.build());
        }

        List<ContentIdea> saved = ideaRepository.saveAll(generatedIdeas);

        log.info("Generated {} content ideas for org: {}", saved.size(), organizationId);
        auditService.logAction("CONTENT_IDEAS_GENERATED", organizationId,
                Map.of("count", String.valueOf(saved.size())));

        return saved.stream()
                .map(this::mapToIdeaResponse)
                .toList();
    }

    /**
     * Create a content idea.
     */
    @Transactional
    public InfluencerDto.ContentIdeaResponse createContentIdea(
            UUID organizationId,
            UUID userId,
            InfluencerDto.CreateIdeaRequest request) {

        InfluencerProfile profile = profileRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElse(null);

        ContentIdea idea = ContentIdea.builder()
                .organizationId(organizationId)
                .influencerProfileId(profile != null ? profile.getId() : null)
                .title(request.getTitle())
                .description(request.getDescription())
                .contentType(request.getContentType())
                .targetPlatforms(request.getTargetPlatforms())
                .pillar(request.getPillar())
                .category(request.getCategory())
                .tags(request.getTags())
                .suggestedHashtags(request.getSuggestedHashtags())
                .suggestedCaption(request.getSuggestedCaption())
                .suggestedCta(request.getSuggestedCta())
                .status("SAVED")
                .source("USER_CREATED")
                .build();

        ContentIdea saved = ideaRepository.save(idea);

        log.info("Created content idea {} for org: {}", saved.getId(), organizationId);

        return mapToIdeaResponse(saved);
    }

    /**
     * Update content idea.
     */
    @Transactional
    public InfluencerDto.ContentIdeaResponse updateContentIdea(
            UUID organizationId,
            UUID ideaId,
            InfluencerDto.UpdateIdeaRequest request) {

        ContentIdea idea = ideaRepository.findByOrganizationIdAndId(organizationId, ideaId)
                .orElseThrow(() -> new ResourceNotFoundException("Content idea not found"));

        if (request.getTitle() != null) idea.setTitle(request.getTitle());
        if (request.getDescription() != null) idea.setDescription(request.getDescription());
        if (request.getStatus() != null) idea.setStatus(request.getStatus());
        if (request.getTags() != null) idea.setTags(request.getTags());
        if (request.getSuggestedCaption() != null) idea.setSuggestedCaption(request.getSuggestedCaption());
        if (request.getSuggestedCta() != null) idea.setSuggestedCta(request.getSuggestedCta());

        ContentIdea saved = ideaRepository.save(idea);

        log.debug("Updated content idea: {}", ideaId);

        return mapToIdeaResponse(saved);
    }

    /**
     * Get ideas summary.
     */
    @Transactional(readOnly = true)
    public InfluencerDto.IdeasSummary getIdeasSummary(UUID organizationId) {
        return InfluencerDto.IdeasSummary.builder()
                .totalIdeas(ideaRepository.countByOrganizationIdAndStatus(organizationId, null))
                .suggested(ideaRepository.countByOrganizationIdAndStatus(organizationId, "SUGGESTED"))
                .saved(ideaRepository.countByOrganizationIdAndStatus(organizationId, "SAVED"))
                .inProgress(ideaRepository.countByOrganizationIdAndStatus(organizationId, "IN_PROGRESS"))
                .published(ideaRepository.countByOrganizationIdAndStatus(organizationId, "PUBLISHED"))
                .archived(ideaRepository.countByOrganizationIdAndStatus(organizationId, "ARCHIVED"))
                .trendingIdeas((long) ideaRepository.findTrendingByOrganizationId(organizationId).size())
                .topPillars(ideaRepository.findDistinctPillarsByOrganizationId(organizationId))
                .build();
    }

    // ===== CROSS-PLATFORM ANALYTICS =====

    /**
     * Get cross-platform analytics.
     */
    @Transactional(readOnly = true)
    public InfluencerDto.CrossPlatformAnalytics getCrossPlatformAnalytics(UUID organizationId, UUID userId) {
        InfluencerProfile profile = profileRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElse(null);

        // Get all connected social accounts
        List<ExtendedSocialAccount> accounts = socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId);

        // Calculate aggregated metrics
        int totalFollowers = accounts.stream()
                .mapToInt(a -> a.getFollowerCount() != null ? a.getFollowerCount() : 0)
                .sum();

        int totalPosts = accounts.stream()
                .mapToInt(a -> a.getPostCount() != null ? a.getPostCount() : 0)
                .sum();

        // Build platform metrics
        Map<String, InfluencerDto.PlatformMetrics> byPlatform = accounts.stream()
                .collect(Collectors.toMap(
                        ExtendedSocialAccount::getPlatform,
                        this::buildPlatformMetrics,
                        (a, b) -> a // In case of duplicate platforms
                ));

        return InfluencerDto.CrossPlatformAnalytics.builder()
                .totalFollowers(totalFollowers)
                .avgEngagementRate(profile != null ? profile.getAvgEngagementRate() : BigDecimal.ZERO)
                .totalPosts(totalPosts)
                .growthRate(profile != null ? profile.getGrowthRate30d() : BigDecimal.ZERO)
                .byPlatform(byPlatform)
                .topContent(new ArrayList<>()) // Would need content tracking
                .engagementByDay(new HashMap<>()) // Would need historical data
                .followerGrowthHistory(new HashMap<>()) // Would need historical data
                .build();
    }

    // ===== SCHEDULED TASKS =====

    /**
     * Update trending topics periodically.
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void updateTrendingTopics() {
        // Mark stale trends as inactive
        Instant threshold = Instant.now().minus(24, ChronoUnit.HOURS);
        List<TrendingTopic> staleTrends = trendingRepository.findStaleTrends(threshold);

        for (TrendingTopic trend : staleTrends) {
            trend.setIsActive(false);
        }

        if (!staleTrends.isEmpty()) {
            trendingRepository.saveAll(staleTrends);
            log.info("Marked {} stale trends as inactive", staleTrends.size());
        }

        // In production, would fetch fresh trends from platform APIs
    }

    // ===== PRIVATE HELPER METHODS =====

    private InfluencerProfile createDefaultProfile(UUID organizationId, UUID userId) {
        InfluencerProfile profile = InfluencerProfile.builder()
                .organizationId(organizationId)
                .userId(userId)
                .totalFollowers(0)
                .build();

        return profileRepository.save(profile);
    }

    private void updateConnectedPlatforms(InfluencerProfile profile) {
        List<ExtendedSocialAccount> accounts = socialAccountRepository
                .findByOrganizationIdAndIsActiveTrue(profile.getOrganizationId());

        List<String> platforms = accounts.stream()
                .map(ExtendedSocialAccount::getPlatform)
                .distinct()
                .toList();

        int totalFollowers = accounts.stream()
                .mapToInt(a -> a.getFollowerCount() != null ? a.getFollowerCount() : 0)
                .sum();

        // Find primary platform (most followers)
        String primaryPlatform = accounts.stream()
                .max(Comparator.comparingInt(a -> a.getFollowerCount() != null ? a.getFollowerCount() : 0))
                .map(ExtendedSocialAccount::getPlatform)
                .orElse(null);

        profile.setPlatformsConnected(platforms);
        profile.setTotalFollowers(totalFollowers);
        profile.setPrimaryPlatform(primaryPlatform);

        profileRepository.save(profile);
    }

    private String generateIdeaTitle(String pillar, String contentType, String niche) {
        // Simple title generation - in production would use AI
        String[] templates = {
                "Top 5 %s Tips for %s",
                "How to Master %s in Your %s Journey",
                "The Ultimate Guide to %s",
                "Why %s Matters for %s Success",
                "Behind the Scenes: My %s Process"
        };
        String template = templates[(int)(Math.random() * templates.length)];
        return String.format(template, pillar, niche != null ? niche : "Content");
    }

    private String generateIdeaDescription(String pillar, String contentType) {
        return String.format("Create a %s about %s that engages your audience and provides value.",
                contentType.toLowerCase(), pillar);
    }

    private List<String> generateHashtagCombinations(
            List<InfluencerDto.HashtagResponse> primary,
            List<InfluencerDto.HashtagResponse> niche,
            List<InfluencerDto.HashtagResponse> trending) {

        List<String> combinations = new ArrayList<>();

        // Combination 1: Mix of all types
        StringBuilder combo1 = new StringBuilder();
        primary.stream().limit(5).forEach(h -> combo1.append("#").append(h.getHashtag()).append(" "));
        niche.stream().limit(3).forEach(h -> combo1.append("#").append(h.getHashtag()).append(" "));
        trending.stream().limit(2).forEach(h -> combo1.append("#").append(h.getHashtag()).append(" "));
        if (combo1.length() > 0) combinations.add(combo1.toString().trim());

        // Combination 2: Trending focus
        StringBuilder combo2 = new StringBuilder();
        trending.stream().limit(5).forEach(h -> combo2.append("#").append(h.getHashtag()).append(" "));
        primary.stream().limit(5).forEach(h -> combo2.append("#").append(h.getHashtag()).append(" "));
        if (combo2.length() > 0) combinations.add(combo2.toString().trim());

        // Combination 3: Niche focus
        StringBuilder combo3 = new StringBuilder();
        niche.stream().limit(7).forEach(h -> combo3.append("#").append(h.getHashtag()).append(" "));
        primary.stream().limit(3).forEach(h -> combo3.append("#").append(h.getHashtag()).append(" "));
        if (combo3.length() > 0) combinations.add(combo3.toString().trim());

        return combinations;
    }

    private InfluencerDto.PlatformMetrics buildPlatformMetrics(ExtendedSocialAccount account) {
        return InfluencerDto.PlatformMetrics.builder()
                .platform(account.getPlatform())
                .followers(account.getFollowerCount())
                .posts(account.getPostCount())
                .engagementRate(BigDecimal.ZERO) // Would calculate from post analytics
                .growthRate(BigDecimal.ZERO) // Would calculate from historical data
                .avgLikes(0)
                .avgComments(0)
                .avgShares(0)
                .bestPostingTime(null) // Would analyze from post performance
                .build();
    }

    // ===== MAPPERS =====

    private InfluencerDto.ProfileResponse mapToProfileResponse(InfluencerProfile profile) {
        return InfluencerDto.ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .displayName(profile.getDisplayName())
                .bio(profile.getBio())
                .niche(profile.getNiche())
                .subNiches(profile.getSubNiches())
                .totalFollowers(profile.getTotalFollowers())
                .primaryPlatform(profile.getPrimaryPlatform())
                .platformsConnected(profile.getPlatformsConnected())
                .contentPillars(profile.getContentPillars())
                .postingFrequency(profile.getPostingFrequency())
                .bestPostingTimes(profile.getBestPostingTimes())
                .avgEngagementRate(profile.getAvgEngagementRate())
                .avgReach(profile.getAvgReach())
                .avgImpressions(profile.getAvgImpressions())
                .growthRate30d(profile.getGrowthRate30d())
                .followerGoal(profile.getFollowerGoal())
                .engagementGoal(profile.getEngagementGoal())
                .contentGoalWeekly(profile.getContentGoalWeekly())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private InfluencerDto.HashtagResponse mapToHashtagResponse(HashtagResearch hashtag) {
        return InfluencerDto.HashtagResponse.builder()
                .id(hashtag.getId())
                .hashtag(hashtag.getHashtag())
                .platform(hashtag.getPlatform())
                .postCount(hashtag.getPostCount())
                .avgLikes(hashtag.getAvgLikes())
                .avgComments(hashtag.getAvgComments())
                .avgEngagementRate(hashtag.getAvgEngagementRate())
                .category(hashtag.getCategory())
                .difficulty(hashtag.getDifficulty())
                .trending(hashtag.getTrending())
                .trendingScore(hashtag.getTrendingScore())
                .relatedHashtags(hashtag.getRelatedHashtags())
                .lastUpdatedAt(hashtag.getLastUpdatedAt())
                .build();
    }

    private InfluencerDto.TrendingTopicResponse mapToTrendingResponse(TrendingTopic topic) {
        return InfluencerDto.TrendingTopicResponse.builder()
                .id(topic.getId())
                .topic(topic.getTopic())
                .platform(topic.getPlatform())
                .region(topic.getRegion())
                .volume(topic.getVolume())
                .velocity(topic.getVelocity())
                .trendScore(topic.getTrendScore())
                .relatedHashtags(topic.getRelatedHashtags())
                .samplePosts(topic.getSamplePosts())
                .firstSeenAt(topic.getFirstSeenAt())
                .lastSeenAt(topic.getLastSeenAt())
                .peakAt(topic.getPeakAt())
                .isActive(topic.getIsActive())
                .build();
    }

    private InfluencerDto.ContentIdeaResponse mapToIdeaResponse(ContentIdea idea) {
        return InfluencerDto.ContentIdeaResponse.builder()
                .id(idea.getId())
                .influencerProfileId(idea.getInfluencerProfileId())
                .title(idea.getTitle())
                .description(idea.getDescription())
                .contentType(idea.getContentType())
                .targetPlatforms(idea.getTargetPlatforms())
                .pillar(idea.getPillar())
                .category(idea.getCategory())
                .tags(idea.getTags())
                .isTrending(idea.getIsTrending())
                .trendScore(idea.getTrendScore())
                .relevanceScore(idea.getRelevanceScore())
                .suggestedHashtags(idea.getSuggestedHashtags())
                .suggestedCaption(idea.getSuggestedCaption())
                .suggestedCta(idea.getSuggestedCta())
                .status(idea.getStatus())
                .source(idea.getSource())
                .createdAt(idea.getCreatedAt())
                .updatedAt(idea.getUpdatedAt())
                .build();
    }
}
