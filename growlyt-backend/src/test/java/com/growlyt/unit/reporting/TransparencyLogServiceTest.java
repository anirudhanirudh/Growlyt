package com.growlyt.unit.reporting;

import com.growlyt.module.reporting.dto.TransparencyLogRequest;
import com.growlyt.module.reporting.dto.TransparencyLogResponse;
import com.growlyt.module.reporting.dto.TransparencySummaryResponse;
import com.growlyt.module.reporting.dto.UpdateOutcomeRequest;
import com.growlyt.module.reporting.entity.ActionType;
import com.growlyt.module.reporting.entity.OutcomeStatus;
import com.growlyt.module.reporting.entity.TransparencyLog;
import com.growlyt.module.reporting.mapper.TransparencyLogMapper;
import com.growlyt.module.reporting.repository.TransparencyLogRepository;
import com.growlyt.module.reporting.service.TransparencyLogService;
import jakarta.persistence.EntityNotFoundException;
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
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransparencyLogService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TransparencyLogService Tests")
class TransparencyLogServiceTest {

    @Mock
    private TransparencyLogRepository logRepository;
    @Mock
    private TransparencyLogMapper logMapper;

    @InjectMocks
    private TransparencyLogService transparencyLogService;

    private UUID organizationId;
    private UUID logId;
    private TransparencyLog sampleLog;
    private TransparencyLogRequest sampleRequest;
    private TransparencyLogResponse sampleResponse;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        logId = UUID.randomUUID();

        sampleLog = TransparencyLog.builder()
                .id(logId)
                .organizationId(organizationId)
                .actionType(ActionType.SEO_FIX)
                .actionTitle("Fixed missing meta description")
                .actionDescription("Added meta description to homepage")
                .reasoning("Page was missing meta description which impacts SEO")
                .expectedOutcome("Improved search snippet display")
                .outcomeStatus(OutcomeStatus.PENDING)
                .performedAt(Instant.now())
                .createdBy("system")
                .dataPoints(Map.of("page_url", "/", "issue_id", "12345"))
                .createdAt(Instant.now())
                .build();

        sampleRequest = TransparencyLogRequest.builder()
                .actionType(ActionType.SEO_FIX)
                .actionTitle("Fixed missing meta description")
                .actionDescription("Added meta description to homepage")
                .reasoning("Page was missing meta description which impacts SEO")
                .expectedOutcome("Improved search snippet display")
                .dataPoints(Map.of("page_url", "/", "issue_id", "12345"))
                .build();

        sampleResponse = TransparencyLogResponse.builder()
                .id(logId)
                .organizationId(organizationId)
                .actionType(ActionType.SEO_FIX)
                .actionTitle("Fixed missing meta description")
                .actionDescription("Added meta description to homepage")
                .reasoning("Page was missing meta description which impacts SEO")
                .expectedOutcome("Improved search snippet display")
                .outcomeStatus(OutcomeStatus.PENDING)
                .performedAt(Instant.now())
                .createdBy("system")
                .dataPoints(Map.of("page_url", "/", "issue_id", "12345"))
                .build();
    }

    @Nested
    @DisplayName("logAction Tests")
    class LogActionTests {

        @Test
        @DisplayName("Should log action successfully with request")
        void shouldLogActionSuccessfullyWithRequest() {
            // Arrange
            when(logMapper.toEntity(any(TransparencyLogRequest.class))).thenReturn(sampleLog);
            when(logRepository.save(any(TransparencyLog.class))).thenReturn(sampleLog);
            when(logMapper.toResponse(any(TransparencyLog.class))).thenReturn(sampleResponse);

            // Act
            TransparencyLogResponse result = transparencyLogService.logAction(
                    organizationId, sampleRequest, "user123");

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getActionType()).isEqualTo(ActionType.SEO_FIX);
            assertThat(result.getActionTitle()).isEqualTo("Fixed missing meta description");
            verify(logRepository).save(any(TransparencyLog.class));
        }

        @Test
        @DisplayName("Should set createdBy to system when null")
        void shouldSetCreatedByToSystemWhenNull() {
            // Arrange
            when(logMapper.toEntity(any(TransparencyLogRequest.class))).thenReturn(sampleLog);
            when(logRepository.save(any(TransparencyLog.class))).thenReturn(sampleLog);
            when(logMapper.toResponse(any(TransparencyLog.class))).thenReturn(sampleResponse);

            // Act
            transparencyLogService.logAction(organizationId, sampleRequest, null);

            // Assert
            verify(logRepository).save(argThat(log -> "system".equals(log.getCreatedBy())));
        }

        @Test
        @DisplayName("Should log action programmatically")
        void shouldLogActionProgrammatically() {
            // Arrange
            when(logRepository.save(any(TransparencyLog.class))).thenReturn(sampleLog);

            // Act
            transparencyLogService.logAction(
                    organizationId,
                    ActionType.CONTENT_GENERATION,
                    "Generated blog post",
                    "Created new blog post about SEO tips",
                    "Content gap identified in topic cluster",
                    "Increased organic traffic",
                    "Article",
                    UUID.randomUUID(),
                    Map.of("topic", "SEO Tips", "word_count", 1500)
            );

            // Assert
            verify(logRepository).save(argThat(log ->
                    log.getActionType() == ActionType.CONTENT_GENERATION &&
                            "Generated blog post".equals(log.getActionTitle())
            ));
        }
    }

    @Nested
    @DisplayName("getLogEntry Tests")
    class GetLogEntryTests {

        @Test
        @DisplayName("Should return log entry by ID")
        void shouldReturnLogEntryById() {
            // Arrange
            when(logRepository.findById(logId)).thenReturn(Optional.of(sampleLog));
            when(logMapper.toResponse(sampleLog)).thenReturn(sampleResponse);

            // Act
            TransparencyLogResponse result = transparencyLogService.getLogEntry(logId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(logId);
            assertThat(result.getActionType()).isEqualTo(ActionType.SEO_FIX);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent log")
        void shouldThrowExceptionForNonExistentLog() {
            // Arrange
            when(logRepository.findById(logId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> transparencyLogService.getLogEntry(logId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Log entry not found");
        }
    }

    @Nested
    @DisplayName("getLogs Tests")
    class GetLogsTests {

        @Test
        @DisplayName("Should return paginated logs")
        void shouldReturnPaginatedLogs() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<TransparencyLog> logsPage = new PageImpl<>(List.of(sampleLog), pageable, 1);

            when(logRepository.findByOrganizationId(organizationId, pageable)).thenReturn(logsPage);
            when(logMapper.toResponse(sampleLog)).thenReturn(sampleResponse);

            // Act
            Page<TransparencyLogResponse> result = transparencyLogService.getLogs(organizationId, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("getLogsByActionType Tests")
    class GetLogsByActionTypeTests {

        @Test
        @DisplayName("Should return logs filtered by action type")
        void shouldReturnLogsFilteredByActionType() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<TransparencyLog> logsPage = new PageImpl<>(List.of(sampleLog), pageable, 1);

            when(logRepository.findByOrganizationIdAndActionType(organizationId, ActionType.SEO_FIX, pageable))
                    .thenReturn(logsPage);
            when(logMapper.toResponse(sampleLog)).thenReturn(sampleResponse);

            // Act
            Page<TransparencyLogResponse> result = transparencyLogService.getLogsByActionType(
                    organizationId, ActionType.SEO_FIX, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getActionType()).isEqualTo(ActionType.SEO_FIX);
        }
    }

    @Nested
    @DisplayName("getLogsByOutcomeStatus Tests")
    class GetLogsByOutcomeStatusTests {

        @Test
        @DisplayName("Should return logs filtered by outcome status")
        void shouldReturnLogsFilteredByOutcomeStatus() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<TransparencyLog> logsPage = new PageImpl<>(List.of(sampleLog), pageable, 1);

            when(logRepository.findByOrganizationIdAndOutcomeStatus(organizationId, OutcomeStatus.PENDING, pageable))
                    .thenReturn(logsPage);
            when(logMapper.toResponse(sampleLog)).thenReturn(sampleResponse);

            // Act
            Page<TransparencyLogResponse> result = transparencyLogService.getLogsByOutcomeStatus(
                    organizationId, OutcomeStatus.PENDING, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("updateOutcome Tests")
    class UpdateOutcomeTests {

        @Test
        @DisplayName("Should update outcome successfully")
        void shouldUpdateOutcomeSuccessfully() {
            // Arrange
            UpdateOutcomeRequest updateRequest = UpdateOutcomeRequest.builder()
                    .outcomeStatus(OutcomeStatus.SUCCESS)
                    .actualOutcome("Meta description now showing in search results")
                    .build();

            TransparencyLog updatedLog = TransparencyLog.builder()
                    .id(logId)
                    .organizationId(organizationId)
                    .actionType(ActionType.SEO_FIX)
                    .actionTitle("Fixed missing meta description")
                    .outcomeStatus(OutcomeStatus.SUCCESS)
                    .actualOutcome("Meta description now showing in search results")
                    .outcomeMeasuredAt(Instant.now())
                    .build();

            TransparencyLogResponse updatedResponse = TransparencyLogResponse.builder()
                    .id(logId)
                    .outcomeStatus(OutcomeStatus.SUCCESS)
                    .actualOutcome("Meta description now showing in search results")
                    .build();

            when(logRepository.findById(logId)).thenReturn(Optional.of(sampleLog));
            when(logRepository.save(any(TransparencyLog.class))).thenReturn(updatedLog);
            when(logMapper.toResponse(any(TransparencyLog.class))).thenReturn(updatedResponse);

            // Act
            TransparencyLogResponse result = transparencyLogService.updateOutcome(logId, updateRequest);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getOutcomeStatus()).isEqualTo(OutcomeStatus.SUCCESS);
            assertThat(result.getActualOutcome()).isEqualTo("Meta description now showing in search results");
            verify(logRepository).save(any(TransparencyLog.class));
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent log")
        void shouldThrowExceptionForNonExistentLog() {
            // Arrange
            UpdateOutcomeRequest updateRequest = UpdateOutcomeRequest.builder()
                    .outcomeStatus(OutcomeStatus.SUCCESS)
                    .build();

            when(logRepository.findById(logId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> transparencyLogService.updateOutcome(logId, updateRequest))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Log entry not found");
        }
    }

    @Nested
    @DisplayName("getSummary Tests")
    class GetSummaryTests {

        @Test
        @DisplayName("Should return transparency summary")
        void shouldReturnTransparencySummary() {
            // Arrange
            Instant since = Instant.now().minus(30, ChronoUnit.DAYS);

            List<Object[]> actionTypeCounts = List.of(
                    new Object[]{ActionType.SEO_FIX, 10L},
                    new Object[]{ActionType.CONTENT_GENERATION, 5L},
                    new Object[]{ActionType.LEAD_SCORING, 3L}
            );

            List<Object[]> statusCounts = List.of(
                    new Object[]{OutcomeStatus.SUCCESS, 12L},
                    new Object[]{OutcomeStatus.PARTIAL, 3L},
                    new Object[]{OutcomeStatus.FAILED, 1L},
                    new Object[]{OutcomeStatus.PENDING, 2L}
            );

            Pageable pageable = PageRequest.of(0, 5);
            Page<TransparencyLog> recentPage = new PageImpl<>(List.of(sampleLog));

            when(logRepository.countByActionTypeSince(eq(organizationId), any(Instant.class)))
                    .thenReturn(actionTypeCounts);
            when(logRepository.countByOutcomeStatusSince(eq(organizationId), any(Instant.class)))
                    .thenReturn(statusCounts);
            when(logRepository.findByOrganizationId(eq(organizationId), any(Pageable.class)))
                    .thenReturn(recentPage);
            when(logMapper.toResponseList(anyList())).thenReturn(List.of(sampleResponse));

            // Act
            TransparencySummaryResponse result = transparencyLogService.getSummary(organizationId, since);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getTotalActions()).isEqualTo(18);
            assertThat(result.getSuccessfulOutcomes()).isEqualTo(12);
            assertThat(result.getPartialOutcomes()).isEqualTo(3);
            assertThat(result.getFailedOutcomes()).isEqualTo(1);
            assertThat(result.getPendingOutcomes()).isEqualTo(2);
            // Success rate: 12 / (12 + 3 + 1) = 12/16 = 75%
            assertThat(result.getSuccessRate()).isEqualTo(75.0);
            assertThat(result.getActionsByType()).containsEntry("SEO_FIX", 10L);
            assertThat(result.getActionsByType()).containsEntry("CONTENT_GENERATION", 5L);
        }

        @Test
        @DisplayName("Should return zero success rate when no measured outcomes")
        void shouldReturnZeroSuccessRateWhenNoMeasuredOutcomes() {
            // Arrange
            Instant since = Instant.now().minus(30, ChronoUnit.DAYS);

            List<Object[]> actionTypeCounts = List.of(
                    new Object[]{ActionType.SEO_FIX, 5L}
            );

            List<Object[]> statusCounts = List.of(
                    new Object[]{OutcomeStatus.PENDING, 5L}
            );

            Page<TransparencyLog> recentPage = new PageImpl<>(List.of());

            when(logRepository.countByActionTypeSince(eq(organizationId), any(Instant.class)))
                    .thenReturn(actionTypeCounts);
            when(logRepository.countByOutcomeStatusSince(eq(organizationId), any(Instant.class)))
                    .thenReturn(statusCounts);
            when(logRepository.findByOrganizationId(eq(organizationId), any(Pageable.class)))
                    .thenReturn(recentPage);
            when(logMapper.toResponseList(anyList())).thenReturn(List.of());

            // Act
            TransparencySummaryResponse result = transparencyLogService.getSummary(organizationId, since);

            // Assert
            assertThat(result.getSuccessRate()).isEqualTo(0.0);
            assertThat(result.getPendingOutcomes()).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("getPendingOutcomes Tests")
    class GetPendingOutcomesTests {

        @Test
        @DisplayName("Should return pending outcomes older than specified days")
        void shouldReturnPendingOutcomesOlderThanDays() {
            // Arrange
            int olderThanDays = 7;
            List<TransparencyLog> pendingLogs = List.of(sampleLog);

            when(logRepository.findPendingOutcomes(eq(organizationId), any(Instant.class)))
                    .thenReturn(pendingLogs);
            when(logMapper.toResponseList(pendingLogs)).thenReturn(List.of(sampleResponse));

            // Act
            List<TransparencyLogResponse> result = transparencyLogService.getPendingOutcomes(
                    organizationId, olderThanDays);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(logRepository).findPendingOutcomes(eq(organizationId), any(Instant.class));
        }
    }

    @Nested
    @DisplayName("getLogsByRelatedEntity Tests")
    class GetLogsByRelatedEntityTests {

        @Test
        @DisplayName("Should return logs for related entity")
        void shouldReturnLogsForRelatedEntity() {
            // Arrange
            String entityType = "Article";
            UUID entityId = UUID.randomUUID();

            sampleLog.setRelatedEntityType(entityType);
            sampleLog.setRelatedEntityId(entityId);

            when(logRepository.findByRelatedEntity(entityType, entityId)).thenReturn(List.of(sampleLog));
            when(logMapper.toResponseList(anyList())).thenReturn(List.of(sampleResponse));

            // Act
            List<TransparencyLogResponse> result = transparencyLogService.getLogsByRelatedEntity(
                    entityType, entityId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(logRepository).findByRelatedEntity(entityType, entityId);
        }
    }

    @Nested
    @DisplayName("deleteOldLogs Tests")
    class DeleteOldLogsTests {

        @Test
        @DisplayName("Should delete old logs")
        void shouldDeleteOldLogs() {
            // Arrange
            int olderThanDays = 90;
            doNothing().when(logRepository).deleteByOrganizationIdAndPerformedAtBefore(
                    eq(organizationId), any(Instant.class));

            // Act
            transparencyLogService.deleteOldLogs(organizationId, olderThanDays);

            // Assert
            verify(logRepository).deleteByOrganizationIdAndPerformedAtBefore(
                    eq(organizationId), any(Instant.class));
        }
    }
}
