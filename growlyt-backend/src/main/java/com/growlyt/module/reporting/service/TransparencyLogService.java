package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.TransparencyLogMapper;
import com.growlyt.module.reporting.repository.TransparencyLogRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for transparency logging ("Why We Did This" feature).
 * Logs all automated actions with reasoning and tracks outcomes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransparencyLogService {

    private final TransparencyLogRepository logRepository;
    private final TransparencyLogMapper logMapper;

    /**
     * Log an automated action with reasoning.
     */
    @Transactional
    public TransparencyLogResponse logAction(UUID organizationId, TransparencyLogRequest request, String createdBy) {
        TransparencyLog logEntry = logMapper.toEntity(request);
        logEntry.setOrganizationId(organizationId);
        logEntry.setCreatedBy(createdBy != null ? createdBy : "system");
        logEntry.setPerformedAt(Instant.now());
        logEntry.setOutcomeStatus(OutcomeStatus.PENDING);

        TransparencyLog saved = logRepository.save(logEntry);
        log.info("Logged action {} for organization {}", request.getActionType(), organizationId);

        return logMapper.toResponse(saved);
    }

    /**
     * Log an action programmatically (for use by other services).
     */
    @Transactional
    public void logAction(UUID organizationId, ActionType actionType, String title, String description,
                          String reasoning, String expectedOutcome, String relatedEntityType,
                          UUID relatedEntityId, Map<String, Object> dataPoints) {
        TransparencyLog logEntry = TransparencyLog.builder()
                .organizationId(organizationId)
                .actionType(actionType)
                .actionTitle(title)
                .actionDescription(description)
                .reasoning(reasoning)
                .expectedOutcome(expectedOutcome)
                .relatedEntityType(relatedEntityType)
                .relatedEntityId(relatedEntityId)
                .dataPoints(dataPoints != null ? dataPoints : Map.of())
                .outcomeStatus(OutcomeStatus.PENDING)
                .performedAt(Instant.now())
                .createdBy("system")
                .build();

        logRepository.save(logEntry);
        log.debug("Logged {} action for entity {} ({})", actionType, relatedEntityType, relatedEntityId);
    }

    /**
     * Get a log entry by ID.
     */
    @Transactional(readOnly = true)
    public TransparencyLogResponse getLogEntry(UUID logId) {
        TransparencyLog entry = logRepository.findById(logId)
                .orElseThrow(() -> new EntityNotFoundException("Log entry not found: " + logId));
        return logMapper.toResponse(entry);
    }

    /**
     * Get all log entries for an organization.
     */
    @Transactional(readOnly = true)
    public Page<TransparencyLogResponse> getLogs(UUID organizationId, Pageable pageable) {
        Page<TransparencyLog> logs = logRepository.findByOrganizationId(organizationId, pageable);
        return logs.map(logMapper::toResponse);
    }

    /**
     * Get log entries by action type.
     */
    @Transactional(readOnly = true)
    public Page<TransparencyLogResponse> getLogsByActionType(UUID organizationId, ActionType actionType,
                                                              Pageable pageable) {
        Page<TransparencyLog> logs = logRepository.findByOrganizationIdAndActionType(
                organizationId, actionType, pageable);
        return logs.map(logMapper::toResponse);
    }

    /**
     * Get log entries by outcome status.
     */
    @Transactional(readOnly = true)
    public Page<TransparencyLogResponse> getLogsByOutcomeStatus(UUID organizationId, OutcomeStatus status,
                                                                 Pageable pageable) {
        Page<TransparencyLog> logs = logRepository.findByOrganizationIdAndOutcomeStatus(
                organizationId, status, pageable);
        return logs.map(logMapper::toResponse);
    }

    /**
     * Get log entries by date range.
     */
    @Transactional(readOnly = true)
    public Page<TransparencyLogResponse> getLogsByDateRange(UUID organizationId, Instant startDate,
                                                             Instant endDate, Pageable pageable) {
        Page<TransparencyLog> logs = logRepository.findByDateRange(
                organizationId, startDate, endDate, pageable);
        return logs.map(logMapper::toResponse);
    }

    /**
     * Get log entries for a related entity.
     */
    @Transactional(readOnly = true)
    public List<TransparencyLogResponse> getLogsByRelatedEntity(String entityType, UUID entityId) {
        List<TransparencyLog> logs = logRepository.findByRelatedEntity(entityType, entityId);
        return logMapper.toResponseList(logs);
    }

    /**
     * Update the outcome of an action.
     */
    @Transactional
    public TransparencyLogResponse updateOutcome(UUID logId, UpdateOutcomeRequest request) {
        TransparencyLog entry = logRepository.findById(logId)
                .orElseThrow(() -> new EntityNotFoundException("Log entry not found: " + logId));

        entry.setOutcomeStatus(request.getOutcomeStatus());
        entry.setActualOutcome(request.getActualOutcome());
        entry.setOutcomeMeasuredAt(Instant.now());

        TransparencyLog saved = logRepository.save(entry);
        log.info("Updated outcome for log entry {} to {}", logId, request.getOutcomeStatus());

        return logMapper.toResponse(saved);
    }

    /**
     * Get transparency summary statistics.
     */
    @Transactional(readOnly = true)
    public TransparencySummaryResponse getSummary(UUID organizationId, Instant since) {
        // Count by action type
        List<Object[]> actionTypeCounts = logRepository.countByActionTypeSince(organizationId, since);
        Map<String, Long> actionsByType = new HashMap<>();
        long totalActions = 0;
        for (Object[] row : actionTypeCounts) {
            ActionType type = (ActionType) row[0];
            Long count = (Long) row[1];
            actionsByType.put(type.name(), count);
            totalActions += count;
        }

        // Count by outcome status
        List<Object[]> statusCounts = logRepository.countByOutcomeStatusSince(organizationId, since);
        Map<String, Long> actionsByStatus = new HashMap<>();
        long successfulOutcomes = 0;
        long partialOutcomes = 0;
        long failedOutcomes = 0;
        long pendingOutcomes = 0;

        for (Object[] row : statusCounts) {
            OutcomeStatus status = (OutcomeStatus) row[0];
            Long count = (Long) row[1];
            actionsByStatus.put(status.name(), count);

            switch (status) {
                case SUCCESS -> successfulOutcomes = count;
                case PARTIAL -> partialOutcomes = count;
                case FAILED -> failedOutcomes = count;
                case PENDING -> pendingOutcomes = count;
            }
        }

        // Calculate success rate (excluding pending)
        long measuredOutcomes = successfulOutcomes + partialOutcomes + failedOutcomes;
        double successRate = measuredOutcomes > 0
                ? (double) successfulOutcomes / measuredOutcomes * 100
                : 0;

        // Get recent highlights
        Pageable highlightPageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "performedAt"));
        Page<TransparencyLog> recentPage = logRepository.findByOrganizationId(organizationId, highlightPageable);
        List<TransparencyLogResponse> recentHighlights = logMapper.toResponseList(recentPage.getContent());

        return TransparencySummaryResponse.builder()
                .totalActions(totalActions)
                .successfulOutcomes(successfulOutcomes)
                .partialOutcomes(partialOutcomes)
                .failedOutcomes(failedOutcomes)
                .pendingOutcomes(pendingOutcomes)
                .successRate(successRate)
                .actionsByType(actionsByType)
                .actionsByStatus(actionsByStatus)
                .recentHighlights(recentHighlights)
                .build();
    }

    /**
     * Get pending outcomes that need to be measured.
     */
    @Transactional(readOnly = true)
    public List<TransparencyLogResponse> getPendingOutcomes(UUID organizationId, int olderThanDays) {
        Instant before = Instant.now().minus(olderThanDays, ChronoUnit.DAYS);
        List<TransparencyLog> pending = logRepository.findPendingOutcomes(organizationId, before);
        return logMapper.toResponseList(pending);
    }

    /**
     * Delete old log entries.
     */
    @Transactional
    public void deleteOldLogs(UUID organizationId, int olderThanDays) {
        Instant before = Instant.now().minus(olderThanDays, ChronoUnit.DAYS);
        logRepository.deleteByOrganizationIdAndPerformedAtBefore(organizationId, before);
        log.info("Deleted log entries older than {} days for organization {}", olderThanDays, organizationId);
    }
}
