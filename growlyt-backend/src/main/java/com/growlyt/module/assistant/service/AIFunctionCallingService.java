package com.growlyt.module.assistant.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.AssistantAction;
import com.growlyt.module.assistant.repository.AssistantActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for AI function calling functionality.
 * Handles action creation, confirmation, and execution.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIFunctionCallingService {

    private final AssistantActionRepository actionRepository;
    private final AssistantMapper mapper;

    // Available functions that the AI can call
    private static final Map<String, FunctionDefinition> AVAILABLE_FUNCTIONS = Map.of(
            "get_analytics_summary", new FunctionDefinition(
                    "get_analytics_summary",
                    "Get summary of key marketing metrics",
                    "low",
                    false,
                    List.of("period", "metrics")
            ),
            "get_keyword_rankings", new FunctionDefinition(
                    "get_keyword_rankings",
                    "Get current keyword ranking positions",
                    "low",
                    false,
                    List.of("limit", "filter")
            ),
            "get_content_performance", new FunctionDefinition(
                    "get_content_performance",
                    "Get performance metrics for content",
                    "low",
                    false,
                    List.of("limit", "sortBy")
            ),
            "create_content_brief", new FunctionDefinition(
                    "create_content_brief",
                    "Create a new content brief",
                    "medium",
                    true,
                    List.of("title", "keyword", "outline")
            ),
            "schedule_social_post", new FunctionDefinition(
                    "schedule_social_post",
                    "Schedule a social media post",
                    "medium",
                    true,
                    List.of("platform", "content", "scheduledAt")
            ),
            "run_report", new FunctionDefinition(
                    "run_report",
                    "Generate a marketing report",
                    "low",
                    false,
                    List.of("reportType", "dateRange")
            )
    );

    /**
     * Parse AI response and create action if function call is detected.
     */
    public ChatResponse.PendingAction parseAndCreateAction(UUID organizationId, UUID conversationId,
                                                            UUID messageId, String aiResponse) {
        // Look for action patterns in the response
        ActionParseResult parseResult = parseActionFromResponse(aiResponse);

        if (parseResult == null) {
            return null;
        }

        // Create the action
        AssistantAction action = createAction(
                organizationId,
                conversationId,
                messageId,
                parseResult.actionType(),
                parseResult.actionName(),
                parseResult.description(),
                parseResult.parameters(),
                parseResult.riskLevel(),
                parseResult.requiresConfirmation()
        );

        return mapper.toPendingAction(action);
    }

    /**
     * Create an action.
     */
    @Transactional
    public AssistantAction createAction(UUID organizationId, UUID conversationId, UUID messageId,
                                         String actionType, String actionName, String description,
                                         Map<String, Object> parameters, String riskLevel,
                                         boolean requiresConfirmation) {
        AssistantAction action = AssistantAction.builder()
                .organizationId(organizationId)
                .conversationId(conversationId)
                .messageId(messageId)
                .actionType(actionType)
                .actionName(actionName)
                .actionDescription(description)
                .parameters(parameters)
                .riskLevel(riskLevel)
                .requiresConfirmation(requiresConfirmation)
                .status(requiresConfirmation ? "pending" : "confirmed")
                .build();

        action = actionRepository.save(action);

        // Auto-execute low-risk actions
        if (!requiresConfirmation) {
            executeAction(action);
        }

        return action;
    }

    /**
     * Confirm and execute an action.
     */
    @Transactional
    public ActionResponse confirmAction(UUID organizationId, UUID actionId,
                                         UUID userId, ActionConfirmRequest request) {
        AssistantAction action = actionRepository.findByIdAndOrganizationId(actionId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Action not found"));

        if (!action.isPending()) {
            throw new ValidationException("Action is not pending confirmation");
        }

        // Apply any modifications
        if (request != null && request.getModifications() != null && !request.getModifications().isEmpty()) {
            Map<String, Object> updatedParams = new HashMap<>(action.getParameters());
            updatedParams.putAll(request.getModifications());
            action.setParameters(updatedParams);
        }

        // Update status
        action.setStatus("confirmed");
        action.setConfirmedBy(userId);
        action.setConfirmedAt(Instant.now());
        action = actionRepository.save(action);

        // Execute the action
        executeAction(action);

        return mapper.toActionResponse(action);
    }

    /**
     * Cancel an action.
     */
    @Transactional
    public ActionResponse cancelAction(UUID organizationId, UUID actionId) {
        AssistantAction action = actionRepository.findByIdAndOrganizationId(actionId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Action not found"));

        if (!action.isPending()) {
            throw new ValidationException("Action is not pending");
        }

        action.setStatus("cancelled");
        action = actionRepository.save(action);

        return mapper.toActionResponse(action);
    }

    /**
     * Get pending actions for a conversation.
     */
    public List<ActionResponse> getPendingActions(UUID conversationId) {
        List<AssistantAction> actions = actionRepository
                .findByConversationIdAndStatusOrderByCreatedAtAsc(conversationId, "pending");
        return mapper.toActionResponseList(actions);
    }

    /**
     * Get actions awaiting confirmation for an organization.
     */
    public List<ActionResponse> getActionsAwaitingConfirmation(UUID organizationId) {
        List<AssistantAction> actions = actionRepository.findActionsAwaitingConfirmation(organizationId);
        return mapper.toActionResponseList(actions);
    }

    /**
     * Get available functions for the AI.
     */
    public List<Map<String, Object>> getAvailableFunctions() {
        return AVAILABLE_FUNCTIONS.values().stream()
                .map(fd -> {
                    Map<String, Object> func = new HashMap<>();
                    func.put("name", fd.name());
                    func.put("description", fd.description());
                    func.put("parameters", fd.requiredParams());
                    return func;
                })
                .toList();
    }

    // ============================================
    // Private Helper Methods
    // ============================================

    private ActionParseResult parseActionFromResponse(String response) {
        // Pattern matching for common action requests in AI responses
        String lowerResponse = response.toLowerCase();

        // Check for content brief creation
        if (lowerResponse.contains("create") && lowerResponse.contains("content brief")) {
            return parseContentBriefAction(response);
        }

        // Check for social post scheduling
        if (lowerResponse.contains("schedule") && lowerResponse.contains("post")) {
            return parseSocialPostAction(response);
        }

        // Check for report generation
        if (lowerResponse.contains("generate") && lowerResponse.contains("report")) {
            return parseReportAction(response);
        }

        return null;
    }

    private ActionParseResult parseContentBriefAction(String response) {
        Map<String, Object> params = new HashMap<>();

        // Extract title (look for quoted text or "Title:" pattern)
        Pattern titlePattern = Pattern.compile("(?:title|article)[:\\s]+[\"']?([^\"'\\n]+)[\"']?", Pattern.CASE_INSENSITIVE);
        Matcher titleMatcher = titlePattern.matcher(response);
        if (titleMatcher.find()) {
            params.put("title", titleMatcher.group(1).trim());
        }

        // Extract keyword
        Pattern keywordPattern = Pattern.compile("(?:keyword|target)[:\\s]+[\"']?([^\"'\\n,]+)[\"']?", Pattern.CASE_INSENSITIVE);
        Matcher keywordMatcher = keywordPattern.matcher(response);
        if (keywordMatcher.find()) {
            params.put("targetKeyword", keywordMatcher.group(1).trim());
        }

        // Extract word count if mentioned
        Pattern wordPattern = Pattern.compile("(\\d[,\\d]*)[\\s-]*words?", Pattern.CASE_INSENSITIVE);
        Matcher wordMatcher = wordPattern.matcher(response);
        if (wordMatcher.find()) {
            params.put("estimatedLength", Integer.parseInt(wordMatcher.group(1).replace(",", "")));
        }

        return new ActionParseResult(
                "create_content_brief",
                "Create Content Brief",
                "Create a new content brief for article creation",
                params,
                "medium",
                true
        );
    }

    private ActionParseResult parseSocialPostAction(String response) {
        Map<String, Object> params = new HashMap<>();

        // Extract platform
        if (response.toLowerCase().contains("linkedin")) {
            params.put("platform", "linkedin");
        } else if (response.toLowerCase().contains("twitter") || response.toLowerCase().contains("x.com")) {
            params.put("platform", "twitter");
        } else if (response.toLowerCase().contains("facebook")) {
            params.put("platform", "facebook");
        } else if (response.toLowerCase().contains("instagram")) {
            params.put("platform", "instagram");
        }

        return new ActionParseResult(
                "schedule_social_post",
                "Schedule Social Post",
                "Schedule a social media post",
                params,
                "medium",
                true
        );
    }

    private ActionParseResult parseReportAction(String response) {
        Map<String, Object> params = new HashMap<>();

        String lowerResponse = response.toLowerCase();

        // Determine report type
        if (lowerResponse.contains("weekly")) {
            params.put("reportType", "weekly_summary");
            params.put("dateRange", "last_7_days");
        } else if (lowerResponse.contains("monthly")) {
            params.put("reportType", "monthly_performance");
            params.put("dateRange", "last_30_days");
        } else if (lowerResponse.contains("quarterly")) {
            params.put("reportType", "quarterly_review");
            params.put("dateRange", "last_quarter");
        } else {
            params.put("reportType", "custom");
            params.put("dateRange", "last_30_days");
        }

        return new ActionParseResult(
                "run_report",
                "Generate Report",
                "Generate a marketing performance report",
                params,
                "low",
                false
        );
    }

    private void executeAction(AssistantAction action) {
        long startTime = System.currentTimeMillis();
        action.setStatus("executing");
        action.setExecutedAt(Instant.now());

        try {
            Map<String, Object> result = switch (action.getActionType()) {
                case "get_analytics_summary" -> executeGetAnalytics(action.getParameters());
                case "get_keyword_rankings" -> executeGetKeywordRankings(action.getParameters());
                case "get_content_performance" -> executeGetContentPerformance(action.getParameters());
                case "create_content_brief" -> executeCreateContentBrief(action.getParameters());
                case "schedule_social_post" -> executeScheduleSocialPost(action.getParameters());
                case "run_report" -> executeRunReport(action.getParameters());
                default -> Map.of("message", "Unknown action type");
            };

            action.setStatus("completed");
            action.setResult(result);
            action.setCompletedAt(Instant.now());
            action.setExecutionTimeMs((int) (System.currentTimeMillis() - startTime));

        } catch (Exception e) {
            log.error("Error executing action: {}", action.getId(), e);
            action.setStatus("failed");
            action.setErrorMessage(e.getMessage());
        }

        actionRepository.save(action);
    }

    // Mock implementations for action execution
    private Map<String, Object> executeGetAnalytics(Map<String, Object> params) {
        return Map.of(
                "success", true,
                "data", Map.of(
                        "totalTraffic", 32000,
                        "organicTraffic", 24000,
                        "trafficChange", 8.2,
                        "totalKeywords", 2100,
                        "top10Keywords", 180,
                        "avgPosition", 18.5
                )
        );
    }

    private Map<String, Object> executeGetKeywordRankings(Map<String, Object> params) {
        return Map.of(
                "success", true,
                "data", List.of(
                        Map.of("keyword", "startup accounting", "position", 3, "change", 2),
                        Map.of("keyword", "small business tax", "position", 7, "change", -1),
                        Map.of("keyword", "bookkeeping services", "position", 12, "change", 5)
                )
        );
    }

    private Map<String, Object> executeGetContentPerformance(Map<String, Object> params) {
        return Map.of(
                "success", true,
                "data", List.of(
                        Map.of("title", "Complete Guide to Business Taxes", "views", 5200, "leads", 23),
                        Map.of("title", "Startup Financial Planning 101", "views", 3100, "leads", 15)
                )
        );
    }

    private Map<String, Object> executeCreateContentBrief(Map<String, Object> params) {
        // In production, this would create an actual content brief
        String briefId = UUID.randomUUID().toString();
        return Map.of(
                "success", true,
                "briefId", briefId,
                "message", "Content brief created successfully",
                "links", List.of(
                        Map.of("label", "View Brief", "url", "/content/briefs/" + briefId),
                        Map.of("label", "View Calendar", "url", "/content/calendar")
                )
        );
    }

    private Map<String, Object> executeScheduleSocialPost(Map<String, Object> params) {
        String postId = UUID.randomUUID().toString();
        return Map.of(
                "success", true,
                "postId", postId,
                "message", "Social post scheduled successfully",
                "platform", params.getOrDefault("platform", "linkedin")
        );
    }

    private Map<String, Object> executeRunReport(Map<String, Object> params) {
        String reportId = UUID.randomUUID().toString();
        return Map.of(
                "success", true,
                "reportId", reportId,
                "message", "Report generated successfully",
                "reportUrl", "/analytics/reports/" + reportId
        );
    }

    // Record classes
    private record FunctionDefinition(
            String name,
            String description,
            String riskLevel,
            boolean requiresConfirmation,
            List<String> requiredParams
    ) {}

    private record ActionParseResult(
            String actionType,
            String actionName,
            String description,
            Map<String, Object> parameters,
            String riskLevel,
            boolean requiresConfirmation
    ) {}
}
