package com.growlyt.module.assistant.service;

import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.AssistantFeedback;
import com.growlyt.module.assistant.entity.AssistantMessage;
import com.growlyt.module.assistant.repository.AssistantFeedbackRepository;
import com.growlyt.module.assistant.repository.AssistantMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for AI feedback and learning functionality.
 * Collects user feedback and applies learnings to improve responses.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIFeedbackService {

    private final AssistantFeedbackRepository feedbackRepository;
    private final AssistantMessageRepository messageRepository;
    private final AIContextMemoryService contextMemoryService;
    private final AssistantMapper mapper;

    // Feedback types
    public static final String FEEDBACK_HELPFUL = "helpful";
    public static final String FEEDBACK_NOT_HELPFUL = "not_helpful";
    public static final String FEEDBACK_INCORRECT = "incorrect";
    public static final String FEEDBACK_SUGGESTION = "suggestion";

    /**
     * Submit feedback for a message.
     */
    @Transactional
    public void submitFeedback(UUID organizationId, UUID userId, FeedbackRequest request) {
        // Validate message exists if provided
        if (request.getMessageId() != null) {
            messageRepository.findById(request.getMessageId())
                    .ifPresent(message -> {
                        // Update message with feedback
                        message.setFeedbackType(request.getFeedbackType());
                        message.setFeedbackRating(request.getRating());
                        messageRepository.save(message);
                    });
        }

        // Create feedback record
        AssistantFeedback feedback = mapper.toFeedbackEntity(request);
        feedback.setOrganizationId(organizationId);
        feedback.setUserId(userId);

        feedbackRepository.save(feedback);

        // Process feedback asynchronously
        processFeedbackAsync(feedback);
    }

    /**
     * Get feedback statistics for an organization.
     */
    public FeedbackStatsResponse getFeedbackStats(UUID organizationId) {
        long totalFeedback = feedbackRepository.count();
        long helpfulCount = feedbackRepository.countByOrganizationIdAndFeedbackType(organizationId, FEEDBACK_HELPFUL);
        long notHelpfulCount = feedbackRepository.countByOrganizationIdAndFeedbackType(organizationId, FEEDBACK_NOT_HELPFUL);
        long incorrectCount = feedbackRepository.countByOrganizationIdAndFeedbackType(organizationId, FEEDBACK_INCORRECT);
        long suggestionCount = feedbackRepository.countByOrganizationIdAndFeedbackType(organizationId, FEEDBACK_SUGGESTION);
        Double averageRating = feedbackRepository.getAverageRating(organizationId);

        double positivePercentage = totalFeedback > 0
                ? (double) helpfulCount / totalFeedback * 100
                : 0.0;

        return FeedbackStatsResponse.builder()
                .totalFeedback(totalFeedback)
                .helpfulCount(helpfulCount)
                .notHelpfulCount(notHelpfulCount)
                .incorrectCount(incorrectCount)
                .suggestionCount(suggestionCount)
                .averageRating(averageRating)
                .positivePercentage(Math.round(positivePercentage * 100.0) / 100.0)
                .build();
    }

    /**
     * Process feedback asynchronously for learning.
     */
    @Async
    public void processFeedbackAsync(AssistantFeedback feedback) {
        try {
            // Apply learning based on feedback type
            switch (feedback.getFeedbackType()) {
                case FEEDBACK_INCORRECT -> handleIncorrectFeedback(feedback);
                case FEEDBACK_NOT_HELPFUL -> handleNotHelpfulFeedback(feedback);
                case FEEDBACK_SUGGESTION -> handleSuggestionFeedback(feedback);
                case FEEDBACK_HELPFUL -> handleHelpfulFeedback(feedback);
            }

            // Mark as processed
            feedback.markProcessed();
            feedbackRepository.save(feedback);

        } catch (Exception e) {
            log.error("Error processing feedback: {}", feedback.getId(), e);
        }
    }

    /**
     * Process batch of unprocessed feedback (scheduled job).
     */
    @Scheduled(cron = "0 */30 * * * *") // Every 30 minutes
    @Transactional
    public void processPendingFeedback() {
        List<AssistantFeedback> unprocessed = feedbackRepository
                .findUnprocessedFeedback(PageRequest.of(0, 100));

        for (AssistantFeedback feedback : unprocessed) {
            try {
                processFeedbackAsync(feedback);
            } catch (Exception e) {
                log.error("Error in batch processing feedback: {}", feedback.getId(), e);
            }
        }

        if (!unprocessed.isEmpty()) {
            log.info("Processed {} pending feedback items", unprocessed.size());
        }
    }

    /**
     * Get recent feedback for analysis.
     */
    public List<AssistantFeedback> getRecentFeedback(UUID organizationId, int days) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        return feedbackRepository.findRecentFeedback(organizationId, since);
    }

    /**
     * Get feedback with corrections (for manual review).
     */
    public List<AssistantFeedback> getFeedbackWithCorrections(UUID organizationId) {
        return feedbackRepository.findFeedbackWithCorrections(organizationId);
    }

    /**
     * Calculate satisfaction score (0-100).
     */
    public int calculateSatisfactionScore(UUID organizationId) {
        long positive = feedbackRepository.countPositiveFeedback(organizationId);
        long negative = feedbackRepository.countNegativeFeedback(organizationId);
        long total = positive + negative;

        if (total == 0) {
            return 100; // Default to 100 if no feedback
        }

        return (int) Math.round((double) positive / total * 100);
    }

    // ============================================
    // Private Learning Methods
    // ============================================

    private void handleIncorrectFeedback(AssistantFeedback feedback) {
        // If correction provided, update context
        if (feedback.hasCorrection()) {
            log.info("Applying correction from feedback: {}", feedback.getId());

            // Extract what was wrong and apply correction to context
            String correction = feedback.getCorrection();

            // Determine context key from correction
            // In production, use NLP to extract proper key
            String contextKey = "correction_" + feedback.getMessageId();

            contextMemoryService.updateContextFromFeedback(
                    feedback.getOrganizationId(),
                    contextKey,
                    correction
            );
        }

        // Log for model improvement analysis
        logFeedbackForAnalysis(feedback, "incorrect");
    }

    private void handleNotHelpfulFeedback(AssistantFeedback feedback) {
        // Log common patterns for improvement
        logFeedbackForAnalysis(feedback, "not_helpful");

        // If comment provided, extract insights
        if (feedback.getComment() != null && !feedback.getComment().isBlank()) {
            analyzeUnhelpfulComment(feedback);
        }
    }

    private void handleSuggestionFeedback(AssistantFeedback feedback) {
        // Store suggestions for feature development
        logFeedbackForAnalysis(feedback, "suggestion");

        // If actionable, create context
        if (feedback.getComment() != null && !feedback.getComment().isBlank()) {
            contextMemoryService.addContext(
                    feedback.getOrganizationId(),
                    AIContextMemoryService.CONTEXT_TYPE_PREFERENCE,
                    "user_suggestion_" + feedback.getId(),
                    feedback.getComment(),
                    AIContextMemoryService.SOURCE_FEEDBACK,
                    Instant.now().plus(90, ChronoUnit.DAYS)
            );
        }
    }

    private void handleHelpfulFeedback(AssistantFeedback feedback) {
        // Positive reinforcement - track what works
        logFeedbackForAnalysis(feedback, "helpful");

        // If message is associated, track the pattern
        if (feedback.getMessageId() != null) {
            messageRepository.findById(feedback.getMessageId())
                    .ifPresent(message -> {
                        // Could track successful response patterns
                        // For now, just log
                        log.debug("Positive feedback for message type: {}", message.getContentType());
                    });
        }
    }

    private void analyzeUnhelpfulComment(AssistantFeedback feedback) {
        String comment = feedback.getComment().toLowerCase();

        // Simple pattern analysis
        if (comment.contains("too long") || comment.contains("verbose")) {
            contextMemoryService.addInferredContext(
                    feedback.getOrganizationId(),
                    AIContextMemoryService.CONTEXT_TYPE_PREFERENCE,
                    "response_length_preference",
                    "User prefers shorter, more concise responses",
                    0.8,
                    feedback.getConversationId()
            );
        }

        if (comment.contains("technical") || comment.contains("complicated")) {
            contextMemoryService.addInferredContext(
                    feedback.getOrganizationId(),
                    AIContextMemoryService.CONTEXT_TYPE_PREFERENCE,
                    "technical_level_preference",
                    "User prefers simpler, less technical explanations",
                    0.8,
                    feedback.getConversationId()
            );
        }

        if (comment.contains("not specific") || comment.contains("generic")) {
            contextMemoryService.addInferredContext(
                    feedback.getOrganizationId(),
                    AIContextMemoryService.CONTEXT_TYPE_PREFERENCE,
                    "specificity_preference",
                    "User prefers more specific, actionable advice",
                    0.8,
                    feedback.getConversationId()
            );
        }
    }

    private void logFeedbackForAnalysis(AssistantFeedback feedback, String category) {
        // In production, this would log to analytics/ML pipeline
        log.info("Feedback analysis - Category: {}, Type: {}, OrgId: {}, MessageId: {}",
                category,
                feedback.getFeedbackType(),
                feedback.getOrganizationId(),
                feedback.getMessageId()
        );

        // Track metrics
        Map<String, Object> metrics = Map.of(
                "category", category,
                "feedbackType", feedback.getFeedbackType(),
                "rating", feedback.getRating() != null ? feedback.getRating() : 0,
                "hasCorrection", feedback.hasCorrection(),
                "hasComment", feedback.getComment() != null && !feedback.getComment().isBlank()
        );

        log.debug("Feedback metrics: {}", metrics);
    }
}
