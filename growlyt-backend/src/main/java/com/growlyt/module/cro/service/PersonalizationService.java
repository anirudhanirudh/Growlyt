package com.growlyt.module.cro.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.CreatePersonalizationRuleRequest;
import com.growlyt.module.cro.dto.PersonalizationRuleResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for personalization rules and segments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalizationService {

    private final PersonalizationRuleRepository ruleRepository;
    private final PersonalizationSegmentRepository segmentRepository;

    /**
     * Get personalization rules for an organization.
     */
    @Transactional(readOnly = true)
    public Page<PersonalizationRuleResponse> getRules(UUID organizationId, Pageable pageable) {
        Page<PersonalizationRule> rules = ruleRepository.findByOrganizationIdOrderByPriorityDesc(organizationId, pageable);
        return rules.map(this::mapRuleToResponse);
    }

    /**
     * Get a single rule by ID.
     */
    @Transactional(readOnly = true)
    public PersonalizationRuleResponse getRule(UUID organizationId, UUID ruleId) {
        PersonalizationRule rule = ruleRepository.findByIdAndOrganizationId(ruleId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));
        return mapRuleToResponse(rule);
    }

    /**
     * Create a personalization rule.
     */
    @Transactional
    public PersonalizationRuleResponse createRule(UUID organizationId, UUID userId, CreatePersonalizationRuleRequest request) {
        PersonalizationRule rule = PersonalizationRule.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .name(request.getName())
                .description(request.getDescription())
                .isEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : true)
                .priority(request.getPriority() != null ? request.getPriority() : 50)
                .conditions(request.getConditions())
                .targetPages(request.getTargetPages() != null ? request.getTargetPages() : new ArrayList<>(List.of("*")))
                .changes(request.getChanges())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .createdBy(userId)
                .build();

        rule = ruleRepository.save(rule);
        log.info("Created personalization rule {} for organization {}", rule.getId(), organizationId);

        return mapRuleToResponse(rule);
    }

    /**
     * Update a personalization rule.
     */
    @Transactional
    public PersonalizationRuleResponse updateRule(UUID organizationId, UUID ruleId, CreatePersonalizationRuleRequest request) {
        PersonalizationRule rule = ruleRepository.findByIdAndOrganizationId(ruleId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));

        if (request.getName() != null) {
            rule.setName(request.getName());
        }
        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }
        if (request.getIsEnabled() != null) {
            rule.setIsEnabled(request.getIsEnabled());
        }
        if (request.getPriority() != null) {
            rule.setPriority(request.getPriority());
        }
        if (request.getConditions() != null) {
            rule.setConditions(request.getConditions());
        }
        if (request.getTargetPages() != null) {
            rule.setTargetPages(request.getTargetPages());
        }
        if (request.getChanges() != null) {
            rule.setChanges(request.getChanges());
        }
        if (request.getStartDate() != null) {
            rule.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            rule.setEndDate(request.getEndDate());
        }

        rule = ruleRepository.save(rule);
        log.info("Updated personalization rule {}", ruleId);

        return mapRuleToResponse(rule);
    }

    /**
     * Toggle a rule's enabled status.
     */
    @Transactional
    public PersonalizationRuleResponse toggleRule(UUID organizationId, UUID ruleId) {
        PersonalizationRule rule = ruleRepository.findByIdAndOrganizationId(ruleId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));

        rule.setIsEnabled(!rule.getIsEnabled());
        rule = ruleRepository.save(rule);
        log.info("Toggled personalization rule {} to {}", ruleId, rule.getIsEnabled());

        return mapRuleToResponse(rule);
    }

    /**
     * Delete a personalization rule.
     */
    @Transactional
    public void deleteRule(UUID organizationId, UUID ruleId) {
        PersonalizationRule rule = ruleRepository.findByIdAndOrganizationId(ruleId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));

        ruleRepository.delete(rule);
        log.info("Deleted personalization rule {}", ruleId);
    }

    /**
     * Reorder rules by priority.
     */
    @Transactional
    public List<PersonalizationRuleResponse> reorderRules(UUID organizationId, List<UUID> ruleIds) {
        List<PersonalizationRule> rules = new ArrayList<>();
        int priority = 100;

        for (UUID ruleId : ruleIds) {
            PersonalizationRule rule = ruleRepository.findByIdAndOrganizationId(ruleId, organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + ruleId));
            rule.setPriority(priority--);
            rules.add(rule);
        }

        ruleRepository.saveAll(rules);
        log.info("Reordered {} personalization rules", rules.size());

        return rules.stream().map(this::mapRuleToResponse).collect(Collectors.toList());
    }

    /**
     * Evaluate rules for a visitor and get applicable changes.
     */
    @Transactional
    public List<Map<String, Object>> evaluateRules(UUID websiteId, String pageUrl, Map<String, Object> visitorContext) {
        List<PersonalizationRule> activeRules = ruleRepository.findActiveRulesByWebsite(websiteId);
        List<Map<String, Object>> allChanges = new ArrayList<>();

        for (PersonalizationRule rule : activeRules) {
            // Check if page matches
            if (!matchesPage(rule.getTargetPages(), pageUrl)) {
                continue;
            }

            // Evaluate conditions
            if (evaluateConditions(rule.getConditions(), visitorContext)) {
                allChanges.addAll(rule.getChanges());

                // Track impression
                rule.setImpressions(rule.getImpressions() + 1);
                ruleRepository.save(rule);
            }
        }

        return allChanges;
    }

    /**
     * Track a conversion for personalization rules.
     */
    @Transactional
    public void trackConversion(UUID websiteId, List<UUID> appliedRuleIds) {
        for (UUID ruleId : appliedRuleIds) {
            ruleRepository.findById(ruleId).ifPresent(rule -> {
                rule.setConversions(rule.getConversions() + 1);
                ruleRepository.save(rule);
            });
        }
    }

    /**
     * Get segments for an organization.
     */
    @Transactional(readOnly = true)
    public Page<PersonalizationSegment> getSegments(UUID organizationId, Pageable pageable) {
        return segmentRepository.findByOrganizationIdOrderByNameAsc(organizationId, pageable);
    }

    /**
     * Create a segment.
     */
    @Transactional
    public PersonalizationSegment createSegment(UUID organizationId, String name, String description,
            SegmentType type, List<Map<String, Object>> conditions) {
        PersonalizationSegment segment = PersonalizationSegment.builder()
                .organizationId(organizationId)
                .name(name)
                .description(description)
                .segmentType(type)
                .conditions(conditions)
                .build();

        segment = segmentRepository.save(segment);
        log.info("Created segment {} for organization {}", segment.getId(), organizationId);

        return segment;
    }

    /**
     * Delete a segment.
     */
    @Transactional
    public void deleteSegment(UUID organizationId, UUID segmentId) {
        PersonalizationSegment segment = segmentRepository.findByIdAndOrganizationId(segmentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Segment not found"));

        segmentRepository.delete(segment);
        log.info("Deleted segment {}", segmentId);
    }

    // Private helper methods

    private boolean matchesPage(List<String> targetPages, String pageUrl) {
        if (targetPages == null || targetPages.isEmpty() || targetPages.contains("*")) {
            return true;
        }

        for (String pattern : targetPages) {
            if (pattern.endsWith("*")) {
                if (pageUrl.startsWith(pattern.substring(0, pattern.length() - 1))) {
                    return true;
                }
            } else if (pageUrl.equals(pattern) || pageUrl.matches(pattern)) {
                return true;
            }
        }

        return false;
    }

    private boolean evaluateConditions(List<Map<String, Object>> conditions, Map<String, Object> context) {
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }

        for (Map<String, Object> condition : conditions) {
            String type = (String) condition.get("type");
            String operator = (String) condition.get("operator");
            Object value = condition.get("value");

            Object contextValue = context.get(type);
            if (!evaluateCondition(contextValue, operator, value)) {
                return false;
            }
        }

        return true;
    }

    private boolean evaluateCondition(Object contextValue, String operator, Object expectedValue) {
        if (contextValue == null) {
            return operator.equals("not_exists") || operator.equals("is_empty");
        }

        String contextStr = contextValue.toString();
        String expectedStr = expectedValue != null ? expectedValue.toString() : "";

        switch (operator) {
            case "equals":
                return contextStr.equals(expectedStr);
            case "not_equals":
                return !contextStr.equals(expectedStr);
            case "contains":
                return contextStr.contains(expectedStr);
            case "not_contains":
                return !contextStr.contains(expectedStr);
            case "starts_with":
                return contextStr.startsWith(expectedStr);
            case "ends_with":
                return contextStr.endsWith(expectedStr);
            case "regex":
                return contextStr.matches(expectedStr);
            case "greater_than":
                return Double.parseDouble(contextStr) > Double.parseDouble(expectedStr);
            case "less_than":
                return Double.parseDouble(contextStr) < Double.parseDouble(expectedStr);
            case "in":
                if (expectedValue instanceof List) {
                    return ((List<?>) expectedValue).contains(contextStr);
                }
                return false;
            case "not_in":
                if (expectedValue instanceof List) {
                    return !((List<?>) expectedValue).contains(contextStr);
                }
                return true;
            case "exists":
                return true;
            case "not_exists":
                return false;
            default:
                return false;
        }
    }

    private PersonalizationRuleResponse mapRuleToResponse(PersonalizationRule rule) {
        return PersonalizationRuleResponse.builder()
                .id(rule.getId())
                .organizationId(rule.getOrganizationId())
                .websiteId(rule.getWebsiteId())
                .name(rule.getName())
                .description(rule.getDescription())
                .isEnabled(rule.getIsEnabled())
                .priority(rule.getPriority())
                .conditions(rule.getConditions())
                .targetPages(rule.getTargetPages())
                .changes(rule.getChanges())
                .startDate(rule.getStartDate())
                .endDate(rule.getEndDate())
                .impressions(rule.getImpressions())
                .conversions(rule.getConversions())
                .conversionRate(rule.getConversionRate())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .createdBy(rule.getCreatedBy())
                .build();
    }
}
