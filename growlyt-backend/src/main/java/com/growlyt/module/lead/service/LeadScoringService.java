package com.growlyt.module.lead.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.entity.*;
import com.growlyt.module.lead.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for lead scoring operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeadScoringService {

    private final LeadRepository leadRepository;
    private final LeadScoringRuleRepository ruleRepository;
    private final LeadActivityRepository activityRepository;

    /**
     * Get all scoring rules for organization.
     */
    @Transactional(readOnly = true)
    public List<LeadScoringRuleResponse> getScoringRules(UUID organizationId) {
        List<LeadScoringRule> rules = ruleRepository.findActiveRulesForOrganization(organizationId);
        return rules.stream().map(LeadScoringRuleResponse::from).toList();
    }

    /**
     * Get organization-specific rules.
     */
    @Transactional(readOnly = true)
    public List<LeadScoringRuleResponse> getOrganizationRules(UUID organizationId) {
        List<LeadScoringRule> rules = ruleRepository.findByOrganizationIdOrderByName(organizationId);
        return rules.stream().map(LeadScoringRuleResponse::from).toList();
    }

    /**
     * Create a new scoring rule.
     */
    @Transactional
    public LeadScoringRuleResponse createRule(CreateScoringRuleRequest request, UUID organizationId) {
        LeadScoringRule rule = LeadScoringRule.builder()
                .organizationId(organizationId)
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .ruleType(request.getRuleType())
                .conditions(request.getConditions())
                .scoreDelta(request.getScoreDelta())
                .maxOccurrences(request.getMaxOccurrences())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .isDefault(false)
                .build();

        rule = ruleRepository.save(rule);
        log.info("Created scoring rule {} for org {}", rule.getId(), organizationId);
        return LeadScoringRuleResponse.from(rule);
    }

    /**
     * Update scoring rule.
     */
    @Transactional
    public LeadScoringRuleResponse updateRule(UUID ruleId, CreateScoringRuleRequest request, UUID organizationId) {
        LeadScoringRule rule = ruleRepository.findById(ruleId)
                .filter(r -> organizationId.equals(r.getOrganizationId()))
                .orElseThrow(() -> new ResourceNotFoundException("Scoring rule not found: " + ruleId));

        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setCategory(request.getCategory());
        rule.setRuleType(request.getRuleType());
        rule.setConditions(request.getConditions());
        rule.setScoreDelta(request.getScoreDelta());
        rule.setMaxOccurrences(request.getMaxOccurrences());
        if (request.getIsActive() != null) rule.setIsActive(request.getIsActive());

        rule = ruleRepository.save(rule);
        log.info("Updated scoring rule {}", ruleId);
        return LeadScoringRuleResponse.from(rule);
    }

    /**
     * Delete scoring rule.
     */
    @Transactional
    public void deleteRule(UUID ruleId, UUID organizationId) {
        LeadScoringRule rule = ruleRepository.findById(ruleId)
                .filter(r -> organizationId.equals(r.getOrganizationId()))
                .orElseThrow(() -> new ResourceNotFoundException("Scoring rule not found: " + ruleId));

        if (rule.getIsDefault()) {
            throw new IllegalStateException("Cannot delete default scoring rules");
        }

        ruleRepository.delete(rule);
        log.info("Deleted scoring rule {}", ruleId);
    }

    /**
     * Toggle scoring rule active status.
     */
    @Transactional
    public LeadScoringRuleResponse toggleRule(UUID ruleId, UUID organizationId) {
        LeadScoringRule rule = ruleRepository.findById(ruleId)
                .filter(r -> organizationId.equals(r.getOrganizationId()) || r.getOrganizationId() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Scoring rule not found: " + ruleId));

        rule.setIsActive(!rule.getIsActive());
        rule = ruleRepository.save(rule);
        log.info("Toggled scoring rule {} to {}", ruleId, rule.getIsActive());
        return LeadScoringRuleResponse.from(rule);
    }

    /**
     * Recalculate all lead scores for an organization.
     */
    @Transactional
    public int recalculateAllScores(UUID organizationId) {
        List<Lead> leads = leadRepository.findByOrganizationId(organizationId);
        int count = 0;

        for (Lead lead : leads) {
            recalculateScore(lead.getId(), organizationId);
            count++;
        }

        log.info("Recalculated scores for {} leads in organization {}", count, organizationId);
        return count;
    }

    /**
     * Get score breakdown for a lead.
     */
    @Transactional(readOnly = true)
    public ScoreBreakdownResponse getScoreBreakdown(UUID leadId, UUID organizationId) {
        Lead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));

        List<LeadScoringRule> rules = ruleRepository.findActiveRulesForOrganization(organizationId);
        List<LeadActivity> activities = activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);

        // Calculate breakdown by category
        Map<ScoringCategory, List<ScoreBreakdownResponse.RuleContribution>> categoryContributions = new HashMap<>();
        for (ScoringCategory category : ScoringCategory.values()) {
            categoryContributions.put(category, new ArrayList<>());
        }

        // Count activity occurrences and calculate contributions
        Map<String, Long> activityCounts = activities.stream()
                .collect(Collectors.groupingBy(LeadActivity::getActivityType, Collectors.counting()));

        for (LeadScoringRule rule : rules) {
            String ruleType = rule.getRuleType();
            long occurrences = activityCounts.getOrDefault(ruleType, 0L);

            if (occurrences > 0) {
                int maxOcc = rule.getMaxOccurrences() != null ? rule.getMaxOccurrences() : Integer.MAX_VALUE;
                int effectiveOccurrences = (int) Math.min(occurrences, maxOcc);
                int totalContribution = effectiveOccurrences * rule.getScoreDelta();

                categoryContributions.get(rule.getCategory()).add(
                        ScoreBreakdownResponse.RuleContribution.builder()
                                .ruleId(rule.getId())
                                .ruleName(rule.getName())
                                .scoreDelta(rule.getScoreDelta())
                                .occurrences(effectiveOccurrences)
                                .totalContribution(totalContribution)
                                .build()
                );
            }
        }

        // Build category breakdown
        List<ScoreBreakdownResponse.CategoryBreakdown> breakdown = new ArrayList<>();
        for (ScoringCategory category : ScoringCategory.values()) {
            List<ScoreBreakdownResponse.RuleContribution> contributions = categoryContributions.get(category);
            int categoryScore = contributions.stream()
                    .mapToInt(ScoreBreakdownResponse.RuleContribution::getTotalContribution)
                    .sum();

            breakdown.add(ScoreBreakdownResponse.CategoryBreakdown.builder()
                    .category(category)
                    .categoryName(category.name())
                    .score(categoryScore)
                    .maxPossible(100) // Placeholder
                    .rules(contributions)
                    .build());
        }

        // Recent score changes from activities with score delta
        List<ScoreBreakdownResponse.ScoreChange> recentChanges = activities.stream()
                .filter(a -> a.getScoreDelta() != null && a.getScoreDelta() != 0)
                .limit(10)
                .map(a -> ScoreBreakdownResponse.ScoreChange.builder()
                        .trigger(a.getActivityType())
                        .scoreDelta(a.getScoreDelta())
                        .newScore(0) // Would need to track this historically
                        .timestamp(a.getCreatedAt().toString())
                        .build())
                .toList();

        return ScoreBreakdownResponse.builder()
                .leadId(leadId)
                .totalScore(lead.getScore())
                .temperature(lead.getTemperature())
                .fitScore(lead.getFitScore())
                .engagementScore(lead.getEngagementScore())
                .categoryBreakdown(breakdown)
                .recentChanges(recentChanges)
                .build();
    }

    /**
     * Recalculate score for a lead.
     */
    @Transactional
    public LeadResponse recalculateScore(UUID leadId, UUID organizationId) {
        Lead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));

        List<LeadScoringRule> rules = ruleRepository.findActiveRulesForOrganization(organizationId);
        List<LeadActivity> activities = activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);

        Map<String, Long> activityCounts = activities.stream()
                .collect(Collectors.groupingBy(LeadActivity::getActivityType, Collectors.counting()));

        int totalScore = 0;
        int fitScore = 0;
        int engagementScore = 0;

        for (LeadScoringRule rule : rules) {
            String ruleType = rule.getRuleType();
            long occurrences = activityCounts.getOrDefault(ruleType, 0L);

            if (occurrences > 0) {
                int maxOcc = rule.getMaxOccurrences() != null ? rule.getMaxOccurrences() : Integer.MAX_VALUE;
                int effectiveOccurrences = (int) Math.min(occurrences, maxOcc);
                int contribution = effectiveOccurrences * rule.getScoreDelta();

                totalScore += contribution;

                switch (rule.getCategory()) {
                    case FIT, DEMOGRAPHIC -> fitScore += contribution;
                    case ENGAGEMENT, BEHAVIORAL -> engagementScore += contribution;
                }
            }
        }

        // Ensure score is non-negative
        totalScore = Math.max(0, totalScore);

        lead.setScore(totalScore);
        lead.setFitScore(fitScore);
        lead.setEngagementScore(engagementScore);
        lead.updateTemperature();

        lead = leadRepository.save(lead);
        log.info("Recalculated score for lead {}: {}", leadId, totalScore);

        return LeadResponse.from(lead);
    }

    /**
     * Apply scoring rules to an activity.
     */
    @Transactional
    public int applyActivityScore(UUID leadId, UUID organizationId, String activityType, Map<String, Object> activityData) {
        Lead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(organizationId))
                .orElse(null);

        if (lead == null) {
            log.warn("Lead not found for scoring: {}", leadId);
            return 0;
        }

        List<LeadScoringRule> rules = ruleRepository.findActiveByOrganizationAndType(organizationId, activityType);
        int totalDelta = 0;

        for (LeadScoringRule rule : rules) {
            if (matchesConditions(rule.getConditions(), activityData)) {
                // Check max occurrences
                if (rule.getMaxOccurrences() != null) {
                    long currentCount = activityRepository.countByLeadIdAndActivityType(leadId, activityType);
                    if (currentCount >= rule.getMaxOccurrences()) {
                        continue;
                    }
                }

                totalDelta += rule.getScoreDelta();
            }
        }

        if (totalDelta != 0) {
            lead.updateScore(totalDelta);
            leadRepository.save(lead);
            log.debug("Applied score delta {} to lead {} for activity {}", totalDelta, leadId, activityType);
        }

        return totalDelta;
    }

    private boolean matchesConditions(Map<String, Object> conditions, Map<String, Object> activityData) {
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }

        for (Map.Entry<String, Object> entry : conditions.entrySet()) {
            String field = entry.getKey();
            Object conditionValue = entry.getValue();

            if (conditionValue instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> condition = (Map<String, Object>) conditionValue;
                String operator = (String) condition.get("operator");
                Object value = condition.get("value");

                Object actualValue = activityData.get(field);
                if (!evaluateCondition(operator, actualValue, value)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean evaluateCondition(String operator, Object actualValue, Object expectedValue) {
        if (actualValue == null) return false;

        String actual = actualValue.toString();
        String expected = expectedValue.toString();

        return switch (operator) {
            case "equals" -> actual.equals(expected);
            case "contains" -> actual.contains(expected);
            case "startsWith" -> actual.startsWith(expected);
            case "endsWith" -> actual.endsWith(expected);
            case "gte" -> {
                try {
                    yield Double.parseDouble(actual) >= Double.parseDouble(expected);
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            case "gt" -> {
                try {
                    yield Double.parseDouble(actual) > Double.parseDouble(expected);
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            case "lte" -> {
                try {
                    yield Double.parseDouble(actual) <= Double.parseDouble(expected);
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            case "lt" -> {
                try {
                    yield Double.parseDouble(actual) < Double.parseDouble(expected);
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            default -> false;
        };
    }
}
