package com.growlyt.module.assistant;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.*;
import com.growlyt.module.assistant.repository.*;
import com.growlyt.module.assistant.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AIFunctionCallingService.
 */
@ExtendWith(MockitoExtension.class)
class AIFunctionCallingServiceTest {

    @Mock
    private AssistantActionRepository actionRepository;

    @Mock
    private AssistantMapper mapper;

    @InjectMocks
    private AIFunctionCallingService functionCallingService;

    private UUID orgId;
    private UUID userId;
    private UUID actionId;
    private UUID conversationId;
    private UUID messageId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        userId = UUID.randomUUID();
        actionId = UUID.randomUUID();
        conversationId = UUID.randomUUID();
        messageId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Create Action Tests")
    class CreateActionTests {

        @Test
        @DisplayName("Should create low-risk action")
        void shouldCreateLowRiskAction() {
            // Arrange
            String actionType = "fetch_analytics";
            Map<String, Object> parameters = Map.of("dateRange", "last_30_days");

            AssistantAction savedAction = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .conversationId(conversationId)
                    .messageId(messageId)
                    .actionType(actionType)
                    .riskLevel("low")
                    .status("pending")
                    .build();

            when(actionRepository.save(any(AssistantAction.class))).thenReturn(savedAction);
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder()
                    .id(actionId)
                    .actionType(actionType)
                    .riskLevel("low")
                    .status("pending")
                    .build());

            // Act
            ActionResponse result = functionCallingService.createAction(
                    orgId, conversationId, messageId, actionType, parameters, "Fetch analytics data");

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getActionType()).isEqualTo(actionType);
            assertThat(result.getRiskLevel()).isEqualTo("low");
            verify(actionRepository).save(any(AssistantAction.class));
        }

        @Test
        @DisplayName("Should create high-risk action")
        void shouldCreateHighRiskAction() {
            // Arrange
            String actionType = "publish_content";
            Map<String, Object> parameters = Map.of("contentId", UUID.randomUUID().toString());

            AssistantAction savedAction = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .conversationId(conversationId)
                    .messageId(messageId)
                    .actionType(actionType)
                    .riskLevel("high")
                    .status("pending")
                    .build();

            when(actionRepository.save(any(AssistantAction.class))).thenReturn(savedAction);
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder()
                    .id(actionId)
                    .actionType(actionType)
                    .riskLevel("high")
                    .status("pending")
                    .build());

            // Act
            ActionResponse result = functionCallingService.createAction(
                    orgId, conversationId, messageId, actionType, parameters, "Publish content");

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isEqualTo("high");
        }
    }

    @Nested
    @DisplayName("Confirm Action Tests")
    class ConfirmActionTests {

        @Test
        @DisplayName("Should confirm pending action")
        void shouldConfirmPendingAction() {
            // Arrange
            AssistantAction action = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .status("pending")
                    .actionType("create_content")
                    .build();

            ActionConfirmRequest request = ActionConfirmRequest.builder()
                    .confirmed(true)
                    .build();

            when(actionRepository.findByIdAndOrganizationId(actionId, orgId))
                    .thenReturn(Optional.of(action));
            when(actionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder()
                    .id(actionId)
                    .status("confirmed")
                    .build());

            // Act
            ActionResponse result = functionCallingService.confirmAction(orgId, actionId, request);

            // Assert
            assertThat(result).isNotNull();
            assertThat(action.getStatus()).isEqualTo("confirmed");
            assertThat(action.getConfirmedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should confirm action with modified parameters")
        void shouldConfirmWithModifiedParameters() {
            // Arrange
            Map<String, Object> originalParams = Map.of("title", "Original Title");
            Map<String, Object> modifiedParams = Map.of("title", "Modified Title");

            AssistantAction action = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .status("pending")
                    .actionType("create_content")
                    .parameters(originalParams)
                    .build();

            ActionConfirmRequest request = ActionConfirmRequest.builder()
                    .confirmed(true)
                    .modifiedParameters(modifiedParams)
                    .build();

            when(actionRepository.findByIdAndOrganizationId(actionId, orgId))
                    .thenReturn(Optional.of(action));
            when(actionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder()
                    .id(actionId)
                    .status("confirmed")
                    .build());

            // Act
            functionCallingService.confirmAction(orgId, actionId, request);

            // Assert
            assertThat(action.getParameters()).isEqualTo(modifiedParams);
        }

        @Test
        @DisplayName("Should throw exception when action not found")
        void shouldThrowWhenActionNotFound() {
            // Arrange
            ActionConfirmRequest request = ActionConfirmRequest.builder()
                    .confirmed(true)
                    .build();

            when(actionRepository.findByIdAndOrganizationId(actionId, orgId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> functionCallingService.confirmAction(orgId, actionId, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Action not found");
        }

        @Test
        @DisplayName("Should throw exception for non-pending action")
        void shouldThrowForNonPendingAction() {
            // Arrange
            AssistantAction action = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .status("completed")
                    .build();

            ActionConfirmRequest request = ActionConfirmRequest.builder()
                    .confirmed(true)
                    .build();

            when(actionRepository.findByIdAndOrganizationId(actionId, orgId))
                    .thenReturn(Optional.of(action));

            // Act & Assert
            assertThatThrownBy(() -> functionCallingService.confirmAction(orgId, actionId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("not in pending status");
        }
    }

    @Nested
    @DisplayName("Cancel Action Tests")
    class CancelActionTests {

        @Test
        @DisplayName("Should cancel pending action")
        void shouldCancelPendingAction() {
            // Arrange
            AssistantAction action = AssistantAction.builder()
                    .id(actionId)
                    .organizationId(orgId)
                    .status("pending")
                    .build();

            when(actionRepository.findByIdAndOrganizationId(actionId, orgId))
                    .thenReturn(Optional.of(action));
            when(actionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder()
                    .id(actionId)
                    .status("cancelled")
                    .build());

            // Act
            ActionResponse result = functionCallingService.cancelAction(orgId, actionId, "Changed my mind");

            // Assert
            assertThat(result).isNotNull();
            assertThat(action.getStatus()).isEqualTo("cancelled");
        }
    }

    @Nested
    @DisplayName("Get Pending Actions Tests")
    class GetPendingActionsTests {

        @Test
        @DisplayName("Should get pending actions for conversation")
        void shouldGetPendingActionsForConversation() {
            // Arrange
            List<AssistantAction> actions = List.of(
                    AssistantAction.builder().id(UUID.randomUUID()).status("pending").build(),
                    AssistantAction.builder().id(UUID.randomUUID()).status("pending").build()
            );

            when(actionRepository.findPendingByConversation(conversationId))
                    .thenReturn(actions);
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder().build());

            // Act
            List<ActionResponse> result = functionCallingService.getPendingActions(conversationId);

            // Assert
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Should get all pending actions for user")
        void shouldGetAllPendingActionsForUser() {
            // Arrange
            List<AssistantAction> actions = List.of(
                    AssistantAction.builder().id(UUID.randomUUID()).status("pending").build()
            );
            Page<AssistantAction> page = new PageImpl<>(actions);

            when(actionRepository.findByOrganizationIdAndStatus(eq(orgId), eq("pending"), any()))
                    .thenReturn(page);
            when(mapper.toActionResponse(any())).thenReturn(ActionResponse.builder().build());

            // Act
            Page<ActionResponse> result = functionCallingService.getPendingActionsForOrg(
                    orgId, PageRequest.of(0, 10));

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Risk Assessment Tests")
    class RiskAssessmentTests {

        @Test
        @DisplayName("Should assess fetch actions as low risk")
        void shouldAssessFetchActionsAsLowRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("fetch_analytics");

            // Assert
            assertThat(riskLevel).isEqualTo("low");
        }

        @Test
        @DisplayName("Should assess get actions as low risk")
        void shouldAssessGetActionsAsLowRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("get_keyword_data");

            // Assert
            assertThat(riskLevel).isEqualTo("low");
        }

        @Test
        @DisplayName("Should assess update actions as medium risk")
        void shouldAssessUpdateActionsAsMediumRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("update_content");

            // Assert
            assertThat(riskLevel).isEqualTo("medium");
        }

        @Test
        @DisplayName("Should assess create actions as medium risk")
        void shouldAssessCreateActionsAsMediumRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("create_lead");

            // Assert
            assertThat(riskLevel).isEqualTo("medium");
        }

        @Test
        @DisplayName("Should assess publish actions as high risk")
        void shouldAssessPublishActionsAsHighRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("publish_content");

            // Assert
            assertThat(riskLevel).isEqualTo("high");
        }

        @Test
        @DisplayName("Should assess delete actions as high risk")
        void shouldAssessDeleteActionsAsHighRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("delete_campaign");

            // Assert
            assertThat(riskLevel).isEqualTo("high");
        }

        @Test
        @DisplayName("Should assess send actions as high risk")
        void shouldAssessSendActionsAsHighRisk() {
            // Act
            String riskLevel = functionCallingService.assessRiskLevel("send_email");

            // Assert
            assertThat(riskLevel).isEqualTo("high");
        }
    }
}
