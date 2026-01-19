package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.repository.ArticleRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.mapper.ShortFormMapper;
import com.growlyt.module.video.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service for short-form video generation (TikTok, Reels, Shorts).
 * Handles hooks, scripts, and optimized vertical video creation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShortFormService {

    private final ShortFormQueueRepository shortFormRepository;
    private final ShortFormMapper shortFormMapper;
    private final OrganizationRepository organizationRepository;
    private final ArticleRepository articleRepository;
    private final AvatarRepository avatarRepository;
    private final VoiceProfileRepository voiceRepository;
    private final VideoProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public Page<ShortFormResponse> getShortForms(UUID organizationId, String status, Pageable pageable) {
        Page<ShortFormQueue> shortForms;
        if (status != null && !status.isBlank()) {
            List<ShortFormQueue> list = shortFormRepository.findByOrganizationIdAndStatus(organizationId, status);
            return Page.empty(pageable);
        } else {
            shortForms = shortFormRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        }
        return shortForms.map(shortFormMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ShortFormResponse getShortForm(UUID id, UUID organizationId) {
        ShortFormQueue shortForm = shortFormRepository.findById(id)
                .filter(s -> s.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Short-form video not found: " + id));
        return shortFormMapper.toResponse(shortForm);
    }

    @Transactional
    public ShortFormResponse createShortForm(UUID organizationId, CreateShortFormRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        ShortFormQueue shortForm = shortFormMapper.toEntity(request);
        shortForm.setOrganization(organization);

        // Set source article if provided
        if (request.getSourceArticleId() != null) {
            Article article = articleRepository.findById(request.getSourceArticleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + request.getSourceArticleId()));
            shortForm.setSourceArticle(article);
        }

        // Set avatar if provided
        if (request.getAvatarId() != null) {
            Avatar avatar = avatarRepository.findById(request.getAvatarId())
                    .filter(a -> a.getOrganization() == null || a.getOrganization().getId().equals(organizationId))
                    .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + request.getAvatarId()));
            shortForm.setAvatar(avatar);
        }

        // Set voice if provided
        if (request.getVoiceId() != null) {
            VoiceProfile voice = voiceRepository.findById(request.getVoiceId())
                    .filter(v -> v.getOrganization() == null || v.getOrganization().getId().equals(organizationId))
                    .orElseThrow(() -> new ResourceNotFoundException("Voice not found: " + request.getVoiceId()));
            shortForm.setVoice(voice);
        }

        // Calculate hook score and engagement prediction
        int hookScore = calculateHookScore(request.getHookText());
        shortForm.setHookScore(hookScore);
        shortForm.setEngagementPrediction(predictEngagement(hookScore, request.getTargetPlatforms()));

        ShortFormQueue saved = shortFormRepository.save(shortForm);
        log.info("Created short-form video {} for organization {}", saved.getId(), organizationId);

        return shortFormMapper.toResponse(saved);
    }

    @Transactional
    public List<ShortFormResponse> generateFromArticle(UUID organizationId, GenerateShortsFromArticleRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        Article article = articleRepository.findById(request.getArticleId())
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + request.getArticleId()));

        Avatar avatar = null;
        if (request.getAvatarId() != null) {
            avatar = avatarRepository.findById(request.getAvatarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + request.getAvatarId()));
        }

        VoiceProfile voice = null;
        if (request.getVoiceId() != null) {
            voice = voiceRepository.findById(request.getVoiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Voice not found: " + request.getVoiceId()));
        }

        // Extract content segments from article
        List<ContentSegment> segments = extractContentSegments(article, request.getCount());

        List<ShortFormQueue> shortForms = new ArrayList<>();
        for (ContentSegment segment : segments) {
            ShortFormQueue shortForm = ShortFormQueue.builder()
                    .organization(organization)
                    .sourceArticle(article)
                    .hookText(segment.hook)
                    .script(segment.script)
                    .targetPlatforms(request.getTargetPlatforms())
                    .videoFormat(request.getVideoFormat() != null ? request.getVideoFormat() : "PORTRAIT")
                    .targetDurationSeconds(request.getTargetDurationSeconds() != null ? request.getTargetDurationSeconds() : 60)
                    .avatar(avatar)
                    .voice(voice)
                    .captionStyle(request.getCaptionStyle())
                    .musicStyle(request.getMusicStyle())
                    .status("PENDING")
                    .progress(0)
                    .hookScore(calculateHookScore(segment.hook))
                    .build();

            shortForm.setEngagementPrediction(predictEngagement(shortForm.getHookScore(), request.getTargetPlatforms()));
            shortForms.add(shortForm);
        }

        List<ShortFormQueue> saved = shortFormRepository.saveAll(shortForms);
        log.info("Generated {} short-form videos from article {} for organization {}",
                saved.size(), article.getId(), organizationId);

        return shortFormMapper.toResponseList(saved);
    }

    @Transactional
    public ShortFormResponse updateShortForm(UUID id, UUID organizationId, CreateShortFormRequest request) {
        ShortFormQueue shortForm = shortFormRepository.findById(id)
                .filter(s -> s.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Short-form video not found: " + id));

        if (!shortForm.getStatus().equals("PENDING") && !shortForm.getStatus().equals("DRAFT")) {
            throw new ValidationException("Cannot update short-form video in status: " + shortForm.getStatus());
        }

        shortForm.setHookText(request.getHookText());
        shortForm.setScript(request.getScript());
        shortForm.setTargetPlatforms(request.getTargetPlatforms());
        if (request.getVideoFormat() != null) {
            shortForm.setVideoFormat(request.getVideoFormat());
        }
        if (request.getTargetDurationSeconds() != null) {
            shortForm.setTargetDurationSeconds(request.getTargetDurationSeconds());
        }
        if (request.getCaptionStyle() != null) {
            shortForm.setCaptionStyle(request.getCaptionStyle());
        }
        if (request.getMusicStyle() != null) {
            shortForm.setMusicStyle(request.getMusicStyle());
        }
        if (request.getScheduledAt() != null) {
            shortForm.setScheduledAt(request.getScheduledAt());
        }

        // Update avatar if provided
        if (request.getAvatarId() != null) {
            Avatar avatar = avatarRepository.findById(request.getAvatarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + request.getAvatarId()));
            shortForm.setAvatar(avatar);
        }

        // Update voice if provided
        if (request.getVoiceId() != null) {
            VoiceProfile voice = voiceRepository.findById(request.getVoiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Voice not found: " + request.getVoiceId()));
            shortForm.setVoice(voice);
        }

        // Recalculate scores
        shortForm.setHookScore(calculateHookScore(request.getHookText()));
        shortForm.setEngagementPrediction(predictEngagement(shortForm.getHookScore(), request.getTargetPlatforms()));

        ShortFormQueue saved = shortFormRepository.save(shortForm);
        return shortFormMapper.toResponse(saved);
    }

    @Transactional
    public void deleteShortForm(UUID id, UUID organizationId) {
        ShortFormQueue shortForm = shortFormRepository.findById(id)
                .filter(s -> s.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Short-form video not found: " + id));

        shortFormRepository.delete(shortForm);
        log.info("Deleted short-form video {} for organization {}", id, organizationId);
    }

    @Transactional
    public VideoGenerationStatusResponse generateShortForm(UUID id, UUID organizationId) {
        ShortFormQueue shortForm = shortFormRepository.findById(id)
                .filter(s -> s.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Short-form video not found: " + id));

        if (shortForm.getStatus().equals("GENERATING")) {
            throw new ValidationException("Short-form video is already being generated");
        }

        shortForm.markGenerating();
        shortFormRepository.save(shortForm);

        // Trigger async generation
        processShortFormGeneration(shortForm);

        return VideoGenerationStatusResponse.builder()
                .projectId(id)
                .status("GENERATING")
                .progress(0)
                .message("Short-form video generation started")
                .startedAt(Instant.now())
                .build();
    }

    @Async
    protected void processShortFormGeneration(ShortFormQueue shortForm) {
        try {
            log.info("Starting short-form generation for {}", shortForm.getId());

            // Simulate generation steps
            updateProgress(shortForm, 10, "Preparing script...");
            Thread.sleep(500);

            updateProgress(shortForm, 30, "Generating voice...");
            Thread.sleep(1000);

            updateProgress(shortForm, 50, "Creating video...");
            Thread.sleep(1500);

            updateProgress(shortForm, 70, "Adding captions...");
            Thread.sleep(500);

            updateProgress(shortForm, 90, "Finalizing...");
            Thread.sleep(500);

            // Mark as ready
            String videoUrl = "/videos/shorts/" + shortForm.getId() + ".mp4";
            String thumbnailUrl = "/thumbnails/shorts/" + shortForm.getId() + ".jpg";
            shortForm.markReady(videoUrl, thumbnailUrl);
            shortFormRepository.save(shortForm);

            log.info("Completed short-form generation for {}", shortForm.getId());
        } catch (Exception e) {
            log.error("Failed short-form generation for {}: {}", shortForm.getId(), e.getMessage());
            shortForm.markFailed(e.getMessage());
            shortFormRepository.save(shortForm);
        }
    }

    private void updateProgress(ShortFormQueue shortForm, int progress, String step) {
        shortForm.setProgress(progress);
        shortFormRepository.save(shortForm);
    }

    @Transactional(readOnly = true)
    public VideoGenerationStatusResponse getGenerationStatus(UUID id, UUID organizationId) {
        ShortFormQueue shortForm = shortFormRepository.findById(id)
                .filter(s -> s.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Short-form video not found: " + id));

        return VideoGenerationStatusResponse.builder()
                .projectId(id)
                .status(shortForm.getStatus())
                .progress(shortForm.getProgress())
                .message(shortForm.getStatus().equals("FAILED") ? shortForm.getErrorMessage() : null)
                .videoUrl(shortForm.getVideoUrl())
                .thumbnailUrl(shortForm.getThumbnailUrl())
                .build();
    }

    @Transactional(readOnly = true)
    public ShortFormStatsResponse getStats(UUID organizationId) {
        List<Object[]> statusCounts = shortFormRepository.countByStatusForOrganization(organizationId);

        int pending = 0, generating = 0, ready = 0, published = 0, failed = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            switch (status) {
                case "PENDING" -> pending = count.intValue();
                case "GENERATING" -> generating = count.intValue();
                case "READY" -> ready = count.intValue();
                case "PUBLISHED" -> published = count.intValue();
                case "FAILED" -> failed = count.intValue();
            }
        }

        int total = pending + generating + ready + published + failed;

        return ShortFormStatsResponse.builder()
                .total(total)
                .pending(pending)
                .generating(generating)
                .ready(ready)
                .published(published)
                .failed(failed)
                .build();
    }

    @Transactional
    public HookAnalysisResponse analyzeHook(String hookText, List<String> platforms) {
        int score = calculateHookScore(hookText);

        List<String> suggestions = new ArrayList<>();
        if (hookText.length() > 100) {
            suggestions.add("Consider shortening the hook - shorter hooks tend to perform better");
        }
        if (!hookText.contains("?") && !hookText.contains("!")) {
            suggestions.add("Add a question or exclamation to increase engagement");
        }
        if (!hookText.toLowerCase().contains("you")) {
            suggestions.add("Make it personal - use 'you' to connect with viewers");
        }

        // Platform-specific suggestions
        if (platforms != null && platforms.contains("TIKTOK")) {
            if (hookText.length() > 50) {
                suggestions.add("TikTok: Keep hooks under 50 characters for best performance");
            }
        }
        if (platforms != null && platforms.contains("YOUTUBE_SHORTS")) {
            if (!hookText.toUpperCase().equals(hookText) && hookText.length() < 20) {
                suggestions.add("YouTube Shorts: Consider using caps for short hooks to grab attention");
            }
        }

        return HookAnalysisResponse.builder()
                .hookText(hookText)
                .score(score)
                .engagementPrediction(predictEngagement(score, platforms))
                .suggestions(suggestions)
                .estimatedViewRetention(Math.min(100, score + 20))
                .build();
    }

    /**
     * Calculate a hook score based on engagement factors.
     */
    private int calculateHookScore(String hookText) {
        if (hookText == null || hookText.isBlank()) return 0;

        int score = 50; // Base score

        // Length factor (optimal: 30-80 chars)
        int length = hookText.length();
        if (length >= 30 && length <= 80) {
            score += 15;
        } else if (length < 30) {
            score += 5;
        } else if (length > 120) {
            score -= 10;
        }

        // Engagement triggers
        String lower = hookText.toLowerCase();
        if (lower.contains("you") || lower.contains("your")) score += 10;
        if (hookText.contains("?")) score += 8;
        if (hookText.contains("!")) score += 5;
        if (lower.contains("secret") || lower.contains("mistake") ||
                lower.contains("truth") || lower.contains("never")) score += 7;
        if (lower.contains("how to") || lower.contains("why")) score += 5;
        if (lower.matches(".*\\d+.*")) score += 3; // Contains numbers

        // Negative factors
        if (hookText.toUpperCase().equals(hookText) && hookText.length() > 30) {
            score -= 5; // Too much caps is spammy
        }

        return Math.max(0, Math.min(100, score));
    }

    /**
     * Predict engagement based on hook score and target platforms.
     */
    private int predictEngagement(int hookScore, List<String> platforms) {
        int prediction = hookScore;

        if (platforms != null) {
            // Platform multipliers
            if (platforms.contains("TIKTOK")) prediction += 5;
            if (platforms.contains("INSTAGRAM_REELS")) prediction += 3;
            if (platforms.size() > 1) prediction += 5; // Multi-platform bonus
        }

        return Math.max(0, Math.min(100, prediction));
    }

    /**
     * Extract content segments from an article for short-form videos.
     */
    private List<ContentSegment> extractContentSegments(Article article, Integer count) {
        int numSegments = count != null ? count : 3;
        List<ContentSegment> segments = new ArrayList<>();

        String content = article.getContent();
        if (content == null || content.isBlank()) {
            // Fallback to title-based hook
            segments.add(new ContentSegment(
                    "Did you know about " + article.getTitle() + "?",
                    "Learn about " + article.getTitle() + " in this quick video."
            ));
            return segments;
        }

        // Split content into paragraphs
        String[] paragraphs = content.split("\n\n+");

        for (int i = 0; i < Math.min(numSegments, paragraphs.length); i++) {
            String para = paragraphs[i].trim();
            if (para.length() < 50) continue;

            // Generate hook from paragraph
            String hook = generateHookFromContent(para, i);
            String script = para.length() > 500 ? para.substring(0, 500) + "..." : para;

            segments.add(new ContentSegment(hook, script));
        }

        // Ensure we have at least one segment
        if (segments.isEmpty()) {
            segments.add(new ContentSegment(
                    "Here's what you need to know about " + article.getTitle(),
                    content.length() > 500 ? content.substring(0, 500) : content
            ));
        }

        return segments;
    }

    private String generateHookFromContent(String content, int index) {
        String[] hookTemplates = {
                "Did you know that %s?",
                "Here's something most people don't know: %s",
                "Stop scrolling! %s",
                "The secret to %s",
                "Why %s matters more than you think"
        };

        // Extract first sentence or key phrase
        String firstSentence = content.split("[.!?]")[0].trim();
        if (firstSentence.length() > 60) {
            firstSentence = firstSentence.substring(0, 60).trim() + "...";
        }

        return String.format(hookTemplates[index % hookTemplates.length], firstSentence.toLowerCase());
    }

    /**
     * Content segment for short-form video.
     */
    private record ContentSegment(String hook, String script) {}

    @lombok.Data
    @lombok.Builder
    public static class ShortFormStatsResponse {
        private Integer total;
        private Integer pending;
        private Integer generating;
        private Integer ready;
        private Integer published;
        private Integer failed;
    }

    @lombok.Data
    @lombok.Builder
    public static class HookAnalysisResponse {
        private String hookText;
        private Integer score;
        private Integer engagementPrediction;
        private List<String> suggestions;
        private Integer estimatedViewRetention;
    }
}
