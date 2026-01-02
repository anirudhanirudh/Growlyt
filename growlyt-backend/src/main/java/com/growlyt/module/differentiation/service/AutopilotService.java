package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.AutopilotConfig;
import com.growlyt.module.differentiation.entity.AutopilotExecution;
import com.growlyt.module.differentiation.entity.AutopilotRule;
import com.growlyt.module.differentiation.repository.AutopilotConfigRepository;
import com.growlyt.module.differentiation.repository.AutopilotExecutionRepository;
import com.growlyt.module.differentiation.repository.AutopilotRuleRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for autopilot mode management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AutopilotService {

    private final AutopilotConfigRepository autopilotConfigRepository;
    private final AutopilotRuleRepository autopilotRuleRepository;
    private final AutopilotExecutionRepository autopilotExecutionRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    /**
     * Get autopilot configuration for an organization.
     */
    @Transactional(readOnly = true)
    public AutopilotConfigResponse getConfig(UUID organizationId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createDefaultConfig(organizationId));

        return mapToConfigResponse(config);
    }

    /**
     * Update autopilot configuration.
     */
    @Transactional
    public AutopilotConfigResponse updateConfig(UUID organizationId, UpdateAutopilotConfigRequest request, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createDefaultConfig(organizationId));

        // Update fields
        if (request.getIsEnabled() != null) {
            config.setIsEnabled(request.getIsEnabled());
        }
        if (request.getName() != null) {
            config.setName(request.getName());
        }
        if (request.getTargetArticlesPerMonth() != null) {
            config.setTargetArticlesPerMonth(request.getTargetArticlesPerMonth());
        }
        if (request.getContentTypes() != null) {
            config.setContentTypes(request.getContentTypes());
        }
        if (request.getMinWordCount() != null) {
            config.setMinWordCount(request.getMinWordCount());
        }
        if (request.getMaxWordCount() != null) {
            config.setMaxWordCount(request.getMaxWordCount());
        }
        if (request.getTone() != null) {
            config.setTone(request.getTone());
        }
        if (request.getKeywordSource() != null) {
            config.setKeywordSource(request.getKeywordSource());
        }
        if (request.getMinSearchVolume() != null) {
            config.setMinSearchVolume(request.getMinSearchVolume());
        }
        if (request.getMaxKeywordDifficulty() != null) {
            config.setMaxKeywordDifficulty(request.getMaxKeywordDifficulty());
        }
        if (request.getExcludeKeywords() != null) {
            config.setExcludeKeywords(request.getExcludeKeywords().toArray(new String[0]));
        }
        if (request.getMinSeoScore() != null) {
            config.setMinSeoScore(request.getMinSeoScore());
        }
        if (request.getRequireHumanReview() != null) {
            config.setRequireHumanReview(request.getRequireHumanReview());
        }
        if (request.getAutoPublishThreshold() != null) {
            config.setAutoPublishThreshold(request.getAutoPublishThreshold());
        }
        if (request.getPreferredPublishDays() != null) {
            config.setPreferredPublishDays(request.getPreferredPublishDays());
        }
        if (request.getPreferredPublishTime() != null) {
            config.setPreferredPublishTime(request.getPreferredPublishTime());
        }
        if (request.getTimezone() != null) {
            config.setTimezone(request.getTimezone());
        }
        if (request.getNotifyOnDraft() != null) {
            config.setNotifyOnDraft(request.getNotifyOnDraft());
        }
        if (request.getNotifyOnPublish() != null) {
            config.setNotifyOnPublish(request.getNotifyOnPublish());
        }
        if (request.getNotificationEmails() != null) {
            config.setNotificationEmails(request.getNotificationEmails().toArray(new String[0]));
        }
        if (request.getSlackWebhookUrl() != null) {
            config.setSlackWebhookUrl(request.getSlackWebhookUrl());
        }
        if (request.getMonthlyBudgetTokens() != null) {
            config.setMonthlyBudgetTokens(request.getMonthlyBudgetTokens());
        }
        if (request.getMonthlyBudgetDollars() != null) {
            config.setMonthlyBudgetDollars(request.getMonthlyBudgetDollars());
        }

        config = autopilotConfigRepository.save(config);

        auditService.logAsync("AutopilotConfig", config.getId(), "UPDATE", userId.toString(),
                Map.of("enabled", config.getIsEnabled()));

        log.info("Autopilot config updated for organization {}", organizationId);

        return mapToConfigResponse(config);
    }

    /**
     * Get rules for an autopilot configuration.
     */
    @Transactional(readOnly = true)
    public List<AutopilotRuleResponse> getRules(UUID organizationId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("AutopilotConfig", "organizationId", organizationId));

        List<AutopilotRule> rules = autopilotRuleRepository.findByAutopilotConfig_IdOrderByPriorityAsc(config.getId());

        return rules.stream()
                .map(this::mapToRuleResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create a new autopilot rule.
     */
    @Transactional
    public AutopilotRuleResponse createRule(UUID organizationId, CreateAutopilotRuleRequest request, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("AutopilotConfig", "organizationId", organizationId));

        AutopilotRule rule = AutopilotRule.builder()
                .autopilotConfig(config)
                .name(request.getName())
                .description(request.getDescription())
                .conditionType(AutopilotRule.ConditionType.valueOf(request.getConditionType()))
                .conditionConfig(request.getConditionConfig())
                .actionType(AutopilotRule.ActionType.valueOf(request.getActionType()))
                .actionConfig(request.getActionConfig())
                .priority(request.getPriority() != null ? request.getPriority() : 100)
                .isEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : true)
                .build();

        rule = autopilotRuleRepository.save(rule);

        auditService.logAsync("AutopilotRule", rule.getId(), "CREATE", userId.toString(),
                Map.of("name", rule.getName()));

        log.info("Autopilot rule {} created for organization {}", rule.getId(), organizationId);

        return mapToRuleResponse(rule);
    }

    /**
     * Delete an autopilot rule.
     */
    @Transactional
    public void deleteRule(UUID organizationId, UUID ruleId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotRule rule = autopilotRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("AutopilotRule", "id", ruleId));

        // Verify rule belongs to this organization
        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("AutopilotConfig", "organizationId", organizationId));

        if (!rule.getAutopilotConfig().getId().equals(config.getId())) {
            throw new BusinessException("RULE_NOT_FOUND", "Rule not found for this organization");
        }

        autopilotRuleRepository.delete(rule);

        auditService.logAsync("AutopilotRule", ruleId, "DELETE", userId.toString(), Map.of());

        log.info("Autopilot rule {} deleted for organization {}", ruleId, organizationId);
    }

    /**
     * Get execution history.
     */
    @Transactional(readOnly = true)
    public Page<AutopilotExecutionResponse> getExecutions(UUID organizationId, UUID userId, Pageable pageable) {
        verifyOrganizationAccess(organizationId, userId);

        Page<AutopilotExecution> executions = autopilotExecutionRepository
                .findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable);

        return executions.map(this::mapToExecutionResponse);
    }

    /**
     * Manually trigger autopilot execution.
     */
    @Transactional
    public AutopilotExecutionResponse triggerExecution(UUID organizationId, UUID userId) {
        verifyOrganizationAccess(organizationId, userId);

        AutopilotConfig config = autopilotConfigRepository.findByOrganization_Id(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("AutopilotConfig", "organizationId", organizationId));

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        // Create execution record
        AutopilotExecution execution = AutopilotExecution.builder()
                .autopilotConfig(config)
                .organization(organization)
                .executionType(AutopilotExecution.ExecutionType.MANUAL)
                .status(AutopilotExecution.Status.PENDING)
                .build();

        execution = autopilotExecutionRepository.save(execution);

        // In a real implementation, this would trigger async content generation
        // For now, we just mark it as pending

        auditService.logAsync("AutopilotExecution", execution.getId(), "TRIGGER", userId.toString(), Map.of());

        log.info("Manual autopilot execution triggered for organization {}", organizationId);

        return mapToExecutionResponse(execution);
    }

    // Helper methods

    private void verifyOrganizationAccess(UUID organizationId, UUID userId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new ResourceNotFoundException("Organization", "id", organizationId);
        }
    }

    private AutopilotConfig createDefaultConfig(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        AutopilotConfig config = AutopilotConfig.builder()
                .organization(organization)
                .isEnabled(false)
                .name("Default Autopilot")
                .build();

        return autopilotConfigRepository.save(config);
    }

    private AutopilotConfigResponse mapToConfigResponse(AutopilotConfig config) {
        // Calculate articles this month
        Instant startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        long articlesThisMonth = autopilotExecutionRepository.countCompletedSince(config.getId(), startOfMonth);

        return AutopilotConfigResponse.builder()
                .id(config.getId())
                .organizationId(config.getOrganization().getId())
                .isEnabled(config.getIsEnabled())
                .name(config.getName())
                .targetArticlesPerMonth(config.getTargetArticlesPerMonth())
                .contentTypes(config.getContentTypes())
                .minWordCount(config.getMinWordCount())
                .maxWordCount(config.getMaxWordCount())
                .tone(config.getTone())
                .keywordSource(config.getKeywordSource())
                .minSearchVolume(config.getMinSearchVolume())
                .maxKeywordDifficulty(config.getMaxKeywordDifficulty())
                .excludeKeywords(config.getExcludeKeywords() != null ? Arrays.asList(config.getExcludeKeywords()) : List.of())
                .minSeoScore(config.getMinSeoScore())
                .requireHumanReview(config.getRequireHumanReview())
                .autoPublishThreshold(config.getAutoPublishThreshold())
                .preferredPublishDays(config.getPreferredPublishDays())
                .preferredPublishTime(config.getPreferredPublishTime())
                .timezone(config.getTimezone())
                .notifyOnDraft(config.getNotifyOnDraft())
                .notifyOnPublish(config.getNotifyOnPublish())
                .notificationEmails(config.getNotificationEmails() != null ? Arrays.asList(config.getNotificationEmails()) : List.of())
                .slackWebhookUrl(config.getSlackWebhookUrl())
                .monthlyBudgetTokens(config.getMonthlyBudgetTokens())
                .monthlyBudgetDollars(config.getMonthlyBudgetDollars())
                .articlesGenerated(config.getArticlesGenerated())
                .articlesPublished(config.getArticlesPublished())
                .tokensUsed(config.getTokensUsed())
                .articlesThisMonth((int) articlesThisMonth)
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    private AutopilotRuleResponse mapToRuleResponse(AutopilotRule rule) {
        return AutopilotRuleResponse.builder()
                .id(rule.getId())
                .autopilotConfigId(rule.getAutopilotConfig().getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .conditionType(rule.getConditionType().name())
                .conditionConfig(rule.getConditionConfig())
                .actionType(rule.getActionType().name())
                .actionConfig(rule.getActionConfig())
                .priority(rule.getPriority())
                .isEnabled(rule.getIsEnabled())
                .timesTriggered(rule.getTimesTriggered())
                .lastTriggeredAt(rule.getLastTriggeredAt())
                .createdAt(rule.getCreatedAt())
                .build();
    }

    private AutopilotExecutionResponse mapToExecutionResponse(AutopilotExecution execution) {
        return AutopilotExecutionResponse.builder()
                .id(execution.getId())
                .autopilotConfigId(execution.getAutopilotConfig().getId())
                .organizationId(execution.getOrganization().getId())
                .executionType(execution.getExecutionType().name())
                .triggeredByRuleId(execution.getTriggeredByRule() != null ? execution.getTriggeredByRule().getId() : null)
                .triggeredByRuleName(execution.getTriggeredByRule() != null ? execution.getTriggeredByRule().getName() : null)
                .selectedKeyword(execution.getSelectedKeyword())
                .keywordSource(execution.getKeywordSource())
                .articleId(execution.getArticle() != null ? execution.getArticle().getId() : null)
                .articleTitle(execution.getArticle() != null ? execution.getArticle().getTitle() : null)
                .briefId(execution.getBrief() != null ? execution.getBrief().getId() : null)
                .status(execution.getStatus().name())
                .resultMessage(execution.getResultMessage())
                .tokensUsed(execution.getTokensUsed())
                .executionTimeMs(execution.getExecutionTimeMs())
                .seoScoreAchieved(execution.getSeoScoreAchieved())
                .qualityChecks(execution.getQualityChecks())
                .wasAutoPublished(execution.getWasAutoPublished())
                .startedAt(execution.getStartedAt())
                .completedAt(execution.getCompletedAt())
                .createdAt(execution.getCreatedAt())
                .build();
    }
}
