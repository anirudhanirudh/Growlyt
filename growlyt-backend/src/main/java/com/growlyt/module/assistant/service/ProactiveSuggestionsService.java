package com.growlyt.module.assistant.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.AssistantSuggestion;
import com.growlyt.module.assistant.repository.AssistantSuggestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for proactive AI suggestions functionality.
 * Generates and manages intelligent suggestions based on data analysis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProactiveSuggestionsService {

    private final AssistantSuggestionRepository suggestionRepository;
    private final AssistantMapper mapper;

    private static final int MAX_PENDING_SUGGESTIONS = 5;
    private static final int SUGGESTION_EXPIRY_DAYS = 7;

    // Suggestion types
    public static final String TYPE_INSIGHT = "insight";
    public static final String TYPE_RECOMMENDATION = "recommendation";
    public static final String TYPE_ALERT = "alert";
    public static final String TYPE_REMINDER = "reminder";

    // Categories
    public static final String CATEGORY_SEO = "seo";
    public static final String CATEGORY_CONTENT = "content";
    public static final String CATEGORY_LEADS = "leads";
    public static final String CATEGORY_TRAFFIC = "traffic";
    public static final String CATEGORY_COMPETITOR = "competitor";

    /**
     * Get pending suggestions for an organization.
     */
    public List<SuggestionResponse> getPendingSuggestions(UUID organizationId) {
        List<AssistantSuggestion> suggestions = suggestionRepository
                .findPendingSuggestions(organizationId, Instant.now(),
                        PageRequest.of(0, MAX_PENDING_SUGGESTIONS));
        return mapper.toSuggestionResponseList(suggestions);
    }

    /**
     * Get suggestions by category.
     */
    public Page<SuggestionResponse> getSuggestionsByCategory(UUID organizationId, String category, Pageable pageable) {
        Page<AssistantSuggestion> suggestions = suggestionRepository
                .findByOrganizationIdAndCategoryOrderByCreatedAtDesc(organizationId, category, pageable);
        return suggestions.map(mapper::toSuggestionResponse);
    }

    /**
     * Get high priority alerts.
     */
    public List<SuggestionResponse> getHighPriorityAlerts(UUID organizationId) {
        List<AssistantSuggestion> alerts = suggestionRepository.findHighPriorityAlerts(organizationId);
        return mapper.toSuggestionResponseList(alerts);
    }

    /**
     * Mark a suggestion as shown.
     */
    @Transactional
    public void markAsShown(UUID organizationId, UUID suggestionId) {
        AssistantSuggestion suggestion = suggestionRepository
                .findByIdAndOrganizationId(suggestionId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found"));

        suggestion.markShown();
        suggestionRepository.save(suggestion);
    }

    /**
     * Mark a suggestion as acted upon.
     */
    @Transactional
    public SuggestionResponse markAsActed(UUID organizationId, UUID suggestionId) {
        AssistantSuggestion suggestion = suggestionRepository
                .findByIdAndOrganizationId(suggestionId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found"));

        suggestion.markActed();
        suggestion = suggestionRepository.save(suggestion);
        return mapper.toSuggestionResponse(suggestion);
    }

    /**
     * Dismiss a suggestion.
     */
    @Transactional
    public SuggestionResponse dismissSuggestion(UUID organizationId, UUID suggestionId, UUID userId) {
        AssistantSuggestion suggestion = suggestionRepository
                .findByIdAndOrganizationId(suggestionId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found"));

        suggestion.dismiss(userId);
        suggestion = suggestionRepository.save(suggestion);
        return mapper.toSuggestionResponse(suggestion);
    }

    /**
     * Create a new suggestion.
     */
    @Transactional
    public SuggestionResponse createSuggestion(UUID organizationId, String type, String category,
                                                String title, String content, int priority,
                                                String triggerType, Map<String, Object> triggerData,
                                                List<Map<String, Object>> suggestedActions) {
        // Check for recent duplicate
        if (suggestionRepository.existsRecentSuggestionByTrigger(
                organizationId, triggerType, Instant.now().minus(24, ChronoUnit.HOURS))) {
            log.debug("Duplicate suggestion suppressed for trigger: {}", triggerType);
            return null;
        }

        // Check max pending suggestions
        long pendingCount = suggestionRepository.countPendingSuggestions(organizationId, Instant.now());
        if (pendingCount >= MAX_PENDING_SUGGESTIONS) {
            log.debug("Max pending suggestions reached for org: {}", organizationId);
            return null;
        }

        AssistantSuggestion suggestion = AssistantSuggestion.builder()
                .organizationId(organizationId)
                .suggestionType(type)
                .category(category)
                .title(title)
                .content(content)
                .priority(priority)
                .triggerType(triggerType)
                .triggerData(triggerData)
                .suggestedActions(suggestedActions)
                .expiresAt(Instant.now().plus(SUGGESTION_EXPIRY_DAYS, ChronoUnit.DAYS))
                .build();

        suggestion = suggestionRepository.save(suggestion);
        log.info("Created suggestion {} for org {}", suggestion.getId(), organizationId);
        return mapper.toSuggestionResponse(suggestion);
    }

    /**
     * Generate suggestions based on analysis (called by scheduled job).
     */
    @Transactional
    public void generateSuggestionsForOrganization(UUID organizationId) {
        // In production, this would query actual data sources
        // For now, we'll generate sample suggestions

        // Check for ranking improvements
        checkRankingChanges(organizationId);

        // Check for traffic anomalies
        checkTrafficAnomalies(organizationId);

        // Check goal progress
        checkGoalProgress(organizationId);

        // Check content opportunities
        checkContentOpportunities(organizationId);
    }

    /**
     * Cleanup expired suggestions (scheduled job).
     */
    @Scheduled(cron = "0 0 */6 * * *") // Every 6 hours
    @Transactional
    public void cleanupExpiredSuggestions() {
        Instant now = Instant.now();
        Instant oldCutoff = now.minus(SUGGESTION_EXPIRY_DAYS, ChronoUnit.DAYS);
        int deleted = suggestionRepository.expireOldSuggestions(now, oldCutoff);
        if (deleted > 0) {
            log.info("Cleaned up {} expired suggestions", deleted);
        }
    }

    /**
     * Generate hourly suggestions for all organizations.
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void generateHourlySuggestions() {
        log.debug("Running hourly suggestion generation");
        // In production, iterate through active organizations
        // For now, this is a placeholder
    }

    // ============================================
    // Private Analysis Methods
    // ============================================

    private void checkRankingChanges(UUID organizationId) {
        // Mock analysis - in production, would query keyword tracking data

        // Example: Significant ranking improvement
        boolean hasImprovement = Math.random() > 0.7;
        if (hasImprovement) {
            createSuggestion(
                    organizationId,
                    TYPE_INSIGHT,
                    CATEGORY_SEO,
                    "Keyword Ranking Breakthrough",
                    "Your keyword 'startup accounting services' jumped from position 15 to position 5! " +
                            "This is a great opportunity to build on this momentum by creating supporting content.",
                    75,
                    "ranking_improvement",
                    Map.of("keyword", "startup accounting services", "oldPosition", 15, "newPosition", 5),
                    List.of(
                            Map.of("label", "Create Supporting Content", "action", "create_content_brief",
                                    "params", Map.of("keyword", "startup accounting services")),
                            Map.of("label", "View Rankings", "action", "navigate",
                                    "params", Map.of("url", "/seo/rankings"))
                    )
            );
        }

        // Example: Significant ranking drop
        boolean hasDrop = Math.random() > 0.85;
        if (hasDrop) {
            createSuggestion(
                    organizationId,
                    TYPE_ALERT,
                    CATEGORY_SEO,
                    "Ranking Alert: Position Drop Detected",
                    "Your keyword 'small business tax preparation' dropped from position 7 to position 18. " +
                            "This might be due to competitor activity or algorithm changes. Consider updating your content.",
                    90,
                    "ranking_drop",
                    Map.of("keyword", "small business tax preparation", "oldPosition", 7, "newPosition", 18),
                    List.of(
                            Map.of("label", "Analyze Competitors", "action", "navigate",
                                    "params", Map.of("url", "/competitors")),
                            Map.of("label", "Update Content", "action", "navigate",
                                    "params", Map.of("url", "/content"))
                    )
            );
        }
    }

    private void checkTrafficAnomalies(UUID organizationId) {
        // Mock analysis - in production, would query analytics data

        boolean hasTrafficSpike = Math.random() > 0.8;
        if (hasTrafficSpike) {
            createSuggestion(
                    organizationId,
                    TYPE_INSIGHT,
                    CATEGORY_TRAFFIC,
                    "Traffic Surge Detected",
                    "Your organic traffic increased by 45% in the last 24 hours! " +
                            "This appears to be driven by your recent article on tax planning. " +
                            "Consider promoting it further on social media.",
                    70,
                    "traffic_spike",
                    Map.of("increase", 45, "source", "organic", "contentId", UUID.randomUUID()),
                    List.of(
                            Map.of("label", "Schedule Social Posts", "action", "schedule_social_post",
                                    "params", Map.of()),
                            Map.of("label", "View Traffic Details", "action", "navigate",
                                    "params", Map.of("url", "/analytics"))
                    )
            );
        }
    }

    private void checkGoalProgress(UUID organizationId) {
        // Mock analysis - in production, would query goals data

        boolean goalAtRisk = Math.random() > 0.75;
        if (goalAtRisk) {
            createSuggestion(
                    organizationId,
                    TYPE_ALERT,
                    CATEGORY_LEADS,
                    "Goal At Risk: Monthly Leads Target",
                    "You're at 67% of your monthly lead target with only 1 week remaining. " +
                            "Consider running a promotion or adding CTAs to your top-performing pages.",
                    85,
                    "goal_at_risk",
                    Map.of("goalName", "Monthly Leads", "progress", 67, "daysRemaining", 7),
                    List.of(
                            Map.of("label", "Optimize CTAs", "action", "navigate",
                                    "params", Map.of("url", "/cro/experiments")),
                            Map.of("label", "Create Lead Magnet", "action", "create_content_brief",
                                    "params", Map.of("type", "lead_magnet"))
                    )
            );
        }
    }

    private void checkContentOpportunities(UUID organizationId) {
        // Mock analysis - in production, would query content and SEO data

        boolean hasOpportunity = Math.random() > 0.7;
        if (hasOpportunity) {
            createSuggestion(
                    organizationId,
                    TYPE_RECOMMENDATION,
                    CATEGORY_CONTENT,
                    "Content Gap Opportunity",
                    "Competitors are ranking for 'quarterly tax planning checklist' but you don't have content " +
                            "targeting this keyword. Based on search volume (1,200/mo) and your domain authority, " +
                            "you have a good chance of ranking.",
                    65,
                    "content_gap",
                    Map.of("keyword", "quarterly tax planning checklist", "searchVolume", 1200, "competition", "medium"),
                    List.of(
                            Map.of("label", "Create Content Brief", "action", "create_content_brief",
                                    "params", Map.of("keyword", "quarterly tax planning checklist")),
                            Map.of("label", "View Gap Analysis", "action", "navigate",
                                    "params", Map.of("url", "/seo/gap-analysis"))
                    )
            );
        }
    }

    /**
     * Count pending suggestions.
     */
    public long countPendingSuggestions(UUID organizationId) {
        return suggestionRepository.countPendingSuggestions(organizationId, Instant.now());
    }
}
