package com.growlyt.module.assistant.dto;

import com.growlyt.module.assistant.entity.*;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;

/**
 * MapStruct mapper for AI assistant entities.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AssistantMapper {

    // Conversation mappings
    @Named("fullConversation")
    ConversationResponse toConversationResponse(AssistantConversation conversation);

    @IterableMapping(qualifiedByName = "basicConversation")
    List<ConversationResponse> toConversationResponseList(List<AssistantConversation> conversations);

    @Named("basicConversation")
    @Mapping(target = "messages", ignore = true)
    @Mapping(target = "pendingActions", ignore = true)
    ConversationResponse toConversationResponseBasic(AssistantConversation conversation);

    // Message mappings
    MessageResponse toMessageResponse(AssistantMessage message);

    List<MessageResponse> toMessageResponseList(List<AssistantMessage> messages);

    // Action mappings
    ActionResponse toActionResponse(AssistantAction action);

    List<ActionResponse> toActionResponseList(List<AssistantAction> actions);

    // Suggestion mappings
    @Mapping(target = "type", source = "suggestionType")
    @Mapping(target = "suggestedActions", source = "suggestedActions", qualifiedByName = "mapSuggestedActions")
    SuggestionResponse toSuggestionResponse(AssistantSuggestion suggestion);

    List<SuggestionResponse> toSuggestionResponseList(List<AssistantSuggestion> suggestions);

    @Named("mapSuggestedActions")
    default List<SuggestionResponse.SuggestedAction> mapSuggestedActions(List<Map<String, Object>> actions) {
        if (actions == null) return List.of();
        return actions.stream()
                .map(action -> SuggestionResponse.SuggestedAction.builder()
                        .label((String) action.get("label"))
                        .action((String) action.get("action"))
                        .params((Map<String, Object>) action.get("params"))
                        .build())
                .toList();
    }

    // Preferences mappings
    PreferencesResponse toPreferencesResponse(AssistantPreferences preferences);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updatePreferencesFromRequest(PreferencesRequest request, @MappingTarget AssistantPreferences preferences);

    // Context mappings
    ContextResponse toContextResponse(AssistantContext context);

    List<ContextResponse> toContextResponseList(List<AssistantContext> contexts);

    // Feedback mappings
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "contextUpdates", ignore = true)
    @Mapping(target = "isProcessed", ignore = true)
    @Mapping(target = "processedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    AssistantFeedback toFeedbackEntity(FeedbackRequest request);

    // Convert action to pending action DTO
    default ChatResponse.PendingAction toPendingAction(AssistantAction action) {
        if (action == null) return null;
        return ChatResponse.PendingAction.builder()
                .id(action.getId())
                .type(action.getActionType())
                .name(action.getActionName())
                .description(action.getActionDescription())
                .parameters(action.getParameters())
                .riskLevel(action.getRiskLevel())
                .requiresConfirmation(action.getRequiresConfirmation())
                .build();
    }
}
